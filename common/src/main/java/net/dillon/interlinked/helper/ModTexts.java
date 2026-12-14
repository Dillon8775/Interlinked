package net.dillon.interlinked.helper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Texts for {@code Interlinked}.
 */
public class ModTexts {
    public static final Component TEAM_ALREADY_EXISTS = Component.literal("A team with that name already exists.");
    public static final Component TEAM_NOT_FOUND = Component.literal("No team with that name was found.");
    public static final Component NO_TEAMS_FOUND = Component.literal("No Interlinked Teams were found.");
    public static final Component ATTACK_FRIENDLY_FIRE = Component.literal("You cannot attack your own team member!").withStyle(ChatFormatting.RED);

    /**
     * @return the player's name in {@link Component} form.
     */
    public static Component getPlayerName(ServerPlayer player) {
        return player.getDisplayName();
    }

    /**
     * @return a boolean converted to a yes or no.
     */
    public static Component yesOrNo(boolean value) {
        return value
                ? Component.literal("yes").copy().withStyle(ChatFormatting.GREEN)
                : Component.literal("no").withStyle(ChatFormatting.RED);
    }

    /**
     * Warns that a player is {@code already an Interlinked operator}.
     */
    public static Component alreadyExists(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" is already an interlinked operator.");
    }

    /**
     * Warns that a player is {@code not an Interlinked operator}.
     */
    public static Component doesntExist(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" it not an interlinked operator.");
    }

    /**
     * Successfully {@code adds} a player as an Interlinked operator.
     */
    public static Component addOpSuccess(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" has been added as a interlinked operator.");
    }

    /**
     * Successfully {@code removes} a player as an Interlinked operator.
     */
    public static Component removeOpSuccess(ServerPlayer player) {
        return ModTexts.getPlayerName(player).copy()
                .append(" has been removed as a interlinked operator.");
    }
}