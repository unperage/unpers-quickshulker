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
import net.minecraft.core.registries.BuiltInRegistries;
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
 import net.kyrptonaught.quickshulker.api.ExtraObjectInventory;
 import net.kyrptonaught.quickshulker.api.ItemCrafterBlockEntity;
 import net.kyrptonaught.quickshulker.menu.ExtraGridLayout;
 import net.kyrptonaught.quickshulker.menu.ExtraGridMenu;
 import net.minecraft.resources.Identifier;
 import net.minecraft.world.entity.Entity;
 import net.minecraft.world.entity.EntityType;
 import net.minecraft.world.entity.decoration.ArmorStand;
 import net.minecraft.world.entity.player.Player;
 import net.minecraft.world.entity.vehicle.boat.ChestBoat;
 import net.minecraft.world.entity.vehicle.boat.ChestRaft;
 import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
 import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
 import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
 import net.minecraft.world.item.BlockItem;
 import net.minecraft.world.item.Items;
//#if MC < 26.3
 import net.kyrptonaught.quickshulker.menu.ExtraGridTypes;
import net.kyrptonaught.quickshulker.api.ComposterInventory;
import net.kyrptonaught.quickshulker.api.CauldronInventory;
import net.kyrptonaught.quickshulker.menu.ComposterMenu;
import net.kyrptonaught.quickshulker.menu.CauldronMenu;
import net.minecraft.server.level.ServerLevel;
//#endif
//#if MC >= 26.3
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.kyrptonaught.quickshulker.api.ComposterInventory;
//$$ import net.kyrptonaught.quickshulker.menu.CauldronMenu;
//$$ import net.kyrptonaught.quickshulker.menu.ComposterMenu;
//$$ import net.kyrptonaught.quickshulker.network.OpenCustomScreenPacket;
//$$ import net.minecraft.server.level.ServerLevel;
//#endif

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
        register(() -> options.quickChest, Blocks.CHEST, "container.chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickTrappedChest, Blocks.TRAPPED_CHEST, "container.chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickHopper, Blocks.HOPPER, "container.hopper",
                null, null, Kind.HOPPER);
        register(() -> options.quickDropper, Blocks.DROPPER, "container.dropper",
                null, null, Kind.DISPENSER);
        register(() -> options.quickDispenser, Blocks.DISPENSER, "container.dispenser",
                null, null, Kind.DISPENSER);
        register(() -> options.quickBarrel, Blocks.BARREL, "container.barrel",
                SoundEvents.BARREL_OPEN, SoundEvents.BARREL_CLOSE, Kind.CHEST);

        registerSecondBatch(options);
        registerCrafter(options);
//#if MC < 26.3
        // 26.1/26.2 的第三批虚拟网格仍用自建菜单类型注册
        net.kyrptonaught.quickshulker.menu.ExtraGridTypes.init();
        registerThirdBatch(options);
        registerComposterLegacy(options);
        registerCauldronLegacy(options);
        //#endif
        //#if MC >= 26.3
        //$$ // 26.3 起不再注册任何自定义 MenuType，改用原版菜单 + 自定义界面包（修复未装模组客户端进服失败）
        //$$ registerThirdBatch(options);
        //$$ registerComposter(options);
        //$$ registerCauldron(options);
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
                .extraContainer()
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

    /** 第二批：所有铜箱子（氧化/打蜡变体按注册表 id 扫描全部覆盖）、漏斗矿车、运输矿车、全部运输船。 */
    private static void registerSecondBatch(ConfigOptions options) {
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null || !id.getPath().endsWith("copper_chest")) continue;
            if (!(item instanceof BlockItem blockItem)) continue;
            Block block = blockItem.getBlock();
            boolean oxidized = id.getPath().contains("oxidized");
            boolean weathered = id.getPath().contains("weathered");
            SoundEvent open = oxidized ? SoundEvents.COPPER_CHEST_OXIDIZED_OPEN : weathered ? SoundEvents.COPPER_CHEST_WEATHERED_OPEN : SoundEvents.COPPER_CHEST_OPEN;
            SoundEvent close = oxidized ? SoundEvents.COPPER_CHEST_OXIDIZED_CLOSE : weathered ? SoundEvents.COPPER_CHEST_WEATHERED_CLOSE : SoundEvents.COPPER_CHEST_CLOSE;
            register(() -> options.quickCopperChest, item, block, stack -> Component.translatable("container.chest"), open, close, Kind.CHEST);
        }
        register(() -> options.quickHopperMinecart, Items.HOPPER_MINECART, null, ItemStack::getHoverName, null, null, Kind.HOPPER);
        register(() -> options.quickChestMinecart, Items.CHEST_MINECART, null, ItemStack::getHoverName, null, null, Kind.CHEST);
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) continue;
            String path = id.getPath();
            if (!path.endsWith("_chest_boat") && !path.endsWith("_chest_raft")) continue;
            register(() -> options.quickChestBoat, item, null, ItemStack::getHoverName, null, null, Kind.CHEST);
        }
    }
    
    /** 第四批：合成器（Crafter）—— 沿用原版 CrafterMenu / CrafterScreen，物品组件持久化见 ItemCrafterBlockEntity。 */
    private static void registerCrafter(ConfigOptions options) {
        new QuickOpenableRegistry.Builder()
                .setItemInstance(Items.CRAFTER)
                .canOpen(() -> options.quickCrafter)
                .extraContainer()
                .creativeOnly()
                .supportsBundleing(false)
                .setOpenAction((player, stack) -> {
                    if (!(player instanceof ServerPlayer sp) || !sp.isCreative()) return;
                    sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
                        RegistryAccess reg = p.level().registryAccess();
                        ItemCrafterBlockEntity crafter = new ItemCrafterBlockEntity(stack, reg, () -> syncBack(sp));
                        return crafter.createMenu(syncId, inv);
                    }, Component.translatable("container.crafter")));
                })
                .register();
    }

//#if MC < 26.3
    /** 第三批（26.1/26.2 旧路径）：展示架（全部变体）、讲台、雕纹书架、唱片机、饰纹陶罐、盔甲架、动力矿车 —— 用自建虚拟网格界面承载。 */
    private static void registerThirdBatch(ConfigOptions options) {
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null || !id.getPath().endsWith("_shelf")) continue;
            if (!(item instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof EntityBlock)) continue;
            registerObject(() -> options.quickShelf, item, blockItem.getBlock(), ExtraObjectInventory.Kind.SHELF);
        }
        registerObject(() -> options.quickLectern, Items.LECTERN, Blocks.LECTERN, ExtraObjectInventory.Kind.LECTERN);
        registerObject(() -> options.quickChiseledBookshelf, Items.CHISELED_BOOKSHELF, Blocks.CHISELED_BOOKSHELF, ExtraObjectInventory.Kind.CHISELED);
        registerObject(() -> options.quickJukebox, Items.JUKEBOX, Blocks.JUKEBOX, ExtraObjectInventory.Kind.JUKEBOX);
        registerObject(() -> options.quickDecoratedPot, Items.DECORATED_POT, Blocks.DECORATED_POT, ExtraObjectInventory.Kind.POT);
        registerObject(() -> options.quickArmorStand, Items.ARMOR_STAND, null, ExtraObjectInventory.Kind.ARMOR_STAND);
        registerObject(() -> options.quickFurnaceMinecart, Items.FURNACE_MINECART, null, ExtraObjectInventory.Kind.FURNACE_MINECART);
    }
    
    private static void registerObject(BooleanSupplier enabled, Item item, Block block, ExtraObjectInventory.Kind kind) {
        // 唱片机已改为生存可用；第三批其余对象仍仅创造模式可用
        boolean survival = kind == ExtraObjectInventory.Kind.JUKEBOX;
        QuickOpenableRegistry.Builder builder = new QuickOpenableRegistry.Builder()
                .setItemInstance(item)
                .canOpen(enabled)
                .extraContainer()
                .supportsBundleing(false);
        if (!survival) builder.creativeOnly();
        builder.setOpenAction((player, stack) -> {
                    if (!(player instanceof ServerPlayer sp) || (!survival && !sp.isCreative())) return;
                    sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
                        RegistryAccess reg = p.level().registryAccess();
                        Object target = createObjectTarget(item, block, kind, p);
                        ExtraGridLayout layout = ExtraGridLayout.forKind(kind);
                        ExtraObjectInventory owned = new ExtraObjectInventory(layout.slotCount(), stack, target, kind, reg, () -> syncBack(sp), sp);
                        return new ExtraGridMenu(ExtraGridTypes.typeFor(layout), syncId, inv, owned, layout);
                    }, stack.getHoverName()));
                })
                .register();
    }
    
    /** 菜单用的临时目标对象（不加入世界）：盔甲架/矿车/船用实体，方块容器用方块实体。 */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object createObjectTarget(Item item, Block block, ExtraObjectInventory.Kind kind, Player player) {
        if (block == null && kind == ExtraObjectInventory.Kind.ARMOR_STAND) {
            EntityType type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("minecraft", "armor_stand"));
            return new ArmorStand(type, player.level());
        }
        if (block == null) {
            Entity target = createVehicle(item, player.level());
            if (target == null) throw new IllegalStateException("No entity for " + item);
            return target;
        }
        BlockEntity be = ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
        if (be == null) throw new IllegalStateException("No block entity for " + item);
        return be;
    }
    //#endif

    //#if MC >= 26.3
    //$$ /** 第三批（26.3+）：展示架、讲台、雕纹书架、唱片机、饰纹陶罐、盔甲架、动力矿车 —— 自建虚拟网格菜单/界面，菜单类型借用原版 GENERIC_9x3。 */
    //$$ private static void registerThirdBatch(ConfigOptions options) {
    //$$     for (Item item : BuiltInRegistries.ITEM) {
    //$$         Identifier id = BuiltInRegistries.ITEM.getKey(item);
    //$$         if (id == null || !id.getPath().endsWith("_shelf")) continue;
    //$$         if (!(item instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof EntityBlock)) continue;
    //$$         registerObject(() -> options.quickShelf, item, blockItem.getBlock(), ExtraObjectInventory.Kind.SHELF);
    //$$     }
    //$$     registerObject(() -> options.quickLectern, Items.LECTERN, Blocks.LECTERN, ExtraObjectInventory.Kind.LECTERN);
    //$$     registerObject(() -> options.quickChiseledBookshelf, Items.CHISELED_BOOKSHELF, Blocks.CHISELED_BOOKSHELF, ExtraObjectInventory.Kind.CHISELED);
    //$$     registerObject(() -> options.quickJukebox, Items.JUKEBOX, Blocks.JUKEBOX, ExtraObjectInventory.Kind.JUKEBOX);
    //$$     registerObject(() -> options.quickDecoratedPot, Items.DECORATED_POT, Blocks.DECORATED_POT, ExtraObjectInventory.Kind.POT);
    //$$     registerObject(() -> options.quickArmorStand, Items.ARMOR_STAND, null, ExtraObjectInventory.Kind.ARMOR_STAND);
    //$$     registerObject(() -> options.quickFurnaceMinecart, Items.FURNACE_MINECART, null, ExtraObjectInventory.Kind.FURNACE_MINECART);
    //$$ }
    //$$
    //$$ /** 按对象种类选虚拟网格布局并把菜单槽位映射到真实对象；打开后用原版 GENERIC_9x3 作菜单载体 + 自定义界面包。 */
    //$$ private static void registerObject(BooleanSupplier enabled, Item item, Block block, ExtraObjectInventory.Kind kind) {
    //$$     // 唱片机已改为生存可用；第三批其余对象仍仅创造模式可用
    //$$     boolean survival = kind == ExtraObjectInventory.Kind.JUKEBOX;
    //$$     QuickOpenableRegistry.Builder builder = new QuickOpenableRegistry.Builder()
    //$$             .setItemInstance(item)
    //$$             .canOpen(enabled)
    //$$             .extraContainer()
    //$$             .supportsBundleing(false);
    //$$     if (!survival) builder.creativeOnly();
    //$$     builder.setOpenAction((player, stack) -> {
    //$$                 if (!(player instanceof ServerPlayer sp) || (!survival && !sp.isCreative())) return;
    //$$                 ExtraGridLayout layout = ExtraGridLayout.forKind(kind);
    //$$                 // 先预告自定义界面，再 openMenu：客户端在 OpenScreen 处理开头直接接管，初始槽位/数据包落在正确菜单上
    //$$                 OpenCustomScreenPacket.send(sp, OpenCustomScreenPacket.KIND_EXTRA_GRID, layout.ordinal());
    //$$                 sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
    //$$                     RegistryAccess reg = p.level().registryAccess();
    //$$                     Object target = createObjectTarget(item, block, kind, p);
    //$$                     ExtraObjectInventory owned = new ExtraObjectInventory(layout.slotCount(), stack, target, kind, reg, () -> syncBack(sp), sp);
    //$$                     return new ExtraGridMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x3, syncId, inv, owned, layout);
    //$$                 }, stack.getHoverName()));
    //$$             })
    //$$             .register();
    //$$ }
    //$$
    //$$ /** 第四批：堆肥桶（仅 26.3+：可堆肥判定走 26.3 的数据驱动 compostable 组件）。 */
    //$$ private static void registerComposter(ConfigOptions options) {
    //$$     new QuickOpenableRegistry.Builder()
    //$$             .setItemInstance(Items.COMPOSTER)
    //$$             .canOpen(() -> options.quickComposter)
    //$$             .extraContainer()
    //$$             .supportsBundleing(false)
    //$$             .setOpenAction((player, stack) -> {
    //$$                 if (!(player instanceof ServerPlayer sp)) return;
    //$$                 OpenCustomScreenPacket.send(sp, OpenCustomScreenPacket.KIND_COMPOSTER, 0);
    //$$                 sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
    //$$                     ServerLevel level = sp.level();
    //$$                     ComposterInventory composter = new ComposterInventory(stack, level, sp, () -> syncBack(sp));
    //$$                     return new ComposterMenu(syncId, inv, composter, composter);
    //$$                 }, stack.getHoverName()));
    //$$             })
    //$$             .register();
    //$$ }
    //$$
    //$$ /** 第四批：炼药锅（仅 26.3+，与堆肥桶相同的单槽界面；交互全部在 CauldronMenu 中处理）。 */
    //$$ private static void registerCauldron(ConfigOptions options) {
    //$$     new QuickOpenableRegistry.Builder()
    //$$             .setItemInstance(Items.CAULDRON)
    //$$             .canOpen(() -> options.quickCauldron)
    //$$             .extraContainer()
    //$$             .supportsBundleing(false)
    //$$             .setOpenAction((player, stack) -> {
    //$$                 if (!(player instanceof ServerPlayer sp)) return;
    //$$                 OpenCustomScreenPacket.send(sp, OpenCustomScreenPacket.KIND_CAULDRON, 0);
    //$$                 sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
    //$$                     CauldronInventory cauldron = new CauldronInventory(stack, () -> syncBack(sp));
    //$$                     return new CauldronMenu(syncId, inv, cauldron, cauldron);
    //$$                 }, stack.getHoverName()));
    //$$             })
    //$$             .register();
    //$$ }
    //$$ /** 菜单用的临时目标对象（不加入世界）：盔甲架/矿车/船用实体，方块容器用方块实体。 */
    //$$ @SuppressWarnings({"rawtypes", "unchecked"})
    //$$ private static Object createObjectTarget(Item item, Block block, ExtraObjectInventory.Kind kind, Player player) {
    //$$     if (block == null && kind == ExtraObjectInventory.Kind.ARMOR_STAND) {
    //$$         EntityType type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("minecraft", "armor_stand"));
    //$$         return new ArmorStand(type, player.level());
    //$$     }
    //$$     if (block == null) {
    //$$         Entity target = createVehicle(item, player.level());
    //$$         if (target == null) throw new IllegalStateException("No entity for " + item);
    //$$         return target;
    //$$     }
    //$$     BlockEntity be = ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
    //$$     if (be == null) throw new IllegalStateException("No block entity for " + item);
    //$$     return be;
    //$$ }
    //#endif

    /**
     * 实体容器的空实体实例（不加入世界）：按物品 id 取同名的实体类型（hopper_minecart / chest_minecart / *_chest_boat / bamboo_chest_raft），
     * 26.x 的实体包是 world.entity.vehicle.minecart / world.entity.vehicle.boat。旧版本没有这批容器，返回 null。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static net.minecraft.world.entity.Entity createVehicle(Item item, net.minecraft.world.level.Level level) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null) return null;
        EntityType type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(id.getNamespace(), id.getPath()));
        if (type == null) return null;
        if (item == Items.HOPPER_MINECART) return new MinecartHopper(type, level);
        if (item == Items.CHEST_MINECART) return new MinecartChest(type, level);
        if (item == Items.FURNACE_MINECART) return new MinecartFurnace(type, level);
        if (id.getPath().endsWith("_chest_raft")) return new ChestRaft(type, level, () -> item);
        return new ChestBoat(type, level, () -> item);
    }

    /**
     * 当前 MC 版本的物品注册表里是否存在路径满足条件的物品（运行时判断，不写死版本号）。
     * 配置菜单的物品行只按这个结果决定是否出现：该版本有的物品尽量全部出现，该版本没加入的物品（没有任何对应注册项）就不出现。
     */
    private static boolean hasItem(java.util.function.Predicate<String> pathMatcher) {
        for (Item item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (id != null && "minecraft".equals(id.getNamespace()) && pathMatcher.test(id.getPath())) return true;
        }
        return false;
    }

    /** 开关行辅助：仅当该版本注册表里存在对应物品时才添加；无注释。 */
    private static void addSwitchIfItemExists(SubItem<Boolean> group, String translationKey, java.util.function.Predicate<String> pathMatcher, boolean current, java.util.function.Consumer<Boolean> setter) {
        if (!hasItem(pathMatcher)) return;
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable(translationKey), current, true), setter));
    }

    /**
     * 物品 → 额外（追加彩蛋容器）/ 创造 区的开关行（均无注释）；仅在 /uqs UnperGG 触发后调用。
     * 每一行都按“当前 MC 版本注册表里是否存在该物品”决定是否显示：低版本没有加入的物品自动不出现，存在的都尽量显示。
     */
    public static void addMenuItems(SubItem<Boolean> extraGroup, SubItem<Boolean> creativeGroup, ConfigOptions options) {
        addSwitchIfItemExists(extraGroup, "key.quickshulker.config.quickJukebox", p -> p.equals("jukebox"), options.quickJukebox, value -> options.quickJukebox = value);
        addSwitchIfItemExists(extraGroup, "key.quickshulker.config.quickComposter", p -> p.equals("composter"), options.quickComposter, value -> options.quickComposter = value);
        addSwitchIfItemExists(extraGroup, "key.quickshulker.config.quickCauldron", p -> p.equals("cauldron"), options.quickCauldron, value -> options.quickCauldron = value);
        // 创造区顺序：箱子，木桶，铜箱子，陷阱箱，漏斗，投掷器，发射器，合成器，讲台，展示架，雕纹书架，饰纹陶罐，盔甲架，漏斗矿车，运输矿车，运输船
        addSwitchIfItemExists(creativeGroup, "block.minecraft.chest", p -> p.equals("chest"), options.quickChest, value -> options.quickChest = value);
        addSwitchIfItemExists(creativeGroup, "block.minecraft.barrel", p -> p.equals("barrel"), options.quickBarrel, value -> options.quickBarrel = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickCopperChest", p -> p.endsWith("copper_chest"), options.quickCopperChest, value -> options.quickCopperChest = value);
        addSwitchIfItemExists(creativeGroup, "block.minecraft.trapped_chest", p -> p.equals("trapped_chest"), options.quickTrappedChest, value -> options.quickTrappedChest = value);
        addSwitchIfItemExists(creativeGroup, "block.minecraft.hopper", p -> p.equals("hopper"), options.quickHopper, value -> options.quickHopper = value);
        addSwitchIfItemExists(creativeGroup, "block.minecraft.dropper", p -> p.equals("dropper"), options.quickDropper, value -> options.quickDropper = value);
        addSwitchIfItemExists(creativeGroup, "block.minecraft.dispenser", p -> p.equals("dispenser"), options.quickDispenser, value -> options.quickDispenser = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickCrafter", p -> p.equals("crafter"), options.quickCrafter, value -> options.quickCrafter = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickLectern", p -> p.equals("lectern"), options.quickLectern, value -> options.quickLectern = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickShelf", p -> p.endsWith("_shelf") && !p.endsWith("bookshelf"), options.quickShelf, value -> options.quickShelf = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickChiseledBookshelf", p -> p.equals("chiseled_bookshelf"), options.quickChiseledBookshelf, value -> options.quickChiseledBookshelf = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickDecoratedPot", p -> p.equals("decorated_pot"), options.quickDecoratedPot, value -> options.quickDecoratedPot = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickArmorStand", p -> p.equals("armor_stand"), options.quickArmorStand, value -> options.quickArmorStand = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickHopperMinecart", p -> p.equals("hopper_minecart"), options.quickHopperMinecart, value -> options.quickHopperMinecart = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickChestMinecart", p -> p.equals("chest_minecart"), options.quickChestMinecart, value -> options.quickChestMinecart = value);
        addSwitchIfItemExists(creativeGroup, "key.quickshulker.config.quickChestBoat", p -> p.endsWith("_chest_boat") || p.endsWith("_chest_raft"), options.quickChestBoat, value -> options.quickChestBoat = value);
    }

    //#if MC < 26.3
    private static void registerComposterLegacy(ConfigOptions options) {
        new QuickOpenableRegistry.Builder()
                .setItemInstance(net.minecraft.world.item.Items.COMPOSTER)
                .canOpen(() -> options.quickComposter)
                .extraContainer()
                .supportsBundleing(false)
                .setOpenAction((player, stack) -> {
                    if (!(player instanceof ServerPlayer sp)) return;
                    sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
                        ServerLevel level = (ServerLevel) p.level();
                        ComposterInventory composter = new ComposterInventory(stack, level, sp, () -> syncBack(sp));
                        return new ComposterMenu(ExtraGridTypes.COMPOSTER, syncId, inv, composter, composter);
                    }, stack.getHoverName()));
                })
                .register();
    }

    private static void registerCauldronLegacy(ConfigOptions options) {
        new QuickOpenableRegistry.Builder()
                .setItemInstance(net.minecraft.world.item.Items.CAULDRON)
                .canOpen(() -> options.quickCauldron)
                .extraContainer()
                .supportsBundleing(false)
                .setOpenAction((player, stack) -> {
                    if (!(player instanceof ServerPlayer sp)) return;
                    sp.openMenu(new SimpleMenuProvider((syncId, inv, p) -> {
                        CauldronInventory cauldron = new CauldronInventory(stack, () -> syncBack(sp));
                        return new CauldronMenu(ExtraGridTypes.CAULDRON, syncId, inv, cauldron, cauldron);
                    }, stack.getHoverName()));
                })
                .register();
    }
    //#endif
}
