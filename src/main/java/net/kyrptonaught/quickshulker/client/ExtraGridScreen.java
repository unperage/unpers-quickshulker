// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.1
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridMenu;
//$$ import net.kyrptonaught.quickshulker.api.ExtraObjectInventory;
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridLayout;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$
//$$ /**
//$$  * 第三批额外容器的界面：统一贴原版箱子背景 {@code minecraft:textures/gui/container/generic_54.png} 的 176×166 区域。
//$$  * <p>
//$$  * 26.1+ 的渲染入口是 {@code Screen.extractRenderStateWithTooltipAndSubtitles}：先调虚方法 {@code extractBackground}，再调
//$$  * {@code AbstractContainerScreen.extractRenderState}（槽位、物品、tooltip、标题/背包标题都在父类里画）。
//$$  * 原版 {@code ContainerScreen} 正是只重写 {@code extractBackground(GuiGraphicsExtractor, int mouseX, int mouseY, float partialTick)} 来贴箱子贴图，
//$$  * 这里照它做两段式 blit：上段 v=0 高 3*18+17=71（三行虚拟网格的完整容器区），下段 v=126 高 96（容器底边 + 玩家物品栏 3 行 + 快捷栏 + 底边）。
//$$  * 26.1.2/26.2/26.3 三版的 extractBackground 与 GuiGraphicsExtractor.blit 重载经 javap 核对一致（26.4 渲染 API 变了，不在支持范围）。
//$$  */
//$$ public class ExtraGridScreen extends AbstractContainerScreen<ExtraGridMenu> {
//$$     private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
//$$     /** 虚拟三行网格对应的上段高度（与原版 ContainerScreen 的 rows*18+17 相同）。 */
//$$     private static final int TOP_HEIGHT = ExtraGridMenu.GRID_ROWS * ExtraGridMenu.SLOT_SIZE + 17;
//$$     /** 下半段在 generic_54.png 中的起始 v 与高度（原版 ContainerScreen 对 rows<=3 固定用 126 / 96）。 */
//$$     private static final int BOTTOM_V = 126;
//$$     private static final int BOTTOM_HEIGHT = 96;
//$$     private static final int TEXTURE_SIZE = 256;
//$$
//$$     public ExtraGridScreen(ExtraGridMenu menu, Inventory playerInventory, Component title) {
//$$         super(menu, playerInventory, title, ExtraGridMenu.IMAGE_WIDTH, ExtraGridMenu.IMAGE_HEIGHT);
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
//$$         // 与原版 ContainerScreen.extractBackground 相同的两段式贴图，固定按三行虚拟网格（176×166 的箱子尺寸）。
//$$         int x = this.leftPos;
//$$         int y = this.topPos;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, ExtraGridMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, ExtraGridMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$     }
//$$
//$$     /**
//$$      * 动力矿车：与堆肥桶/炼药锅界面相同的顶部正中央数字，显示当前燃料值 “X/32000”（初始 0/32000）；
//$$      * 恰好满值 32000/32000 时为绿色字体，其余为与堆肥桶一致的深灰色。
//$$      */
//$$     @Override
//#if MC >= 26.4
//$$     public void extractRenderState(GuiGraphicsExtractor graphics) {
//$$         super.extractRenderState(graphics);
//#else
//$$     public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
//$$         if (this.getMenu().layout() == ExtraGridLayout.FURNACE) {
//$$             int fuel = this.getMenu().fuelValue();
//$$             int color = fuel >= ExtraObjectInventory.FURNACE_MAX_FUEL ? 0xFF55FF55 : 0xFF404040;
//$$             graphics.centeredText(this.font, fuel + "/" + ExtraObjectInventory.FURNACE_MAX_FUEL,
//$$                     this.leftPos + ExtraGridMenu.IMAGE_WIDTH / 2, this.topPos + 6, color);
//$$         }
//$$     }
//$$ }
//#endif
