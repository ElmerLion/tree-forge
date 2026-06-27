package com.treeforge.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.treeforge.generation.TreeSettings;
import com.treeforge.generation.TreeStyle;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TreePreviewStateStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path STATE_PATH = FabricLoader.getInstance().getConfigDir().resolve("treeforge").resolve("preview_state.json");

    private TreePreviewStateStorage() {
    }

    public static PreviewState load(TreeSettings fallbackSettings) {
        if (!Files.exists(STATE_PATH)) {
            return PreviewState.defaults(fallbackSettings);
        }

        try (Reader reader = Files.newBufferedReader(STATE_PATH)) {
            SavedPreviewState saved = GSON.fromJson(reader, SavedPreviewState.class);
            if (saved == null) {
                return PreviewState.defaults(fallbackSettings);
            }

            return new PreviewState(
                saved.visible,
                saved.originLocked,
                saved.origin == null ? BlockPos.ZERO : new BlockPos(saved.origin.x, saved.origin.y, saved.origin.z),
                Math.floorMod(saved.rotation, 4),
                saved.settings == null ? fallbackSettings : saved.settings.toTreeSettings(fallbackSettings)
            );
        } catch (IOException | RuntimeException exception) {
            return PreviewState.defaults(fallbackSettings);
        }
    }

    public static void save(boolean visible, boolean originLocked, BlockPos origin, int rotation, TreeSettings settings) {
        try {
            Files.createDirectories(STATE_PATH.getParent());
            SavedPreviewState saved = SavedPreviewState.from(visible, originLocked, origin, rotation, settings);
            try (Writer writer = Files.newBufferedWriter(STATE_PATH)) {
                GSON.toJson(saved, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public record PreviewState(boolean visible, boolean originLocked, BlockPos origin, int rotation, TreeSettings settings) {
        private static PreviewState defaults(TreeSettings settings) {
            return new PreviewState(false, false, BlockPos.ZERO, 0, settings);
        }
    }

    private record SavedPreviewState(boolean visible, boolean originLocked, SavedBlockPos origin, int rotation, SavedSettings settings) {
        private static SavedPreviewState from(boolean visible, boolean originLocked, BlockPos origin, int rotation, TreeSettings settings) {
            return new SavedPreviewState(
                visible,
                originLocked,
                new SavedBlockPos(origin.getX(), origin.getY(), origin.getZ()),
                rotation,
                SavedSettings.from(settings)
            );
        }
    }

    private record SavedBlockPos(int x, int y, int z) {
    }

    private record SavedSettings(String style, long seed, int height, float trunkBend, int trunkThickness, float trunkTaper, float trunkLean, float trunkNoise, int branchCount, float branchDensity, float branchLength, float branchStart, float branchUpwardChance, float branchAngle, float branchDroop, float leafDensity, float canopySize, int crownWidth, float crownDepth, float leafPruning, float leafFluffiness, float leafVerticalSpread, int leafBlobCount, int rootCount, int rootLength, float rootFlare, boolean decaySafe) {
        private static SavedSettings from(TreeSettings settings) {
            return new SavedSettings(
                settings.style().name(),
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
                settings.decaySafe()
            );
        }

        private TreeSettings toTreeSettings(TreeSettings fallback) {
            TreeStyle parsedStyle = fallback.style();
            try {
                parsedStyle = TreeStyle.valueOf(this.style);
            } catch (IllegalArgumentException | NullPointerException ignored) {
            }

            return new TreeSettings(
                parsedStyle,
                this.height,
                this.trunkBend,
                this.trunkThickness,
                this.trunkTaper,
                this.trunkLean,
                this.trunkNoise,
                this.branchCount,
                this.branchDensity,
                this.branchLength,
                this.branchStart,
                this.branchUpwardChance,
                this.branchAngle,
                this.branchDroop,
                this.leafDensity,
                this.canopySize,
                this.crownWidth,
                this.crownDepth,
                this.leafPruning,
                this.leafFluffiness,
                this.leafVerticalSpread,
                this.leafBlobCount,
                this.rootCount,
                this.rootLength,
                this.rootFlare,
                this.decaySafe,
                this.seed,
                Blocks.OAK_WOOD.defaultBlockState(),
                Blocks.OAK_LEAVES.defaultBlockState()
            );
        }
    }
}
