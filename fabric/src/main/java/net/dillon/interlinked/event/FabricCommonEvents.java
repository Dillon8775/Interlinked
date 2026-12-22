package net.dillon.interlinked.event;

import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.main.CommonMain;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

public class FabricCommonEvents {

    public static void registerCommonEvents() {
        ServerPlayerEvents.COPY_FROM.register(CommonMain::registerKeepInventoryTeams);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            InterlinkedCommand.register(dispatcher);
        });
    }
}