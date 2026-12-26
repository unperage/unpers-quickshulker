// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config.screen;

import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.SubItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
//#if MC >= 1.21.10
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#else
//#endif

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConfigSection extends Screen {

    public List<ConfigItem<?>> configs = new CopyOnWriteArrayList<>();
    public NotSuckyButton sectionSelectionBTN;
    Component title;
    int selectionIndex = 0;
    int scrollOffset = 0;

    public ConfigSection(ConfigScreen configScreen, Component title) {
        super(title);
        this.title = title;
        this.sectionSelectionBTN = new NotSuckyButton(0, 32, 10, 20, title, widget -> configScreen.setSelectedSection(selectionIndex));
        configScreen.addConfigSection(this);
    }

    /** Puts every option of this section back to its default; groups recurse into their children. */
    public void resetAll() {
        for (ConfigItem<?> item : configs) {
            if (item instanceof SubItem<?> sub) sub.resetAll();
            else item.resetToDefault();
        }
    }

    public void save() {
        for (ConfigItem<?> configItem : configs) {
            configItem.save();
        }
    }

    public int getTotalSectionSize() {
        int size = configs.size() * 3 + 5;
        for (ConfigItem<?> configItem : configs) {
            size += configItem.getSize();
        }
        return size;
    }

    public ConfigItem<?> addConfigItem(ConfigItem<?> item) {
        this.configs.add(item);
        return item;
    }

    public ConfigItem<?> insertConfigItem(ConfigItem<?> item, int slot) {
        this.configs.add(slot, item);
        return item;
    }

    public ConfigItem<?> removeConfigItem(int slot) {
        return this.configs.remove(slot);
    }

    @Override
    public void tick() {
        super.tick();
        for (ConfigItem<?> configItem : configs) {
            configItem.tick();
        }
    }

    @Override
    //#if MC >= 1.21.10
    public boolean keyPressed(@NotNull KeyEvent input) {
        for (ConfigItem<?> configItem : configs) {
            if (configItem.keyPressed(input))
                return true;
        }
        return false;
    }
    //
    @Override
    public boolean charTyped(@NotNull CharacterEvent input) {
        for (ConfigItem<?> configItem : configs) {
            if (configItem.charTyped(input))
                return true;
        }
        return false;
    }
    //
    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent click, boolean doubled) {
        for (ConfigItem<?> configItem : configs) {
            configItem.mouseClicked(click, doubled);
        }
        mouseScrolled(click.x(), click.y(), 0,0); // update scroll if option changes screen size
        return false;
    }
    //
    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent click, double dragX, double dragY) {
        for (ConfigItem<?> configItem : configs) {
            configItem.mouseDragged(click, dragX, dragY);
        }
        return false;
    }
    //
    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent click) {
        for (ConfigItem<?> configItem : configs) {
            configItem.mouseReleased(click);
        }
        return false;
    }
    //#else
    //$$ public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //$$     for (ConfigItem<?> configItem : configs) {
    //$$         if (configItem.keyPressed(keyCode, scanCode, modifiers))
    //$$             return true;
    //$$     }
    //$$     return false;
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean charTyped(char chr, int modifiers) {
    //$$     for (ConfigItem<?> configItem : configs) {
    //$$         if (configItem.charTyped(chr, modifiers))
    //$$             return true;
    //$$     }
    //$$     return false;
    //$$ }
    //$$
    //$$ public boolean mouseClicked(double mouseX, double mouseY, int button) {
    //$$     for (ConfigItem<?> configItem : configs) {
    //$$         configItem.mouseClicked(mouseX, mouseY, button);
    //$$     }
    //$$     mouseScrolled(mouseX, mouseY, 0, 0); // update scroll if option changes screen size
    //$$     return false;
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    //$$     for (ConfigItem<?> configItem : configs) {
    //$$         configItem.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    //$$     }
    //$$     return false;
    //$$ }
    //$$
    //$$ @Override
    //$$ public boolean mouseReleased(double mouseX, double mouseY, int button) {
    //$$     for (ConfigItem<?> configItem : configs) {
    //$$         configItem.mouseReleased(mouseX, mouseY, button);
    //$$     }
    //$$     return false;
    //$$ }
    //#endif

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.clamp(scrollOffset + (int) (verticalAmount * 15), -calculateSectionHeight(), 0);
        return true;
    }

    public int calculateSectionHeight() {
        int visibleHeight = this.height;
        int sectionSize = getTotalSectionSize();
        if (sectionSize <= visibleHeight) return 0;
        return sectionSize - visibleHeight;
    }

    public void render(GuiGraphics context, int startY, int mouseX, int mouseY, float delta) {
        //#if MC >= 26.4
        //$$ super.extractRenderState(context);
        //#else
        super.render(context, mouseX, mouseY, delta);
        //#endif
        int runningY = scrollOffset + startY + 5;
        for (ConfigItem<?> configItem : configs) {
            // if (runningY + configItem.getSize() > 55 && runningY < 55 + height)
            configItem.render(context, 20, runningY, mouseX, mouseY, delta);
            runningY += configItem.getSize() + 3;
        }

    }

    public void render2(GuiGraphics context, int startY, int mouseX, int mouseY, float delta) {
        int runningY = scrollOffset + startY + 5;
        for (ConfigItem<?> configItem : configs) {
            configItem.render2(context, 20, runningY, mouseX, mouseY, delta);
            runningY += configItem.getSize() + 3;
        }
    }

    @Override
    //#if MC >= 26.4
    //$$ public void extractBackground(@NotNull GuiGraphicsExtractor context) {
    //#else
    public void renderBackground(@NotNull GuiGraphics context, int mouseX, int mouseY, float delta) {
    //#endif
    }
}
