package dev.zoenetic.farmtofactory.neoforge.registry;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class FarmToFactoryCapabilities {

    private FarmToFactoryCapabilities() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FarmToFactoryCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                FarmToFactoryBlockEntities.DRAG_CHAIN.get(),
                (chain, side) -> chain.handler()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                FarmToFactoryBlockEntities.EVISCERATOR.get(),
                (stage, side) -> stage.outputView()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                FarmToFactoryBlockEntities.HIDE_PULLER.get(),
                (stage, side) -> stage.outputView()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                FarmToFactoryBlockEntities.KNOCKING_BOX.get(),
                (box, side) -> box.outputView()
        );
    }

}
