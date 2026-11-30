package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlockEntities;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DragChainBlock extends HorizontalKineticBlock implements IBE<DragChainBlockEntity> {

    public DragChainBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, Part.MIDDLE));
    }

    private static final VoxelShape CHAIN_Z = Block.box(6.0, 3.0, 0.0, 10.0, 13.0, 16.0);
    private static final VoxelShape CHAIN_X = Block.box(0.0, 3.0, 6.0, 16.0, 13.0, 10.0);

    public enum Part implements StringRepresentable {
        MIDDLE("middle"),
        START("start"),
        END("end");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HORIZONTAL_FACING).getAxis() == Direction.Axis.X ? CHAIN_X : CHAIN_Z;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection());
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<DragChainBlockEntity> getBlockEntityClass() {
        return DragChainBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DragChainBlockEntity> getBlockEntityType() {
        return FarmToFactoryBlockEntities.DRAG_CHAIN.get();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            withBlockEntityDo(level, pos, chain -> {
                if (chain.hasHook()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                            new ItemStack(FarmToFactoryItems.HOOK.get()));
                }
                if (!chain.load().isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), chain.load());
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                            new ItemStack(Items.CHAIN));
                }
            });
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
