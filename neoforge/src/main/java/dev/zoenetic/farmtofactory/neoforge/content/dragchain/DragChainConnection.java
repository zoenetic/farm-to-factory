package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DragChainConnection {

    private static final Map<UUID, BlockPos> SELECTIONS = new ConcurrentHashMap<>();

    private DragChainConnection() {
    }

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(DragChainConnection::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();

        if (level.isClientSide()) {
            return;
        }

        ItemStack held = event.getItemStack();
        BlockPos clicked = event.getPos();

        if (!held.is(Items.CHAIN)) {
            return;
        }

        Player player = event.getEntity();
        int available = player.isCreative() ? Integer.MAX_VALUE : held.getCount();
        BlockState state = level.getBlockState(clicked);

        if (state.getBlock() instanceof DragChainBlock) {
            if (DragChainRun.extend(level, clicked, event.getFace())) {
                event.setCanceled(true);
                spend(player, held, 1);
            } else if (DragChainBlock.isEnd(state)) {
                event.setCanceled(true);
                SELECTIONS.put(player.getUUID(), clicked);
            }

            return;
        }

        if (!DragChainRun.isShaft(state)) {
            return;
        }

        event.setCanceled(true);
        BlockPos first = SELECTIONS.remove(player.getUUID());

        if (first == null || first.equals(clicked)) {
            SELECTIONS.put(player.getUUID(), clicked);
            return;
        }

        if (level.getBlockState(first).getBlock() instanceof DragChainBlock) {
            spend(player, held, DragChainRun.extendTo(level, first, clicked, available));
            return;
        }

        DragChainRun.Run run = DragChainRun.plan(level, first, clicked);

        if (run == null || run.positions().size() > available) {
            return;
        }

        DragChainRun.build(level, run);
        spend(player, held, run.positions().size());
    }

    private static void spend(Player player, ItemStack held, int count) {
        if (!player.isCreative()) {
            held.shrink(count);
        }
    }
}
