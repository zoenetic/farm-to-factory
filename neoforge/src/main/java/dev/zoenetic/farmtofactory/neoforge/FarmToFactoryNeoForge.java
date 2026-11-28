package dev.zoenetic.farmtofactory.neoforge;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.platform.NeoForgePlatform;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(FarmToFactory.MOD_ID)
public final class FarmToFactoryNeoForge {

    public FarmToFactoryNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        FarmToFactory.init(new NeoForgePlatform());
    }
}
