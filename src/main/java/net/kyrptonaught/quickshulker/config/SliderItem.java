// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

/**
 * An integer slider built on the vanilla {@link AbstractSliderButton}: dragging, the handle, the tooltip and the
 * keyboard behaviour all come from the game instead of being drawn here.
 * <p>
 * The widget is not added to the screen's child list - config rows are laid out by hand - so the item positions it on
 * every frame and forwards the three mouse events to it. Its value is kept in sync both ways: dragging calls
 * {@link #setValue} (which fires the live-save hook), and anything else changing the value calls {@code syncItem}.
 */
public class SliderItem extends ConfigItem<Integer> {

    private static final int BAR_WIDTH = 120;
    private static final int BAR_HEIGHT = 20;

    private final int min;
    private final int max;
    private final String unit;
    private final VanillaSlider slider;

    /**
     * True between a press on the bar and the matching release. Release events are otherwise broadcast to every row
     * in the list, and {@code AbstractSliderButton#onRelease} always plays the button click sound - which is why
     * clicking anything else (a section tab, another switch) used to produce a second click sound.
     */
    private boolean dragging;

    public SliderItem(Component name, Integer value, Integer defaultValue, int min, int max, String unit) {
        super(name, value, defaultValue);
        this.min = min;
        this.max = max;
        this.unit = unit;
        this.slider = new VanillaSlider(0, 0, BAR_WIDTH, BAR_HEIGHT, Component.empty(),
                toSlider(Math.clamp(value == null ? min : value, min, max)));
        this.slider.refreshMessage();
        useDefaultResetBTN();
    }

    public int min() {
        return this.min;
    }

    public int max() {
        return this.max;
    }

    private double toSlider(int itemValue) {
        return this.max == this.min ? 0.0 : (itemValue - this.min) / (double) (this.max - this.min);
    }

    private int fromSlider(double sliderValue) {
        return Math.clamp((int) Math.round(this.min + sliderValue * (this.max - this.min)), this.min, this.max);
    }

    @Override
    public void setValue(Integer value) {
        int clamped = Math.clamp(value == null ? this.min : value, this.min, this.max);

        super.setValue(clamped);
        if (this.slider != null) this.slider.syncItem(clamped);
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        if (isHidden()) return;

        // Right aligned in front of the reset button, on the item's own row.
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int rightEdge = this.resetButton != null ? this.resetButton.getX() - 8 : screenWidth - 20;
        this.slider.setX(rightEdge - BAR_WIDTH);
        this.slider.setY(y);
        this.slider.active = true;
        this.slider.visible = true;

        //#if MC >= 26.4
        //$$ this.slider.extractRenderState(context);
        //#elseif MC >= 26.1
        //$$ this.slider.extractRenderState(context, mouseX, mouseY, delta);
        //#else
        this.slider.render(context, mouseX, mouseY, delta);
        //#endif
    }

    private boolean overBar(double mouseX, double mouseY) {
        return mouseX >= this.slider.getX() && mouseX < this.slider.getX() + this.slider.getWidth()
                && mouseY >= this.slider.getY() && mouseY < this.slider.getY() + this.slider.getHeight();
    }

    @Override
    //#if MC >= 1.21.10
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        if (isHidden()) {
            this.dragging = false;
            return;
        }
        this.dragging = overBar(click.x(), click.y());
        if (this.dragging) this.slider.mouseClicked(click, doubled);
    }
    //
    @Override
    public void mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
        super.mouseDragged(click, dragX, dragY);
        if (!this.dragging || isHidden()) return;
        this.slider.mouseDragged(click, dragX, dragY);
    }
    //
    @Override
    public void mouseReleased(MouseButtonEvent click) {
        super.mouseReleased(click);
        if (!this.dragging) return;
        this.dragging = false;
        this.slider.mouseReleased(click);
    }
    //#else
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     if (isHidden()) {
    //$$         this.dragging = false;
    //$$         return;
    //$$     }
    //$$     this.dragging = overBar(mouseX, mouseY);
    //$$     if (this.dragging) this.slider.mouseClicked(mouseX, mouseY, button);
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    //$$     super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    //$$     if (!this.dragging || isHidden()) return;
    //$$     this.slider.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseReleased(double mouseX, double mouseY, int button) {
    //$$     super.mouseReleased(mouseX, mouseY, button);
    //$$     if (!this.dragging) return;
    //$$     this.dragging = false;
    //$$     this.slider.mouseReleased(mouseX, mouseY, button);
    //$$ }
    //#endif

    /** The vanilla widget, narrowed to "one integer between min and max". */
    private final class VanillaSlider extends AbstractSliderButton {

        VanillaSlider(int x, int y, int width, int height, Component message, double value) {
            super(x, y, width, height, message, value);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(SliderItem.this.value + " " + SliderItem.this.unit));
        }

        /** Dragging moves the value; every integer step goes through the live-save hook. */
        @Override
        protected void applyValue() {
            int next = fromSlider(this.value);

            // Must be qualified: inside this class setValue(int) would widen to AbstractSliderButton.setValue(double)
            // and call applyValue() again, which is an endless loop that never reaches the config value.
            if (next != SliderItem.this.value) SliderItem.this.setValue(next);
        }

        /** Someone else changed the value (reset button, config reload): move the handle without recursing. */
        void syncItem(int itemValue) {
            double target = toSlider(itemValue);
            if (Math.abs(this.value - target) > 1e-9) {
                this.value = target;
            }
            refreshMessage();
        }

        void refreshMessage() {
            updateMessage();
        }
    }
}
