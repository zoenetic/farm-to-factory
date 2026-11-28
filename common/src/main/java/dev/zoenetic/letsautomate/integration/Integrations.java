package dev.zoenetic.letsautomate.integration;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.integration.farmandcharm.FarmAndCharmIntegration;
import dev.zoenetic.letsautomate.platform.Platform;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Integrations {

    private static final String STRICT_PROPERTY = "lets_automate.strictIntegrations";

    private static final List<Integration> ALL = List.of(
            new FarmAndCharmIntegration()
    );

    private static volatile Set<String> enabledModIds = Set.of();

    private Integrations() {
    }

    public static void enableAll(Platform platform) {
        Set<String> enabled = new LinkedHashSet<>();

        for (Integration integration : ALL) {
            String modId = integration.modId();

            if (!platform.isModLoaded(modId)) {
                LetsAutomate.LOGGER.debug("{} not found, not enabling its integration", modId);
                continue;
            }

            try {
                integration.enable(platform);
                enabled.add(modId);
            } catch (RuntimeException | LinkageError failure) {
                LetsAutomate.LOGGER.error("The integration for {} failed to enable", modId, failure);
                if (Boolean.getBoolean(STRICT_PROPERTY)) {
                    throw failure;
                }
            }
        }

        LetsAutomate.LOGGER.info("Enabled integrations: {}", enabled);
        enabledModIds = Set.copyOf(enabled);
    }

    public static boolean isEnabled(String modId) {
        return enabledModIds.contains(modId);
    }

    public static List<Integration> all() {
        return ALL;
    }
}
