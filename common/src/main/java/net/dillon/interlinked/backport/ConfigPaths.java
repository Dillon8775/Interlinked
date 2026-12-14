package net.dillon.interlinked.backport;

import java.nio.file.Path;

public class ConfigPaths {
    private static Path configDir;

    public static void initialize(Path path) {
        configDir = path;
    }

    public static Path getConfigDir() {
        if (configDir == null) {
            throw new IllegalStateException("ConfigPaths has not been initialized!");
        }

        return configDir;
    }
}