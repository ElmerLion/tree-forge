package com.treeforge;

import com.mojang.brigadier.Command;
import com.treeforge.generation.OakTreeGenerator;
import com.treeforge.preview.TreePreviewController;
import com.treeforge.preview.TreePreviewRenderer;
import com.treeforge.screen.TreeForgeScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TreeForgeClient implements ClientModInitializer {
    public static final String MOD_ID = "treeforge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        TreePreviewController.initialize(new OakTreeGenerator());
        registerCommand();
        registerKeys();
        LOGGER.info("Tree Forge loaded.");
    }

    private static void registerCommand() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("treeforge")
                .executes(context -> {
                    openEditor();
                    return Command.SINGLE_SUCCESS;
                })
                .then(ClientCommands.literal("show").executes(context -> {
                    TreePreviewController.setVisible(true);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(ClientCommands.literal("hide").executes(context -> {
                    TreePreviewController.setVisible(false);
                    return Command.SINGLE_SUCCESS;
                }))));
    }

    private static void openEditor() {
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> client.setScreen(new TreeForgeScreen(null)));
    }

    private static void registerKeys() {
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.treeforge.open",
            GLFW.GLFW_KEY_G,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "treeforge"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                openEditor();
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TreePreviewController.saveState());
        LevelRenderEvents.COLLECT_SUBMITS.register(TreePreviewRenderer::render);
    }
}
