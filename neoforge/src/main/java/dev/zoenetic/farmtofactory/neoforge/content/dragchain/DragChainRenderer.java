package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.logistics.box.PackageItem;
import dev.zoenetic.farmtofactory.FarmToFactory;
import dev.zoenetic.farmtofactory.neoforge.content.carcass.CarcassPose;
import dev.zoenetic.farmtofactory.neoforge.content.carcass.CarcassPoses;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.LongConsumer;

public class DragChainRenderer implements BlockEntityRenderer<DragChainBlockEntity> {

    public static final ModelResourceLocation HOOK =
            ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(FarmToFactory.MOD_ID, "block" +
                    "/drag_chain/hook"));
    public static final ModelResourceLocation LINK =
            ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(FarmToFactory.MOD_ID, "block" +
                    "/drag_chain/link"));
    public static final ModelResourceLocation SPROCKET =
            ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(FarmToFactory.MOD_ID, "block" +
                    "/drag_chain/sprocket"));

    private static final float DEFAULT_LOAD_DROP = 0.25F;
    private static final double PIXELS_PER_RPM_TICK = 16.0 / DragChainBlockEntity.TRAVEL_DIVISOR;
    private static final double PITCH = 16.0 / 5.0;
    private static final double WRAP_RADIUS = 12.8 / Math.PI;
    private static final double HOOK_TOP = 12.0;
    private static final double HOOK_WRAP = Math.PI * WRAP_RADIUS / 2.0;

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
        BlockState state = chain.getBlockState();

        if (state.getValue(DragChainBlock.PART) != DragChainBlock.Part.MIDDLE) {
            renderShaft(chain, state, poseStack, buffers, light);
        }

        renderLinks(chain, state, poseStack, buffers, light, overlay);

        DragChainBlockEntity.RenderedHook hook = chain.renderedHook(partialTick);

        if (hook != null) {
            renderHook(chain, hook, poseStack, buffers, light, overlay);
        }
    }


    private void renderHook(
            DragChainBlockEntity chain,
            DragChainBlockEntity.RenderedHook hook,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        BlockState state = chain.getBlockState();
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        DragChainBlock.Part part = state.getValue(DragChainBlock.PART);

        float position = hook.progress() - 0.5F;
        double forward = 16.0 * (chain.travelDirection() == facing ? position : -position);
        double height = Strand.BOTTOM.height();
        double side = part == DragChainBlock.Part.START ? -1.0 : 1.0;
        double outward = side * forward;

        if ((part == DragChainBlock.Part.START || part == DragChainBlock.Part.END) && outward > 0.0) {
            if (outward > HOOK_WRAP) {
                return;
            }

            double angle = outward / WRAP_RADIUS;
            forward = side * WRAP_RADIUS * Math.sin(angle);
            height = 8.0 - WRAP_RADIUS * Math.cos(angle);
        }

        poseStack.pushPose();
        poseStack.translate(
                0.5F + facing.getStepX() * (float) (forward / 16.0),
                (float) (height / 16.0),
                0.5F + facing.getStepZ() * (float) (forward / 16.0)
        );

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRotation(facing)));
        poseStack.translate(-0.5F, (float) (-HOOK_TOP / 16.0), -0.5F);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(),
                buffers.getBuffer(RenderType.cutout()),
                null,
                Minecraft.getInstance().getModelManager().getModel(HOOK),
                1.0F, 1.0F, 1.0F,
                light,
                overlay
        );
        poseStack.popPose();

        ItemStack load = hook.load();

        if (!load.isEmpty()) {
            CarcassPose pose = CarcassPoses.INSTANCE.pose(load);
            if (pose != null) {
                renderPosed(pose, facing, poseStack, buffers, light, overlay);
            } else {
                float hang = PackageItem.isPackage(load) ? PackageItem.getHookDistance(load) : DEFAULT_LOAD_DROP;
                renderItem(load, (float) (HOOK_TOP / 16.0) + hang, chain, poseStack, buffers, light, overlay);
            }
        }

        poseStack.popPose();
    }

    private void renderItem(
            ItemStack stack,
            float drop,
            DragChainBlockEntity chain,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0F, -drop, 0.0F);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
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

    private void renderLinks(
            DragChainBlockEntity chain,
            BlockState state,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);

        double time = AnimationTickHolder.getRenderTime(chain.getLevel());
        double travelled = -time * chain.travelSpeed() * PIXELS_PER_RPM_TICK;

        BlockPos pos = chain.getBlockPos();
        double leadingEdge = 16.0 * (pos.getX() * facing.getStepX() + pos.getZ() * facing.getStepZ());

        if (facing.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            leadingEdge += 16.0;
        }

        double trailingEdge = leadingEdge - 16.0;
        double shaft = leadingEdge - 8.0;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRotation(facing)));
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        LinkPainter painter = new LinkPainter(
                poseStack,
                buffers.getBuffer(RenderType.cutout()),
                Minecraft.getInstance().getModelManager().getModel(LINK),
                Minecraft.getInstance().getModelManager().getModel(SPROCKET),
                light,
                overlay,
                travelled,
                leadingEdge
        );

        switch (state.getValue(DragChainBlock.PART)) {
            case MIDDLE -> {
                painter.straight(Strand.TOP, trailingEdge, leadingEdge);
                painter.straight(Strand.BOTTOM, trailingEdge, leadingEdge);
            }
            case START -> {
                painter.straight(Strand.TOP, shaft, leadingEdge);
                painter.straight(Strand.BOTTOM, shaft, leadingEdge);
                painter.wrap(Strand.BOTTOM, shaft);
                painter.sprocket(Strand.BOTTOM, shaft);
            }
            case END -> {
                painter.straight(Strand.TOP, trailingEdge, shaft);
                painter.straight(Strand.BOTTOM, trailingEdge, shaft);
                painter.wrap(Strand.TOP, shaft);
                painter.sprocket(Strand.TOP, shaft);
            }
        }

        poseStack.popPose();
    }

    private void renderPosed(
            CarcassPose pose,
            Direction facing,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        ModelPart model = CarcassPoses.INSTANCE.model(pose);
        model.getAllParts().forEach(ModelPart::resetPose);

        pose.parts().forEach((name, rotation) -> {
            if (model.hasChild(name)) {
                ModelPart part = model.getChild(name);
                part.xRot += (float) Math.toRadians(rotation.x());
                part.yRot += (float) Math.toRadians(rotation.y());
                part.zRot += (float) Math.toRadians(rotation.z());
            }
        });

        Vector3f offset = pose.offset();
        Vector3f rotation = pose.rotation();

        poseStack.pushPose();
        poseStack.translate(0.0F, (float) (-HOOK_TOP / 16.0), 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRotation(facing)));
        poseStack.translate(offset.x() / 16.0F, offset.y() / 16.0F, offset.z() / 16.0F);
        poseStack.mulPose(new Quaternionf().rotationZYX(
                (float) Math.toRadians(rotation.z()),
                (float) Math.toRadians(rotation.y()),
                (float) Math.toRadians(rotation.x())
        ));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        model.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(pose.texture())), light, overlay);

        poseStack.popPose();
    }

    private void renderShaft(
            DragChainBlockEntity chain,
            BlockState state,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light
    ) {
        Direction.Axis axis = ((IRotate) state.getBlock()).getRotationAxis(state);
        SuperByteBuffer shaft = CachedBuffers.block(
                KineticBlockEntityRenderer.KINETIC_BLOCK,
                KineticBlockEntityRenderer.shaft(axis)
        );
        KineticBlockEntityRenderer.standardKineticRotationTransform(shaft, chain, light).renderInto(poseStack,
                buffers.getBuffer(RenderType.solid()));
    }

    private enum Strand {
        TOP(1, 0L),
        BOTTOM(-1, 1L);

        private final int sign;
        private final long parity;

        Strand(int sign, long parity) {
            this.sign = sign;
            this.parity = parity;
        }

        private double height() {
            return 8.0 + sign * WRAP_RADIUS;
        }
    }

    private record LinkPainter(
            PoseStack poseStack,
            VertexConsumer consumer,
            BakedModel link,
            BakedModel sprocket,
            int light,
            int overlay,
            double travelled,
            double leadingEdge
    ) {
        private void sprocket(Strand strand, double shaft) {
            double angle = ((travelled - strand.sign * shaft + strand.parity * PITCH) % (2.0 * PITCH)) / WRAP_RADIUS;

            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotation((float) -angle));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            draw(sprocket);
            poseStack.popPose();
        }

        private void draw(BakedModel model) {
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                    poseStack.last(), consumer, null, model, 1.0F, 1.0F, 1.0F, light, overlay
            );
        }

        private void straight(Strand strand, double from, double to) {
            double low = Math.min(strand.sign * from, strand.sign * to);
            double high = Math.max(strand.sign * from, strand.sign * to);

            forEachLink(low, high, index -> {
                double world = strand.sign * position(index);
                paint(strand, index, leadingEdge - world, strand.height(), 0.0);
            });
        }

        private void wrap(Strand strand, double shaft) {
            double start = strand.sign * shaft;

            forEachLink(start, start + Math.PI * WRAP_RADIUS, index -> {
                double angle = (position(index) - start) / WRAP_RADIUS;
                double along = 8.0 - strand.sign * WRAP_RADIUS * Math.sin(angle);
                double height = 8.0 + strand.sign * WRAP_RADIUS * Math.cos(angle);
                paint(strand, index, along, height, angle);
            });
        }

        private void forEachLink(double from, double to, LongConsumer action) {
            long first = (long) Math.ceil((from - travelled) / PITCH);
            long last = (long) Math.ceil((to - travelled) / PITCH);

            for (long index = first; index < last; index++) {
                action.accept(index);
            }
        }

        private double position(long index) {
            return travelled + index * PITCH;
        }

        private void paint(Strand strand, long index, double along, double height, double angle) {
            poseStack.pushPose();
            poseStack.translate(0.5F, (float) (height / 16.0), (float) (along / 16.0));
            poseStack.mulPose(Axis.XP.rotation((float) -angle));

            if (((index + strand.parity) & 1L) == 1L) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            }

            poseStack.translate(-0.5F, -0.5F, -0.5F);

            draw(link);

            poseStack.popPose();
        }
    }

    private static float yRotation(Direction facing) {
        return switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
    }
}
