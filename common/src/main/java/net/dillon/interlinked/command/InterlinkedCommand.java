package net.dillon.interlinked.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.dillon.dillonlib.widespread.DillonsCommands;
import net.dillon.interlinked.manager.TeamManager;
import net.dillon.interlinked.option.DataNames;
import net.dillon.interlinked.option.ModCommonOptions;
import net.dillon.interlinked.util.ModTexts;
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

import static net.dillon.interlinked.manager.TeamManager.*;
import static net.dillon.interlinked.option.OptionInstances.common;

public class InterlinkedCommand {
    private static final String targetArgument = "target";
    private static final String teamNameArgument = "team_name";
    private static final String playerLeaderArgument = "player_leader";
    private static final String teleLinkArgument = "tele_link";
    private static final String teleLinkDistanceArgument = "tele_link_distance";
    private static final String healthLinkArgument = "health_link";
    private static final String heartPerPlayerArgument = "heart_per_player";
    private static final String friendlyFlightArgument = "friendly_flight_argument";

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
                common().teams.forEach(team -> builder.suggest(team.name));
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
     * @return the passed team name argument.
     */
    private static String getTeamName(CommandContext<CommandSourceStack> context) {
        return StringArgument.getString(context, teamNameArgument);
    }

    /**
     * @return the passed team name argument.
     */
    private static Integer getTeleLinkDistance(CommandContext<CommandSourceStack> context) {
        return IntegerArgument.getInteger(context, teleLinkDistanceArgument);
    }

    /**
     * Adds all data arguments to the list.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> addDataArguments(RequiredArgumentBuilder<CommandSourceStack, String> teamArgument) {
        for (LiteralArgumentBuilder<CommandSourceStack> argument : setDataArguments()) {
            teamArgument.then(argument);
        }

        return teamArgument;
    }

    /**
     * @return the data argument branches of the command.
     */
    private static List<LiteralArgumentBuilder<CommandSourceStack>> setDataArguments() {
        List<LiteralArgumentBuilder<CommandSourceStack>> arguments = new ArrayList<>();

        for (DataNames dataName : DataNames.values()) {
            LiteralArgumentBuilder<CommandSourceStack> branch = Commands.literal(dataName.getId());

            switch (dataName) {
                case LEADER -> branch.then(targetPlayer())
                        .executes(context -> {
                            modifyTeamData(
                                    context,
                                    getTeamName(context),
                                    dataName.getId(),
                                    EntityArgument.getPlayer(context, targetArgument).getScoreboardName()
                            );
                            return 1;
                        });

                case TELE_LINK_DISTANCE -> branch.then(teleLinkDistance())
                        .executes(context -> {
                            modifyTeamData(
                                    context,
                                    getTeamName(context),
                                    dataName.getId(),
                                    getTeleLinkDistance(context)
                            );
                            return 1;
                        });

                default -> branch.then(Commands.argument("value", BooleanArgument.bool())
                        .executes(context -> {
                            modifyTeamData(
                                    context,
                                    getTeamName(context),
                                    dataName.getId(),
                                    BooleanArgument.getBool(context, "value")
                            );
                            return 1;
                        }));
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
                                                        .then(
                                                                Commands.argument(playerLeaderArgument, EntityArgument.player())
                                                                        .then(
                                                                                Commands.argument(teleLinkArgument, BooleanArgument.bool())
                                                                                        .then(
                                                                                                teleLinkDistance()
                                                                                                        .then(
                                                                                                                Commands.argument(healthLinkArgument, BooleanArgument.bool())
                                                                                                                        .then(
                                                                                                                                Commands.argument(heartPerPlayerArgument, BooleanArgument.bool())
                                                                                                                                        .then(
                                                                                                                                                Commands.argument(friendlyFlightArgument, BooleanArgument.bool())
                                                                                                                                                        .executes(context ->
                                                                                                                                                                createTeam(
                                                                                                                                                                        context,
                                                                                                                                                                        getTeamName(context),
                                                                                                                                                                        EntityArgument.getPlayer(context, playerLeaderArgument).getScoreboardName(),
                                                                                                                                                                        List.of(
                                                                                                                                                                                EntityArgument.getPlayer(context, playerLeaderArgument).getScoreboardName()
                                                                                                                                                                        ),
                                                                                                                                                                        BooleanArgument.getBool(context, teleLinkArgument),
                                                                                                                                                                        getTeleLinkDistance(context),
                                                                                                                                                                        BooleanArgument.getBool(context, healthLinkArgument),
                                                                                                                                                                        BooleanArgument.getBool(context, heartPerPlayerArgument),
                                                                                                                                                                        BooleanArgument.getBool(context, friendlyFlightArgument)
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

    /**
     * Warns that a player is {@code already an Interlinked operator}.
     */
    private static Component alreadyExists(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" is already an interlinked operator.");
    }

    /**
     * Warns that a player is {@code not an Interlinked operator}.
     */
    private static Component doesntExist(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" it not an interlinked operator.");
    }

    /**
     * Successfully {@code adds} a player as an Interlinked operator.
     */
    private static Component addOpSuccess(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" has been added as a interlinked operator.");
    }

    /**
     * Successfully {@code removes} a player as an Interlinked operator.
     */
    private static Component removeOpSuccess(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" has been removed as a interlinked operator.");
    }
}