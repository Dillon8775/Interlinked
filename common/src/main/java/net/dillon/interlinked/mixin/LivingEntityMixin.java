package net.dillon.interlinked.mixin;

import net.dillon.interlinked.helper.ModHelper;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Implements damage, dying and healing logic for Interlinked players.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    /**
     * Heals all other players in a team.
     */
    @Inject(method = "heal", at = @At("TAIL"))
    private void healOtherPlayers(final float heal, CallbackInfo ci) {
        TeamManager.sendToEachPlayer((LivingEntity) (Object)this, teamPlayer -> teamPlayer.heal(heal));
    }

    /**
     * Heals all other players in a team, naturally.
     */
    @Inject(method = "healNaturally", at = @At("TAIL"))
    private void healOtherPlayersNaturally(final float heal, CallbackInfo ci) {
        TeamManager.sendToEachPlayer((LivingEntity) (Object)this, teamPlayer -> teamPlayer.healNaturally(heal));
    }

    /**
     * Kills all other players who were not holding a totem.
     */
    @Inject(method = "checkTotemDeathProtection", at = @At("TAIL"))
    private void killOtherPlayers(DamageSource killingDamage, CallbackInfoReturnable<Boolean> cir) {
        if (!((LivingEntity)(Object)this instanceof ServerPlayer self)) {
            return;
        }

        if (ModHelper.isSyncing(self)) {
            return;
        }

        boolean selfSaved = cir.getReturnValueZ();

        TeamManager.sendToEachPlayer(self, teamPlayer -> {
            if (teamPlayer.isDeadOrDying()) {
                return;
            }

            // The original player was saved by their totem.
            if (selfSaved) {
                teamPlayer.hurtServer(self.level(), teamPlayer.damageSources().magic(), Float.MAX_VALUE);
            }
        });
    }
}