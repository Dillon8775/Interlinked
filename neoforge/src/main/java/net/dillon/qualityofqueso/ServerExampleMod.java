package net.dillon.qualityofqueso;

import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.dillon.examplemod.main.ModConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = ModConstants.MOD_ID, dist = Dist.DEDICATED_SERVER)
public class ServerExampleMod {

    public ServerExampleMod(ModContainer container, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(container, modEventBus);
    }
}