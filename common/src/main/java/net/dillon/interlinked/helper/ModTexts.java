package net.dillon.interlinked.helper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Texts for {@code Interlinked}.
 */
public class ModTexts {
    public static final Component ATTACK_FRIENDLY_FIRE = Component.literal("You cannot attack your own team member!").withStyle(ChatFormatting.RED);

    /**
     * @return the player's name in {@link Component} form.
     */
    public static Component getPlayerName(ServerPlayer player) {
        return player.getDisplayName();
    }
}