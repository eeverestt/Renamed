package com.everest;

import com.everest.command.NickCommand;
import com.everest.nick.NickManager;
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entrypoint
public class Nameless implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("renamed");
    public static final String VERSION = /*$ mod_version*/"1.0.2";
    public static final String MINECRAFT = /*$ minecraft*/"1.21.1";

    @Override
    public void onInitialize() {
        NickManager.init();
        NickCommand.init();

        LOGGER.info("this mod is totally not a fae");
    }
}
