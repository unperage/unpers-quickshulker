// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.core.Registry;
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.flag.FeatureFlags;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.SimpleContainerData;
//$$
//$$ import java.util.concurrent.atomic.AtomicReference;
//$$
//$$ /** 炼药锅菜单类型的注册（26.3+）。在 mod 初始化阶段调用 {@link #init()} 完成注册。 */
//$$ public final class CauldronTypes {
//$$     public static final MenuType<CauldronMenu> CAULDRON = create("extra_cauldron");
//$$
//$$     private CauldronTypes() {
//$$     }
//$$
//$$     public static void init() {
//$$     }
//$$
//$$     private static MenuType<CauldronMenu> create(String path) {
//$$         AtomicReference<MenuType<CauldronMenu>> self = new AtomicReference<>();
//$$         MenuType<CauldronMenu> type = new MenuType<CauldronMenu>((syncId, inv) ->
//$$                 new CauldronMenu(self.get(), syncId, inv, new SimpleContainer(1), new SimpleContainerData(2)),
//$$                 FeatureFlags.VANILLA_SET);
//$$         self.set(type);
//$$         return Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, path), type);
//$$     }
//$$ }
//#endif
