package dev.zoenetic.letsautomate.neoforge.gametest;

import dev.zoenetic.letsautomate.LetsAutomate;
import dev.zoenetic.letsautomate.integration.ModIds;
import dev.zoenetic.letsautomate.integration.farmandcharm.FarmAndCharmMachines;
import dev.zoenetic.letsautomate.integration.machine.MachineAccess;
import dev.zoenetic.letsautomate.neoforge.integration.SlotRoleItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Map;
import java.util.Objects;

@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineTransferTests {

    private static final String TEMPLATE = "test_platform";

    private static final int INGREDIENT_SLOT = 0;
    private static final int CONTAINER_SLOT = 6;
    private static final int OUTPUT_SLOT = 7;

    private static final ResourceLocation CRAFTING_BOWL_BLOCK = ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, "crafting_bowl");
    private static final ResourceLocation STOVE_BLOCK = ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, "stove");

    @GameTest(template = TEMPLATE)
    public static void cookingPotTakesIngredientsAndGivesItsOutput(GameTestHelper helper) {
        assertPotShapedSlotRoles(helper, FarmAndCharmMachines.COOKING_POT, "cooking_pot");
    }

    @GameTest(template = TEMPLATE)
    public static void roasterTakesIngredientsAndGivesItsOutput(GameTestHelper helper) {
        assertPotShapedSlotRoles(helper, FarmAndCharmMachines.ROASTER, "roaster");
    }

    @GameTest(template = TEMPLATE)
    public static void everyMachineIsServedByOurHandler(GameTestHelper helper) {
        Map<MachineAccess, String> blockPaths = Map.of(
                FarmAndCharmMachines.COOKING_POT, "cooking_pot",
                FarmAndCharmMachines.CRAFTING_BOWL, "crafting_bowl",
                FarmAndCharmMachines.MINCER, "mincer",
                FarmAndCharmMachines.ROASTER, "roaster",
                FarmAndCharmMachines.STOVE, "stove"
        );

        helper.assertTrue(
                blockPaths.size() == FarmAndCharmMachines.ALL.size(),
                "the table has " + FarmAndCharmMachines.ALL.size()
                        + " machines but this test covers " + blockPaths.size()
        );

        BlockPos pos = new BlockPos(2, 1, 2);

        for (Map.Entry<MachineAccess, String> machine : blockPaths.entrySet()) {
            String blockPath = machine.getValue();
            Block block = BuiltInRegistries.BLOCK.get(
                    ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, blockPath));

            helper.assertTrue(block != Blocks.AIR, blockPath + " is not a registered block");
            helper.setBlock(pos, block.defaultBlockState());

            IItemHandler handler = Objects.requireNonNull(
                    helper.getLevel().getCapability(
                            Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP),
                    "no item handler on " + blockPath);

            helper.assertTrue(
                    handler instanceof SlotRoleItemHandler,
                    blockPath + " is served by " + handler.getClass().getName()
                            + " rather than ours, so something else now registers it"
            );
        }

        helper.succeed();
    }

    private static void assertPotShapedSlotRoles(
            GameTestHelper helper, MachineAccess slots, String blockPath) {

        BlockPos pos = new BlockPos(2, 1, 2);
        Block block = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath(ModIds.FARM_AND_CHARM, blockPath));

        helper.assertTrue(block != Blocks.AIR, blockPath + " is not a registered block");
        helper.setBlock(pos, block.defaultBlockState());

        IItemHandler handler = Objects.requireNonNull(
                helper.getLevel().getCapability(
                        Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP),
                "no item handler on " + blockPath);

        helper.assertTrue(
                handler.getSlots() == slots.expectedContainerSize(),
                blockPath + " exposes " + handler.getSlots()
                        + " slots, expected " + slots.expectedContainerSize()
        );

        helper.assertTrue(
                handler.insertItem(INGREDIENT_SLOT, new ItemStack(Items.POTATO), false).isEmpty(),
                "an ingredient slot refused a potato"
        );
        helper.assertTrue(
                handler.insertItem(CONTAINER_SLOT, new ItemStack(Items.BOWL), false).isEmpty(),
                "the container slot refused a bowl"
        );
        helper.assertTrue(
                !handler.insertItem(OUTPUT_SLOT, new ItemStack(Items.POTATO), false).isEmpty(),
                "the output slot accepted a potato"
        );

        Container container = Objects.requireNonNull(
                (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos)),
                "no container on " + blockPath);
        container.setItem(OUTPUT_SLOT, new ItemStack(Items.BREAD));

        helper.assertTrue(
                handler.extractItem(INGREDIENT_SLOT, 1, false).isEmpty(),
                "an ingredient slot gave up its contents"
        );
        helper.assertTrue(
                handler.extractItem(OUTPUT_SLOT, 1, false).is(Items.BREAD),
                "the output slot would not give up its contents"
        );

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void craftingBowlTakesIngredientsAndGivesItsOutput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        Block bowl = BuiltInRegistries.BLOCK.get(CRAFTING_BOWL_BLOCK);

        helper.assertTrue(bowl != Blocks.AIR, "farm_and_charm:crafting_bowl is not registered");
        helper.setBlock(pos, bowl.defaultBlockState());

        IItemHandler handler = Objects.requireNonNull(
                helper.getLevel().getCapability(
                        Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP
                ),
                "no item handler on the crafting bowl"
        );

        helper.assertTrue(
            handler.insertItem(0, new ItemStack(Items.POTATO), false).isEmpty(),
            "an ingredient slot refused a potato"
        );

        helper.assertTrue(
                !handler.insertItem(4, new ItemStack(Items.POTATO), false).isEmpty(),
                "the output slot accepted an ingredient"
        );

        Container container = Objects.requireNonNull(
                (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos)),
                "no container on the crafting bowl"
        );
        container.setItem(4, new ItemStack(Items.BREAD));

        helper.assertTrue(
                handler.extractItem(4, 1, false).is(Items.BREAD),
                "the output slot would not give up its contents"
        );

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void stoveTakesIngredientsAndFuelAndGivesItsOutput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        Block stove = BuiltInRegistries.BLOCK.get(STOVE_BLOCK);

        helper.assertTrue(stove != Blocks.AIR, "farm_and_charm:stove is not registered");
        helper.setBlock(pos, stove.defaultBlockState());

        IItemHandler handler = Objects.requireNonNull(
                helper.getLevel().getCapability(
                        Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP
                ),
                "no item handler on the stove"
        );

        helper.assertTrue(
                handler.insertItem(1, new ItemStack(Items.POTATO), false).isEmpty(),
                "an ingredient slot refused a potato"
        );

        helper.assertTrue(
                handler.insertItem(4, new ItemStack(Items.COAL), false).isEmpty(),
                "the fuel slot refused coal"
        );

        helper.assertTrue(
                !handler.insertItem(0, new ItemStack(Items.POTATO), false).isEmpty(),
                "the output slot accepted an ingredient"
        );

        Container container = Objects.requireNonNull(
                (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos)),
                "no container on the stove"
        );
        container.setItem(0, new ItemStack(Items.BREAD));

        helper.assertTrue(
                handler.extractItem(0, 1, false).is(Items.BREAD),
                "the output slot would not give up its contents"
        );

        helper.succeed();
    }
}
