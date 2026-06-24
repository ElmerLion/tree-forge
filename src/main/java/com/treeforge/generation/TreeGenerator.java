package com.treeforge.generation;

public interface TreeGenerator {
    GeneratedTree generate(TreeSettings settings, long seed);
}
