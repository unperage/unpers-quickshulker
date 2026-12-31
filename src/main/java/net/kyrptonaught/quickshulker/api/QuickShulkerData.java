// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.shulkerutils.ShulkerUtils;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class QuickShulkerData {
    public BiConsumer<Player, ItemStack> openConsumer;
    public boolean supportsBundleing = false;
    /**
     * Retained for source compatibility only - it is no longer consulted.
     * <p>
     * {@code Util.isOpenableItem} now requires exactly one item in the stack for every container, so stackable
     * containers (workbench, ender chest, ...) cannot be opened while more than one sits in the hand or the slot.
     * Opening one out of a stack would mean silently picking a copy and leaving the rest, which was never
     * intentional behaviour.
     */
    @Deprecated
    public boolean ignoreSingleStackCheck = false;
    /**
     * Evaluated on every lookup, not once at registration.
     * <p>
     * The "enabled items" config switches used to be read only while the registry was being filled at startup, so
     * turning an item off in the config screen had no effect until the game was restarted. Keeping the predicate on
     * the data lets {@code getQuickie} answer with the current setting instead of the one that was live at launch.
     */
    public java.util.function.BooleanSupplier canOpen = () -> true;

    public boolean canOpenInHand = true;
    /** 仅创造模式可用（额外容器：打开后把物品写入 NBT 的方块容器）。打开入口统一检查此标志。 */
    public boolean creativeOnly = false;
    /**
     * 放置优先（实体容器：运输船、矿车）。右键时如果准星正对着原版可放置的目标（船对着方块/水面、矿车对着铁轨），
     * 让原版执行放置而不是快捷打开界面；只有没有可放置目标时右键才打开界面。
     */
    public boolean placementFirst = false;
    /**
     * 仅限装了本模组（会发送 ClientSwitchesPacket 且能接收自定义界面包）的客户端使用：
     * 服务端遇到纯原版/未装模组客户端时直接拒绝打开（收纳袋界面走自定义 S2C 界面包，原版客户端不认识）。
     */
    public boolean requiresOurClient = false;
    /**
     * 彩蛋额外容器（第一批到第四批：箱子/漏斗/矿车/运输船/展示架/唱片机/堆肥桶/炼药锅等）。
     * 这些容器仅在玩家客户端的 {@code unperGG} 为 true 时可用，与游戏模式无关；见 {@code Util.unperGGLocked}。
     */
    public boolean extraContainer = false;
    BiFunction<Player, ItemStack, Container> bundleInvGetter;
    BiFunction<ItemStack, Boolean, SoundEvent> soundGetter;
    CanBundleInsertItemFunction canBundleInsertItem;

    public QuickShulkerData() {

    }

    public QuickShulkerData(BiConsumer<Player, ItemStack> openConsumer, Boolean supportsBundleing) {
        this.openConsumer = openConsumer;
        this.supportsBundleing = supportsBundleing;
    }

    public QuickShulkerData(BiConsumer<Player, ItemStack> openConsumer, Boolean supportsBundleing, Boolean ignoreSingleStackCheck) {
        this.openConsumer = openConsumer;
        this.supportsBundleing = supportsBundleing;
        this.ignoreSingleStackCheck = ignoreSingleStackCheck;
    }

    public Container getInventory(Player player, ItemStack stack) {
        if (bundleInvGetter != null) return bundleInvGetter.apply(player, stack);
        return ShulkerUtils.getInventoryFromShulker(stack);
    }

    public SoundEvent getSound(ItemStack stack, boolean isOpenSound){
        return soundGetter == null ? null : soundGetter.apply(stack, isOpenSound);
    }

    public boolean canBundleInsertItem(Player player, Container inventory, ItemStack hostStack, ItemStack insertStack) {
        if (canBundleInsertItem != null)
            return canBundleInsertItem.canBundleInsertItem(player, inventory, hostStack, insertStack);
        return !ShulkerUtils.isShulkerItem(insertStack);
    }

    public static class QuickEnderData extends QuickShulkerData {
        public QuickEnderData() {
            super();
            canBundleInsertItem = CanBundleInsertItemFunction.ALWAYS;
        }

        public QuickEnderData(BiConsumer<Player, ItemStack> openConsumer, Boolean supportsBundleing) {
            super(openConsumer, supportsBundleing);
            canBundleInsertItem = CanBundleInsertItemFunction.ALWAYS;
        }

        public QuickEnderData(BiConsumer<Player, ItemStack> openConsumer, Boolean supportsBundleing, Boolean ignoreSingleStackCheck) {
            super(openConsumer, supportsBundleing, ignoreSingleStackCheck);
            canBundleInsertItem = CanBundleInsertItemFunction.ALWAYS;
        }

        public Container getInventory(Player player, ItemStack stack) {
            if (!QuickShulkerMod.getConfig().quickEChest)
                return null;
            return player.getEnderChestInventory();
        }
    }
}
