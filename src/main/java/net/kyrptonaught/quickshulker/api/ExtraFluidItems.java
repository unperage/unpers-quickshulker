// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.core.Registry;
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//$$ import net.minecraft.core.registries.Registries;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.resources.ResourceKey;
//$$ import net.minecraft.world.item.Item;
//$$
//$$ /**
//$$  * 炼药锅界面里的“水 / 岩浆 / 细雪”占位显示物品（不是桶，也不能被正常获取）：
//$$  * 只用来在槽位里画出对应的液体图标，交互全部由 {@code CauldronMenu} 接管。
//$$  * 不会被加入创造模式物品栏。
//$$  */
//$$ public final class ExtraFluidItems {
//$$     public static final Item WATER = register("water");
//$$     public static final Item LAVA = register("lava");
//$$     public static final Item POWDER_SNOW = register("powder_snow");
//$$
//$$     private ExtraFluidItems() {
//$$     }
//$$
//$$     /** 触发类初始化（在 mod 初始化阶段调用，确保物品与客户端模型同时注册）。 */
//$$     public static void init() {
//$$     }
//$$
//$$     private static Item register(String path) {
//$$         Identifier id = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, path);
//$$         ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
//$$         return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
//$$     }
//$$ }
//#endif
