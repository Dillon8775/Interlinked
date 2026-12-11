package net.dillon.interlinked;

import net.dillon.interlinked.event.FabricClientEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientInterlinked implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricClientEvents.registerClientEvents();
    }
}