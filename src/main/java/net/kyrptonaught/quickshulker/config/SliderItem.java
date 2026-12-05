/*
 * MIT License
 *
 * Copyright (c) 2019 kyrptonaught
 * Copyright (c) 2024 Haocen2004
 * Copyright (c) 2025 MoRanpcy
 * Copyright (c) 2025 EnderPhantomWing
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

/**
 * An integer slider: the value is picked by pressing or dragging anywhere on the bar, and every change is written out
 * immediately, the same way the boolean and keybind rows behave.
 * <p>
 * The bar sits right aligned on the item's own row, just left of the reset button, so it lines up with the other
 * values in the list. The framework only forwards clicks by itself, which is why {@code ConfigItem} also carries the
 * drag and release hooks and the section/screen pass them down.
 */
public class SliderItem extends ConfigItem<Integer> {
    private static final int BAR_WIDTH = 120;
    private static final int BAR_HEIGHT = 20;

    private final int min;
    private final int max;
    private final String unit;

    private int barX;
    private int barY;
    private int barWidth = BAR_WIDTH;
    private boolean dragging;

    public SliderItem(Component name, Integer value, Integer defaultValue, int min, int max, String unit) {
        super(name, value, defaultValue);
        this.min = min;
        this.max = max;
        this.unit = unit;
        setValue(value);
        useDefaultResetBTN();
    }

    @Override
    public void setValue(Integer value) {
        int clamped = Mth.clamp(value == null ? this.min : value, this.min, this.max);
        super.setValue(clamped);
    }

    public int min() {
        return this.min;
    }

    public int max() {
        return this.max;
    }

    /** Turns a mouse X inside the bar into the value that position represents. */
    private void setFromMouse(double mouseX) {
        double fraction = (mouseX - (this.barX + 1)) / (double) Math.max(1, this.barWidth - 2);
        fraction = Mth.clamp(fraction, 0.0, 1.0);
        int next = (int) Math.round(this.min + fraction * (this.max - this.min));
        if (!this.value.equals(next)) setValue(next);
    }

    private boolean overBar(double mouseX, double mouseY) {
        return mouseX >= this.barX && mouseX < this.barX + this.barWidth
                && mouseY >= this.barY && mouseY < this.barY + BAR_HEIGHT;
    }

    @Override
    //#if MC >= 1.21.10
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        if (overBar(click.x(), click.y())) {
            this.dragging = true;
            setFromMouse(click.x());
        } else {
            this.dragging = false;
        }
    }
    //
    @Override
    public void mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
        super.mouseDragged(click, dragX, dragY);
        if (this.dragging) setFromMouse(click.x());
    }
    //
    @Override
    public void mouseReleased(MouseButtonEvent click) {
        super.mouseReleased(click);
        this.dragging = false;
    }
    //#else
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     if (overBar(mouseX, mouseY)) {
    //$$         this.dragging = true;
    //$$         setFromMouse(mouseX);
    //$$     } else {
    //$$         this.dragging = false;
    //$$     }
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    //$$     super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    //$$     if (this.dragging) setFromMouse(mouseX);
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseReleased(double mouseX, double mouseY, int button) {
    //$$     super.mouseReleased(mouseX, mouseY, button);
    //$$     this.dragging = false;
    //$$ }
    //#endif

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        if (isHidden()) return;

        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int rightEdge = this.resetButton != null
                ? this.resetButton.getX() - 8
                : screenWidth - 20;
        this.barWidth = BAR_WIDTH;
        this.barX = rightEdge - this.barWidth;
        this.barY = y;

        // track, then the filled part, then a 2px white handle
        context.fill(this.barX, this.barY, this.barX + this.barWidth, this.barY + BAR_HEIGHT, 0xFF000000);
        context.fill(this.barX + 1, this.barY + 1, this.barX + this.barWidth - 1, this.barY + BAR_HEIGHT - 1, 0xFF2B2B2B);

        double fraction = (this.max == this.min) ? 0.0
                : (this.value - this.min) / (double) (this.max - this.min);
        int filled = (int) Math.round((this.barWidth - 2) * fraction);
        context.fill(this.barX + 1, this.barY + 1, this.barX + 1 + filled, this.barY + BAR_HEIGHT - 1, 0xFF3F7A3F);

        int handleX = this.barX + 1 + filled;
        context.fill(handleX - 1, this.barY, handleX + 1, this.barY + BAR_HEIGHT, 0xFFFFFFFF);

        Component label = Component.literal(this.value + " " + this.unit);
        int labelWidth = Minecraft.getInstance().font.width(label);
        context.drawString(Minecraft.getInstance().font, label,
                this.barX + (this.barWidth - labelWidth) / 2, this.barY + 6, 0xFFFFFFFF, true);
    }
}
