package net.dillon.interlinked.team;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.dillon.dillonlib.task.CommonTasks;
import net.dillon.dillonlib.util.TickValue;
import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.helper.ModHelper;
import net.dillon.interlinked.helper.ModTexts;
import net.dillon.interlinked.option.DataNames;
import net.dillon.interlinked.option.ModCommonOptions;
import net.dillon.interlinked.option.OptionInstances;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static net.dillon.interlinked.helper.ModHelper.getPlayerListFromContext;
import static net.dillon.interlinked.helper.ModTexts.yesOrNo;
import static net.dillon.interlinked.option.OptionInstances.common;
import static net.dillon.interlinked.option.OptionInstances.updateCommon;

/**
 * Manages {@link Team}.
 */
public class TeamManager {

    /**
     * @return if a player is an {@code Interlinked Operator}.
     */
    public static boolean isInterlinkedOperator(ServerPlayer player) {
        return common().operators.contains(player.getScoreboardName());
    }

    /**
     * @return a team leader in a {@code Interlinked Team}.
     */
    public static ServerPlayer getTeamLeader(Team team, PlayerList playerList) {
        if (team == null || team.getTeamLeader().isEmpty()) {
            throw new RuntimeException("Team or team leader cannot be null or empty!");
        }

        return getPlayerByName(playerList, team.getTeamLeader());
    }

    /**
     * @return a {@link ServerPlayer} by its player name.
     */
    public static ServerPlayer getPlayerByName(PlayerList playerList, String playerName) {
        return playerList.getPlayer(playerName);
    }

    /**
     * @return if a team {@code exists}.
     */
    public static Team getTeamByName(String teamName) {
        for (Team team : common().teams) {
            if (team.getTeamName().equals(teamName)) {
                return team;
            }
        }

        return null;
    }

    /**
     * @return if any team was found.
     */
    private static boolean anyTeamFound(CommandContext<CommandSourceStack> context) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return false;
        }

        Set<Team> allTeams = common().teams;
        if (allTeams.isEmpty()) {
            context.getSource().sendFailure(ModTexts.NO_TEAMS_FOUND);
            return false;
        }

        return true;
    }

    /**
     * Sets a new team leader.
     */
    public static void changeTeamLeader(Team team, String newLeader, PlayerList playerList) {
        ServerPlayer previousLeader = TeamManager.getPlayerByName(playerList, team.getTeamLeader());
        if (previousLeader != null) {
            previousLeader.removeEffect(MobEffects.GLOWING);
        }

        team.setTeamLeader(newLeader);

        ServerPlayer newPlayerLeader = TeamManager.getPlayerByName(playerList, newLeader);
        ModHelper.addGlowingEffectIfNotNull(newPlayerLeader);

        playerList.getPlayers().forEach(onlinePlayer -> {
            if (onlinePlayer.equals(newPlayerLeader)) {
                onlinePlayer.sendOverlayMessage(
                        Component.literal("You are now the team leader!")
                                .withStyle(ChatFormatting.GREEN)
                );
            } else {
                onlinePlayer.sendOverlayMessage(
                        Component.literal(newLeader + " is now your team leader!")
                                .withStyle(ChatFormatting.RED)
                );
            }

            CommonTasks.playSoundFromLiving(onlinePlayer, SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS);
        });
    }

    /**
     * @return if a player on an Interlinked team should keep their inventory.
     */
    public static boolean shouldPlayerKeepInventory(ServerPlayer serverPlayer) {
        for (Team team : OptionInstances.common().teams) {
            // If not keep inventory then return original
            if (!team.isKeepInventory()) {
                return false;
            }

            // Iterate over each player as a string name
            List<String> teamPlayers = team.getPlayers();
            for (String teamPlayer : teamPlayers) {
                // If self scoreboard name equals team player return true
                if (serverPlayer.getScoreboardName().equals(teamPlayer)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Runs a command for a player when something happens to any player in the team.
     */
    public static <T extends LivingEntity> void sendToEachPlayer(final T entity, Consumer<ServerPlayer> teamPlayerConsumer) {
        Level level = entity.level();

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!(entity instanceof ServerPlayer serverPlayer)) {
            return;
        }

        Set<UUID> syncing = ModHelper.syncingPlayers().get();

        if (!syncing.add(serverPlayer.getUUID())) {
            return;
        }

        try {
            String playerName = serverPlayer.getScoreboardName();
            OptionInstances.common().teams.forEach(team -> {
                if (!team.getPlayers().contains(playerName) || !team.isHealthLink()) {
                    return;
                }

                for (String teamMember : team.getPlayers()) {
                    if (teamMember.equals(playerName)) {
                        continue;
                    }

                    ServerPlayer teamPlayer = getPlayerByName(serverLevel.getServer().getPlayerList(), teamMember);

                    if (teamPlayer == null || !syncing.add(teamPlayer.getUUID())) {
                        continue;
                    }

                    try {
                        teamPlayerConsumer.accept(teamPlayer);
                    } finally {
                        syncing.remove(teamPlayer.getUUID());
                    }
                }
            });
        } finally {
            syncing.remove(serverPlayer.getUUID());

            if (syncing.isEmpty()) {
                ModHelper.syncingPlayers().remove();
            }
        }
    }

    /**
     * {@code Deletes} and Interlinked team.
     */
    public static int deleteTeam(CommandContext<CommandSourceStack> context, String name) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        updateCommon(common -> {
            Team team = getTeamByName(name);
            if (team == null) {
                context.getSource().sendFailure(Component.literal("No team with that name was found."));
            } else {
                ServerPlayer leader = TeamManager.getTeamLeader(team, getPlayerListFromContext(context));
                if (leader != null) {
                    leader.removeEffect(MobEffects.GLOWING);
                }
                common.teams.remove(team);
                context.getSource().sendSuccess(() -> Component.literal("Team \"" + name + "\" was deleted."), true);
            }
        });

        return -1;
    }

    /**
     * {@code Lists all} Interlinked teams.
     */
    public static int disbandAllTeams(CommandContext<CommandSourceStack> context) {
        if (!anyTeamFound(context)) {
            return 0;
        }

        int t = 0;
        for (Team data : common().teams) {
            deleteTeam(context, data.getTeamName());
            t++;
        }

        context.getSource().sendSuccess(() -> Component.literal("Disbanded all teams."), false);
        return t;
    }

    /**
     * {@code Lists all} current Interlinked teams.
     */
    public static int listAllTeams(CommandContext<CommandSourceStack> context) {
        if (!anyTeamFound(context)) {
            return 0;
        }

        Component message = Component.literal("All current teams:");

        int t = 0;
        for (Team data : common().teams) {
            message = message.copy().append(
                    Component.literal("\n- " + data.getTeamName() + " (" + data.getPlayers().size() + " players)")
            );
            t++;
        }

        Component finalMessage = message;
        context.getSource().sendSuccess(() -> finalMessage, false);
        return t;
    }

    /**
     * {@code Lists all players} in an Interlinked Team.
     */
    public static int listAllPlayers(CommandContext<CommandSourceStack> context, String name) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        Team data = getTeamByName(name);

        if (data == null) {
            context.getSource().sendFailure(
                    ModTexts.TEAM_NOT_FOUND
            );
            return 0;
        }

        Component message = Component.literal("Players in team \"" + name + "\":");

        int p = 0;
        for (String player : data.getPlayers()) {
            message = message.copy().append(
                    Component.literal("\n- " + player)
            );
            p++;
        }

        Component finalMessage = message;
        context.getSource().sendSuccess(() -> finalMessage, false);
        return p;
    }

    /**
     * {@code Creates} a default Interlinked team.
     */
    public static int createDefaultTeam(
            CommandContext<CommandSourceStack> context,
            ServerPlayer executer,
            String teamName
    ) {
        String teamLeader = executer.getScoreboardName();

        return createTeam(
                context,
                new ArrayList<>(List.of(teamLeader)),
                teamName,
                teamLeader,
                false,
                true,
                100,
                true,
                false,
                false,
                false
        );
    }

    /**
     * {@code Creates} an Interlinked team.
     */
    public static int createTeam(
            CommandContext<CommandSourceStack> context,
            List<String> players,
            String teamName,
            String teamLeader,
            boolean swapLeaders,
            boolean teleLink,
            int teleportDistance,
            boolean healthLink,
            boolean heartPerPlayer,
            boolean friendlyFire,
            boolean keepInventory
    ) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        Team data = new Team(
                players,
                teamName,
                teamLeader,
                swapLeaders,
                teleLink,
                teleportDistance,
                healthLink,
                heartPerPlayer,
                friendlyFire,
                keepInventory
        );

        updateCommon(common -> {
            if (getTeamByName(teamName) != null) {
                context.getSource().sendSuccess(() -> ModTexts.TEAM_ALREADY_EXISTS, true);
            } else {
                common.teams.add(
                        data
                );

                context.getSource().sendSuccess(() -> Component.literal("Team \"" + teamName + "\" created."), true);
            }
        });

        ModHelper.addGlowingEffectIfNotNull(getTeamLeader(data, getPlayerListFromContext(context)));

        return 1;
    }

    /**
     * {@code Prints all team data} from an Interlinked team.
     */
    public static int getTeamData(CommandContext<CommandSourceStack> context, String name) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        Team team = getTeamByName(name);

        if (team == null) {
            context.getSource().sendFailure(
                    ModTexts.TEAM_NOT_FOUND
            );
            return 0;
        }

        Component teamName = Component.literal(team.getTeamName())
                .withStyle(ChatFormatting.AQUA);

        Component teamLeader = Component.literal(team.getTeamLeader())
                .withStyle(ChatFormatting.GOLD);

        Component shouldSwapLeaders = yesOrNo(team.shouldSwapLeaders());
        Component healthLink = yesOrNo(team.isHealthLink());
        Component giveExtraHeartPerPlayer = yesOrNo(team.shouldGiveExtraHeartPerPlayer());
        Component friendlyFire = yesOrNo(team.isFriendlyFire());
        Component keepInventory = yesOrNo(team.isKeepInventory());

        Component teleLink = yesOrNo(team.isTeleLink());
        Component teleLinkDistance = Component.literal(String.valueOf(team.getTeleLinkDistance()))
                .withStyle(ChatFormatting.AQUA);

        context.getSource().sendSuccess(
                () -> Component.literal("Team Name: ").append(teamName),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("Team Leader: ").append(teamLeader),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("Swap Leaders: ").append(shouldSwapLeaders),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("TeleLink: ").append(teleLink),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("TeleLink Distance: ").append(teleLinkDistance),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("HealthLink: ").append(healthLink),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("Give Extra Heart Per Player: ").append(giveExtraHeartPerPlayer),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("Friendly Fire: ").append(friendlyFire),
                false
        );

        context.getSource().sendSuccess(
                () -> Component.literal("Keep Inventory: ").append(keepInventory),
                false
        );

        return 1;
    }

    /**
     * Modifies {@code player data} in an Interlinked team, by removing or adding them.
     *
     * @see Team
     */
    public static int modifyPlayerData(CommandContext<CommandSourceStack> context, String name, ServerPlayer player, boolean add) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        Team data = getTeamByName(name);

        if (data == null) {
            context.getSource().sendFailure(
                    ModTexts.TEAM_NOT_FOUND
            );
            return 0;
        }

        String playerName = player.getScoreboardName();

        if (add) {
            if (data.getPlayers().contains(playerName)) {
                context.getSource().sendSuccess(
                        () -> Component.literal(playerName + " is already on this team."),
                        true
                );
                return 0;
            }

            data.getPlayers().add(playerName);

            context.getSource().sendSuccess(
                    () -> Component.literal("Added " + playerName + " to team \"" + name + "\"."),
                    true
            );
        } else {
            if (!data.getPlayers().contains(playerName)) {
                context.getSource().sendFailure(
                        Component.literal(playerName + " is not on this team.")
                );
                return 0;
            }

            if (!data.getTeamLeader().equals(playerName)) {
                data.getPlayers().remove(playerName);

                context.getSource().sendSuccess(
                        () -> Component.literal("Removed " + playerName + " from team \"" + name + "\"."),
                        true
                );
            } else {
                context.getSource().sendFailure(
                        Component.literal("You cannot remove " + playerName + " from team \"" + name + "\" because they are the leader.")
                );
                return 0;
            }
        }

        ModCommonOptions.INSTANCE.save();
        return 1;
    }

    /**
     * Modifies an {@code Interlinked} team's data.
     *
     * @see Team
     */
    public static int modifyTeamData(CommandContext<CommandSourceStack> context, String name, String argument, Object value) {
        if (!InterlinkedCommand.canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        Team team = getTeamByName(name);

        if (team == null) {
            context.getSource().sendFailure(
                    ModTexts.TEAM_NOT_FOUND
            );
            return 0;
        }

        String argumentMessage = "unknown";
        if (argument.equals(DataNames.TEAM_NAME.getId())) {
            team.setTeamName((String) value);
            argumentMessage = DataNames.TEAM_NAME.getName();

        } else if (argument.equals(DataNames.TEAM_LEADER.getId())) {
            changeTeamLeader(team, (String) value, getPlayerListFromContext(context));
            argumentMessage = DataNames.TEAM_LEADER.getName();

        } else if (argument.equals(DataNames.SWAP_LEADERS.getId())) {
            team.setSwapLeaders((Boolean) value);
            argumentMessage = DataNames.SWAP_LEADERS.getName();

        } else if (argument.equals(DataNames.TIME_UNTIL_SWAP_LEADERS.getId())) {
            int minutesUntilSwapLeaders = (Integer) value;
            team.setInitialTicksUntilLeaderSwap(new TickValue(minutesUntilSwapLeaders).toTicksMinutes());
            argumentMessage = DataNames.TIME_UNTIL_SWAP_LEADERS.getName();

        } else if (argument.equals(DataNames.TELE_LINK.getId())) {
            team.setTeleLink((Boolean) value);
            argumentMessage = DataNames.TELE_LINK.getName();

        } else if (argument.equals(DataNames.TELE_LINK_DISTANCE.getId())) {
            team.setTeleLinkDistance((Integer) value);
            argumentMessage = DataNames.TELE_LINK_DISTANCE.getName();

        } else if (argument.equals(DataNames.HEALTH_LINK.getId())) {
            team.setHealthLink((Boolean) value);
            argumentMessage = DataNames.HEALTH_LINK.getName();

        } else if (argument.equals(DataNames.GIVE_EXTRA_HEART_PER_PLAYER.getId())) {
            team.setGiveExtraHeartPerPlayer((Boolean) value);
            argumentMessage = DataNames.GIVE_EXTRA_HEART_PER_PLAYER.getName();

        } else if (argument.equals(DataNames.FRIENDLY_FIRE.getId())) {
            team.setFriendlyFire((Boolean) value);
            argumentMessage = DataNames.FRIENDLY_FIRE.getName();

        } else if (argument.equals(DataNames.KEEP_INVENTORY.getId())) {
            team.setKeepInventory((Boolean) value);
            argumentMessage = DataNames.KEEP_INVENTORY.getName();
        }

        ModCommonOptions.INSTANCE.save();

        String finalArgumentMessage = argumentMessage;

        if (finalArgumentMessage.equals("unknown")) {
            context.getSource().sendFailure(Component.literal("Failed to update team argument " + finalArgumentMessage + " for team \"" + name + "\" to \"" + value + "\"."));
            return 0;
        } else {
            context.getSource().sendSuccess(
                    () -> Component.literal("Updated " + finalArgumentMessage + " for team \"" + name + "\" to \"" + value + "\"."),
                    true
            );
        }

        return 1;
    }
}