package net.dillon.examplemod.event;

import net.dillon.examplemod.main.ModConstants;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModConstants.MOD_ID)
public class ForgeCommonEvents {

    @SubscribeEvent
    public static void registerCommandsForge(RegisterCommandsEvent dispatcher) {
    }
}