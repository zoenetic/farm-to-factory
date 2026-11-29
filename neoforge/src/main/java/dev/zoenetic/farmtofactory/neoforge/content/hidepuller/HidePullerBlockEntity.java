package dev.zoenetic.farmtofactory.neoforge.content.hidepuller;

import dev.zoenetic.farmtofactory.neoforge.content.stage.StageBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class HidePullerBlockEntity extends StageBlockEntity {

    public HidePullerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected Outcome outcomeFor(ItemStack cargo) {
        if (cargo.is(FarmToFactoryItems.BEEF_CARCASS.get())) {
            return new StageBlockEntity.Outcome(
                    new ItemStack(Items.LEATHER),
                    new ItemStack(FarmToFactoryItems.SKINNED_BEEF_CARCASS.get()));
        }

        return null;
    }
}
