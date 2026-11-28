package dev.zoenetic.letsautomate;

import dev.zoenetic.letsautomate.integration.Integrations;
import dev.zoenetic.letsautomate.platform.Platform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LetsAutomate {

    public static final String MOD_ID = "lets_automate";

    public static final Logger LOGGER = LoggerFactory.getLogger("Create: Let's Automate");

    private static Platform platform;

    private LetsAutomate() {
    }

    public static void init(Platform platform) {
        LetsAutomate.platform = platform;
        Integrations.enableAll(platform);
    }

    public static Platform platform() {
        if (platform == null) {
            throw new IllegalStateException("LetsAutomate.init has not run yet");
        }
        return platform;
    }
}
