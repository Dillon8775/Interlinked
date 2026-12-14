package net.dillon.interlinked;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.dillon.interlinked.backport.ConfigPaths;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(value = ModConstants.MOD_ID)
public final class Interlinked {

    public Interlinked(IEventBus modEventBus, ModContainer container) {
        ConfigPaths.initialize(FMLPaths.CONFIGDIR.get());

        final var context = new NeoForgeLoadContext(container, modEventBus);
        Balm.initializeMod(ModConstants.MOD_ID, context, CommonMain::initialize);
    }
}