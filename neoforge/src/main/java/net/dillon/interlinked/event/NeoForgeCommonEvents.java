package net.dillon.interlinked.event;

import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class NeoForgeCommonEvents {

    @SubscribeEvent
    public static void registerCommandsNeoForged(PlayerEvent.Clone event) {
        CommonMain.registerKeepInventoryTeams(event.getOriginal(), event.getEntity(), event.isWasDeath());
    }
}