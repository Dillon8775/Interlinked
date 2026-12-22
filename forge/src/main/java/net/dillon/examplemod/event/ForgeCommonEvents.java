package net.dillon.examplemod.event;

import net.dillon.interlinked.command.InterlinkedCommand;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.main.CommonMain;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModConstants.MOD_ID)
public class ForgeCommonEvents {

    @SubscribeEvent
    public static void registerPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer originalPlayer) || !(event.getEntity() instanceof ServerPlayer entityPlayer)) {
            return;
        }

        CommonMain.registerKeepInventoryTeams(originalPlayer, entityPlayer, event.isWasDeath());
    }

    @SubscribeEvent
    public static void registerCommandsForge(RegisterCommandsEvent dispatcher) {
        InterlinkedCommand.register(dispatcher.getDispatcher());
    }
}