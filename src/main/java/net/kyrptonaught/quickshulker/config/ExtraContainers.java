// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.items.BooleanItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.SubItem;
import net.kyrptonaught.quickshulker.api.BlockNbtInventory;
import net.kyrptonaught.quickshulker.api.EntityNbtInventory;
import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
import net.kyrptonaught.quickshulker.api.ServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Extra containers unlocked by the {@code /uqs UnperGG} easter egg.
 * <p>
 * Nothing here is listed under 物品 → 额外 in the config menu until the egg has fired ({@link ConfigOptions#unperGG}).
 * The containers themselves are registered on the common side unconditionally: the egg is a client command that only
 * writes the client config, so a dedicated server would never see it. What a player may use is decided by the
 * per-player switches synced from the client ({@code ClientSwitches}) and the creative-only rule.
 * <p>
 * 第一批（方块容器，仅创造模式）：
 * <ul>
 *   <li>箱子、陷阱箱、木桶：27 格，箱子界面</li>
 *   <li>漏斗：5 格，漏斗界面</li>
 *   <li>投掷器、发射器：9 格，发射器界面</li>
 * </ul>
 * 第二批（仅创造模式）：
 * <ul>
 *   <li>所有铜箱子（各氧化/打蜡变体）：27 格，箱子界面</li>
 *   <li>漏斗矿车：5 格，漏斗界面；运输矿车、所有运输船：27 格，箱子界面</li>
 * </ul>
 * 共同特性：快捷打开后往里放物品，内容会写回物品组件 —— 方块容器写 {@code minecraft:block_entity_data}
 * （{@link BlockNbtInventory}），矿车/运输船写 {@code minecraft:entity_data}（{@link EntityNbtInventory}）——
 * 也就是得到“带相应 NBT 的容器”，放置后里面的物品还在。同时写一份 {@code minecraft:container} 组件用于悬停预览。
 */
public final class ExtraContainers {

    private ExtraContainers() {
    }

    /** 这些容器物品各自对应的界面种类。 */
    private enum Kind {CHEST, HOPPER, DISPENSER}

    /**
     * Registers the extra containers. Called once from {@code QuickShulkerMod.registerProviders}.
     */
    public static void registerProviders(ConfigOptions options) {
        // 这里故意不检查 options.unperGG：/uqs UnperGG 是客户端命令，只写客户端的配置；专用服务端自己的配置里
        // unperGG 永远是 false。按它门控会让服务端根本不认识这些容器，客户端发出的打开请求被服务端静默丢弃。
        // 彩蛋只负责客户端是否显示 物品 → 额外 的菜单行（见 ModConfigMenu）；
        // 某玩家能否使用由 per-player 开关同步（ClientSwitches）与 creativeOnly 限制决定，服务端只按这两者放行。
        register(() -> options.quickChest, Blocks.CHEST, "block.minecraft.chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickTrappedChest, Blocks.TRAPPED_CHEST, "block.minecraft.trapped_chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickHopper, Blocks.HOPPER, "block.minecraft.hopper",
                null, null, Kind.HOPPER);
        register(() -> options.quickDropper, Blocks.DROPPER, "block.minecraft.dropper",
                null, null, Kind.DISPENSER);
        register(() -> options.quickDispenser, Blocks.DISPENSER, "block.minecraft.dispenser",
                null, null, Kind.DISPENSER);
        register(() -> options.quickBarrel, Blocks.BARREL, "block.minecraft.barrel",
                SoundEvents.BARREL_OPEN, SoundEvents.BARREL_CLOSE, Kind.CHEST);

        //#if MC >= 26.1
        //$$ registerSecondBatch(options);
        //$$ registerThirdBatch(options);
        //$$ // 第三批自建菜单类型必须在 mod 初始化阶段就注册进 BuiltInRegistries.MENU（不能等到第一次打开界面，否则注册表同步/冻结时还没有它们）
        //$$ net.kyrptonaught.quickshulker.menu.ExtraGridTypes.init();
        //$$ registerCrafter(options);
        //#endif
    }

    /** 方块容器：按方块创建对应的方块实体（不加入世界）做 NBT 编解码。 */
    private static void register(BooleanSupplier enabled, Block block, String titleKey,
                                 SoundEvent openSound, SoundEvent closeSound, Kind kind) {
        register(enabled, block.asItem(), block, stack -> Component.translatable(titleKey), openSound, closeSound, kind);
    }

    /**
     * @param item  按物品实例精确注册（矿车/船/铜箱子共享物品类或方块类，不能按类注册）
     * @param block 方块容器传方块；实体容器（矿车/运输船）传 null
     */
    private static void register(BooleanSupplier enabled, Item item, Block block, Function<ItemStack, Component> title,
                                 SoundEvent openSound, SoundEvent closeSound, Kind kind) {
        if (block != null) ServerRules.register(block, item);
        QuickOpenableRegistry.Builder builder = new QuickOpenableRegistry.Builder()
                .setItemInstance(item)
                .canOpen(enabled)
                // 只允许创造模式：客户端 isOpenableItem 与服务端 Util.openItem* 都会检查该标志
                .creativeOnly()
                // 只做“打开界面后放物品”的 NBT 容器，不参与右键快捷打包 / 拖拽存取
                .supportsBundleing(false)
                .getSound((stack, isOpenSound) -> isOpenSound ? openSound : closeSound)
                .setOpenAction((player, stack) -> {
                    // 服务端兜底：非创造模式一律不打开
                    if (!(player instanceof ServerPlayer serverPlayer) || !serverPlayer.isCreative()) return;
                    serverPlayer.openMenu(new SimpleMenuProvider((syncId, playerInventory, p) -> {
                        RegistryAccess registries = p.level().registryAccess();
                        Container container;
                        if (block != null) {
                            BlockEntity blockEntity = ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
                            if (blockEntity == null) throw new IllegalStateException("No block entity for " + item);
                            container = new BlockNbtInventory(stack, blockEntity, blockEntity.getType(), registries, () -> syncBack(serverPlayer));
                        } else {
                            net.minecraft.world.entity.Entity entity = createVehicle(item, p.level());
                            if (entity == null) throw new IllegalStateException("No entity for " + item);
                            container = new EntityNbtInventory(stack, entity, registries, () -> syncBack(serverPlayer));
                        }
                        return createMenu(kind, syncId, playerInventory, container);
                    }, title.apply(stack)));
                });
        // 实体容器（矿车、运输船）：右键瞄准可放置目标时优先让原版放置，而不是抢着打开界面
        if (block == null) builder.placementFirst();
        builder.register();
    }

    private static void syncBack(ServerPlayer serverPlayer) {
        // 物品的 NBT 改了，让当前界面里的那个槽位立刻把新物品同步给客户端
        if (!serverPlayer.hasDisconnected() && serverPlayer.containerMenu != null) {
            serverPlayer.containerMenu.broadcastChanges();
        }
    }

    private static AbstractContainerMenu createMenu(Kind kind, int syncId, net.minecraft.world.entity.player.Inventory inventory, Container container) {
        return switch (kind) {
            case HOPPER -> new HopperMenu(syncId, inventory, container);
            case DISPENSER -> new DispenserMenu(syncId, inventory, container);
            case CHEST -> ChestMenu.threeRows(syncId, inventory, container);
        };
    }

    //#if MC >= 26.1
    //$$ /** 第二批：所有铜箱子（铜箱子的氧化/打蜡变体在 26.2 起是 WeatheringCopperCollection，26.1.2 还是单个方块；按注册表 id 扫描全都覆盖） */
    //$$ private static void registerSecondBatch(ConfigOptions options) {
    //$$     for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
    //$$         net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
    //$$         if (id == null || !id.getPath().endsWith("copper_chest")) continue;
    //$$         if (!(item instanceof net.minecraft.world.item.BlockItem blockItem)) continue;
    //$$         Block block = blockItem.getBlock();
    //$$         boolean oxidized = id.getPath().contains("oxidized");
    //$$         boolean weathered = id.getPath().contains("weathered");
    //$$         SoundEvent open = oxidized ? SoundEvents.COPPER_CHEST_OXIDIZED_OPEN : weathered ? SoundEvents.COPPER_CHEST_WEATHERED_OPEN : SoundEvents.COPPER_CHEST_OPEN;
    //$$         SoundEvent close = oxidized ? SoundEvents.COPPER_CHEST_OXIDIZED_CLOSE : weathered ? SoundEvents.COPPER_CHEST_WEATHERED_CLOSE : SoundEvents.COPPER_CHEST_CLOSE;
    //$$         register(() -> options.quickCopperChest, item, block, ItemStack::getHoverName, open, close, Kind.CHEST);
    //$$     }
    //$$     // 漏斗矿车（5 格，漏斗界面）、运输矿车与所有运输船（27 格，箱子界面）：实体容器，NBT 写 entity_data
    //$$     register(() -> options.quickHopperMinecart, net.minecraft.world.item.Items.HOPPER_MINECART, null, ItemStack::getHoverName, null, null, Kind.HOPPER);
    //$$     register(() -> options.quickChestMinecart, net.minecraft.world.item.Items.CHEST_MINECART, null, ItemStack::getHoverName, null, null, Kind.CHEST);
    //$$     for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
    //$$         net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
    //$$         if (id == null) continue;
    //$$         String path = id.getPath();
    //$$         if (!path.endsWith("_chest_boat") && !path.endsWith("_chest_raft")) continue;
    //$$         register(() -> options.quickChestBoat, item, null, ItemStack::getHoverName, null, null, Kind.CHEST);
    //$$     }
    //$$ }
    //$$ /** 第三批：展示架（全部变体）、讲台、雕纹书架、唱片机、饰纹陶罐、盔甲架 —— 游戏内没有容器 UI 的对象，统一用自建的 176×166 箱子尺寸三行虚拟网格菜单承载（只按实际格数生成真实槽位，其余格子纯背景空白） */
    //$$ private static void registerThirdBatch(ConfigOptions options) {
    //$$     for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
    //$$         net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
    //$$         if (id == null || !id.getPath().endsWith("_shelf")) continue;
    //$$         if (!(item instanceof net.minecraft.world.item.BlockItem blockItem) || !(blockItem.getBlock() instanceof EntityBlock)) continue;
    //$$         registerObject(() -> options.quickShelf, item, blockItem.getBlock(), net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.SHELF);
    //$$     }
    //$$     registerObject(() -> options.quickLectern, net.minecraft.world.item.Items.LECTERN, Blocks.LECTERN, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.LECTERN);
    //$$     registerObject(() -> options.quickChiseledBookshelf, net.minecraft.world.item.Items.CHISELED_BOOKSHELF, Blocks.CHISELED_BOOKSHELF, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.CHISELED);
    //$$     registerObject(() -> options.quickJukebox, net.minecraft.world.item.Items.JUKEBOX, Blocks.JUKEBOX, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.JUKEBOX);
    //$$     registerObject(() -> options.quickDecoratedPot, net.minecraft.world.item.Items.DECORATED_POT, Blocks.DECORATED_POT, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.POT);
    //$$     registerObject(() -> options.quickArmorStand, net.minecraft.world.item.Items.ARMOR_STAND, null, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.ARMOR_STAND);
//$$     registerObject(() -> options.quickFurnaceMinecart, net.minecraft.world.item.Items.FURNACE_MINECART, null, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.FURNACE_MINECART);
    //$$ }
    //$$
    //$$ /** 第四批：合成器（Crafter）—— 原版 CrafterMenu / CrafterScreen，界面、3×3 合成网格、结果预览与禁用槽位全部沿用原版；物品组件持久化见 ItemCrafterBlockEntity。 */
    //$$ private static void registerCrafter(ConfigOptions options) {
    //$$     new QuickOpenableRegistry.Builder()
    //$$             .setItemInstance(net.minecraft.world.item.Items.CRAFTER)
    //$$             .canOpen(() -> options.quickCrafter)
    //$$             .creativeOnly()
    //$$             .supportsBundleing(false)
    //$$             .setOpenAction((player, stack) -> {
    //$$                 if (!(player instanceof ServerPlayer sp) || !sp.isCreative()) return;
    //$$                 sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
    //$$                     RegistryAccess reg = p.level().registryAccess();
    //$$                     net.kyrptonaught.quickshulker.api.ItemCrafterBlockEntity crafter = new net.kyrptonaught.quickshulker.api.ItemCrafterBlockEntity(stack, reg, () -> syncBack(sp));
    //$$                     return crafter.createMenu(syncId, inv);
    //$$                 }, stack.getHoverName()));
    //$$             })
    //$$             .register();
    //$$ }
    //$$
    //$$ /** 按对象种类选虚拟网格布局：讲台/唱片机/饰纹陶罐 = SINGLE，展示架 = SHELF(3 格)，雕纹书架 = BOOKS(6 格)，盔甲架 = ARMOR(6 格)；不再是 HopperMenu / ChestMenu(GENERIC_9x1)。 */
    //$$ @SuppressWarnings({"rawtypes", "unchecked"})
    //$$ private static void registerObject(BooleanSupplier enabled, Item item, Block block, net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind kind) {
    //$$     new QuickOpenableRegistry.Builder()
    //$$             .setItemInstance(item)
    //$$             .canOpen(enabled)
    //$$             .creativeOnly()
    //$$             .supportsBundleing(false)
    //$$             .setOpenAction((player, stack) -> {
    //$$                 if (!(player instanceof ServerPlayer sp) || !sp.isCreative()) return;
    //$$                 sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
    //$$                     RegistryAccess reg = p.level().registryAccess();
    //$$                     Object target;
    //$$                     if (block == null && kind == net.kyrptonaught.quickshulker.api.ExtraObjectInventory.Kind.ARMOR_STAND) {
    //$$                         net.minecraft.world.entity.EntityType type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "armor_stand"));
    //$$                         target = new net.minecraft.world.entity.decoration.ArmorStand(type, p.level());
    //$$                     } else if (block == null) {
    //$$                         target = createVehicle(item, p.level());
    //$$                         if (target == null) throw new IllegalStateException("No entity for " + item);
    //$$                     } else {
    //$$                         BlockEntity be = ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
    //$$                         if (be == null) throw new IllegalStateException("No block entity for " + item);
    //$$                         target = be;
    //$$                     }
    //$$                     net.kyrptonaught.quickshulker.menu.ExtraGridLayout layout = net.kyrptonaught.quickshulker.menu.ExtraGridLayout.forKind(kind);
    //$$                     // 菜单容量与布局的真实槽位数一致：ExtraObjectInventory 装载前 layout.slotCount() 格（展示架实测 3、雕纹书架 6、单格对象 1、盔甲架 6），写回也只遍历这些真实槽位
    //$$                     net.kyrptonaught.quickshulker.api.ExtraObjectInventory owned = new net.kyrptonaught.quickshulker.api.ExtraObjectInventory(layout.slotCount(), stack, target, kind, reg, () -> syncBack(sp), sp);
//$$                     Container container = owned;
    //$$                     return new net.kyrptonaught.quickshulker.menu.ExtraGridMenu(net.kyrptonaught.quickshulker.menu.ExtraGridTypes.typeFor(layout), syncId, inv, container, layout);
    //$$                 }, stack.getHoverName()));
    //$$             })
    //$$             .register();
    //$$ }
    //#endif

    /**
     * 实体容器的空实体实例（不加入世界）：按物品 id 取同名的实体类型（hopper_minecart / chest_minecart / *_chest_boat / bamboo_chest_raft），
     * 26.x 的实体包是 world.entity.vehicle.minecart / world.entity.vehicle.boat。旧版本没有这批容器，返回 null。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static net.minecraft.world.entity.Entity createVehicle(Item item, net.minecraft.world.level.Level level) {
        //#if MC >= 26.1
        //$$ net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        //$$ if (id == null) return null;
        //$$ net.minecraft.world.entity.EntityType type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(id.getNamespace(), id.getPath()));
        //$$ if (type == null) return null;
        //$$ if (item == net.minecraft.world.item.Items.HOPPER_MINECART) return new net.minecraft.world.entity.vehicle.minecart.MinecartHopper(type, level);
        //$$ if (item == net.minecraft.world.item.Items.CHEST_MINECART) return new net.minecraft.world.entity.vehicle.minecart.MinecartChest(type, level);
//$$ if (item == net.minecraft.world.item.Items.FURNACE_MINECART) return new net.minecraft.world.entity.vehicle.minecart.MinecartFurnace(type, level);
        //$$ if (id.getPath().endsWith("_chest_raft")) return new net.minecraft.world.entity.vehicle.boat.ChestRaft(type, level, () -> item);
        //$$ return new net.minecraft.world.entity.vehicle.boat.ChestBoat(type, level, () -> item);
        //#else
        return null;
        //#endif
    }

    /**
     * Adds the switch rows of the extra containers to the 物品 → 额外 group. Called only when the egg has fired.
     */
    public static void addMenuItems(SubItem<Boolean> group, ConfigOptions options) {
        Component tip = Component.translatable("key.quickshulker.config.tooltip.creativeOnly");
        // 第一批
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.chest"), options.quickChest, true), value -> options.quickChest = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.trapped_chest"), options.quickTrappedChest, true), value -> options.quickTrappedChest = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.hopper"), options.quickHopper, true), value -> options.quickHopper = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.dropper"), options.quickDropper, true), value -> options.quickDropper = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.dispenser"), options.quickDispenser, true), value -> options.quickDispenser = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.barrel"), options.quickBarrel, true), value -> options.quickBarrel = value).setToolTip(tip));
        // 第二批
        //#if MC >= 26.1
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickCopperChest"), options.quickCopperChest, true), value -> options.quickCopperChest = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickHopperMinecart"), options.quickHopperMinecart, true), value -> options.quickHopperMinecart = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickChestMinecart"), options.quickChestMinecart, true), value -> options.quickChestMinecart = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickChestBoat"), options.quickChestBoat, true), value -> options.quickChestBoat = value).setToolTip(tip));
        //$$ // 第三批：游戏内没有容器 UI 的对象（自建箱子式界面）
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickShelf"), options.quickShelf, true), value -> options.quickShelf = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickLectern"), options.quickLectern, true), value -> options.quickLectern = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickChiseledBookshelf"), options.quickChiseledBookshelf, true), value -> options.quickChiseledBookshelf = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickJukebox"), options.quickJukebox, true), value -> options.quickJukebox = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickDecoratedPot"), options.quickDecoratedPot, true), value -> options.quickDecoratedPot = value).setToolTip(tip));
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickArmorStand"), options.quickArmorStand, true), value -> options.quickArmorStand = value).setToolTip(tip));
//$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickFurnaceMinecart"), options.quickFurnaceMinecart, true), value -> options.quickFurnaceMinecart = value).setToolTip(tip));
        //$$ // 第四批：合成器
        //$$ group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("key.quickshulker.config.quickCrafter"), options.quickCrafter, true), value -> options.quickCrafter = value).setToolTip(tip));
        //#endif
    }
}

