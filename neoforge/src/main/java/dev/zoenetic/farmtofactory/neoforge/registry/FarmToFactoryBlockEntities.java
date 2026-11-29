package dev.zoenetic.farmtofactory.neoforge.registry;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.eviscerator.EvisceratorBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.hidepuller.HidePullerBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.content.knockingbox.KnockingBoxBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FarmToFactoryBlockEntities {

    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FarmToFactory.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DragChainBlockEntity>> DRAG_CHAIN =
            BLOCK_ENTITIES.register("drag_chain", () -> BlockEntityType.Builder
                    .of((pos, state) -> new DragChainBlockEntity(FarmToFactoryBlockEntities.DRAG_CHAIN.get(), pos,
                                    state),
                            FarmToFactoryBlocks.DRAG_CHAIN.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KnockingBoxBlockEntity>> KNOCKING_BOX =
            BLOCK_ENTITIES.register("knocking_box", () -> BlockEntityType.Builder
                    .of((pos, state) -> new KnockingBoxBlockEntity(FarmToFactoryBlockEntities.KNOCKING_BOX.get(), pos
                                    , state),
                            FarmToFactoryBlocks.KNOCKING_BOX.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HidePullerBlockEntity>> HIDE_PULLER =
            BLOCK_ENTITIES.register("hide_puller", () -> BlockEntityType.Builder
                    .of((pos, state) -> new HidePullerBlockEntity(FarmToFactoryBlockEntities.HIDE_PULLER.get(), pos,
                                    state),
                            FarmToFactoryBlocks.HIDE_PULLER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EvisceratorBlockEntity>> EVISCERATOR =
            BLOCK_ENTITIES.register("eviscerator", () -> BlockEntityType.Builder
                    .of((pos, state) -> new EvisceratorBlockEntity(FarmToFactoryBlockEntities.EVISCERATOR.get(), pos,
                                    state),
                            FarmToFactoryBlocks.EVISCERATOR.get())
                    .build(null));

    private FarmToFactoryBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
