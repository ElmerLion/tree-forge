package com.treeforge.screen;

import com.treeforge.generation.TreePreset;
import com.treeforge.generation.TreeSettings;
import com.treeforge.preview.TreePreviewController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TreeForgeScreen extends Screen {
    private final Screen parent;

    public TreeForgeScreen(Screen parent) {
        super(Component.translatable("text.treeforge.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int leftX = 12;
        int rightX = this.width - 188;
        int y = 34;
        int sliderWidth = 176;

        addRenderableWidget(new IntSlider(leftX, y, sliderWidth, 20, 3, 32, TreePreviewController.settings().height(),
            "text.treeforge.option.height", value -> apply(TreePreviewController.settings().withHeight(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 24, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().trunkBend(),
            "text.treeforge.option.trunk_bend", value -> apply(TreePreviewController.settings().withTrunkBend(value))));
        addRenderableWidget(new IntSlider(leftX, y + 48, sliderWidth, 20, 1, 6, TreePreviewController.settings().trunkThickness(),
            "text.treeforge.option.trunk_thickness", value -> apply(TreePreviewController.settings().withTrunkThickness(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 72, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().trunkTaper(),
            "text.treeforge.option.trunk_taper", value -> apply(TreePreviewController.settings().withTrunkTaper(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 96, sliderWidth, 20, 0.0F, 5.0F, TreePreviewController.settings().trunkLean(),
            "text.treeforge.option.trunk_lean", value -> apply(TreePreviewController.settings().withTrunkLean(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 120, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().trunkNoise(),
            "text.treeforge.option.trunk_noise", value -> apply(TreePreviewController.settings().withTrunkNoise(value))));
        addRenderableWidget(new IntSlider(leftX, y + 144, sliderWidth, 20, 0, 24, TreePreviewController.settings().branchCount(),
            "text.treeforge.option.branch_count", value -> apply(TreePreviewController.settings().withBranchCount(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 168, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().branchDensity(),
            "text.treeforge.option.branches", value -> apply(TreePreviewController.settings().withBranchDensity(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 192, sliderWidth, 20, 0.25F, 2.5F, TreePreviewController.settings().branchLength(),
            "text.treeforge.option.branch_length", value -> apply(TreePreviewController.settings().withBranchLength(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 216, sliderWidth, 20, 0.05F, 0.9F, TreePreviewController.settings().branchStart(),
            "text.treeforge.option.branch_start", value -> apply(TreePreviewController.settings().withBranchStart(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 240, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().branchUpwardChance(),
            "text.treeforge.option.branch_upward", value -> apply(TreePreviewController.settings().withBranchUpwardChance(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 264, sliderWidth, 20, 10.0F, 90.0F, TreePreviewController.settings().branchAngle(),
            "text.treeforge.option.branch_angle", value -> apply(TreePreviewController.settings().withBranchAngle(value))));
        addRenderableWidget(new FloatSlider(leftX, y + 288, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().branchDroop(),
            "text.treeforge.option.branch_droop", value -> apply(TreePreviewController.settings().withBranchDroop(value))));

        addRenderableWidget(new FloatSlider(rightX, y, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().leafDensity(),
            "text.treeforge.option.leaves", value -> apply(TreePreviewController.settings().withLeafDensity(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 24, sliderWidth, 20, 0.25F, 2.5F, TreePreviewController.settings().canopySize(),
            "text.treeforge.option.leaf_cluster", value -> apply(TreePreviewController.settings().withCanopySize(value))));
        addRenderableWidget(new IntSlider(rightX, y + 48, sliderWidth, 20, 2, 40, TreePreviewController.settings().crownWidth(),
            "text.treeforge.option.crown_width", value -> apply(TreePreviewController.settings().withCrownWidth(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 72, sliderWidth, 20, 0.05F, 1.0F, TreePreviewController.settings().crownDepth(),
            "text.treeforge.option.crown_depth", value -> apply(TreePreviewController.settings().withCrownDepth(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 96, sliderWidth, 20, 0.0F, 1.0F, TreePreviewController.settings().leafPruning(),
            "text.treeforge.option.leaf_pruning", value -> apply(TreePreviewController.settings().withLeafPruning(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 120, sliderWidth, 20, 0.7F, 1.6F, TreePreviewController.settings().leafFluffiness(),
            "text.treeforge.option.leaf_fluffiness", value -> apply(TreePreviewController.settings().withLeafFluffiness(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 144, sliderWidth, 20, 0.7F, 1.7F, TreePreviewController.settings().leafVerticalSpread(),
            "text.treeforge.option.leaf_vertical_spread", value -> apply(TreePreviewController.settings().withLeafVerticalSpread(value))));
        addRenderableWidget(new FloatSlider(rightX, y + 168, sliderWidth, 20, 0.0F, 3.0F, TreePreviewController.settings().rootFlare(),
            "text.treeforge.option.root_flare", value -> apply(TreePreviewController.settings().withRootFlare(value))));

        addRenderableWidget(Button.builder(TreePreset.TINY_BUILDER_OAK.label(), button -> applyPreset(TreePreset.TINY_BUILDER_OAK))
            .bounds(rightX, y + 204, 56, 20)
            .build());
        addRenderableWidget(Button.builder(TreePreset.CLASSIC_BUILDER_OAK.label(), button -> applyPreset(TreePreset.CLASSIC_BUILDER_OAK))
            .bounds(rightX + 60, y + 204, 56, 20)
            .build());
        addRenderableWidget(Button.builder(TreePreset.LARGE_BUILDER_OAK.label(), button -> applyPreset(TreePreset.LARGE_BUILDER_OAK))
            .bounds(rightX + 120, y + 204, 56, 20)
            .build());

        addRenderableWidget(Button.builder(Component.translatable("text.treeforge.button.reroll"), button -> TreePreviewController.reroll())
            .bounds(rightX, y + 228, 86, 20)
            .build());
        addRenderableWidget(Button.builder(Component.literal("Rotate"), button -> TreePreviewController.rotate())
            .bounds(rightX + 90, y + 228, 86, 20)
            .build());
        addRenderableWidget(Button.builder(Component.translatable("text.treeforge.button.save"), button -> TreePreviewController.savePreset())
            .bounds(rightX, y + 252, 86, 20)
            .build());
        addRenderableWidget(Button.builder(Component.translatable("text.treeforge.button.place"), button -> TreePreviewController.placeInIntegratedCreativeWorld())
            .bounds(rightX + 90, y + 252, 86, 20)
            .build());
        addRenderableWidget(Button.builder(previewVisibilityLabel(), button -> {
                TreePreviewController.setVisible(!TreePreviewController.isVisible());
                button.setMessage(previewVisibilityLabel());
            })
            .bounds(rightX, y + 276, 86, 20)
            .build());
        addRenderableWidget(Button.builder(previewLockLabel(), button -> {
                TreePreviewController.setOriginLocked(!TreePreviewController.isOriginLocked());
                button.setMessage(previewLockLabel());
            })
            .bounds(rightX + 90, y + 276, 86, 20)
            .build());
        addRenderableWidget(Button.builder(Component.translatable("text.treeforge.button.done"), button -> onClose())
            .bounds(rightX, y + 300, 176, 20)
            .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(6, 8, 200, 388, 0x90000000);
        guiGraphics.fill(this.width - 194, 8, this.width - 6, 388, 0x90000000);
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.textRenderer().accept(12, 14, this.title);
        guiGraphics.textRenderer().accept(this.width - 188, 14, Component.literal("Leaves / Roots"));
        guiGraphics.textRenderer().accept(this.width - 188, 368, Component.translatable("text.treeforge.option.seed", TreePreviewController.settings().seed()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static void apply(TreeSettings settings) {
        TreePreviewController.updateSettings(settings);
    }

    private static Component previewVisibilityLabel() {
        return Component.translatable(TreePreviewController.isVisible()
            ? "text.treeforge.button.hide_preview"
            : "text.treeforge.button.show_preview");
    }

    private static Component previewLockLabel() {
        return Component.translatable(TreePreviewController.isOriginLocked()
            ? "text.treeforge.button.unlock_preview"
            : "text.treeforge.button.lock_preview");
    }

    private void applyPreset(TreePreset preset) {
        TreePreviewController.applyPreset(preset);
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TreeForgeScreen(this.parent));
        }
    }

    private interface IntValueConsumer {
        void accept(int value);
    }

    private interface FloatValueConsumer {
        void accept(float value);
    }

    private static final class IntSlider extends AbstractSliderButton {
        private final int min;
        private final int max;
        private final String translationKey;
        private final IntValueConsumer consumer;

        private IntSlider(int x, int y, int width, int height, int min, int max, int initial, String translationKey, IntValueConsumer consumer) {
            super(x, y, width, height, Component.empty(), (initial - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.translationKey = translationKey;
            this.consumer = consumer;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(this.translationKey, value()));
        }

        @Override
        protected void applyValue() {
            this.consumer.accept(value());
        }

        private int value() {
            return this.min + (int) Math.round(this.value * (this.max - this.min));
        }
    }

    private static final class FloatSlider extends AbstractSliderButton {
        private final float min;
        private final float max;
        private final String translationKey;
        private final FloatValueConsumer consumer;

        private FloatSlider(int x, int y, int width, int height, float min, float max, float initial, String translationKey, FloatValueConsumer consumer) {
            super(x, y, width, height, Component.empty(), (initial - min) / (double) (max - min));
            this.min = min;
            this.max = max;
            this.translationKey = translationKey;
            this.consumer = consumer;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(this.translationKey, String.format("%.2f", value())));
        }

        @Override
        protected void applyValue() {
            this.consumer.accept(value());
        }

        private float value() {
            return this.min + (float) this.value * (this.max - this.min);
        }
    }
}
