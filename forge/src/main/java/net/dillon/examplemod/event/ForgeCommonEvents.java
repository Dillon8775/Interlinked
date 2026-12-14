package net.dillon.examplemod.event;

import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.helper.ModConstants;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModConstants.MOD_ID)
public class ForgeCommonEvents {

    @SubscribeEvent
    public static void registerCommandsForge(RegisterCommandsEvent dispatcher) {
        InterlinkedCommand.register(dispatcher.getDispatcher());
    }
}