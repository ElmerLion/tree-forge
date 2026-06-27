package com.treeforge.generation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

public enum TreePreset {
    TINY_BUILDER_OAK(
        "text.treeforge.preset.tiny_builder_oak",
        new TreeSettings(
            TreeStyle.OAK,
            6,
            0.18F,
            1,
            0.64F,
            0.10F,
            0.08F,
            4,
            0.66F,
            0.78F,
            0.45F,
            0.55F,
            36.0F,
            0.02F,
            0.88F,
            0.82F,
            5,
            0.54F,
            0.18F,
            1.02F,
            0.90F,
            3,
            2,
            1,
            0.40F,
            true,
            System.nanoTime(),
            Blocks.OAK_WOOD.defaultBlockState(),
            Blocks.OAK_LEAVES.defaultBlockState()
        )
    ),
    CLASSIC_BUILDER_OAK(
        "text.treeforge.preset.classic_builder_oak",
        new TreeSettings(
            TreeStyle.OAK,
            11,
            0.34F,
            2,
            0.70F,
            0.25F,
            0.16F,
            8,
            0.72F,
            1.08F,
            0.36F,
            0.52F,
            45.0F,
            0.08F,
            0.84F,
            1.05F,
            11,
            0.58F,
            0.26F,
            1.08F,
            1.04F,
            6,
            4,
            3,
            1.05F,
            true,
            System.nanoTime(),
            Blocks.OAK_WOOD.defaultBlockState(),
            Blocks.OAK_LEAVES.defaultBlockState()
        )
    ),
    LARGE_BUILDER_OAK(
        "text.treeforge.preset.large_builder_oak",
        new TreeSettings(
            TreeStyle.OAK,
            19,
            0.42F,
            4,
            0.82F,
            0.55F,
            0.22F,
            12,
            0.72F,
            1.18F,
            0.28F,
            0.46F,
            50.0F,
            0.10F,
            0.82F,
            1.12F,
            18,
            0.54F,
            0.32F,
            1.16F,
            1.10F,
            8,
            6,
            5,
            2.20F,
            true,
            System.nanoTime(),
            Blocks.OAK_WOOD.defaultBlockState(),
            Blocks.OAK_LEAVES.defaultBlockState()
        )
    );

    private final String translationKey;
    private final TreeSettings settings;

    TreePreset(String translationKey, TreeSettings settings) {
        this.translationKey = translationKey;
        this.settings = settings;
    }

    public Component label() {
        return Component.translatable(this.translationKey);
    }

    public TreeSettings settingsWithFreshSeed() {
        return this.settings.withSeed(System.nanoTime());
    }
}
