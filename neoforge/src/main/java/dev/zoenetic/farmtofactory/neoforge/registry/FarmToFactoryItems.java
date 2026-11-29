package dev.zoenetic.farmtofactory.neoforge.registry;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.carcass.CarcassItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FarmToFactoryItems {

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FarmToFactory.MOD_ID);

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FarmToFactory.MOD_ID);

    public static final DeferredItem<CarcassItem> BEEF_CARCASS = ITEMS.registerItem("beef_carcass",
            props -> new CarcassItem(props, CarcassItem.style(23.0F)), new Item.Properties().stacksTo(1));

    public static final DeferredItem<CarcassItem> SKINNED_BEEF_CARCASS = ITEMS.registerItem("skinned_beef_carcass",
            props -> new CarcassItem(props, CarcassItem.style(23.0F)), new Item.Properties().stacksTo(1));

    public static final DeferredItem<CarcassItem> DRESSED_BEEF_CARCASS = ITEMS.registerItem("dressed_beef_carcass",
            props -> new CarcassItem(props, CarcassItem.style(23.0F)), new Item.Properties().stacksTo(1));

    public static final DeferredItem<BlockItem> DRAG_CHAIN =
            ITEMS.registerSimpleBlockItem(FarmToFactoryBlocks.DRAG_CHAIN);

    public static final DeferredItem<BlockItem> EVISCERATOR =
            ITEMS.registerSimpleBlockItem(FarmToFactoryBlocks.EVISCERATOR);

    public static final DeferredItem<BlockItem> HIDE_PULLER =
            ITEMS.registerSimpleBlockItem(FarmToFactoryBlocks.HIDE_PULLER);

    public static final DeferredItem<BlockItem> KNOCKING_BOX =
            ITEMS.registerSimpleBlockItem(FarmToFactoryBlocks.KNOCKING_BOX);

    public static final DeferredItem<Item> OFFAL = ITEMS.registerSimpleItem("offal");

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + FarmToFactory.MOD_ID))
                    .icon(BEEF_CARCASS::toStack)
                    .displayItems((parameters, output) -> {
                        output.accept(KNOCKING_BOX.get());
                        output.accept(DRAG_CHAIN.get());
                        output.accept(HIDE_PULLER.get());
                        output.accept(EVISCERATOR.get());
                        output.accept(BEEF_CARCASS.get());
                        output.accept(SKINNED_BEEF_CARCASS.get());
                        output.accept(DRESSED_BEEF_CARCASS.get());
                        output.accept(OFFAL.get());
                    })
                    .build()
            );

    private FarmToFactoryItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
