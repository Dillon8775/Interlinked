package net.dillon.interlinked.main;

import net.dillon.interlinked.option.ModCommonOptions;

/**
 * The common entrypoint for Interlinked.
 */
public class CommonMain {

    public static void initialize() {
        ModCommonOptions.INSTANCE.load();
    }
}