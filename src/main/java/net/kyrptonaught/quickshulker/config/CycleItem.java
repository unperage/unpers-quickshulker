// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.NotSuckyButton;
import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

import java.util.List;
import java.util.Map;

/**
 * A button cycling through a fixed list of string values; each click advances to the next one (wrapping around).
 * The label shown is the current value's translation, so all choices stay in one control.
 */
public class CycleItem extends ConfigItem<String> {
    private final NotSuckyButton widget;
    private final List<String> values;
    private final Map<String, Component> labels;

    public CycleItem(Component name, String value, String defaultValue, List<String> values, Map<String, Component> labels) {
        super(name, value, defaultValue);
        this.values = values;
        this.labels = labels;
        this.widget = new NotSuckyButton(0, 0, 100, 20, Component.literal("Mode"), w -> {
            int i = values.indexOf(this.value);
            setValue(values.get((i + 1) % values.size()));
        });
        setValue(value);
        useDefaultResetBTN();
    }

    @Override
    public void setValue(String value) {
        super.setValue(value);
        widget.setButtonColor(DyeColor.WHITE.getFireworkColor());
        widget.setMessage(labels.getOrDefault(this.value, Component.literal(String.valueOf(this.value))));
    }

    @Override
    //#if MC >= 1.21.10
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        widget.mouseClicked(click, doubled);
    }
    //#else
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     widget.mouseClicked(mouseX, mouseY, button);
    //$$ }
    //#endif

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        this.widget.setY(y);
        this.widget.setX(resetButton.getX() - resetButton.getWidth() - (widget.getWidth() / 2) - 20);
        widget.render(context, mouseX, mouseY, delta);
    }
}
