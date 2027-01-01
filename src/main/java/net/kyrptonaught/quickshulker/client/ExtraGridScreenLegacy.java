// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC < 26.3
 package net.kyrptonaught.quickshulker.client;

 import net.kyrptonaught.quickshulker.menu.ExtraGridTypes;
 import net.minecraft.client.gui.screens.MenuScreens;

 /** 26.1/26.2 仍使用自建菜单类型注册（26.3 起改用原版菜单 + 自定义界面包，不再碰 minecraft:menu 注册表）。 */
 public final class ExtraGridScreenLegacy {
     private ExtraGridScreenLegacy() {
     }

     public static void register() {
         MenuScreens.register(ExtraGridTypes.SINGLE, ExtraGridScreen::new);
         MenuScreens.register(ExtraGridTypes.SHELF, ExtraGridScreen::new);
         MenuScreens.register(ExtraGridTypes.BOOKS, ExtraGridScreen::new);
         MenuScreens.register(ExtraGridTypes.ARMOR, ExtraGridScreen::new);
         MenuScreens.register(ExtraGridTypes.FURNACE, ExtraGridScreen::new);
        MenuScreens.register(ExtraGridTypes.BUNDLE, BundleItemScreen::new);
        MenuScreens.register(ExtraGridTypes.COMPOSTER, ComposterScreen::new);
        MenuScreens.register(ExtraGridTypes.CAULDRON, CauldronScreen::new);
     }
 }
//#endif
