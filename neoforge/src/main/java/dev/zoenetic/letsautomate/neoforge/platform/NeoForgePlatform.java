package dev.zoenetic.letsautomate.neoforge.platform;

import dev.zoenetic.letsautomate.platform.Platform;

import net.neoforged.fml.ModList;

import java.util.Optional;

/**
 * {@link Platform} on NeoForge. Pure glue: no decisions live here.
 */
public final class NeoForgePlatform implements Platform {

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Optional<String> modVersion(String modId) {
        return ModList.get()
                .getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString());
    }
}
