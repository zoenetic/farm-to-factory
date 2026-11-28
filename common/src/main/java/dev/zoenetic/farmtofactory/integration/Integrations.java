package dev.zoenetic.farmtofactory.integration;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.platform.Platform;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Integrations {

    private static final String STRICT_PROPERTY = "farm_to_factory.strictIntegrations";

    private static final List<Integration> ALL = List.of();

    private static volatile Set<String> enabledModIds = Set.of();

    private Integrations() {
    }

    public static void enableAll(Platform platform) {
        Set<String> enabled = new LinkedHashSet<>();

        for (Integration integration : ALL) {
            String modId = integration.modId();

            if (!platform.isModLoaded(modId)) {
                FarmToFactory.LOGGER.debug("{} not found, not enabling its integration", modId);
                continue;
            }

            try {
                integration.enable(platform);
                enabled.add(modId);
            } catch (RuntimeException | LinkageError failure) {
                FarmToFactory.LOGGER.error("The integration for {} failed to enable", modId, failure);
                if (Boolean.getBoolean(STRICT_PROPERTY)) {
                    throw failure;
                }
            }
        }

        FarmToFactory.LOGGER.info("Enabled integrations: {}", enabled);
        enabledModIds = Set.copyOf(enabled);
    }

    public static boolean isEnabled(String modId) {
        return enabledModIds.contains(modId);
    }

    public static List<Integration> all() {
        return ALL;
    }
}
