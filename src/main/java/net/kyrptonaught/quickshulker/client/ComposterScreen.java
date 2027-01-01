// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.kyrptonaught.quickshulker.menu.ComposterMenu;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$
//$$ /**
//$$  * 堆肥桶界面：与第三批一致的三行虚拟网格（176×166 箱子背景），顶部正中央显示当前阶段 “k/8”，
//$$  * 第 8 阶段（骨粉就绪）为绿色字体。
//$$  */
//$$ public class ComposterScreen extends AbstractContainerScreen<ComposterMenu> {
//$$     private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
//$$     private static final int TOP_HEIGHT = 3 * 18 + 17;
//$$     private static final int BOTTOM_V = 126;
//$$     private static final int BOTTOM_HEIGHT = 96;
//$$     private static final int TEXTURE_SIZE = 256;
//$$     private static final int STAGE_COLOR = 0xFF404040;
//$$     private static final int STAGE_READY_COLOR = 0xFF55FF55;
//$$
//$$     public ComposterScreen(ComposterMenu menu, Inventory playerInventory, Component title) {
//$$         super(menu, playerInventory, title, ComposterMenu.IMAGE_WIDTH, ComposterMenu.IMAGE_HEIGHT);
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
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, ComposterMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, ComposterMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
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
//$$         int stage = this.menu.stage();
//$$         int color = stage >= 8 ? STAGE_READY_COLOR : STAGE_COLOR;
//$$         graphics.centeredText(this.font, stage + "/8", this.leftPos + ComposterMenu.IMAGE_WIDTH / 2, this.topPos + 6, color);
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 堆肥桶界面（26.1/26.2 用 GuiGraphicsExtractor，1.21.11 用 GuiGraphics）
package net.kyrptonaught.quickshulker.client;

import net.kyrptonaught.quickshulker.menu.ComposterMenu;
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

public class ComposterScreen extends AbstractContainerScreen<ComposterMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int TOP_HEIGHT = 3 * 18 + 17;
    private static final int BOTTOM_V = 126;
    private static final int BOTTOM_HEIGHT = 96;
    private static final int TEXTURE_SIZE = 256;
    private static final int STAGE_COLOR = 0xFF404040;
    private static final int STAGE_READY_COLOR = 0xFF55FF55;

    public ComposterScreen(ComposterMenu menu, Inventory playerInventory, Component title) {
//#if MC >= 26.1
//$$         super(menu, playerInventory, title, ComposterMenu.IMAGE_WIDTH, ComposterMenu.IMAGE_HEIGHT);
//#else
        super(menu, playerInventory, title);
        this.imageWidth = ComposterMenu.IMAGE_WIDTH;
        this.imageHeight = ComposterMenu.IMAGE_HEIGHT;
//#endif
    }

//#if MC >= 26.1
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//$$         int x = this.leftPos;
//$$         int y = this.topPos;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, ComposterMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, ComposterMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$     }
//$$
//$$     @Override
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//$$         int stage = this.menu.stage();
//$$         int color = stage >= 8 ? STAGE_READY_COLOR : STAGE_COLOR;
//$$         graphics.centeredText(this.font, stage + "/8", this.leftPos + ComposterMenu.IMAGE_WIDTH / 2, this.topPos + 6, color);
//$$     }
//#else
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, ComposterMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, ComposterMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int stage = this.menu.stage();
        int color = stage >= 8 ? STAGE_READY_COLOR : STAGE_COLOR;
        graphics.drawCenteredString(this.font, stage + "/8", this.leftPos + ComposterMenu.IMAGE_WIDTH / 2, this.topPos + 6, color);
    }
//#endif
}
//#endif
