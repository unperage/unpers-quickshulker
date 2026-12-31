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
//$$ import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.inventory.AbstractContainerMenu;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.SimpleContainerData;
//$$
//$$ /**
//$$  * 客户端：收到 {@link OpenCustomScreenPacket} 后记下“下一个 OpenScreen 要换成哪种自定义菜单”，
//$$  * 由 {@code ClientPacketListenerMixin} 在 {@code handleOpenScreen} 开头调用 {@link #tryOpen} 直接创建
//$$  * 自定义菜单/界面并取消原版处理。服务端随 OpenScreen 之后立即发送的初始槽位/数据包因此直接落在
//$$  * 正确的自定义菜单上，不会再出现重开界面物品不显示（要点击一次才刷新）的问题。
//$$  */
//$$ @Environment(EnvType.CLIENT)
//$$ public final class CustomScreenOpener {
//$$     private static final long PENDING_TIMEOUT_MS = 2000L;
//$$     private static volatile int pendingKind = -1;
//$$     private static volatile int pendingLayout;
//$$     private static volatile long pendingSince;
//$$
//$$     private CustomScreenOpener() {
//$$     }
//$$
//$$     public static void receive(int kind, int layout) {
//$$         pendingKind = kind;
//$$         pendingLayout = layout;
//$$         pendingSince = System.currentTimeMillis();
//$$     }
//$$
//$$     /** 由 ClientPacketListenerMixin 调用；返回 true 表示已经接管并取消原版 OpenScreen 处理。 */
//$$     public static boolean tryOpen(ClientboundOpenScreenPacket packet, Minecraft client) {
//$$         if (!client.isSameThread()) return false;
//$$         if (pendingKind < 0 || client.player == null) return false;
//$$         if (System.currentTimeMillis() - pendingSince > PENDING_TIMEOUT_MS) {
//$$             clear();
//$$             return false;
//$$         }
//$$         MenuType<?> expected = pendingKind == OpenCustomScreenPacket.KIND_BUNDLE ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3;
//$$         if (packet.getType() != expected) return false;
//$$         int kind = pendingKind;
//$$         int layoutIndex = pendingLayout;
//$$         clear();
//$$         int containerId = packet.getContainerId();
//$$         Component title = packet.getTitle();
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
//$$                 return false;
//$$             }
//$$         }
//$$         client.player.containerMenu = menu;
//$$         client.gui.setScreen(screen);
//$$         return true;
//$$     }
//$$
//$$     private static void clear() {
//$$         pendingKind = -1;
//$$         pendingLayout = 0;
//$$     }
//$$ }
//#endif
