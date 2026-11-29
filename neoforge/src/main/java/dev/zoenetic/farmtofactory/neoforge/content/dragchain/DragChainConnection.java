package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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
        if (!held.is(Items.CHAIN) || !DragChainRun.isShaft(level.getBlockState(clicked))) {
            return;
        }

        event.setCanceled(true);

        Player player = event.getEntity();
        BlockPos first = SELECTIONS.remove(player.getUUID());

        if (first == null || first.equals(clicked)) {
            SELECTIONS.put(player.getUUID(), clicked);
            return;
        }

        DragChainRun.Run run = DragChainRun.plan(level, first, clicked);
        if (run == null) {
            return;
        }

        int cost = run.positions().size();
        if (!player.isCreative() && held.getCount() < cost) {
            return;
        }

        DragChainRun.build(level, run);

        if (!player.isCreative()) {
            held.shrink(cost);
        }
    }
}
