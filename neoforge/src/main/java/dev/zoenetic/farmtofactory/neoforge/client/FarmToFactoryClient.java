package dev.zoenetic.farmtofactory.neoforge.client;

import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainRenderer;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlockEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class FarmToFactoryClient {

    private FarmToFactoryClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FarmToFactoryClient::onRegisterRenderers);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FarmToFactoryBlockEntities.DRAG_CHAIN.get(), DragChainRenderer::new);
    }
}
