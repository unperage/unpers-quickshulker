// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config.screen.items;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
//#if MC >= 1.21.10
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

import java.util.ArrayList;
import java.util.List;

public class SubItem<E> extends ConfigItem<E> {
    protected boolean expanded;
    protected int subStart = 0;
    protected List<ConfigItem<?>> configs = new ArrayList<>();

    public SubItem(Component name, boolean isExpanded) {
        super(name, null, null);
        this.expanded = isExpanded;
    }

    public SubItem(Component name) {
        this(name, false);
    }

    public boolean requiresRestart() {
        for (ConfigItem<?> item : configs) {
            if (item.requiresRestart())
                return true;
        }
        return super.requiresRestart();
    }

    /** Puts every child option back to its default. */
    public void resetAll() {
        for (ConfigItem<?> item : configs) {
            item.resetToDefault();
        }
    }

    public void save() {
        for (ConfigItem<?> item : configs)
            item.save();
        super.save();
    }

    public boolean isValueDefault() {
        for (ConfigItem<?> item : configs) {
            if (item.isValueDefault())
                return true;
        }
        return false;
    }

    public void tick() {
        for (ConfigItem<?> item : configs) {
            if (item.isHidden()) continue;
            item.tick();
        }
    }

    @Override
    //#if MC >= 1.21.10
    public void mouseClicked(MouseButtonEvent click, boolean doubled) {
        super.mouseClicked(click, doubled);
        if (!isHidden() && click.y() > subStart && click.y() < subStart + 20)
            expanded = !expanded;
    //
        if (expanded && !isHidden()) {
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                item.mouseClicked(click, doubled);
            }
        }
    }
    //
    @Override
    public void mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
        if (expanded && !isHidden()) {
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                item.mouseDragged(click, dragX, dragY);
            }
        }
    }
    //
    @Override
    public void mouseReleased(MouseButtonEvent click) {
        if (expanded && !isHidden()) {
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                item.mouseReleased(click);
            }
        }
    }
    //
    @Override
    public boolean charTyped(CharacterEvent input) {
        if (expanded && !isHidden()) {
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                if (item.charTyped(input))
                    return true;
            }
        }
        return false;
    }
    //
    @Override
    public boolean keyPressed(KeyEvent input) {
        if (expanded && !isHidden()) {
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                if (item.keyPressed(input))
                    return true;
            }
        }
        return false;
    }
    //#else
    //$$ public void mouseClicked(double mouseX, double mouseY, int button) {
    //$$     super.mouseClicked(mouseX, mouseY, button);
    //$$     if (!isHidden() && mouseY > subStart && mouseY < subStart + 20)
    //$$         expanded = !expanded;
    //$$
    //$$     if (expanded && !isHidden()) {
    //$$         for (ConfigItem<?> item : configs) {
    //$$             if (item.isHidden()) continue;
    //$$             item.mouseClicked(mouseX, mouseY, button);
    //$$         }
    //$$     }
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    //$$     if (expanded && !isHidden()) {
    //$$         for (ConfigItem<?> item : configs) {
    //$$             if (item.isHidden()) continue;
    //$$             item.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    //$$         }
    //$$     }
    //$$ }
    //$$
    //$$ @Override
    //$$ public void mouseReleased(double mouseX, double mouseY, int button) {
    //$$     if (expanded && !isHidden()) {
    //$$         for (ConfigItem<?> item : configs) {
    //$$             if (item.isHidden()) continue;
    //$$             item.mouseReleased(mouseX, mouseY, button);
    //$$         }
    //$$     }
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean charTyped(char chr, int modifiers) {
    //$$     if (expanded && !isHidden()) {
    //$$         for (ConfigItem<?> item : configs) {
    //$$             if (item.isHidden()) continue;
    //$$             if (item.charTyped(chr, modifiers))
    //$$                 return true;
    //$$         }
    //$$     }
    //$$     return false;
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //$$     if (expanded && !isHidden()) {
    //$$         for (ConfigItem<?> item : configs) {
    //$$             if (item.isHidden()) continue;
    //$$             if (item.keyPressed(keyCode, scanCode, modifiers))
    //$$                 return true;
    //$$         }
    //$$     }
    //$$     return false;
    //$$ }
    //#endif

    public int getContentSize() {
        if (expanded && !isHidden()) {
            int size = 0;
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                size += item.getSize() + 3;
            }
            return size;
        }
        return 0;
    }

    public void clearConfigItems() {
        configs.clear();
    }

    public ConfigItem<?> addConfigItem(ConfigItem<?> item) {
        this.configs.add(item);
        return item;
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        if (isHidden()) return;
        context.drawString(Minecraft.getInstance().font, expanded ? "-" : "+", x - 10, y + 5, -1, false);
        subStart = y;
        if (expanded) {
            int runningY = subStart + 23;
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                item.render(context, 30, runningY, mouseX, mouseY, delta);
                runningY += item.getSize() + 3;
            }
        }
    }

    @Override
    public void render2(GuiGraphics context, int x, int y, int mouseX, int mouseY, float delta) {
        super.render2(context, x, y, mouseX, mouseY, delta);
        if (isHidden()) return;

        if (expanded) {
            int runningY = y + 23;
            for (ConfigItem<?> item : configs) {
                if (item.isHidden()) continue;
                item.render2(context, 30, runningY, mouseX, mouseY, delta);
                runningY += item.getSize() + 3;
            }
        }
    }
}
