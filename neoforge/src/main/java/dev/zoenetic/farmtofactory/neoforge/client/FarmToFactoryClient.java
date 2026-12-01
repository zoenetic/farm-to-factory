package dev.zoenetic.farmtofactory.neoforge.client;

import dev.zoenetic.farmtofactory.neoforge.content.carcass.CarcassPoses;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainRenderer;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlockEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

public final class FarmToFactoryClient {

    private FarmToFactoryClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FarmToFactoryClient::onRegisterRenderers);
        modEventBus.addListener(FarmToFactoryClient::onRegisterAdditionalModels);
        modEventBus.addListener(FarmToFactoryClient::onRegisterReloadListeners);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FarmToFactoryBlockEntities.DRAG_CHAIN.get(), DragChainRenderer::new);
    }

    private static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(DragChainRenderer.HOOK);
        event.register(DragChainRenderer.LINK);
        event.register(DragChainRenderer.SPROCKET);
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(CarcassPoses.INSTANCE);
    }
}
