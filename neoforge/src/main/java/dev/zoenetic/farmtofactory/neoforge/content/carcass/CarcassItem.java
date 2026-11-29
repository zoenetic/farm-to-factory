package dev.zoenetic.farmtofactory.neoforge.content.carcass;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CarcassItem extends PackageItem {

    public CarcassItem(Properties properties, PackageStyles.PackageStyle style) {
        super(properties, style);
    }

    public static PackageStyles.PackageStyle style(float hookOffset) {
        return new PackageStyles.PackageStyle("carcass", 12, 12, hookOffset, false);
    }

    @Override
    public String getDescriptionId() {
        return Util.makeDescriptionId("item", BuiltInRegistries.ITEM.getKey(this));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
