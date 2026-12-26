// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.NotSuckyButton;
import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
//#if MC >= 26.4
//$$ import net.minecraft.world.item.component.FireworkExplosion;
//#endif
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

/**
 * A two-state button whose label is a word instead of true/false.
 * <p>
 * Used for "execution mode": the value is shown as Hold or Toggle, and a click flips it - same interaction as
 * {@code BooleanItem}, only the wording differs.
 */
public class ModeItem extends ConfigItem<Boolean> {
    private final Component holdLabel;
    private final Component toggleLabel;
    private final NotSuckyButton widget;

    public ModeItem(Component name, Boolean value, Boolean defaultValue, Component holdLabel, Component toggleLabel) {
        super(name, value, defaultValue);
        this.holdLabel = holdLabel;
        this.toggleLabel = toggleLabel;
        this.widget = new NotSuckyButton(0, 0, 100, 20, Component.literal("Mode"), w -> setValue(!this.value));
        setValue(value);
        useDefaultResetBTN();
    }

    @Override
    public void setValue(Boolean value) {
        super.setValue(value);
        // Both states render in plain white: the label already says Hold or Toggle, so tinting the button only made
        // the two states look like different kinds of control.
        //#if MC >= 26.4
        //$$ widget.setButtonColor(FireworkExplosion.defaultFireworkTint(DyeColor.WHITE));
        //#else
        widget.setButtonColor(DyeColor.WHITE.getFireworkColor());
        //#endif
        widget.setMessage(value ? toggleLabel : holdLabel);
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
        //#if MC >= 26.4
        //$$ widget.extractRenderState(context);
        //#else
        widget.render(context, mouseX, mouseY, delta);
        //#endif
    }
}
