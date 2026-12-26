// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
//#if MC >= 1.21.10
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

/**
 * A one-line text input row. Click on the row to start editing (the current text is loaded into the buffer), type to
 * change it, Enter or a click elsewhere commits the new value (which fires the item's value-updated hook), Escape
 * cancels. While editing every key goes to the buffer so screen shortcuts cannot fire by accident.
 */
public class TextItem extends ConfigItem<String> {
    private boolean editing = false;
    private String buffer = "";
    private int ax = 0;
    private int ay = 0;

    public TextItem(Component name, String value, String defaultValue) {
        super(name, value == null ? "" : value, defaultValue == null ? "" : defaultValue);
        useDefaultResetBTN();
    }

    @Override
    public void setValue(String value) {
        super.setValue(value == null ? "" : value);
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        if (isHidden()) return;
        ax = x;
        ay = y;
        Minecraft mc = Minecraft.getInstance();
        String shown = editing ? buffer + "_" : (this.value == null ? "" : this.value);
        int tx = Math.min(x + 100, x + mc.font.width(getTitleText()) + 12);
        context.drawString(mc.font, Component.literal(shown), tx, y + 6, editing ? 0xFFFF55 : 0xFFFFFF, true);
    }

    //#if MC >= 1.21.10
    @Override
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        if (isHidden()) return;
        boolean inside = click.x() >= ax - 10 && click.x() <= ax + 260 && click.y() >= ay && click.y() < ay + 20;
        if (inside) {
            if (!editing) {
                editing = true;
                buffer = this.value == null ? "" : this.value;
            }
        } else if (editing) {
            submit();
        }
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (!editing) return false;
        //#if MC >= 26.1
        //$$ String typed = input.codepointAsString();
        //#else
        String typed = new String(Character.toChars(input.codepoint()));
        //#endif
        if (typed != null && !typed.isEmpty() && typed.charAt(0) >= 32) buffer += typed;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (!editing) return false;
        int key = input.input();
        if (key == InputConstants.KEY_RETURN) {
            submit();
        } else if (key == InputConstants.KEY_ESCAPE) {
            editing = false;
            buffer = "";
        } else if (key == InputConstants.KEY_BACKSPACE) {
            if (!buffer.isEmpty()) buffer = buffer.substring(0, buffer.length() - 1);
        }
        return true;
    }
    //#else
    //$$ @Override
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     if (isHidden()) return;
    //$$     boolean inside = mouseX >= ax - 10 && mouseX <= ax + 260 && mouseY >= ay && mouseY < ay + 20;
    //$$     if (inside) {
    //$$         if (!editing) {
    //$$             editing = true;
    //$$             buffer = this.value == null ? "" : this.value;
    //$$         }
    //$$     } else if (editing) {
    //$$         submit();
    //$$     }
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean charTyped(char chr, int modifiers) {
    //$$     if (!editing) return false;
    //$$     if (chr >= 32) buffer += chr;
    //$$     return true;
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //$$     if (!editing) return false;
    //$$     if (keyCode == InputConstants.KEY_RETURN) {
    //$$         submit();
    //$$     } else if (keyCode == InputConstants.KEY_ESCAPE) {
    //$$         editing = false;
    //$$         buffer = "";
    //$$     } else if (keyCode == InputConstants.KEY_BACKSPACE) {
    //$$         if (!buffer.isEmpty()) buffer = buffer.substring(0, buffer.length() - 1);
    //$$     }
    //$$     return true;
    //$$ }
    //#endif

    private void submit() {
        editing = false;
        String next = buffer.trim();
        buffer = "";
        if (!next.equals(this.value == null ? "" : this.value)) setValue(next);
    }
}
