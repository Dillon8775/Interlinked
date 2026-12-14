package net.dillon.examplemod;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.dillon.interlinked.backport.ConfigPaths;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(ModConstants.MOD_ID)
public final class ExampleMod {

    public ExampleMod(FMLJavaModLoadingContext context) {
        ConfigPaths.initialize(FMLPaths.CONFIGDIR.get());

        final var forgeLoadContext = new ForgeLoadContext(context.getModEventBus());
        Balm.initializeMod(ModConstants.MOD_ID, forgeLoadContext, CommonMain::initialize);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientExampleMod::init);
        DistExecutor.unsafeRunWhenOn(Dist.DEDICATED_SERVER, () -> ServerExampleMod::init);
    }
}