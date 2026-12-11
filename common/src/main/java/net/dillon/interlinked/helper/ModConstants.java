package net.dillon.interlinked.helper;

import net.dillon.dillonlib.platform.info.ModInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Constant values for Interlinked.
 */
public class ModConstants {
    public static final String MOD_ID = "interlinked";
    public static final ModInfo MOD_INFO = ModInfo.create(
            MOD_ID,
            "interlinked",
            Component.translatable("interlinked")
    );
    public static final Logger LOGGER = LoggerFactory.getLogger("Simple Keybinds");
    public static final Identifier LOGO = Identifier.fromNamespaceAndPath("interlinked", "interlinked");
    public static final String SHARED_INV_MOD_LINK = "https://modrinth.com/mod/sharedinv";
}