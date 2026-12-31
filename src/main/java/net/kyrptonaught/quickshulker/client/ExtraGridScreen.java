// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.1
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridMenu;
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridTypes;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.client.gui.screens.MenuScreens;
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
//$$     /** 把四种自建菜单类型注册到 MenuScreens；只在客户端初始化时调用一次。 */
//$$     public static void register() {
//$$         MenuScreens.register(ExtraGridTypes.SINGLE, ExtraGridScreen::new);
//$$         MenuScreens.register(ExtraGridTypes.SHELF, ExtraGridScreen::new);
//$$         MenuScreens.register(ExtraGridTypes.BOOKS, ExtraGridScreen::new);
//$$         MenuScreens.register(ExtraGridTypes.ARMOR, ExtraGridScreen::new);
//$$     }
//$$
//$$     @Override
//$$     public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//$$         super.extractBackground(graphics, mouseX, mouseY, partialTick);
//$$         // 与原版 ContainerScreen.extractBackground 相同的两段式贴图，固定按三行虚拟网格（176×166 的箱子尺寸）。
//$$         int x = this.leftPos;
//$$         int y = this.topPos;
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, ExtraGridMenu.IMAGE_WIDTH, TOP_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + TOP_HEIGHT, 0.0F, (float) BOTTOM_V, ExtraGridMenu.IMAGE_WIDTH, BOTTOM_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
//$$         // 箱子贴图自带的 27 个槽位凹槽要抹掉未使用的位置：把没有注册 Slot 的虚拟格用面板底色盖平，只留真实槽位的凹槽。
//$$         for (int row = 0; row < ExtraGridMenu.GRID_ROWS; row++) {
//$$             for (int col = 0; col < 9; col++) {
//$$                 int sx = 8 + col * ExtraGridMenu.SLOT_SIZE;
//$$                 int sy = 18 + row * ExtraGridMenu.SLOT_SIZE;
//$$                 boolean used = false;
//$$                 for (net.minecraft.world.inventory.Slot slot : this.menu.slots) {
//$$                     if (slot.x == sx && slot.y == sy) { used = true; break; }
//$$                 }
//$$                 if (!used) {
//$$                     // 不用写死的颜色：从当前材质包的同一张箱子贴图里取一段无槽位的纯面板底色带（标题栏内部 u=20,v=4,18×6），
//$$                     // 每格竖向平铺 3 次盖住 18×18 的凹槽区域，材质包换色时这里跟着变。
//$$                     for (int ty = 0; ty < 18; ty += 6) {
//$$                         graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x + sx - 1, y + sy - 1 + ty, 20.0F, 4.0F, 18, 6, TEXTURE_SIZE, TEXTURE_SIZE);
//$$                     }
//$$                 }
//$$             }
//$$         }
//$$     }
//$$ }
//#endif
