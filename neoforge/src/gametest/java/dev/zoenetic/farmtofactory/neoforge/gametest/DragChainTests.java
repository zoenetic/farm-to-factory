package dev.zoenetic.farmtofactory.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.dragchain.DragChainBlockEntity;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryBlocks;
import dev.zoenetic.farmtofactory.neoforge.registry.FarmToFactoryItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmToFactory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DragChainTests {

    @GameTest(template = Helpers.TEMPLATE, timeoutTicks = 400)
    public static void aDrivenChainCarriesCargoToTheEnd(GameTestHelper helper) {
        Helpers.placeChainRig(helper);

        DragChainBlockEntity first = (DragChainBlockEntity) helper.getBlockEntity(Helpers.FIRST);
        helper.assertTrue(first != null, "the first chain block has no block entity");
        helper.assertTrue(
                first.acceptCargo(new ItemStack(FarmToFactoryItems.BEEF_CARCASS.get())),
                "the chain refused a carcass"
        );
        helper.succeedWhen(() -> {
            DragChainBlockEntity last = (DragChainBlockEntity) helper.getBlockEntity(Helpers.LAST);
            helper.assertTrue(last != null, "the last chain block has no block entity");
            helper.assertTrue(last.cargo().is(FarmToFactoryItems.BEEF_CARCASS.get()),
                    "the carcass has not reached the end of the chain"
            );
        });
    }

    private DragChainTests() {
    }
}
