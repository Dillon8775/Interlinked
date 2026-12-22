package net.dillon.interlinked.event;

import net.dillon.interlinked.main.CommonMain;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

public class FabricCommonEvents {

    public static void registerCommonEvents() {
        ServerPlayerEvents.COPY_FROM.register(CommonMain::registerKeepInventoryTeams);
    }
}