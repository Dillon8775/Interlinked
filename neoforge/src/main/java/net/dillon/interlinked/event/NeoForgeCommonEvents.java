package net.dillon.interlinked.event;

import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.helper.ModConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class NeoForgeCommonEvents {

    @SubscribeEvent
    public static void registerCommandsNeoForged(RegisterCommandsEvent event) {
        InterlinkedCommand.register(event.getDispatcher());
    }
}