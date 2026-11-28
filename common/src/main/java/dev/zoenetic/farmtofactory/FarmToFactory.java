package dev.zoenetic.farmtofactory;

import dev.zoenetic.farmtofactory.integration.Integrations;
import dev.zoenetic.farmtofactory.platform.Platform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FarmToFactory {

    public static final String MOD_ID = "farm_to_factory";

    public static final Logger LOGGER = LoggerFactory.getLogger("Create: Farm to Factory");

    private static Platform platform;

    private FarmToFactory() {
    }

    public static void init(Platform platform) {
        FarmToFactory.platform = platform;
        Integrations.enableAll(platform);
    }

    public static Platform platform() {
        if (platform == null) {
            throw new IllegalStateException("FarmToFactory.init has not run yet");
        }
        return platform;
    }
}
