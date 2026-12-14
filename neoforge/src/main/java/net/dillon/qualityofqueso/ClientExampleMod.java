package net.dillon.qualityofqueso;

import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.dillon.examplemod.main.ModConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = ModConstants.MOD_ID, dist = Dist.CLIENT)
public class ClientExampleMod {

    public ClientExampleMod(ModContainer container, IEventBus modEventBus) {
        modEventBus.addListener(this::clientSetup);

//        container.registerExtensionPoint(
//                IConfigScreenFactory.class,
//                (mc, parent) -> null
//        );

        final var context = new NeoForgeLoadContext(container, modEventBus);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
    }
}