// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.kyrptonaught.quickshulker.bundle.BundleItemMenu;
//$$ import net.kyrptonaught.quickshulker.menu.CauldronMenu;
//$$ import net.kyrptonaught.quickshulker.menu.ComposterMenu;
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridLayout;
//$$ import net.kyrptonaught.quickshulker.menu.ExtraGridMenu;
//$$ import net.kyrptonaught.quickshulker.network.OpenCustomScreenPacket;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.gui.screens.Screen;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.inventory.AbstractContainerMenu;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.SimpleContainerData;
//$$
//$$ /**
//$$  * 客户端：收到 {@link OpenCustomScreenPacket} 后，把原版 OpenScreen 用原版菜单类型临时建出来的菜单/界面
//$$  * 换成真正的自定义菜单与界面（收纳袋 / 第三批虚拟网格 / 堆肥桶 / 炼药锅）。
//$$  * 原版 OpenScreen 包先到、本包后到；万一自定义包先被主线程处理，会保留待处理状态并在客户端 tick 里重试。
//$$  */
//$$ @Environment(EnvType.CLIENT)
//$$ public final class CustomScreenOpener {
//$$     private static int pendingContainerId = Integer.MIN_VALUE;
//$$     private static int pendingKind = -1;
//$$     private static int pendingLayout;
//$$     private static Component pendingTitle;
//$$     private static long pendingSince;
//$$
//$$     private CustomScreenOpener() {
//$$     }
//$$
//$$     public static void request(int containerId, int kind, int layout, Component title) {
//$$         pendingContainerId = containerId;
//$$         pendingKind = kind;
//$$         pendingLayout = layout;
//$$         pendingTitle = title;
//$$         pendingSince = System.currentTimeMillis();
//$$         apply(Minecraft.getInstance());
//$$     }
//$$
//$$     public static void tick(Minecraft client) {
//$$         if (pendingTitle == null) return;
//$$         if (System.currentTimeMillis() - pendingSince > 1000L) {
//$$             clear();
//$$             return;
//$$         }
//$$         apply(client);
//$$     }
//$$
//$$     private static void apply(Minecraft client) {
//$$         if (pendingTitle == null || client.player == null || client.player.containerMenu == null) return;
//$$         if (client.player.containerMenu.containerId != pendingContainerId) return;
//$$         int containerId = pendingContainerId;
//$$         int kind = pendingKind;
//$$         int layoutIndex = pendingLayout;
//$$         Component title = pendingTitle;
//$$         clear();
//$$         Inventory inventory = client.player.getInventory();
//$$         AbstractContainerMenu menu;
//$$         Screen screen;
//$$         switch (kind) {
//$$             case OpenCustomScreenPacket.KIND_BUNDLE -> {
//$$                 BundleItemMenu bundleMenu = new BundleItemMenu(containerId, inventory);
//$$                 menu = bundleMenu;
//$$                 screen = new BundleItemScreen(bundleMenu, inventory, title);
//$$             }
//$$             case OpenCustomScreenPacket.KIND_EXTRA_GRID -> {
//$$                 ExtraGridLayout[] layouts = ExtraGridLayout.values();
//$$                 ExtraGridLayout layout = layouts[Math.floorMod(layoutIndex, layouts.length)];
//$$                 ExtraGridMenu gridMenu = new ExtraGridMenu(MenuType.GENERIC_9x3, containerId, inventory, new SimpleContainer(layout.slotCount()), layout);
//$$                 menu = gridMenu;
//$$                 screen = new ExtraGridScreen(gridMenu, inventory, title);
//$$             }
//$$             case OpenCustomScreenPacket.KIND_COMPOSTER -> {
//$$                 ComposterMenu composterMenu = new ComposterMenu(containerId, inventory, new SimpleContainer(1), new SimpleContainerData(1));
//$$                 menu = composterMenu;
//$$                 screen = new ComposterScreen(composterMenu, inventory, title);
//$$             }
//$$             case OpenCustomScreenPacket.KIND_CAULDRON -> {
//$$                 CauldronMenu cauldronMenu = new CauldronMenu(containerId, inventory, new SimpleContainer(1), new SimpleContainerData(2));
//$$                 menu = cauldronMenu;
//$$                 screen = new CauldronScreen(cauldronMenu, inventory, title);
//$$             }
//$$             default -> {
//$$                 return;
//$$             }
//$$         }
//$$         client.player.containerMenu = menu;
//$$         client.gui.setScreen(screen);
//$$     }
//$$
//$$     private static void clear() {
//$$         pendingTitle = null;
//$$         pendingKind = -1;
//$$         pendingContainerId = Integer.MIN_VALUE;
//$$     }
//$$ }
//#endif
