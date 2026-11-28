package dev.zoenetic.letsautomate.integration;

import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import dev.zoenetic.letsautomate.platform.Platform;

import java.util.List;

public interface Integration {

    String modId();

    void enable(Platform platform);

    List<MachineAccess> machines();

}
