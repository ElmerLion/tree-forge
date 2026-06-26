package com.treeforge.generation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

public enum TreePreset {
    TINY_BUILDER_OAK(
        "text.treeforge.preset.tiny_builder_oak",
        new TreeSettings(
            TreeStyle.OAK,
            6,
            0.24F,
            1,
            0.72F,
            0.15F,
            0.12F,
            3,
            0.58F,
            0.70F,
            0.42F,
            0.58F,
            38.0F,
            0.04F,
            0.86F,
            0.88F,
            5,
            0.62F,
            0.22F,
            0.95F,
            0.92F,
            4,
            2,
            1,
            0.25F,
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
            0.68F,
            0.25F,
            0.16F,
            7,
            0.66F,
            1.05F,
            0.34F,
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
            7,
            4,
            3,
            0.65F,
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
            13,
            0.72F,
            1.22F,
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
            11,
            6,
            5,
            1.05F,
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
