package dev.zoenetic.farmtofactory.neoforge.platform;

import dev.zoenetic.farmtofactory.platform.Platform;

import net.neoforged.fml.ModList;

import java.util.Optional;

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
