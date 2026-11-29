package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DragChainRenderer implements BlockEntityRenderer<DragChainBlockEntity> {

    private static final float DEFAULT_HANG = 0.75F;

    public DragChainRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            DragChainBlockEntity chain,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        ItemStack cargo = chain.cargo();
        if (cargo.isEmpty()) {
            return;
        }

        Direction travel = chain.travelDirection();
        float along = chain.renderedPosition(partialTick) - 0.5F;
        float hang = PackageItem.isPackage(cargo) ? PackageItem.getHookDistance(cargo) : DEFAULT_HANG;

        poseStack.pushPose();
        poseStack.translate(
                0.5F + travel.getStepX() * along,
                0.5F - hang,
                0.5F + travel.getStepZ() * along
        );

        Minecraft.getInstance().getItemRenderer().renderStatic(
                cargo,
                ItemDisplayContext.FIXED,
                light,
                overlay,
                poseStack,
                buffers,
                chain.getLevel(),
                0
        );
        
        poseStack.popPose();
    }
}
