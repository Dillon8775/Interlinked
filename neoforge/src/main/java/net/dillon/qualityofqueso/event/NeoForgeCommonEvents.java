package net.dillon.qualityofqueso.event;

import net.dillon.examplemod.main.ModConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class NeoForgeCommonEvents {

    @SubscribeEvent
    public static void registerCommandsNeoForged(RegisterCommandsEvent dispatcher) {
    }
}