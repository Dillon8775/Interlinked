package net.dillon.interlinked.event;

import net.dillon.interlinked.backport.ConfigPaths;
import net.dillon.interlinked.command.InterlinkedCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public class FabricCommonEvents {

    public static void registerCommonEvents() {
        ConfigPaths.initialize(FabricLoader.getInstance().getConfigDir());

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            InterlinkedCommand.register(dispatcher);
        });
    }
}