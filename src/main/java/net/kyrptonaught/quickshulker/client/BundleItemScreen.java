// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.kyrptonaught.quickshulker.bundle.BundleItemMenu;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//$$ import net.minecraft.client.input.MouseButtonEvent;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.util.Mth;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$
//$$ /**
//$$  * 收纳袋界面（移植自上游 MoRanpcy/quickshulker 的 26.3 版本）：176×202，8 列 × 5 可见行 + 右侧滚动条，
//$$  * 背景复用原版 generic_54 与创造物品栏滚动条贴图。
//$$  */
//$$ @Environment(EnvType.CLIENT)
//$$ public class BundleItemScreen extends AbstractContainerScreen<BundleItemMenu> {
//$$     private static final Identifier SCROLLER_TEXTURE = Identifier.withDefaultNamespace("container/creative_inventory/scroller");
//$$     private static final Identifier CONTAINER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
//$$     private static final Identifier SCROLLBAR_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/creative_inventory/tab_items.png");
//$$     private static final int SCROLLBAR_WIDTH = 12;
//$$     private static final int SCROLLBAR_HEIGHT = 15;
//$$     private static final int ROWS_COUNT = 5;
//$$     private static final int COLUMNS_COUNT = 8;
//$$     private float scrollPosition;
//$$     private boolean scrolling;
//$$
//$$     public BundleItemScreen(BundleItemMenu handler, Inventory inventory, Component title) {
//$$         super(handler, inventory, title, 176, 202);
//$$         this.scrollPosition = 0.0f;
//$$         this.scrolling = false;
//$$         this.inventoryLabelY = this.imageHeight - 94;
//$$     }
//$$
//$$     @Override
//#if MC >= 26.4
//$$     public void extractRenderState(GuiGraphicsExtractor graphics) {
//$$         super.extractRenderState(graphics);
//$$     }
//$$
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics) {
//$$         super.extractBackground(graphics);
//#else
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//$$         this.extractTooltip(graphics, mouseX, mouseY);
//$$     }
//$$
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//#endif
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, ROWS_COUNT * 18 + 17, 256, 256);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos + ROWS_COUNT * 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
//$$         this.drawScrollbarBackground(graphics);
//$$         int i = this.leftPos + 156;
//$$         int j = this.topPos + 18;
//$$         int k = j + 88;
//$$         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_TEXTURE, i, j + (int) ((k - j - SCROLLBAR_HEIGHT) * this.scrollPosition), SCROLLBAR_WIDTH, SCROLLBAR_HEIGHT);
//$$     }
//$$
//$$     public void drawScrollbarBackground(GuiGraphicsExtractor graphics) {
//$$         int i = this.leftPos + 8 + COLUMNS_COUNT * 18 - 1;
//$$         int j = this.topPos + 18 - 1;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, i, j, 170, 17, 18, 72, 256, 256);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, i, j + 72, 170, 111, 18, 18, 256, 256);
//$$     }
//$$
//$$     @Override
//$$     public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
//$$         if (click.button() == 0) {
//$$             if (this.isClickInScrollbar(click.x(), click.y())) {
//$$                 return this.scrolling = true;
//$$             }
//$$         }
//$$         return super.mouseClicked(click, doubled);
//$$     }
//$$
//$$     protected boolean isClickInScrollbar(double mouseX, double mouseY) {
//$$         int k = this.leftPos + 156;
//$$         int l = this.topPos + 18;
//$$         int m = k + 12;
//$$         int n = l + 88;
//$$         return mouseX >= k && mouseY >= l && mouseX < m && mouseY < n;
//$$     }
//$$
//$$     @Override
//$$     public boolean mouseReleased(MouseButtonEvent click) {
//$$         if (click.button() == 0) {
//$$             this.scrolling = false;
//$$         }
//$$         return super.mouseReleased(click);
//$$     }
//$$
//$$     @Override
//$$     public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
//$$         this.scrollPosition = this.menu.getScrollPosition(this.scrollPosition, verticalAmount);
//$$         this.menu.scrollItems(this.scrollPosition);
//$$         return true;
//$$     }
//$$
//$$     @Override
//$$     public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
//$$         if (this.scrolling) {
//$$             int i = this.topPos + 18;
//$$             int j = i + 88;
//$$             this.scrollPosition = ((float) click.y() - i - 7.5F) / (j - i - 15.0F);
//$$             this.scrollPosition = Math.clamp(this.scrollPosition, 0.0F, 1.0F);
//$$             this.menu.scrollItems(this.scrollPosition);
//$$             return true;
//$$         }
//$$         return super.mouseDragged(click, offsetX, offsetY);
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 收纳袋界面（26.1/26.2 用 GuiGraphicsExtractor，1.21.11 用 GuiGraphics）
package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.bundle.BundleItemMenu;
//#if MC >= 26.1
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

@Environment(EnvType.CLIENT)
public class BundleItemScreen extends AbstractContainerScreen<BundleItemMenu> {
    private static final Identifier SCROLLER_TEXTURE = Identifier.withDefaultNamespace("container/creative_inventory/scroller");
    private static final Identifier CONTAINER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final Identifier SCROLLBAR_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/creative_inventory/tab_items.png");
    private static final int SCROLLBAR_WIDTH = 12;
    private static final int SCROLLBAR_HEIGHT = 15;
    private static final int ROWS_COUNT = 5;
    private static final int COLUMNS_COUNT = 8;
    private float scrollPosition;
    private boolean scrolling;

    public BundleItemScreen(BundleItemMenu handler, Inventory inventory, Component title) {
//#if MC >= 26.1
//$$         super(handler, inventory, title, 176, 202);
//#else
        super(handler, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 202;
//#endif
        this.scrollPosition = 0.0f;
        this.scrolling = false;
        this.inventoryLabelY = this.imageHeight - 94;
    }

//#if MC >= 26.1
//$$     @Override
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//$$         this.extractTooltip(graphics, mouseX, mouseY);
//$$     }
//$$
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, ROWS_COUNT * 18 + 17, 256, 256);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos + ROWS_COUNT * 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
//$$         this.drawScrollbarBackground(graphics);
//$$         int i = this.leftPos + 156;
//$$         int j = this.topPos + 18;
//$$         int k = j + 88;
//$$         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_TEXTURE, i, j + (int) ((k - j - SCROLLBAR_HEIGHT) * this.scrollPosition), SCROLLBAR_WIDTH, SCROLLBAR_HEIGHT);
//$$     }
//$$
//$$     public void drawScrollbarBackground(GuiGraphicsExtractor graphics) {
//$$         int i = this.leftPos + 8 + COLUMNS_COUNT * 18 - 1;
//$$         int j = this.topPos + 18 - 1;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, i, j, 170, 17, 18, 72, 256, 256);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, i, j + 72, 170, 111, 18, 18, 256, 256);
//$$     }
//#else
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, ROWS_COUNT * 18 + 17, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos + ROWS_COUNT * 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
        int bi = this.leftPos + 8 + COLUMNS_COUNT * 18 - 1;
        int bj = this.topPos + 18 - 1;
        graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, bi, bj, 170, 17, 18, 72, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, SCROLLBAR_BACKGROUND_TEXTURE, bi, bj + 72, 170, 111, 18, 18, 256, 256);
        int i = this.leftPos + 156;
        int j = this.topPos + 18;
        int k = j + 88;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_TEXTURE, i, j + (int) ((k - j - SCROLLBAR_HEIGHT) * this.scrollPosition), SCROLLBAR_WIDTH, SCROLLBAR_HEIGHT);
    }
//#endif

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() == 0) {
            if (this.isClickInScrollbar(click.x(), click.y())) {
                return this.scrolling = true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    protected boolean isClickInScrollbar(double mouseX, double mouseY) {
        int k = this.leftPos + 156;
        int l = this.topPos + 18;
        int m = k + 12;
        int n = l + 88;
        return mouseX >= k && mouseY >= l && mouseX < m && mouseY < n;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0) {
            this.scrolling = false;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollPosition = this.menu.getScrollPosition(this.scrollPosition, verticalAmount);
        this.menu.scrollItems(this.scrollPosition);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
        if (this.scrolling) {
            int i = this.topPos + 18;
            int j = i + 88;
            this.scrollPosition = ((float) click.y() - i - 7.5F) / (j - i - 15.0F);
            this.scrollPosition = Math.clamp(this.scrollPosition, 0.0F, 1.0F);
            this.menu.scrollItems(this.scrollPosition);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }
}
//#endif
