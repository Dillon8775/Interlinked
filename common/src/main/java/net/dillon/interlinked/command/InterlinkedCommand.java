package net.dillon.interlinked.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.dillon.dillonlib.widespread.DillonsCommands;
import net.dillon.interlinked.option.DataNames;
import net.dillon.interlinked.option.ModCommonOptions;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

import static net.dillon.interlinked.helper.ModTexts.*;
import static net.dillon.interlinked.option.DataNames.*;
import static net.dillon.interlinked.option.OptionInstances.common;
import static net.dillon.interlinked.team.TeamManager.*;
import static net.minecraft.commands.arguments.BooleanArgument.getBool;

public class InterlinkedCommand {
    private static final String targetArgument = "target";
    private static final String teamNameArgument = stringArgument(TEAM_NAME);
    private static final String newTeamNameArgument = "New Team Name (string)";
    private static final String teamLeaderArgument = DataNames.TEAM_LEADER.getName();
    private static final String swapLeadersArgument = booleanArgument(DataNames.SWAP_LEADERS);
    private static final String timeUntilSwapLeadersArgument = DataNames.TIME_UNTIL_SWAP_LEADERS.getName() + " (minutes)";
    private static final String teleLinkArgument = booleanArgument(DataNames.TELE_LINK);
    private static final String teleLinkDistanceArgument = DataNames.TELE_LINK_DISTANCE.getName() + " (blocks)";
    private static final String healthLinkArgument = booleanArgument(DataNames.HEALTH_LINK);
    private static final String giveExtraHeartPerPlayerArgument = booleanArgument(DataNames.GIVE_EXTRA_HEART_PER_PLAYER);
    private static final String friendlyFlightArgument = booleanArgument(DataNames.FRIENDLY_FIRE);
    private static final String keepInventoryArgument = booleanArgument(DataNames.KEEP_INVENTORY);

    /**
     * @return if a player can execute an operator command.
     */
    public static boolean canExecuteOperatorCommand(CommandSourceStack source) {
        try {
            if (!(DillonsCommands.hasAdminPermissionsOrCommandSource(source) || isInterlinkedOperator(source.getPlayerOrException()))) {
                DillonsCommands.sendNoPermissionMessage(source);
                return false;
            } else {
                return true;
            }
        } catch (CommandSyntaxException c) {
            source.sendFailure(Component.literal(c.getMessage()));
            return false;
        }
    }

    /**
     * Adds/removes a player as a {@code Interlinked operator.}
     */
    private static int modifyPlayerAsOperator(CommandContext<CommandSourceStack> context, boolean add) {
        if (!canExecuteOperatorCommand(context.getSource())) {
            return 0;
        }

        try {
            ServerPlayer player = EntityArgument.getPlayer(context, targetArgument);
            String uuid = player.getScoreboardName();

            ModCommonOptions.INSTANCE.update(options -> {
                if (add) {
                    if (isInterlinkedOperator(player)) {
                        context.getSource().sendSuccess(() -> alreadyExists(player), true);
                    } else {
                        options.operators.add(uuid);
                        context.getSource().sendSuccess(() -> addOpSuccess(player), true);
                    }
                } else {
                    if (options.operators.remove(uuid)) {
                        context.getSource().sendSuccess(() -> removeOpSuccess(player), true);
                    } else {
                        context.getSource().sendFailure(doesntExist(player));
                    }
                }
            });

            return 1;
        } catch (CommandSyntaxException c) {
            context.getSource().sendFailure(Component.literal(c.getMessage()));
            return 0;
        }
    }

    /**
     * @return a created new team name argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> newTeamName() {
        return Commands.argument(newTeamNameArgument, StringArgument.string());
    }

    /**
     * @return a created team name argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> teamName() {
        return teamName(false);
    }

    /**
     * @return a created team name argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> teamName(boolean create) {
        RequiredArgumentBuilder<CommandSourceStack, String> command = Commands.argument(teamNameArgument, StringArgument.string());
        if (!create) {
            command.suggests(SuggestionProviders.serverOnly((minecraftServer, commandContext, builder) -> {
                common().teams.forEach(team -> builder.suggest(team.getSafeTeamName()));
                return builder.buildFuture();
            }));
        }
        return command;
    }

    /**
     * @return a created player argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> targetPlayer() {
        return Commands.argument(targetArgument, EntityArgument.player());
    }

    /**
     * @return a created distance argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, Integer> teleLinkDistance() {
        return Commands.argument(teleLinkDistanceArgument, IntegerArgument.integer(10, 10000));
    }

    /**
     * @return a created time until swpa leaders argument.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, Integer> timeUntilSwapLeaders() {
        return Commands.argument(timeUntilSwapLeadersArgument, IntegerArgument.integer(1, 1440));
    }

    /**
     * @return the passed team name argument.
     */
    private static String getTeamName(CommandContext<CommandSourceStack> context) {
        return StringArgument.getString(context, teamNameArgument);
    }

    /**
     * @return the passed new team name argument.
     */
    private static String getNewTeamName(CommandContext<CommandSourceStack> context) {
        return StringArgument.getString(context, newTeamNameArgument);
    }

    /**
     * @return the passed tele link distance argument.
     */
    private static Integer getTeleLinkDistance(CommandContext<CommandSourceStack> context) {
        return IntegerArgument.getInteger(context, teleLinkDistanceArgument);
    }

    /**
     * @return the passed time until swap leaders argument.
     */
    private static Integer getTimeUntilSwapLeaders(CommandContext<CommandSourceStack> context) {
        return IntegerArgument.getInteger(context, timeUntilSwapLeadersArgument);
    }

    /**
     * Adds all data arguments to the list.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> addDataArguments(RequiredArgumentBuilder<CommandSourceStack, String> teamNameArgument) {
        for (LiteralArgumentBuilder<CommandSourceStack> argument : setDataArguments()) {
            teamNameArgument.then(argument);
        }

        return teamNameArgument;
    }

    /**
     * @return the data argument branches of the command.
     */
    private static List<LiteralArgumentBuilder<CommandSourceStack>> setDataArguments() {
        List<LiteralArgumentBuilder<CommandSourceStack>> arguments = new ArrayList<>();

        for (DataNames dataName : DataNames.values()) {
            LiteralArgumentBuilder<CommandSourceStack> branch = Commands.literal(dataName.getId());

            switch (dataName) {
                case TEAM_NAME -> branch.then(newTeamName()
                        .executes(context -> modifyTeamData(
                                context,
                                getTeamName(context),
                                dataName.getId(),
                                getNewTeamName(context)
                        )));

                case TEAM_LEADER -> branch.then(targetPlayer()
                        .executes(context -> modifyTeamData(
                                context,
                                getTeamName(context),
                                dataName.getId(),
                                EntityArgument.getPlayer(context, targetArgument).getScoreboardName()
                        )));

                case TELE_LINK_DISTANCE -> branch.then(teleLinkDistance()
                        .executes(context -> modifyTeamData(
                                context,
                                getTeamName(context),
                                dataName.getId(),
                                getTeleLinkDistance(context)
                        )));

                case TIME_UNTIL_SWAP_LEADERS -> branch.then(timeUntilSwapLeaders()
                        .executes(context -> modifyTeamData(
                                context,
                                getTeamName(context),
                                dataName.getId(),
                                getTimeUntilSwapLeaders(context)
                        )));

                default -> branch.then(Commands.argument("value", BooleanArgument.bool())
                        .executes(context -> modifyTeamData(
                                context,
                                getTeamName(context),
                                dataName.getId(),
                                getBool(context, "value")
                        )));
            }

            arguments.add(branch);
        }

        return arguments;
    }

    /**
     * Registers {@code /interlinked} command.
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("interlinked")
                        .then(
                                Commands.literal("list_all_teams")
                                        .executes(TeamManager::listAllTeams)
                        )
                        .then(
                                Commands.literal("disband_all_teams")
                                        .executes(TeamManager::disbandAllTeams)
                        )
                        .then(
                                Commands.literal("set")
                                        .then(
                                                addDataArguments(teamName())
                                        )
                        )
                        .then(
                                Commands.literal("get_data")
                                        .then(
                                                teamName()
                                                        .executes(context ->
                                                                getTeamData(
                                                                        context,
                                                                        getTeamName(context)
                                                                )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("list_players_in_team")
                                        .then(
                                                teamName()
                                                        .executes(context ->
                                                                listAllPlayers(
                                                                        context,
                                                                        getTeamName(context)
                                                                )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("delete")
                                        .then(
                                                teamName()
                                                        .executes(context ->
                                                                deleteTeam(
                                                                        context,
                                                                        getTeamName(context)
                                                                )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("operator")
                                        .then(
                                                Commands.literal("add")
                                                        .then(
                                                                targetPlayer()
                                                                        .executes(context ->
                                                                                modifyPlayerAsOperator(context, true)
                                                                        )
                                                        )
                                        )
                                        .then(
                                                Commands.literal("remove")
                                                        .then(
                                                                targetPlayer()
                                                                        .executes(context ->
                                                                                modifyPlayerAsOperator(context, false)
                                                                        )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("add_player")
                                        .then(
                                                teamName()
                                                        .then(
                                                                targetPlayer()
                                                                        .executes(context ->
                                                                                modifyPlayerData(
                                                                                        context,
                                                                                        getTeamName(context),
                                                                                        EntityArgument.getPlayer(context, targetArgument),
                                                                                        true
                                                                                )
                                                                        )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("remove_player")
                                        .then(
                                                teamName()
                                                        .then(
                                                                targetPlayer()
                                                                        .executes(context ->
                                                                                modifyPlayerData(
                                                                                        context,
                                                                                        getTeamName(context),
                                                                                        EntityArgument.getPlayer(context, targetArgument),
                                                                                        false
                                                                                )
                                                                        )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("create")
                                        .then(
                                                teamName(true)
                                                        .executes(context ->
                                                                createDefaultTeam(
                                                                        context,
                                                                        context.getSource().getPlayerOrException(),
                                                                        getTeamName(context)
                                                                )
                                                        )
                                                        .then(
                                                                Commands.argument(teamLeaderArgument, EntityArgument.player())
                                                                        .executes(context ->
                                                                                createDefaultTeam(
                                                                                        context,
                                                                                        EntityArgument.getPlayer(context, teamLeaderArgument),
                                                                                        getTeamName(context)
                                                                                )
                                                                        )
                                                                        .then(
                                                                                Commands.argument(swapLeadersArgument, BooleanArgument.bool())
                                                                                        .then(
                                                                                                Commands.argument(teleLinkArgument, BooleanArgument.bool())
                                                                                                        .then(
                                                                                                                teleLinkDistance()
                                                                                                                        .then(
                                                                                                                                Commands.argument(healthLinkArgument, BooleanArgument.bool())
                                                                                                                                        .then(
                                                                                                                                                Commands.argument(giveExtraHeartPerPlayerArgument, BooleanArgument.bool())
                                                                                                                                                        .then(
                                                                                                                                                                Commands.argument(friendlyFlightArgument, BooleanArgument.bool())
                                                                                                                                                                        .then(
                                                                                                                                                                                Commands.argument(keepInventoryArgument, BooleanArgument.bool())
                                                                                                                                                                                        .executes(context ->
                                                                                                                                                                                                createTeam(
                                                                                                                                                                                                        context,
                                                                                                                                                                                                        new ArrayList<>(List.of(EntityArgument.getPlayer(context, teamLeaderArgument).getScoreboardName())),
                                                                                                                                                                                                        getTeamName(context),
                                                                                                                                                                                                        EntityArgument.getPlayer(context, teamLeaderArgument).getScoreboardName(),
                                                                                                                                                                                                        getBool(context, swapLeadersArgument),
                                                                                                                                                                                                        getBool(context, teleLinkArgument),
                                                                                                                                                                                                        getTeleLinkDistance(context),
                                                                                                                                                                                                        getBool(context, healthLinkArgument),
                                                                                                                                                                                                        getBool(context, giveExtraHeartPerPlayerArgument),
                                                                                                                                                                                                        getBool(context, friendlyFlightArgument),
                                                                                                                                                                                                        getBool(context, keepInventoryArgument)
                                                                                                                                                                                                )
                                                                                                                                                                                        )
                                                                                                                                                                        )
                                                                                                                                                        )
                                                                                                                                        )
                                                                                                                        )
                                                                                                        )
                                                                                        )
                                                                        )
                                                        )
                                        )
                        )
        );
    }
}