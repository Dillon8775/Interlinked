package net.dillon.interlinked.main;

import net.dillon.dillonlib.core.DillonLibModReferences;
import net.dillon.dillonlib.task.CommonTasks;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.platform.InterlinkedPlatforms;
import net.dillon.interlinked.platform.ModReferences;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.net.URI;

import static net.dillon.dillonlib.task.CommonTasks.sendSystemMessage;
import static net.dillon.interlinked.helper.ModConstants.MOD_INFO;

/**
 * Client events for Interlinked.
 */
public class ClientEvents {

    public static void onPlayerJoin(Connection connection, LocalPlayer player) {
        if (MOD_INFO.hasUpdate()) {
            CommonTasks.sendUpdateMessage(MOD_INFO, player);
        }

        if (InterlinkedPlatforms.getPlatform().platform().fabric() && !DillonLibModReferences.isModLoaded(ModReferences.SHARED_INVENTORY)) {
            sendSystemMessage(
                    player,
                    Component.translatable("interlinked.link_inventories")
                            .setStyle(
                                    Style.EMPTY
                                            .withClickEvent(
                                                    new ClickEvent.OpenUrl(
                                                            URI.create(ModConstants.SHARED_INV_MOD_LINK)
                                                    )
                                            )
                            )
            );
        }
    }
}