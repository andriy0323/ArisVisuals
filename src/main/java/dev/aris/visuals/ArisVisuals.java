package dev.aris.visuals;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArisVisuals implements ModInitializer {
    public static final String MOD_ID = "arisvisuals";
    public static final String NAME = "Aris Visuals";
    public static final String VERSION = "0.1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("[{}] common init", NAME);
    }
}
