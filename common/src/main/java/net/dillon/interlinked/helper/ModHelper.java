package net.dillon.interlinked.helper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Helper class for Interlinked.
 */
public class ModHelper {
    private static final ThreadLocal<Set<UUID>> SYNCING_PLAYERS = ThreadLocal.withInitial(HashSet::new);

    /**
     * @return the current list of syncing players.
     */
    public static ThreadLocal<Set<UUID>> syncingPlayers() {
        return SYNCING_PLAYERS;
    }

    /**
     * @return if this player is syncing with another player.
     */
    public static boolean isSyncing(ServerPlayer player) {
        return SYNCING_PLAYERS.get().contains(player.getUUID());
    }

    /**
     * @return if the player's game mode is valid for modification team members.
     */
    public static boolean isValidGameMode(ServerPlayer serverPlayer) {
        return serverPlayer.gameMode().isSurvival();
    }

    /**
     * Adds a glowing effect to a player if they aren't null.
     */
    public static void addGlowingEffectIfNotNull(ServerPlayer serverPlayer) {
        if (serverPlayer == null) {
            return;
        }

        serverPlayer.addEffect(new MobEffectInstance(MobEffects.GLOWING, -1, 0, false, false));
    }
}