package com.treeforge.generation;

import net.minecraft.world.level.block.state.BlockState;

public record TreeSettings(
    TreeStyle style,
    int height,
    float trunkBend,
    int trunkThickness,
    float trunkTaper,
    float trunkLean,
    float trunkNoise,
    int branchCount,
    float branchDensity,
    float branchLength,
    float branchStart,
    float branchUpwardChance,
    float branchAngle,
    float branchDroop,
    float leafDensity,
    float canopySize,
    int crownWidth,
    float crownDepth,
    float leafPruning,
    float leafFluffiness,
    float leafVerticalSpread,
    int leafBlobCount,
    int rootCount,
    int rootLength,
    float rootFlare,
    boolean decaySafe,
    long seed,
    BlockState logBlock,
    BlockState leafBlock
) {
    public static TreeSettings defaultOak() {
        return TreePreset.CLASSIC_BUILDER_OAK.settingsWithFreshSeed();
    }

    public TreeSettings withHeight(int height) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withTrunkBend(float trunkBend) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withTrunkThickness(int trunkThickness) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withTrunkTaper(float trunkTaper) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withTrunkLean(float trunkLean) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withTrunkNoise(float trunkNoise) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchCount(int branchCount) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchDensity(float branchDensity) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchLength(float branchLength) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchStart(float branchStart) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchUpwardChance(float branchUpwardChance) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchAngle(float branchAngle) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withBranchDroop(float branchDroop) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withLeafDensity(float leafDensity) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withCanopySize(float canopySize) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withCrownWidth(int crownWidth) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withCrownDepth(float crownDepth) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withLeafPruning(float leafPruning) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withLeafFluffiness(float leafFluffiness) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withLeafVerticalSpread(float leafVerticalSpread) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withLeafBlobCount(int leafBlobCount) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withRootCount(int rootCount) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withRootLength(int rootLength) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withRootFlare(float rootFlare) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    public TreeSettings withSeed(long seed) {
        return copy(height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, seed);
    }

    private TreeSettings copy(int height, float trunkBend, int trunkThickness, float trunkTaper, float trunkLean, float trunkNoise, int branchCount, float branchDensity, float branchLength, float branchStart, float branchUpwardChance, float branchAngle, float branchDroop, float leafDensity, float canopySize, int crownWidth, float crownDepth, float leafPruning, float leafFluffiness, float leafVerticalSpread, int leafBlobCount, int rootCount, int rootLength, float rootFlare, long seed) {
        return new TreeSettings(style, height, trunkBend, trunkThickness, trunkTaper, trunkLean, trunkNoise, branchCount, branchDensity, branchLength, branchStart, branchUpwardChance, branchAngle, branchDroop, leafDensity, canopySize, crownWidth, crownDepth, leafPruning, leafFluffiness, leafVerticalSpread, leafBlobCount, rootCount, rootLength, rootFlare, decaySafe, seed, logBlock, leafBlock);
    }
}
