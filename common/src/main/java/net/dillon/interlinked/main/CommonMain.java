package net.dillon.interlinked.main;

import net.blay09.mods.balm.core.BalmRegistrars;
import net.dillon.dillonlib.command.ReloadCommonConfigCommand;
import net.dillon.interlinked.helper.ModConstants;
import net.dillon.interlinked.option.ModCommonOptions;
import net.dillon.interlinked.team.TeamManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * The common entrypoint for Interlinked.
 */
public class CommonMain {

    public static void initialize(BalmRegistrars registrars) {
        ModCommonOptions.INSTANCE.load();

        ReloadCommonConfigCommand.createReloadableForCommon(
                ModConstants.MOD_ID,
                ModCommonOptions.INSTANCE
        );
    }

    /**
     * Registers keep inventory correctly for players on a team that has the rule that died.
     */
    public static void registerKeepInventoryTeams(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        if (newPlayer.level().getGameRules().get(GameRules.KEEP_INVENTORY) || !TeamManager.shouldPlayerKeepInventory(newPlayer)) {
            return; // Not valid death
        }

        // Copy over inventory
        System.out.println("what?");
        newPlayer.getInventory().replaceWith(oldPlayer.getInventory());
    }
}