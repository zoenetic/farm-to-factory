package dev.zoenetic.letsautomate.platform;

import java.util.Optional;

public interface Platform {

    boolean isModLoaded(String modId);

    Optional<String> modVersion(String modId);
}
