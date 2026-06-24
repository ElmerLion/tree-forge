package com.treeforge.preview;

import com.mojang.blaze3d.vertex.QuadInstance;
import com.treeforge.generation.GeneratedTree;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class TreePreviewRenderer {
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final int LEAF_COLOR = 0x8CFFFFFF;
    private static final int WOOD_COLOR = 0xA8FFFFFF;
    private static final Direction[] DIRECTIONS = Direction.values();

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
        if (camera == null) {
            return;
        }

        List<PreviewQuad> quads = collectQuads(client, tree, origin, camera);
        if (quads.isEmpty()) {
            return;
        }

        context.submitNodeCollector().submitCustomGeometry(
            context.poseStack(),
            RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS),
            (pose, vertexConsumer) -> {
                QuadInstance quadInstance = new QuadInstance();
                quadInstance.setLightCoords(FULL_BRIGHT);
                quadInstance.setOverlayCoords(0);

                for (PreviewQuad quad : quads) {
                    quadInstance.setColor(quad.color());
                    vertexConsumer.putBlockBakedQuad(quad.x(), quad.y(), quad.z(), quad.quad(), quadInstance);
                }
            }
        );
    }

    private static List<PreviewQuad> collectQuads(Minecraft client, GeneratedTree tree, BlockPos origin, Vec3 camera) {
        List<PreviewQuad> quads = new ArrayList<>();
        Map<BlockPos, BlockState> blocks = tree.blocks();

        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos relativePos = entry.getKey();
            BlockState state = entry.getValue();
            BlockPos worldPos = origin.offset(relativePos);
            BlockStateModel model = client.getModelManager().getBlockStateModelSet().get(state);
            int color = state.getBlock() instanceof LeavesBlock ? LEAF_COLOR : WOOD_COLOR;
            float x = (float) (worldPos.getX() - camera.x());
            float y = (float) (worldPos.getY() - camera.y());
            float z = (float) (worldPos.getZ() - camera.z());

            addUnculledQuads(quads, model, state, x, y, z, color);
            for (Direction direction : DIRECTIONS) {
                if (!blocks.containsKey(relativePos.relative(direction))) {
                    addFaceQuads(quads, model, direction, x, y, z, color);
                }
            }
        }

        return quads;
    }

    private static void addUnculledQuads(List<PreviewQuad> quads, BlockStateModel model, BlockState state, float x, float y, float z, int color) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(net.minecraft.util.RandomSource.create(state.getSeed(BlockPos.ZERO)), parts);
        for (BlockStateModelPart part : parts) {
            for (var quad : part.getQuads(null)) {
                quads.add(new PreviewQuad(x, y, z, quad, color));
            }
        }
    }

    private static void addFaceQuads(List<PreviewQuad> quads, BlockStateModel model, Direction direction, float x, float y, float z, int color) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(BlockStateModelPartRandom.randomFor(direction), parts);
        for (BlockStateModelPart part : parts) {
            for (var quad : part.getQuads(direction)) {
                quads.add(new PreviewQuad(x, y, z, quad, color));
            }
        }
    }

    private record PreviewQuad(float x, float y, float z, net.minecraft.client.resources.model.geometry.BakedQuad quad, int color) {
    }

    private static final class BlockStateModelPartRandom {
        private BlockStateModelPartRandom() {
        }

        private static net.minecraft.util.RandomSource randomFor(Direction direction) {
            return net.minecraft.util.RandomSource.create(42L + direction.ordinal());
        }
    }
}
