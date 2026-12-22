package net.dillon.interlinked.mixin;

import com.mojang.authlib.GameProfile;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.helper.ModHelper;
import net.dillon.interlinked.helper.ModTexts;
import net.dillon.interlinked.option.OptionInstances;
import net.dillon.interlinked.team.Saved;
import net.dillon.interlinked.team.Team;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static net.dillon.interlinked.helper.ModHelper.getPlayerListFromLevel;
import static net.dillon.interlinked.helper.ModHelper.safeKill;

/**
 * Implements basic logic for interlinked players.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {
    @Shadow
    public abstract void teleportTo(double x, double y, double z);
    @Shadow
    public abstract GameType gameMode();
    @Unique
    private static final Identifier HEART_PER_PLAYER = Identifier.fromNamespaceAndPath(
            ModConstants.MOD_ID,
            "heart_per_player"
    );
    @Unique
    private boolean wasDeadBeforeHurt;

    public ServerPlayerMixin(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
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
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void cancelFriendlyFire(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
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
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void captureDeathState(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        wasDeadBeforeHurt = getSelf().isDeadOrDying();
    }

    /**
     * Hurts all other players on a team.
     */
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void hurtOtherPlayers(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer self = getSelf();

        if (!cir.getReturnValueZ() || ModHelper.isSyncing(self)) {
            return;
        }

        boolean justDied = !wasDeadBeforeHurt && self.isDeadOrDying();

        TeamManager.sendToEachPlayer(self, teamPlayer -> {
            teamPlayer.hurtServer(
                    level,
                    source,
                    damage
            );

            // Safe kill other players
            if (justDied && !((Saved)self).wasSaved()) {
                if (!((Saved)teamPlayer).wasSaved()) {
                    safeKill(teamPlayer, level, damageSources());
                }
            } else if (justDied && !((Saved)teamPlayer).wasSaved()) {
                if (!((Saved)self).wasSaved()) {
                    safeKill(self, level, damageSources());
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
                maxHealth.addOrUpdateTransientModifier(new AttributeModifier(
                        HEART_PER_PLAYER,
                        teamMembersOnline.size() * 2.0,
                        AttributeModifier.Operation.ADD_VALUE
                ));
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
                            leaderPlayer.level(),
                            leaderPlayer.getX(),
                            leaderPlayer.getY(),
                            leaderPlayer.getZ(),
                            Set.of(),
                            self.getYRot(),
                            self.getXRot(),
                            false
                    );
                }
            }
        }

        // Remove modifier if the player is not on a team
        if (!onTeam) {
            maxHealth.removeModifier(HEART_PER_PLAYER);
        }
    }
}