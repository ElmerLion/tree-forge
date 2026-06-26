package com.treeforge.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.treeforge.generation.GeneratedTree;
import com.treeforge.generation.TreeSettings;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TreePresetStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PRESET_DIR = FabricLoader.getInstance().getConfigDir().resolve("treeforge").resolve("presets");

    private TreePresetStorage() {
    }

    public static String save(GeneratedTree tree, TreeSettings settings) throws IOException {
        if (tree == null) {
            throw new IOException("No generated tree is available.");
        }

        Files.createDirectories(PRESET_DIR);
        String fileName = "oak_" + Long.toUnsignedString(settings.seed()) + ".json";
        Path path = PRESET_DIR.resolve(fileName);

        List<SavedBlock> blocks = new ArrayList<>();
        for (var entry : tree.blocks().entrySet()) {
            blocks.add(SavedBlock.from(entry.getKey(), entry.getValue()));
        }

        SavedTree savedTree = new SavedTree(
            "Tree Forge Oak",
            settings.style().name().toLowerCase(),
            settings.seed(),
            settings.height(),
            settings.trunkBend(),
            settings.trunkThickness(),
            settings.trunkTaper(),
            settings.trunkLean(),
            settings.trunkNoise(),
            settings.branchCount(),
            settings.branchDensity(),
            settings.branchLength(),
            settings.branchStart(),
            settings.branchUpwardChance(),
            settings.branchAngle(),
            settings.branchDroop(),
            settings.leafDensity(),
            settings.canopySize(),
            settings.crownWidth(),
            settings.crownDepth(),
            settings.leafPruning(),
            settings.leafFluffiness(),
            settings.leafVerticalSpread(),
            settings.leafBlobCount(),
            settings.rootCount(),
            settings.rootLength(),
            settings.rootFlare(),
            blocks
        );

        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(savedTree, writer);
        }

        return fileName;
    }

    private record SavedTree(String name, String style, long seed, int height, float trunkBend, int trunkThickness, float trunkTaper, float trunkLean, float trunkNoise, int branchCount, float branchDensity, float branchLength, float branchStart, float branchUpwardChance, float branchAngle, float branchDroop, float leafDensity, float canopySize, int crownWidth, float crownDepth, float leafPruning, float leafFluffiness, float leafVerticalSpread, int leafBlobCount, int rootCount, int rootLength, float rootFlare, List<SavedBlock> blocks) {
    }

    private record SavedBlock(int x, int y, int z, String block) {
        private static SavedBlock from(BlockPos pos, BlockState state) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            return new SavedBlock(pos.getX(), pos.getY(), pos.getZ(), id.toString());
        }
    }
}
