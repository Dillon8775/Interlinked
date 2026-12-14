package net.dillon.interlinked;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.dillon.interlinked.event.FabricCommonEvents;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.fabricmc.api.ModInitializer;

public class Interlinked implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricCommonEvents.registerCommonEvents();

        Balm.initializeMod(ModConstants.MOD_ID, EmptyLoadContext.INSTANCE, CommonMain::initialize);
    }
}