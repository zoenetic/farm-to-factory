package dev.zoenetic.letsautomate.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import dev.zoenetic.letsautomate.LetsAutomate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Objects;

@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineHeatTests {

    private static final String TEMPLATE = "test_platform";

    private static final ResourceLocation COOKING_POT = ResourceLocation.fromNamespaceAndPath("farm_and_charm", "cooking_pot");

    private static final ResourceLocation POTATO_SOUP = ResourceLocation.fromNamespaceAndPath("farm_and_charm", "potato_soup");

    private static final TagKey<Block> CONVENTIONAL_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "allows_cooking"));

    private static final TagKey<Block> EFFECTIVE_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("farm_and_charm", "allows_cooking"));

    @GameTest(template = TEMPLATE)
    public static void blazeBurnerIsInBothCookingTags(GameTestHelper helper) {
        BlockPos burner = new BlockPos(2, 1, 2);
        helper.setBlock(burner, AllBlocks.BLAZE_BURNER.getDefaultState());

        BlockState state = helper.getLevel().getBlockState(helper.absolutePos(burner));
        helper.assertTrue(state.is(CONVENTIONAL_TAG), "not in c:allows_cooking; state was " + state);
        helper.assertTrue(state.is(EFFECTIVE_TAG), "not in farm_and_charm:allows_cooking; state was " + state);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 1400)
    public static void aBlazeBurnerCooksPotatoSoup(GameTestHelper helper) {
        BlockPos burner = new BlockPos(2, 1, 2);
        helper.setBlock(burner, AllBlocks.BLAZE_BURNER.getDefaultState());

        BlockPos pot = loadedPot(helper, burner.above());

        helper.succeedWhen(() -> helper.assertTrue(
                hasSoup(helper, pot),
                "no potato soup after 900+ ticks over a blaze burner"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 1400)
    public static void aCampfireCooksPotatoSoup(GameTestHelper helper) {
        BlockPos fire = new BlockPos(2, 1, 2);
        helper.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState());

        BlockPos pot = loadedPot(helper, fire.above());

        helper.succeedWhen(() -> helper.assertTrue(
                hasSoup(helper, pot),
                "no soup over a campfire either: " + helper.getLevel().getBlockState(helper.absolutePos(fire))
        ));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 1400)
    public static void withoutHeatNothingCooks(GameTestHelper helper) {
        BlockPos pot = loadedPot(helper, new BlockPos(2, 1, 2));

        helper.runAtTickTime(1200, () -> {
            helper.assertTrue(
                    !hasSoup(helper, pot),
                    "the pot cooked with no heat source"
            );
            helper.succeed();
        });
    }

    private static BlockPos loadedPot(GameTestHelper helper, BlockPos pos) {
        Block cookingPot = BuiltInRegistries.BLOCK.get(COOKING_POT);
        helper.assertTrue(cookingPot != Blocks.AIR, "farm_and_charm:cooking_pot is not registered");
        helper.setBlock(pos, cookingPot.defaultBlockState());

        Container container = Objects.requireNonNull(
                (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos)),
                "the cooking pot has no container"
        );

        Item onion = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("farm_and_charm", "onion")
        );
        helper.assertTrue(onion != Items.AIR, "farm_and_charm:onion is not registered");

        container.setItem(0, new ItemStack(Items.POTATO));
        container.setItem(1, new ItemStack(onion));
        container.setItem(6, new ItemStack(Items.BOWL));
        return pos;
    }

    private static boolean hasSoup(GameTestHelper helper, BlockPos pos) {
        Container container = (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        if (container == null) {
            return false;
        }

        ItemStack output = container.getItem(7);
        return !output.isEmpty() && BuiltInRegistries.ITEM.getKey(output.getItem()).equals(POTATO_SOUP);
    }

    private MachineHeatTests() {}
}
