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
//$$ import net.minecraft.world.inventory.SimpleContainerData;
//$$ import net.minecraft.world.flag.FeatureFlags;
//$$ import net.minecraft.world.inventory.MenuType;
//$$
//$$ import java.util.concurrent.atomic.AtomicReference;
//$$
//$$ /** 堆肥桶菜单类型的注册（26.3+）。必须在 mod 初始化阶段调用 {@link #init()} 完成注册。 */
//$$ public final class ComposterTypes {
//$$     public static final MenuType<ComposterMenu> COMPOSTER = create("extra_composter");
//$$
//$$     private ComposterTypes() {
//$$     }
//$$
//$$     public static void init() {
//$$     }
//$$
//$$     private static MenuType<ComposterMenu> create(String path) {
//$$         AtomicReference<MenuType<ComposterMenu>> self = new AtomicReference<>();
//$$         MenuType<ComposterMenu> type = new MenuType<ComposterMenu>((syncId, inv) ->
//$$                 new ComposterMenu(self.get(), syncId, inv, new SimpleContainer(1), new SimpleContainerData(1)),
//$$                 FeatureFlags.VANILLA_SET);
//$$         self.set(type);
//$$         return Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, path), type);
//$$     }
//$$ }
//#endif
