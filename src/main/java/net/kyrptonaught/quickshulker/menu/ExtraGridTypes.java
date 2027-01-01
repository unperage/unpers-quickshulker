// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11 && MC < 26.3
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.core.Registry;
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.flag.FeatureFlags;
//$$ import net.minecraft.world.inventory.MenuType;
//$$
//$$ import java.util.concurrent.atomic.AtomicReference;
//$$
//$$ /**
//$$  * 第三批额外容器的自建菜单类型（common 侧）：每种虚拟网格布局注册一个 MenuType，id 在 quickshulker 命名空间下。
//$$  * <p>
//$$  * 客户端收到 OpenScreen 后只凭 MenuType 重建菜单（{@code MenuType.create(syncId, inventory)}），
//$$  * 所以客户端工厂在这里按布局创建一个同槽位数、内容为空的 {@link SimpleContainer} 占位，
//$$  * 真实物品仍由服务端随后的槽位同步包写入。
//$$  * <p>
//$$  * 26.1.2 / 26.2 / 26.3 的 {@code MenuType} 构造器是 private（参数是包私有的 {@code MenuType.MenuSupplier}），
//$$  * 这里依赖各版本 {@code versions/<mc>/quickshulker.accesswidener} 里的 accessible 条目把它放开；三版签名经 javap 核对一致。
//$$  */
//$$ public final class ExtraGridTypes {
//$$     public static final MenuType<ExtraGridMenu> SINGLE = create("extra_grid_single", ExtraGridLayout.SINGLE);
//$$     public static final MenuType<ExtraGridMenu> SHELF = create("extra_grid_shelf", ExtraGridLayout.SHELF);
//$$     public static final MenuType<ExtraGridMenu> BOOKS = create("extra_grid_books", ExtraGridLayout.BOOKS);
//$$     public static final MenuType<ExtraGridMenu> ARMOR = create("extra_grid_armor", ExtraGridLayout.ARMOR);
//$$     public static final MenuType<ExtraGridMenu> FURNACE = create("extra_grid_furnace", ExtraGridLayout.FURNACE);
//$$
//$$     private ExtraGridTypes() {
//$$     }
//$$
//$$     /** 触发类初始化，把四种菜单类型注册进 BuiltInRegistries.MENU；在 mod 初始化阶段调用（不能等到第一次开界面）。 */
//$$     public static void init() {
//$$     }
//$$
//$$     /** 布局 → 已注册的菜单类型，服务端创建菜单时用。 */
//$$     public static MenuType<ExtraGridMenu> typeFor(ExtraGridLayout layout) {
//$$         return switch (layout) {
//$$             case SINGLE -> SINGLE;
//$$             case SHELF -> SHELF;
//$$             case BOOKS -> BOOKS;
//$$             case ARMOR -> ARMOR;
//$$             case FURNACE -> FURNACE;
//$$         };
//$$     }
//$$     private static MenuType<ExtraGridMenu> create(String path, ExtraGridLayout layout) {
//$$         // 客户端工厂 lambda 需要把 MenuType 传给 ExtraGridMenu 基类；构造完成后再经 self 回填，避免在字段初始化里引用尚未赋值的常量。
//$$         AtomicReference<MenuType<ExtraGridMenu>> self = new AtomicReference<>();
//$$         MenuType<ExtraGridMenu> type = new MenuType<ExtraGridMenu>((syncId, inv) -> new ExtraGridMenu(self.get(), syncId, inv, new SimpleContainer(layout.slotCount()), layout), FeatureFlags.VANILLA_SET);
//$$         self.set(type);
//$$         return Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, path), type);
//$$     }
//$$ }
//#endif
