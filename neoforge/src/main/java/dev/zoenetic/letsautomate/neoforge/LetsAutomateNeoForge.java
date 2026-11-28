package dev.zoenetic.letsautomate.neoforge;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.neoforge.integration.MachineCapabilities;
import dev.zoenetic.letsautomate.neoforge.platform.NeoForgePlatform;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LetsAutomate.MOD_ID)
public final class LetsAutomateNeoForge {

    public LetsAutomateNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        LetsAutomate.init(new NeoForgePlatform());
        RecipeMirrorSpike.register(NeoForge.EVENT_BUS);
        FanProcessingSpike.register(modEventBus);
        MachineCapabilities.register(modEventBus);
    }
}
