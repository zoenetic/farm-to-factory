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
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        ChainLoop loop = ChainLoop.of(chain.route(), facing, WRAP_RADIUS, PITCH);

        if (state.getValue(DragChainBlock.PART) != DragChainBlock.Part.MIDDLE) {
            renderShaft(chain, state, poseStack, buffers, light);
        }

        renderLinks(chain, state, loop, poseStack, buffers, light, overlay);

        DragChainBlockEntity.RenderedHook hook = chain.renderedHook(partialTick);

        if (hook != null) {
            renderHook(chain, hook, loop, poseStack, buffers, light, overlay);
        }
    }

    private void renderHook(
            DragChainBlockEntity chain,
            DragChainBlockEntity.RenderedHook hook,
            ChainLoop loop,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        Direction facing = chain.getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        int index = chain.index();
        double[] point = hookPoint(loop, index, hook.progress(), chain.travelDirection() == facing);
        
        if (point == null) {
            return;
        }
        
        double forward = point[0] - loop.centreH(index);
        double height = 8.0 + point[1] - loop.centreY(index);
        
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
            ChainLoop loop,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay
    ) {
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        
        if (loop.total() <= 0.0) {
            return;
        }
        
        int index = chain.index();
        double moved = AnimationTickHolder.getRenderTime(chain.getLevel()) * chain.travelSpeed() * PIXELS_PER_RPM_TICK;
        double shift = ((moved % loop.total()) + loop.total()) % loop.total();
        double ownH = loop.centreH(index);
        double ownY = loop.centreY(index);
        VertexConsumer consumer = buffers.getBuffer(RenderType.cutout());
        BakedModel link = Minecraft.getInstance().getModelManager().getModel(LINK);
        
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRotation(facing)));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        
        for (ChainLoop.Piece piece : loop.pieces()) {
            if (piece.owner() != index) {
                continue;
            }
            
            long first = (long) Math.ceil((piece.start() - shift) / loop.pitch());
            long last = (long) Math.ceil((piece.start() + piece.length() - shift) / loop.pitch());
            
            for (long k = first; k < last; k++) {
                double along = shift + k * loop.pitch() - piece.start();
                
                poseStack.pushPose();
                poseStack.translate(
                    0.5F,
                    (float) ((8.0 + piece.y(along) - ownY) / 16.0),
                    (float) ((8.0 - (piece.h(along) - ownH)) / 16.0)
                );
                poseStack.mulPose(Axis.XP.rotation((float) piece.elevation(along)));
                
                if ((k & 1L) == 1L) {
                    poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
                }
                
                poseStack.translate(-0.5F, -0.5F, -0.5F);
                draw(poseStack, consumer, link, light, overlay);
                poseStack.popPose();
            }
        }
        
        ChainLoop.Contact contact = loop.contact(index);
        
        if (contact != null && DragChainBlock.isPulley(state)) {
            double turn = (contact.angle() + (shift - contact.at()) / WRAP_RADIUS) % (Math.PI / 2.0);
            
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotation((float) turn));
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            draw (poseStack, consumer, Minecraft.getInstance().getModelManager().getModel(SPROCKET), light, overlay);
            poseStack.popPose();
        }
        
        poseStack.popPose();
    }
    
    private record Step(double h, double y, double length) {
        private static Step between(ChainLoop loop, int from) {
            double h = loop.centreH(from + 1) - loop.centreH(from);
            double y = loop.centreY(from + 1) - loop.centreY(from);
            double length = Math.hypot(h, y);
            return new Step(h / length, y / length, length);
        }
        
        private double downAngle() {
            return Math.atan2(y, h) - Math.PI / 2.0;
        }
    }
    
    private static double[] hookPoint(ChainLoop loop, int index, float progress, boolean forward) {
        int count = loop.blocks();
        double centreH = loop.centreH(index);
        double centreY = loop.centreY(index);
        
        if (count < 2) {
            return new double[]{centreH + 16.0 * (forward ? progress - 0.5 : 0.5 - progress), centreY - WRAP_RADIUS};
        }
        
        Step in = Step.between(loop, index > 0 ? index - 1 : 0);
        Step out = Step.between(loop, index < count - 1 ? index : count - 2);
        double along = (forward ? progress : 1.0 - progress) * (in.length() + out.length()) / 2.0 - in.length() / 2.0;
        
        if (index == 0 && along < 0.0 || index == count - 1 && along > 0.0) {
            double turned = Math.abs(along) / WRAP_RADIUS;
            if (turned > Math.PI / 2.0) {
                return null;
            }
            
            double polar = index == 0 ? out.downAngle() - turned : in.downAngle() + turned;
            
            return new double[]{centreH + WRAP_RADIUS * Math.cos(polar), centreY + WRAP_RADIUS * Math.sin(polar)};
        }
        
        double spanStart = index == 0 ? 0.0 : -in.length() / 2.0;
        double spanEnd = index == count - 1 ? 0.0 : out.length() / 2.0;
        double fraction = (along - spanStart) / (spanEnd - spanStart);
        double from = loop.bottomFrom(index);
        return loop.at(from + fraction * (loop.bottomTo(index) - from));
    }
    
    private static void draw(PoseStack poseStack, VertexConsumer consumer, BakedModel model, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(), consumer, null, model, 1.0F, 1.0F, 1.0F, light, overlay
        );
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

    private static float yRotation(Direction facing) {
        return switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
    }
}
