package net.dillon.interlinked.mixin;

import com.mojang.authlib.GameProfile;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.helper.ModHelper;
import net.dillon.interlinked.helper.ModTexts;
import net.dillon.interlinked.option.OptionInstances;
import net.dillon.interlinked.team.Saved;
import net.dillon.interlinked.team.Team;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static net.dillon.interlinked.helper.ModHelper.getPlayerListFromLevel;
import static net.dillon.interlinked.helper.ModHelper.safeKill;

/**
 * Implements basic logic for interlinked players.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {
    @Shadow
    public abstract void teleportTo(double x, double y, double z);

    /**
     * 1.20.1 attribute modifiers are keyed by {@link UUID} instead of a ResourceLocation,
     * so a stable UUID is derived from the modifier name to keep it identical across sessions.
     */
    @Unique
    private static final String HEART_PER_PLAYER_NAME = ModConstants.MOD_ID + ":heart_per_player";
    @Unique
    private static final UUID HEART_PER_PLAYER_ID = UUID.nameUUIDFromBytes(
            HEART_PER_PLAYER_NAME.getBytes(StandardCharsets.UTF_8)
    );
    @Unique
    private boolean wasDeadBeforeHurt;

    public ServerPlayerMixin(Level level, BlockPos blockPos, float f, GameProfile gameProfile) {
        super(level, blockPos, f, gameProfile);
    }

    /**
     * @return the self server player object.
     */
    @Unique
    private ServerPlayer getSelf() {
        return (ServerPlayer) (Object)this;
    }

    /**
     * Cancels out damage if it comes from another player in a {@code Interlinked Team} and {@code friendly fire} is enabled.
     */
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void cancelFriendlyFire(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        // Get this player name
        ServerPlayer self = getSelf();
        String selfName = self.getScoreboardName();

        for (Team data : OptionInstances.common().teams) {
            // Continue to next statement if friendly fire isn't enabled
            if (!data.isFriendlyFire()) {
                return;
            }

            // Get players
            List<String> players = data.getPlayers();

            // Continue to next statement if player isn't in this team
            if (!players.contains(selfName)) {
                continue;
            }

            // Check if attacker is player
            Entity attacker = source.getEntity();
            if (attacker instanceof ServerPlayer attackerPlayer) {
                String attackerName = attackerPlayer.getScoreboardName();

                // Cancel out damage from attacker if they are both on the same team and friendly fire is enabled
                if (players.contains(attackerName)) {
                    attackerPlayer.sendSystemMessage(ModTexts.ATTACK_FRIENDLY_FIRE, true);
                    cir.cancel();
                }
            }
        }
    }

    /**
     * Captures weather the player was already dead before they were hurt, making damaging other players not instantly kill them when a team player doesn't respawn.
     */
    @Inject(method = "hurt", at = @At("HEAD"))
    private void captureDeathState(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        wasDeadBeforeHurt = getSelf().isDeadOrDying();
    }

    /**
     * Hurts all other players on a team.
     */
    @Inject(method = "hurt", at = @At("RETURN"))
    private void hurtOtherPlayers(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer self = getSelf();

        if (!cir.getReturnValueZ() || ModHelper.isSyncing(self)) {
            return;
        }

        boolean justDied = !wasDeadBeforeHurt && self.isDeadOrDying();

        TeamManager.sendToEachPlayer(self, teamPlayer -> {
            teamPlayer.hurt(
                    source,
                    damage
            );

            // Safe kill other players
            if (justDied && !((Saved)self).wasSaved()) {
                if (!((Saved)teamPlayer).wasSaved()) {
                    safeKill(teamPlayer, damageSources());
                }
            } else if (justDied && !((Saved)teamPlayer).wasSaved()) {
                if (!((Saved)self).wasSaved()) {
                    safeKill(self, damageSources());
                }
            }
        });
    }

    /**
     * Ticks interlinked player logic.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void interlinkedPlayerTick(CallbackInfo ci) {
        Level level = this.level();

        // Only continue in instance of server level
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // Get self
        ServerPlayer self = getSelf();

        // Get player name
        String playerName = self.getScoreboardName();

        // Get player attributes
        boolean onTeam = false;
        AttributeInstance maxHealth = self.getAttribute(Attributes.MAX_HEALTH);

        // Iterate over each team
        for (Team team : OptionInstances.common().teams) {
            List<String> players = team.getPlayers();

            // HeartPerPlayer logic
            if (team.shouldGiveExtraHeartPerPlayer()) {
                // Determine the amount of team members online
                List<ServerPlayer> teamMembersOnline = new ArrayList<>();
                players.forEach(teamPlayerName -> {
                    ServerPlayer teamPlayer = TeamManager.getPlayerByName(getPlayerListFromLevel(serverLevel), teamPlayerName);
                    // If player is not null (meaning they are online), add to list
                    if (teamPlayer != null) {
                        teamMembersOnline.add(teamPlayer);
                    }
                });

                // Update max health for each player accordingly
                // (1.20.1 has no addOrUpdateTransientModifier: replace the modifier only when its value changes,
                // since addTransientModifier throws if a modifier with the same UUID is already present)
                double extraHealth = teamMembersOnline.size() * 2.0;
                AttributeModifier existing = maxHealth.getModifier(HEART_PER_PLAYER_ID);
                if (existing == null || existing.getAmount() != extraHealth) {
                    if (existing != null) {
                        maxHealth.removeModifier(HEART_PER_PLAYER_ID);
                    }
                    maxHealth.addTransientModifier(new AttributeModifier(
                            HEART_PER_PLAYER_ID,
                            HEART_PER_PLAYER_NAME,
                            extraHealth,
                            AttributeModifier.Operation.ADDITION
                    ));
                    clampHealthToMax(self);
                }
            }

            // Cancel out if player isn't in team because it won't work otherwise
            if (!players.contains(playerName)) {
                continue;
            } else { // Otherwise, set on team to true
                onTeam = team.shouldGiveExtraHeartPerPlayer();
            }

            // Team Leader logic
            ServerPlayer leaderPlayer = TeamManager.getTeamLeader(team, getPlayerListFromLevel(serverLevel));
            if (leaderPlayer == null) {
                continue;
            }

            // Ensure leader has glowing
            if (!leaderPlayer.hasEffect(MobEffects.GLOWING)) {
                ModHelper.addGlowingEffectIfNotNull(leaderPlayer);
            }

            // Ensure leaders game mode is valid
            boolean isLeaderValidGameMode = ModHelper.isValidGameMode(leaderPlayer);
            if (!isLeaderValidGameMode) {
                continue;
            }

            // Safe-guard health
            if (team.isHealthLink()
                    && !self.isDeadOrDying()
                    && !leaderPlayer.isDeadOrDying()
                    && self.getHealth() != leaderPlayer.getHealth()) {
                self.setHealth(leaderPlayer.getHealth());
            }

            // Tele-Link logic (ensure player is not the leader)
            if (team.isTeleLink()) {
                int teleLinkDistance = team.getTeleLinkDistance() * team.getTeleLinkDistance();
                boolean awayFromLeader = self.distanceToSqr(leaderPlayer) >= teleLinkDistance
                        || (self.level().dimension() != leaderPlayer.level().dimension());
                if (!leaderPlayer.isDeadOrDying()
                        && ModHelper.isValidGameMode(self)
                        && !playerName.equals(leaderPlayer.getScoreboardName())
                        && awayFromLeader) {

                    self.teleportTo(
                            serverLevel,
                            leaderPlayer.getX(),
                            leaderPlayer.getY(),
                            leaderPlayer.getZ(),
                            Set.of(),
                            self.getYRot(),
                            self.getXRot()
                    );
                }
            }
        }

        // Remove modifier if the player is not on a team
        if (!onTeam && maxHealth.getModifier(HEART_PER_PLAYER_ID) != null) {
            maxHealth.removeModifier(HEART_PER_PLAYER_ID);
            clampHealthToMax(self);
        }
    }

    /**
     * 1.20.1 does not clamp current health when max health drops (1.21 does this in
     * {@code LivingEntity#refreshDirtyAttributes}), so the player would keep the extra hearts
     * and the HUD would still draw them. Clamp manually after changing the modifier.
     */
    @Unique
    private static void clampHealthToMax(ServerPlayer player) {
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}