// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.kyrptonaught.quickshulker.bundle.BundleItemMenu;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.network.chat.Component;
//$$
//$$ /**
//$$  * 客户端：收到服务端的 {@code BundleOpenPacket} 后，把原版 OpenScreen 暂时建出来的临时菜单/界面
//$$  * 替换成真正的收纳袋菜单与界面。原版 OpenScreen 包和本包按顺序到达；万一自定义包先被主线程处理，
//$$  * 这里会保留待处理状态并在客户端 tick 里重试短时间。
//$$  */
//$$ @Environment(EnvType.CLIENT)
//$$ public final class BundleScreenOpener {
//$$     private static int pendingContainerId = Integer.MIN_VALUE;
//$$     private static Component pendingTitle;
//$$     private static long pendingSince;
//$$
//$$     private BundleScreenOpener() {
//$$     }
//$$
//$$     public static void request(int containerId, Component title) {
//$$         pendingContainerId = containerId;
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
//$$         Component title = pendingTitle;
//$$         clear();
//$$         BundleItemMenu menu = new BundleItemMenu(containerId, client.player.getInventory());
//$$         client.player.containerMenu = menu;
//$$         client.gui.setScreen(new BundleItemScreen(menu, client.player.getInventory(), title));
//$$     }
//$$
//$$     private static void clear() {
//$$         pendingTitle = null;
//$$         pendingContainerId = Integer.MIN_VALUE;
//$$     }
//$$ }
//#endif
