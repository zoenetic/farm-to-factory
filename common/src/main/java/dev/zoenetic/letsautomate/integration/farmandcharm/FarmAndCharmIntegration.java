package dev.zoenetic.letsautomate.integration.farmandcharm;

import dev.zoenetic.letsautomate.integration.Integration;
import dev.zoenetic.letsautomate.integration.ModIds;
import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import dev.zoenetic.letsautomate.platform.Platform;

import java.util.List;

public final class FarmAndCharmIntegration implements Integration {

    @Override
    public String modId() {
        return ModIds.FARM_AND_CHARM;
    }

    @Override
    public List<MachineAccess> machines() {
        return FarmAndCharmMachines.ALL;
    }

    @Override
    public void enable(Platform platform) {
    }
}
