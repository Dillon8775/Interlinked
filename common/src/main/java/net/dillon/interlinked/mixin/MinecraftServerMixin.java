package net.dillon.interlinked.mixin;

import net.dillon.interlinked.team.Team;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

import static net.dillon.interlinked.option.OptionInstances.updateCommon;

/**
 * Implements all tick events for each Interlinked team.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow
    public abstract PlayerList getPlayerList();

    /**
     * Ticks Interlinked teams.
     */
    @Inject(method = "tickServer", at = @At("TAIL"))
    private void interlinkedServerTick(BooleanSupplier haveTime, CallbackInfo ci) {
        updateCommon(interlinked -> {
            for (Team team : interlinked.teams) {
                // Continue iteration if team shouldn't swap leaders
                if (!team.shouldSwapLeaders()) {
                    continue;
                }

                // Get list of all team players
                List<String> rawTeamPlayers = team.getPlayers();

                // Get list of all online players
                List<ServerPlayer> onlineServerPlayers = rawTeamPlayers.stream()
                        .map(this.getPlayerList()::getPlayerByName)
                        .filter(Objects::nonNull)
                        .toList();

                // Stop iteration if not enough players are online
                if (onlineServerPlayers.size() <= 1) {
                    return;
                }

                // Decrement ticks as long as enough players are online
                if (team.getTicksUntilLeaderSwap() > 0) {
                    team.decrementTicksUntilLeadersSwap();
                }

                // Swap team leader once timer reaches 0
                if (team.getTicksUntilLeaderSwap() == 0) {
                    List<String> onlineTeamPlayers = onlineServerPlayers.stream()
                            .map(ServerPlayer::getScoreboardName)
                            .toList();

                    int leaderIndex = onlineTeamPlayers.indexOf(team.getTeamLeader());
                    String newTeamLeader;

                    if (leaderIndex == -1 || leaderIndex == onlineTeamPlayers.size() - 1) {
                        newTeamLeader = onlineTeamPlayers.getFirst();
                    } else {
                        newTeamLeader = onlineTeamPlayers.get(leaderIndex + 1);
                    }
                    TeamManager.changeTeamLeader(team, newTeamLeader, this.getPlayerList());

                    team.setTicksUntilLeadersSwap(team.getInitialTicksUntilLeaderSwap());
                }
            }
        });
    }
}