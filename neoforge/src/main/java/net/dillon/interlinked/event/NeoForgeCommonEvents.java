package net.dillon.interlinked.event;

import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class NeoForgeCommonEvents {

    @SubscribeEvent
    public static void registerPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer originalPlayer) || !(event.getEntity() instanceof ServerPlayer entityPlayer)) {
            return;
        }

        CommonMain.registerKeepInventoryTeams(originalPlayer, entityPlayer, event.isWasDeath());
    }

    @SubscribeEvent
    public static void registerCommandsNeoForged(RegisterCommandsEvent event) {
        InterlinkedCommand.register(event.getDispatcher());
    }
}