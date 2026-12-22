package net.dillon.interlinked.helper;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.damagesource.DamageSources;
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
     * @return the {@link PlayerList} from a command context.
     */
    public static PlayerList getPlayerListFromContext(CommandContext<CommandSourceStack> context) {
        return getPlayerListFromLevel(context.getSource().getLevel());
    }

    /**
     * @return the {@link PlayerList} from a server level.
     */
    public static PlayerList getPlayerListFromLevel(ServerLevel serverLevel) {
        return serverLevel.getServer().getPlayerList();
    }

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
     * Safely kills a player.
     */
    public static void safeKill(ServerPlayer serverPlayer, ServerLevel level, DamageSources sources) {
        serverPlayer.hurtServer(level, sources.generic(), Float.MAX_VALUE);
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