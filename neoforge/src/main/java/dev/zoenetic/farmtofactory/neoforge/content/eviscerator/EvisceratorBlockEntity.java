package dev.zoenetic.farmtofactory.neoforge.content.eviscerator;

import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class EvisceratorBlockEntity extends StageBlockEntity {

    public EvisceratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected Outcome outcomeFor(ItemStack cargo) {
        if (cargo.is(FarmToFactoryItems.SKINNED_BEEF_CARCASS.get())) {
            return new Outcome(
                    new ItemStack(FarmToFactoryItems.OFFAL.get()),
                    new ItemStack(FarmToFactoryItems.DRESSED_BEEF_CARCASS.get()));
        }

        return null;
    }
}