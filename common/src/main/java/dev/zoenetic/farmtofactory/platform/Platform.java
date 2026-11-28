package dev.zoenetic.farmtofactory.platform;

import java.util.Optional;

public interface Platform {

    boolean isModLoaded(String modId);

    Optional<String> modVersion(String modId);
}
