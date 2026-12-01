package dev.zoenetic.farmtofactory.neoforge.content.knockingbox;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KnockingBoxBlock extends HorizontalKineticBlock implements IBE<KnockingBoxBlockEntity> {

    public KnockingBoxBlock(Properties properties) {
        super(properties);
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
    public Class<KnockingBoxBlockEntity> getBlockEntityClass() {
        return KnockingBoxBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KnockingBoxBlockEntity> getBlockEntityType() {
        return FarmToFactoryBlockEntities.KNOCKING_BOX.get();
    }

    private static final VoxelShape SHAPE = Block.box(0.0, -8.0, 0.0, 16.0, 24.0, 16.0);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
