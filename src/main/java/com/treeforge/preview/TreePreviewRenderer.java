package com.treeforge.preview;

import com.treeforge.generation.GeneratedTree;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

import java.util.Map;

public final class TreePreviewRenderer {
    private static final int OUTLINE_COLOR = 0xC8AEE7FF;
    private static final float OUTLINE_WIDTH = 1.5F;
    private static final int FILL_RED = 92;
    private static final int FILL_GREEN = 170;
    private static final int FILL_BLUE = 255;
    private static final int FILL_ALPHA = 46;

    private TreePreviewRenderer() {
    }

    public static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) {
            return;
        }

        GeneratedTree tree = TreePreviewController.tree();
        if (tree == null) {
            return;
        }

        TreePreviewController.updateOriginFromCrosshair();
        BlockPos origin = TreePreviewController.origin();
        Vec3 camera = context.levelState().cameraRenderState.pos;

        for (Map.Entry<BlockPos, BlockState> entry : tree.blocks().entrySet()) {
            BlockState state = entry.getValue();
            BlockPos worldPos = origin.offset(entry.getKey());
            if (isSatisfiedByPlacedBlock(state, client.level.getBlockState(worldPos))) {
                continue;
            }
            VoxelShape shape = state.getShape(client.level, worldPos);
            if (shape.isEmpty()) {
                shape = Shapes.block();
            }
            VoxelShape previewShape = shape;

            MovingBlockRenderState renderState = new MovingBlockRenderState();
            renderState.blockPos = worldPos;
            renderState.randomSeedPos = worldPos;
            renderState.blockState = state;
            renderState.biome = client.level.getBiome(worldPos);
            renderState.cardinalLighting = client.level.cardinalLighting();
            renderState.lightEngine = client.level.getLightEngine();

            context.poseStack().pushPose();
            context.poseStack().translate(
                worldPos.getX() - camera.x,
                worldPos.getY() - camera.y,
                worldPos.getZ() - camera.z
            );
            context.submitNodeCollector().submitMovingBlock(context.poseStack(), renderState);
            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(),
                (pose, consumer) -> renderFilledShape(pose, consumer, previewShape));
            context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.linesTranslucent(),
                (pose, consumer) -> renderShapeOutline(pose, consumer, previewShape));
            context.poseStack().popPose();
        }
    }

    private static boolean isSatisfiedByPlacedBlock(BlockState previewState, BlockState worldState) {
        return worldState.equals(previewState) || worldState.is(previewState.getBlock());
    }

    private static void renderFilledShape(PoseStack.Pose pose, VertexConsumer consumer, VoxelShape shape) {
        for (AABB box : shape.toAabbs()) {
            renderFilledBox(pose, consumer, box);
        }
    }

    private static void renderFilledBox(PoseStack.Pose pose, VertexConsumer consumer, AABB box) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        addQuad(pose, consumer, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
        addQuad(pose, consumer, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ);
        addQuad(pose, consumer, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
        addQuad(pose, consumer, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ);
        addQuad(pose, consumer, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ);
        addQuad(pose, consumer, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
    }

    private static void addQuad(PoseStack.Pose pose, VertexConsumer consumer,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float x4, float y4, float z4) {
        consumer.addVertex(pose, x1, y1, z1).setColor(FILL_RED, FILL_GREEN, FILL_BLUE, FILL_ALPHA);
        consumer.addVertex(pose, x2, y2, z2).setColor(FILL_RED, FILL_GREEN, FILL_BLUE, FILL_ALPHA);
        consumer.addVertex(pose, x3, y3, z3).setColor(FILL_RED, FILL_GREEN, FILL_BLUE, FILL_ALPHA);
        consumer.addVertex(pose, x4, y4, z4).setColor(FILL_RED, FILL_GREEN, FILL_BLUE, FILL_ALPHA);
    }

    private static void renderShapeOutline(PoseStack.Pose pose, VertexConsumer consumer, VoxelShape shape) {
        shape.forAllEdges((minX, minY, minZ, maxX, maxY, maxZ) ->
            addLine(pose, consumer, minX, minY, minZ, maxX, maxY, maxZ));
    }

    private static void addLine(PoseStack.Pose pose, VertexConsumer consumer,
                                double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ) {
        Vector3f normal = new Vector3f(
            (float) (maxX - minX),
            (float) (maxY - minY),
            (float) (maxZ - minZ)
        ).normalize();

        consumer.addVertex(pose, (float) minX, (float) minY, (float) minZ)
            .setColor(OUTLINE_COLOR)
            .setNormal(pose, normal)
            .setLineWidth(OUTLINE_WIDTH);
        consumer.addVertex(pose, (float) maxX, (float) maxY, (float) maxZ)
            .setColor(OUTLINE_COLOR)
            .setNormal(pose, normal)
            .setLineWidth(OUTLINE_WIDTH);
    }
}
