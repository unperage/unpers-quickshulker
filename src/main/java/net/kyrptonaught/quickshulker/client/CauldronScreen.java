// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.kyrptonaught.quickshulker.menu.CauldronMenu;
//$$ import net.kyrptonaught.quickshulker.menu.CauldronTypes;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.MenuScreens;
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
//$$     public static void register() {
//$$         MenuScreens.register(CauldronTypes.CAULDRON, CauldronScreen::new);
//$$     }
//$$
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
//$$ }
//#endif
