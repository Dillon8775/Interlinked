package net.dillon.interlinked.mixin;

import net.dillon.interlinked.helper.ModHelper;
import net.dillon.interlinked.team.Saved;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Implements damage, dying and healing logic for Interlinked players.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements Saved {
    @Unique
    private boolean selfSaved;

    public LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void setSaved(boolean saved) {
        this.selfSaved = saved;
    }

    @Override
    public boolean wasSaved() {
        return this.selfSaved;
    }

    /**
     * @return this self entity.
     */
    @Unique
    private LivingEntity self() {
        return ((LivingEntity) (Object) this);
    }

    /**
     * Heals all other players in a team.
     */
    @Inject(method = "heal", at = @At("TAIL"))
    private void healOtherPlayers(final float heal, CallbackInfo ci) {
        TeamManager.sendToEachPlayer(this.self(), teamPlayer -> teamPlayer.heal(heal));
    }

    /**
     * Heals all other players in a team, naturally.
     */
    @Inject(method = "healNaturally", at = @At("TAIL"))
    private void healOtherPlayersNaturally(final float heal, CallbackInfo ci) {
        TeamManager.sendToEachPlayer(this.self(), teamPlayer -> teamPlayer.healNaturally(heal));
    }

    /**
     * Kills all other players who were not holding a totem.
     */
    @Inject(method = "checkTotemDeathProtection", at = @At("TAIL"))
    private void killOtherPlayers(DamageSource killingDamage, CallbackInfoReturnable<Boolean> cir) {
        if (!(this.self() instanceof ServerPlayer self)) {
            return;
        }

        if (ModHelper.isSyncing(self)) {
            return;
        }

        this.setSaved(cir.getReturnValueZ());

        TeamManager.sendToEachPlayer(self, teamPlayer -> {
            if (teamPlayer.isDeadOrDying()) {
                return;
            }

            // The original player was saved by their totem.
            if (this.wasSaved()) {
                teamPlayer.hurtServer(self.level(), teamPlayer.damageSources().magic(), Float.MAX_VALUE);
            }
        });
    }

    /**
     * Prevents players from losing their inventory upon death if their has team has it enabled.
     */
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"), cancellable = true)
    private void preventDroppingLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
        if (!(this.self() instanceof ServerPlayer self)) {
            return;
        }

        if (self.level().getGameRules().get(GameRules.KEEP_INVENTORY) || !TeamManager.shouldPlayerKeepInventory(self)) {
            return;
        }

        // Cancel out of player should keep inventory
        ci.cancel();
    }
}