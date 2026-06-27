package com.treeforge.preview;

import com.treeforge.generation.GeneratedTree;
import com.treeforge.generation.TreeGenerator;
import com.treeforge.generation.TreePreset;
import com.treeforge.generation.TreeSettings;
import com.treeforge.storage.TreePreviewStateStorage;
import com.treeforge.storage.TreePresetStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.io.IOException;

public final class TreePreviewController {
    private static TreeGenerator generator;
    private static TreeSettings settings = TreeSettings.defaultOak();
    private static GeneratedTree tree;
    private static BlockPos origin = BlockPos.ZERO;
    private static int rotation;
    private static boolean visible;
    private static boolean originLocked;

    private TreePreviewController() {
    }

    public static void initialize(TreeGenerator treeGenerator) {
        generator = treeGenerator;
        TreePreviewStateStorage.PreviewState state = TreePreviewStateStorage.load(settings);
        visible = state.visible();
        originLocked = state.originLocked();
        origin = state.origin();
        rotation = state.rotation();
        settings = state.settings();
        regenerate(settings.seed());
    }

    public static TreeSettings settings() {
        return settings;
    }

    public static GeneratedTree tree() {
        return !visible || tree == null ? null : tree.rotated(rotation);
    }

    public static GeneratedTree currentTreeForSavingOrPlacement() {
        return tree == null ? null : tree.rotated(rotation);
    }

    public static boolean isVisible() {
        return visible;
    }

    public static void setVisible(boolean newVisible) {
        visible = newVisible;
        persistState();
        Minecraft client = Minecraft.getInstance();
        Component message = Component.literal("Tree Forge preview " + (visible ? "shown." : "hidden."))
            .withStyle(visible ? ChatFormatting.GREEN : ChatFormatting.YELLOW);
        client.execute(() -> message(client, message));
    }

    public static boolean isOriginLocked() {
        return originLocked;
    }

    public static void setOriginLocked(boolean locked) {
        Minecraft client = Minecraft.getInstance();
        if (locked) {
            origin = resolveOriginFromCrosshair(client);
        }

        originLocked = locked;
        persistState();
        Component message = Component.literal("Tree Forge preview " + (originLocked ? "locked." : "unlocked."))
            .withStyle(originLocked ? ChatFormatting.AQUA : ChatFormatting.YELLOW);
        client.execute(() -> message(client, message));
    }

    public static BlockPos origin() {
        return origin;
    }

    public static void updateSettings(TreeSettings newSettings) {
        settings = newSettings;
        regenerate(newSettings.seed());
        persistState();
    }

    public static void applyPreset(TreePreset preset) {
        updateSettings(preset.settingsWithFreshSeed());
    }

    public static void reroll() {
        updateSettings(settings.withSeed(System.nanoTime()));
    }

    public static void rotate() {
        rotation = Math.floorMod(rotation + 1, 4);
        persistState();
    }

    public static void updateOriginFromCrosshair() {
        if (originLocked) {
            return;
        }

        origin = resolveOriginFromCrosshair(Minecraft.getInstance());
    }

    private static BlockPos resolveOriginFromCrosshair(Minecraft client) {
        if (client.hitResult instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK) {
            return blockHit.getBlockPos().relative(blockHit.getDirection());
        }

        if (client.player != null) {
            return client.player.blockPosition().relative(client.player.getDirection(), 4);
        }

        return origin;
    }

    public static void savePreset() {
        Minecraft client = Minecraft.getInstance();
        try {
            String fileName = TreePresetStorage.save(currentTreeForSavingOrPlacement(), settings);
            message(client, Component.translatable("text.treeforge.message.saved", fileName).withStyle(ChatFormatting.GREEN));
        } catch (IOException exception) {
            message(client, Component.literal("Failed to save Tree Forge preset: " + exception.getMessage()).withStyle(ChatFormatting.RED));
        }
    }

    public static void placeInIntegratedCreativeWorld() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !client.player.getAbilities().instabuild || client.level == null) {
            message(client, Component.translatable("text.treeforge.message.place_creative_only").withStyle(ChatFormatting.RED));
            return;
        }

        MinecraftServer server = client.getSingleplayerServer();
        if (server == null) {
            message(client, Component.translatable("text.treeforge.message.place_creative_only").withStyle(ChatFormatting.RED));
            return;
        }

        ServerLevel level = server.getLevel(client.level.dimension());
        GeneratedTree current = currentTreeForSavingOrPlacement();
        if (level == null || current == null) {
            return;
        }

        server.execute(() -> current.blocks().forEach((relative, state) ->
            level.setBlock(origin.offset(relative), state, 3)));
        message(client, Component.translatable("text.treeforge.message.placed", current.blocks().size()).withStyle(ChatFormatting.GREEN));
    }

    private static void regenerate(long seed) {
        if (generator != null) {
            tree = generator.generate(settings, seed);
        }
    }

    public static void saveState() {
        persistState();
    }

    private static void persistState() {
        TreePreviewStateStorage.save(visible, originLocked, origin, rotation, settings);
    }

    private static void message(Minecraft client, Component message) {
        if (client.player != null) {
            client.player.sendSystemMessage(message);
        }
    }
}
