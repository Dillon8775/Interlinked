package net.dillon.examplemod;

import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.dillon.examplemod.main.ModConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ModConstants.MOD_ID)
public final class ExampleMod {

    public ExampleMod(FMLJavaModLoadingContext context) {
        final var forgeLoadContext = new ForgeLoadContext(context.getModEventBus());

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientExampleMod::init);
        DistExecutor.unsafeRunWhenOn(Dist.DEDICATED_SERVER, () -> ServerExampleMod::init);
    }
}