package dev.zoenetic.farmtofactory.neoforge;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.client.FarmToFactoryClient;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainConnection;
import dev.zoenetic.farmtofactory.neoforge.platform.NeoForgePlatform;

import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlockEntities;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryCapabilities;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(FarmToFactory.MOD_ID)
public final class FarmToFactoryNeoForge {

    public FarmToFactoryNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        FarmToFactory.init(new NeoForgePlatform());
        FarmToFactoryBlocks.register(modEventBus);
        FarmToFactoryBlockEntities.register(modEventBus);
        FarmToFactoryCapabilities.register(modEventBus);
        FarmToFactoryItems.register(modEventBus);

        DragChainConnection.register(NeoForge.EVENT_BUS);

        if (FMLEnvironment.dist.isClient()) {
            FarmToFactoryClient.register(modEventBus);
        }
    }
}
