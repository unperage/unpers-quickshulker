// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.kyrptonaught.quickshulker.menu.CauldronMenu;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$
//$$ /**
//$$  * 炼药锅界面：与堆肥桶一致的三行虚拟网格（176×166 箱子背景），仅在水有阶段（1..3）时
//$$  * 在顶部正中央显示 “k/3”，空锅不显示。
//$$  */
//$$ public class CauldronScreen extends AbstractContainerScreen<CauldronMenu> {
//$$     private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
//$$     private static final int TOP_HEIGHT = 3 * 18 + 17;
//$$     private static final int BOTTOM_V = 126;
//$$     private static final int BOTTOM_HEIGHT = 96;
//$$     private static final int TEXTURE_SIZE = 256;
//$$     private static final int STAGE_COLOR = 0xFF404040;
//$$
//$$     public CauldronScreen(CauldronMenu menu, Inventory playerInventory, Component title) {
//$$         super(menu, playerInventory, title, CauldronMenu.IMAGE_WIDTH, CauldronMenu.IMAGE_HEIGHT);
//$$     }
//$$
//$$     @Override
//#if MC >= 26.4
//$$     public void extractBackground(GuiGraphicsExtractor graphics) {
//$$         super.extractBackground(graphics);
//#else
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//#endif
//$$         int x = this.leftPos;
//$$         int y = this.topPos;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, CauldronMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, CauldronMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$     }
//$$
//$$     @Override
//#if MC >= 26.4
//$$     public void extractRenderState(GuiGraphicsExtractor graphics) {
//$$         super.extractRenderState(graphics);
//#else
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
//$$         if (this.menu.fluid() == CauldronInventory.WATER && this.menu.level() > 0) {
//$$             graphics.centeredText(this.font, this.menu.level() + "/3",
//$$                     this.leftPos + CauldronMenu.IMAGE_WIDTH / 2, this.topPos + 6, STAGE_COLOR);
//$$         }
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 炼药锅界面（26.1/26.2 用 GuiGraphicsExtractor，1.21.11 用 GuiGraphics）
package net.kyrptonaught.quickshulker.client;

import net.kyrptonaught.quickshulker.api.CauldronInventory;
import net.kyrptonaught.quickshulker.menu.CauldronMenu;
//#if MC >= 26.1
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CauldronScreen extends AbstractContainerScreen<CauldronMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int TOP_HEIGHT = 3 * 18 + 17;
    private static final int BOTTOM_V = 126;
    private static final int BOTTOM_HEIGHT = 96;
    private static final int TEXTURE_SIZE = 256;
    private static final int STAGE_COLOR = 0xFF404040;

    public CauldronScreen(CauldronMenu menu, Inventory playerInventory, Component title) {
//#if MC >= 26.1
//$$         super(menu, playerInventory, title, CauldronMenu.IMAGE_WIDTH, CauldronMenu.IMAGE_HEIGHT);
//#else
        super(menu, playerInventory, title);
        this.imageWidth = CauldronMenu.IMAGE_WIDTH;
        this.imageHeight = CauldronMenu.IMAGE_HEIGHT;
//#endif
    }

//#if MC >= 26.1
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//$$         int x = this.leftPos;
//$$         int y = this.topPos;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, CauldronMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, CauldronMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$     }
//$$
//$$     @Override
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//$$         if (this.menu.fluid() == CauldronInventory.WATER && this.menu.level() > 0) {
//$$             graphics.centeredText(this.font, this.menu.level() + "/3",
//$$                     this.leftPos + CauldronMenu.IMAGE_WIDTH / 2, this.topPos + 6, STAGE_COLOR);
//$$         }
//$$     }
//#else
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, CauldronMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, CauldronMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.menu.fluid() == CauldronInventory.WATER && this.menu.level() > 0) {
            graphics.drawCenteredString(this.font, this.menu.level() + "/3",
                    this.leftPos + CauldronMenu.IMAGE_WIDTH / 2, this.topPos + 6, STAGE_COLOR);
        }
    }
//#endif
}
//#endif
