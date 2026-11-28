package dev.zoenetic.farmtofactory.integration;

import dev.zoenetic.farmtofactory.platform.Platform;

public interface Integration {

    String modId();

    void enable(Platform platform);
}
