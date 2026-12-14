package net.dillon.examplemod;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public class ServerExampleMod implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
    }
}