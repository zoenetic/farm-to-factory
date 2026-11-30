package dev.zoenetic.farmtofactory.neoforge.registry;

import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlock;
import dev.zoenetic.farmtofactory.neoforge.content.knockingbox.KnockingBoxBlock;
import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FarmToFactoryBlocks {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FarmToFactory.MOD_ID);

    public static final DeferredBlock<DragChainBlock> DRAG_CHAIN = BLOCKS.registerBlock("drag_chain",
            DragChainBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 4.0F)
                    .sound(SoundType.CHAIN)
                    .noOcclusion()
    );

    public static final DeferredBlock<KnockingBoxBlock> KNOCKING_BOX = BLOCKS.registerBlock("knocking_box",
            KnockingBoxBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
    );

    public static final DeferredBlock<StageBlock> HIDE_PULLER = BLOCKS.registerBlock("hide_puller",
            props -> new StageBlock(props, FarmToFactoryBlockEntities.HIDE_PULLER::get),
            stageProperties());

    public static final DeferredBlock<StageBlock> EVISCERATOR = BLOCKS.registerBlock("eviscerator",
            props -> new StageBlock(props, FarmToFactoryBlockEntities.EVISCERATOR::get),
            stageProperties());

    private static BlockBehaviour.Properties stageProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 6.0F)
                .sound(SoundType.NETHERITE_BLOCK);
    }

    private FarmToFactoryBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
