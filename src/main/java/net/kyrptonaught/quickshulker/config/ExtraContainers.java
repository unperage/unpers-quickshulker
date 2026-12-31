// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.items.BooleanItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.SubItem;
import net.kyrptonaught.quickshulker.api.BlockNbtInventory;
import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
import net.kyrptonaught.quickshulker.api.ServerRules;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
//#if MC >= 26.2
//$$ import net.minecraft.world.level.block.entity.BlockEntityTypes;
//#endif

import java.util.function.BooleanSupplier;

/**
 * Extra containers unlocked by the {@code /uqs UnperGG} easter egg.
 * <p>
 * Nothing here is available until the egg has fired ({@link ConfigOptions#unperGG}): the containers are only registered
 * (and only listed under 物品 → 额外) once that flag is set. This class is the single place holding the list, so the
 * registration in {@code QuickShulkerMod}, the menu rows built by {@link ModConfigMenu} and the switch indices all
 * grow from the same table.
 * <p>
 * 第一批（方块容器，全部仅创造模式可用）：
 * <ul>
 *   <li>箱子、陷阱箱、木桶：27 格，箱子界面</li>
 *   <li>漏斗：5 格，漏斗界面</li>
 *   <li>投掷器、发射器：9 格，发射器界面</li>
 * </ul>
 * 它们的共同特性：快捷打开后往里放物品，内容会写回物品的 {@code minecraft:block_entity_data} 组件
 * （{@link BlockNbtInventory}），也就是得到“带相应方块 NBT 的容器”——放置后里面的物品还在。
 */
public final class ExtraContainers {

    private ExtraContainers() {
    }

    /** 这六种方块物品各自对应的界面种类。 */
    private enum Kind {CHEST, HOPPER, DISPENSER}

    // 26.2 起方块实体类型的静态常量从 BlockEntityType 搬到了 BlockEntityTypes；旧版本仍是 BlockEntityType.XXX。
    //#if MC >= 26.2
    //$$ private static final BlockEntityType<?> CHEST_TYPE = BlockEntityTypes.CHEST;
    //$$ private static final BlockEntityType<?> TRAPPED_CHEST_TYPE = BlockEntityTypes.TRAPPED_CHEST;
    //$$ private static final BlockEntityType<?> HOPPER_TYPE = BlockEntityTypes.HOPPER;
    //$$ private static final BlockEntityType<?> DROPPER_TYPE = BlockEntityTypes.DROPPER;
    //$$ private static final BlockEntityType<?> DISPENSER_TYPE = BlockEntityTypes.DISPENSER;
    //$$ private static final BlockEntityType<?> BARREL_TYPE = BlockEntityTypes.BARREL;
    //#else
    private static final BlockEntityType<?> CHEST_TYPE = BlockEntityType.CHEST;
    private static final BlockEntityType<?> TRAPPED_CHEST_TYPE = BlockEntityType.TRAPPED_CHEST;
    private static final BlockEntityType<?> HOPPER_TYPE = BlockEntityType.HOPPER;
    private static final BlockEntityType<?> DROPPER_TYPE = BlockEntityType.DROPPER;
    private static final BlockEntityType<?> DISPENSER_TYPE = BlockEntityType.DISPENSER;
    private static final BlockEntityType<?> BARREL_TYPE = BlockEntityType.BARREL;
    //#endif

    /**
     * Registers the first batch of extra containers. Called once from {@code QuickShulkerMod.registerProviders}, and only
     * does anything when the egg has already fired.
     */
    public static void registerProviders(ConfigOptions options) {
        // 这里故意不检查 options.unperGG：/uqs UnperGG 是客户端命令，只写客户端的配置；专用服务端自己的配置里
        // unperGG 永远是 false（而且选项菜单里也没有彩蛋开关）。按它门控会让服务端根本不认识这六个容器，
        // 客户端发出的打开请求被服务端静默丢弃 —— 表现就是“无法打开”。
        // 彩蛋只负责客户端是否显示 物品 → 额外 的菜单行（见 ModConfigMenu）；
        // 某玩家能否使用由 per-player 开关同步（ClientSwitches）与 creativeOnly 限制决定，服务端只按这两者放行。
        register(() -> options.quickChest, Blocks.CHEST, CHEST_TYPE, "block.minecraft.chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickTrappedChest, Blocks.TRAPPED_CHEST, TRAPPED_CHEST_TYPE, "block.minecraft.trapped_chest",
                SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, Kind.CHEST);
        register(() -> options.quickHopper, Blocks.HOPPER, HOPPER_TYPE, "block.minecraft.hopper",
                null, null, Kind.HOPPER);
        register(() -> options.quickDropper, Blocks.DROPPER, DROPPER_TYPE, "block.minecraft.dropper",
                null, null, Kind.DISPENSER);
        register(() -> options.quickDispenser, Blocks.DISPENSER, DISPENSER_TYPE, "block.minecraft.dispenser",
                null, null, Kind.DISPENSER);
        register(() -> options.quickBarrel, Blocks.BARREL, BARREL_TYPE, "block.minecraft.barrel",
                SoundEvents.BARREL_OPEN, SoundEvents.BARREL_CLOSE, Kind.CHEST);
    }

    private static void register(BooleanSupplier enabled, Block block, BlockEntityType<?> type, String titleKey,
                                 SoundEvent openSound, SoundEvent closeSound, Kind kind) {
        Item item = block.asItem();
        ServerRules.register(block, item);
        new QuickOpenableRegistry.Builder()
                // 按方块类注册（与工作台等普通容器一致）；六个方块类互不相同，不会互相覆盖
                .setItem(block.getClass())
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
                        BlockEntity blockEntity = BlockNbtInventory.create(type, block);
                        if (blockEntity == null) throw new IllegalStateException("No block entity for " + titleKey);
                        Container container = new BlockNbtInventory(stack, blockEntity, type, registries, () -> {
                            // 物品的 NBT 改了，让当前界面里的那个槽位立刻把新物品同步给客户端（创造物品栏/背包里看到的就是带 NBT 的容器）
                            if (!serverPlayer.hasDisconnected() && serverPlayer.containerMenu != null) {
                                serverPlayer.containerMenu.broadcastChanges();
                            }
                        });
                        return createMenu(kind, syncId, playerInventory, container);
                    }, Component.translatable(titleKey)));
                })
                .register();
    }

    private static AbstractContainerMenu createMenu(Kind kind, int syncId, net.minecraft.world.entity.player.Inventory inventory, Container container) {
        return switch (kind) {
            case HOPPER -> new HopperMenu(syncId, inventory, container);
            case DISPENSER -> new DispenserMenu(syncId, inventory, container);
            case CHEST -> ChestMenu.threeRows(syncId, inventory, container);
        };
    }

    /**
     * Adds the switch rows of the extra containers to the 物品 → 额外 group. Called only when the egg has fired.
     */
    public static void addMenuItems(SubItem<Boolean> group, ConfigOptions options) {
        Component tip = Component.translatable("key.quickshulker.config.tooltip.creativeOnly");
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.chest"), options.quickChest, true), value -> options.quickChest = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.trapped_chest"), options.quickTrappedChest, true), value -> options.quickTrappedChest = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.hopper"), options.quickHopper, true), value -> options.quickHopper = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.dropper"), options.quickDropper, true), value -> options.quickDropper = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.dispenser"), options.quickDispenser, true), value -> options.quickDispenser = value).setToolTip(tip));
        group.addConfigItem(ModConfigMenu.live(new BooleanItem(Component.translatable("block.minecraft.barrel"), options.quickBarrel, true), value -> options.quickBarrel = value).setToolTip(tip));
    }
}
