package com.treeforge.generation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GeneratedTree {
    private final Map<BlockPos, BlockState> blocks;
    private final TreeMetadata metadata;

    public GeneratedTree(Map<BlockPos, BlockState> blocks, TreeMetadata metadata) {
        this.blocks = Collections.unmodifiableMap(new LinkedHashMap<>(blocks));
        this.metadata = metadata;
    }

    public Map<BlockPos, BlockState> blocks() {
        return this.blocks;
    }

    public TreeMetadata metadata() {
        return this.metadata;
    }

    public int logCount() {
        return this.metadata.logCount();
    }

    public int leafCount() {
        return this.metadata.leafCount();
    }

    public GeneratedTree rotated(int quarterTurns) {
        int turns = Math.floorMod(quarterTurns, 4);
        if (turns == 0) {
            return this;
        }

        Map<BlockPos, BlockState> rotated = new LinkedHashMap<>();
        for (Map.Entry<BlockPos, BlockState> entry : this.blocks.entrySet()) {
            rotated.put(rotate(entry.getKey(), turns), entry.getValue());
        }
        return new GeneratedTree(rotated, this.metadata);
    }

    private static BlockPos rotate(BlockPos pos, int turns) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        return switch (turns) {
            case 1 -> new BlockPos(-z, y, x);
            case 2 -> new BlockPos(-x, y, -z);
            case 3 -> new BlockPos(z, y, -x);
            default -> pos;
        };
    }
}
