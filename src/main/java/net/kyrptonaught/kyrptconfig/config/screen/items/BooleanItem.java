// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config.screen.items;

import net.kyrptonaught.kyrptconfig.config.screen.NotSuckyButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
//#if MC > 1.21.1
import net.minecraft.util.ARGB;
//#endif
//#if MC >= 26.4
//$$ import net.minecraft.world.item.component.FireworkExplosion;
//#endif
//#if MC >= 1.21.10
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

public class BooleanItem extends ConfigItem<Boolean> {
    private final NotSuckyButton boolWidget;

    public BooleanItem(Component name, Boolean value, Boolean defaultValue) {
        super(name, value, defaultValue);
        this.boolWidget = new NotSuckyButton(0, 0, 100, 20, Component.literal("BoolButton"), widget -> setValue(!this.value));
        setValue(value);
        useDefaultResetBTN();
    }

    @Override
    public void setValue(Boolean value) {
        super.setValue(value);
        if (value) {
            boolWidget.setMessage(Component.translatable("key.kyrptconfig.config.true"));
            //#if MC >= 26.4
            //$$ FireworkExplosion.defaultFireworkTint(DyeColor.LIME);
            //#else
            boolWidget.setButtonColor(DyeColor.LIME.getFireworkColor());
            //#endif
        } else {
            boolWidget.setMessage(Component.translatable("key.kyrptconfig.config.false"));
            final int RED =
                    //#if MC <= 1.21.1
                    //$$ DyeColor.RED.getTextColor();
                    //#else
                    ARGB.opaque(16711680);
                    //#endif
            boolWidget.setButtonColor(RED);
        }
    }

    @Override
    //#if MC >= 1.21.10
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        boolWidget.mouseClicked(click, doubled);
    }
    //#else
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     boolWidget.mouseClicked(mouseX, mouseY, button);
    //$$ }
    //#endif

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        this.boolWidget.setY(y);
        this.boolWidget.setX(resetButton.getX() - resetButton.getWidth() - (boolWidget.getWidth() / 2) - 20);

        //#if MC >= 26.4
        //$$ boolWidget.extractRenderState(context);
        //#else
        boolWidget.render(context, mouseX, mouseY, delta);
        //#endif
    }
}