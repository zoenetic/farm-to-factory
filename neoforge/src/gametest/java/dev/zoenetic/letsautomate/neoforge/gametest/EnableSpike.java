package dev.zoenetic.letsautomate.neoforge.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;

import dev.zoenetic.letsautomate.LetsAutomate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

/**
 * M1 spike 5: can Create drive Farm & Charm's own machines instead of having their recipes
 * translated? Two questions — can Create's item transfer reach them, and can Create's
 * Deployer turn the Mincer's crank.
 */
@GameTestHolder(LetsAutomate.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EnableSpike {

    private static final String TEMPLATE = "test_platform";

    private static final ResourceLocation MINCER =
            ResourceLocation.fromNamespaceAndPath("farm_and_charm", "mincer");

    private static final ResourceLocation MINCED_BEEF =
            ResourceLocation.fromNamespaceAndPath("farm_and_charm", "minced_beef");

    @GameTest(template = TEMPLATE)
    public static void creativeTransferCanReachTheMincer(GameTestHelper helper) {
        BlockPos pos = placeMincer(helper);

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer: Create cannot see it");

        ItemStack leftover = ItemStack.EMPTY;
        boolean accepted = false;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            leftover = handler.insertItem(slot, new ItemStack(Items.BEEF, 1), false);
            if (leftover.isEmpty()) {
                accepted = true;
                break;
            }
        }

        helper.assertTrue(accepted, "every slot refused beef through the capability");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void deployerPathCranksTheMincer(GameTestHelper helper) {
        BlockPos pos = placeMincer(helper);
        BlockPos absolute = helper.absolutePos(pos);

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, absolute, Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer");
        handler.insertItem(0, new ItemStack(Items.BEEF, 1), false);

        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        // Exactly the call Create's Deployer makes on a block, with a fake player.
        DeployerHandler.safeOnUse(
                helper.getLevel().getBlockState(absolute),
                helper.getLevel(),
                absolute,
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(absolute);
        helper.assertTrue(blockEntity != null, "the mincer lost its block entity");

        // Read the crank through NBT rather than their classes: the keys are CrankTicks and
        // Cranked, so this stays decoupled from Farm & Charm's code.
        CompoundTag tag = blockEntity.saveWithoutMetadata(helper.getLevel().registryAccess());
        boolean cranked = tag.getInt("CrankTicks") > 0 || tag.getFloat("Cranked") > 0F;

        helper.assertTrue(
                cranked,
                "a fake-player use did not turn the crank; NBT was " + tag);
        helper.succeed();
    }

    /**
     * The whole premise in one test: a real Create contraption — creative motor driving a
     * Deployer — turning a real Mincer's crank until it produces minced beef. No recipe of
     * ours is involved; Farm & Charm's own recipe and its own 20-crank cost still apply.
     *
     * <p>The Deployer reaches two blocks, so it sits at y+2 above the Mincer. Facing DOWN
     * makes its rotation axis X (or Z), never Y, so the motor goes beside it rather than
     * above it. The motor is wound up to MAX_SPEED only to keep the test inside a sane
     * timeout: at the default 16 RPM one mince is well over a thousand ticks.
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 900)
    public static void aDeployerRigMincesBeef(GameTestHelper helper) {
        BlockPos mincerPos = placeMincer(helper);

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(mincerPos), Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer");
        handler.insertItem(0, new ItemStack(Items.BEEF, 1), false);

        BlockPos deployerPos = mincerPos.above(2);
        helper.setBlock(deployerPos, AllBlocks.DEPLOYER.getDefaultState()
                .setValue(DeployerBlock.FACING, Direction.DOWN)
                .setValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE, true));

        BlockPos motorPos = deployerPos.west();
        helper.setBlock(motorPos, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(CreativeMotorBlock.FACING, Direction.EAST));

        if (helper.getLevel().getBlockEntity(helper.absolutePos(motorPos))
                instanceof CreativeMotorBlockEntity motor) {
            motor.generatedSpeed.setValue(CreativeMotorBlockEntity.MAX_SPEED);
        }

        helper.succeedWhen(() -> helper.assertTrue(
                hasMincedBeef(helper, mincerPos),
                "no minced beef in the mincer yet"));
    }

    /**
     * The control. Same rig without the motor, so the Deployer never turns: if this one
     * ever produces minced beef then the other test proves nothing about Create driving it.
     */
    @GameTest(template = TEMPLATE, timeoutTicks = 900)
    public static void withoutRotationNothingIsMinced(GameTestHelper helper) {
        BlockPos mincerPos = placeMincer(helper);

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(mincerPos), Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer");
        handler.insertItem(0, new ItemStack(Items.BEEF, 1), false);

        helper.setBlock(mincerPos.above(2), AllBlocks.DEPLOYER.getDefaultState()
                .setValue(DeployerBlock.FACING, Direction.DOWN)
                .setValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE, true));

        // Minced beef never disappears once made, so checking once at the end is enough.
        helper.runAtTickTime(600, () -> {
            helper.assertTrue(
                    !hasMincedBeef(helper, mincerPos),
                    "an unpowered Deployer minced the beef, so the rig test proves nothing");
            helper.succeed();
        });
    }

    private static boolean hasMincedBeef(GameTestHelper helper, BlockPos mincerPos) {
        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(mincerPos), Direction.UP);
        if (handler == null) {
            return false;
        }

        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(MINCED_BEEF)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Why the obvious wrapper is wrong. {@code MincerBlockEntity.canTakeItemThroughFace}
     * is {@code direction == UP && canPlaceItem(slot, stack)}, and canPlaceItem ignores its
     * slot argument and compares against slot 0 — the input. So asking the Mincer whether
     * the minced beef may leave compares minced beef to the input slot and says no, from
     * every face including UP. A SidedInvWrapper can never empty this machine.
     */
    @GameTest(template = TEMPLATE)
    public static void theMachinesOwnFaceRulesRefuseExtraction(GameTestHelper helper) {
        BlockPos pos = placeMincer(helper);
        Container container = (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        helper.assertTrue(container != null, "the mincer has no container");
        container.setItem(1, mincedBeef());

        for (Direction side : Direction.values()) {
            SidedInvWrapper wrapper = new SidedInvWrapper((WorldlyContainer) container, side);
            for (int slot = 0; slot < wrapper.getSlots(); slot++) {
                helper.assertTrue(
                        wrapper.extractItem(slot, 1, true).isEmpty(),
                        "a SidedInvWrapper unexpectedly extracted from " + side + " slot " + slot);
            }
        }

        helper.succeed();
    }

    /**
     * And the fix: with the slot roles stated explicitly, Create can take the output.
     */
    @GameTest(template = TEMPLATE)
    public static void creativeTransferCanExtractTheOutput(GameTestHelper helper) {
        BlockPos pos = placeMincer(helper);
        Container container = (Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        helper.assertTrue(container != null, "the mincer has no container");
        container.setItem(1, mincedBeef());

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer");

        ItemStack taken = ItemStack.EMPTY;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            taken = handler.extractItem(slot, 1, false);
            if (!taken.isEmpty()) {
                break;
            }
        }

        helper.assertTrue(!taken.isEmpty(), "nothing could be extracted from the output slot");
        helper.assertTrue(
                BuiltInRegistries.ITEM.getKey(taken.getItem()).equals(MINCED_BEEF),
                "extracted " + taken + " instead of minced beef");
        helper.assertTrue(container.getItem(1).isEmpty(), "the output slot was not emptied");
        helper.succeed();
    }

    /**
     * The other half of stating slot roles: an input item must not be able to land in the
     * output slot. Farm & Charm's own canPlaceItem would allow it.
     */
    @GameTest(template = TEMPLATE)
    public static void inputCannotBeInsertedIntoTheOutputSlot(GameTestHelper helper) {
        BlockPos pos = placeMincer(helper);

        IItemHandler handler = helper.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        helper.assertTrue(handler != null, "no item handler on a mincer");

        ItemStack refused = handler.insertItem(1, new ItemStack(Items.BEEF, 1), false);
        helper.assertTrue(!refused.isEmpty(), "beef was accepted into the output slot");
        helper.succeed();
    }

    private static ItemStack mincedBeef() {
        return new ItemStack(BuiltInRegistries.ITEM.get(MINCED_BEEF));
    }

    private static BlockPos placeMincer(GameTestHelper helper) {
        Block mincer = BuiltInRegistries.BLOCK.get(MINCER);
        helper.assertTrue(
                mincer != net.minecraft.world.level.block.Blocks.AIR,
                "farm_and_charm:mincer is not registered");

        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, mincer.defaultBlockState());
        return pos;
    }

    private EnableSpike() {
    }
}
