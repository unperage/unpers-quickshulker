// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class QuickOpenableRegistry {
    private static final HashMap<Class<? extends ItemLike>, QuickShulkerData> quickies = new HashMap<>();
    /** 按物品实例精确注册的条目（矿车/运输船/铜箱子等共享物品类或方块类的变体）。优先于按类查找。 */
    private static final HashMap<Item, QuickShulkerData> ITEM_QUICKIES = new HashMap<>();

    public static QuickShulkerData getQuickie(ItemLike item) {
        // The enabled switches are read here, on every lookup, so toggling an item off in the config screen takes
        // effect immediately instead of at the next restart.
        QuickShulkerData data = getQuickieRaw(item);
        if (data != null && !data.canOpen.getAsBoolean()) return null;
        return data;
    }

    /**
     * The registered data without consulting the enabled switches.
     * <p>
     * Needed to tell "this item was never a container" apart from "this item is a container the player turned off".
     * The two cases have to behave differently on the client: the latter must swallow the right-click, otherwise the
     * client reports PASS, vanilla sends the use-item packet anyway, and the server - which has its own config file -
     * happily opens the menu the player disabled locally.
     */
    public static QuickShulkerData getQuickieRaw(ItemLike item) {
        if (item instanceof Item exact) {
            QuickShulkerData byItem = ITEM_QUICKIES.get(exact);
            if (byItem != null) return byItem;
        }
        if (item instanceof BlockItem) {
            QuickShulkerData byBlock = quickies.get(((BlockItem) item).getBlock().getClass());
            if (byBlock != null) return byBlock;
        }
        return quickies.get(item.getClass());
    }

    public static void register(Class<? extends ItemLike> quickItem, QuickShulkerData quickShulkerData) {
        quickies.put(quickItem, quickShulkerData);
    }

    /** 按物品实例精确注册一个可快捷打开的容器。 */
    public static void register(Item quickItem, QuickShulkerData quickShulkerData) {
        ITEM_QUICKIES.put(quickItem, quickShulkerData);
    }

    @Deprecated
    public static void register(Class<? extends ItemLike> quickItem, Boolean requiresSingularStack, Boolean supportsBundleing, BiConsumer<Player, ItemStack> consumer) {
        register(quickItem, new QuickShulkerData(consumer, supportsBundleing));
    }

    @Deprecated
    public static void register(Class<? extends ItemLike> quickItem, Boolean supportsBundleing, BiConsumer<Player, ItemStack> consumer) {
        register(quickItem, new QuickShulkerData(consumer, supportsBundleing));
    }

    @Deprecated
    public static void register(Class<? extends ItemLike> quickItem, BiConsumer<Player, ItemStack> consumer) {
        register(quickItem, new QuickShulkerData(consumer, false));
    }

    @SafeVarargs
    @Deprecated
    public static void register(BiConsumer<Player, ItemStack> consumer, Class<? extends ItemLike>... quickItems) {
        for (Class<? extends ItemLike> block : quickItems) {
            register(block, consumer);
        }
    }

    public static class Builder {
        private final List<Class<? extends ItemLike>> quickItems = new ArrayList<>();
        private final List<Item> quickItemInstances = new ArrayList<>();
        private final QuickShulkerData qsdata;

        public Builder() {
            qsdata = new QuickShulkerData();
        }

        public Builder(QuickShulkerData qsdata) {
            this.qsdata = qsdata;
        }

        public void register() {
            for (Class<? extends ItemLike> quickItem : quickItems)
                QuickOpenableRegistry.register(quickItem, qsdata);
            for (Item quickItem : quickItemInstances)
                QuickOpenableRegistry.register(quickItem, qsdata);
        }

        /** 按物品实例精确注册（不会波及同类的其它物品，例如矿车类里的普通矿车）。 */
        @SafeVarargs
        public final Builder setItemInstance(Item... items) {
            this.quickItemInstances.addAll(List.of(items));
            return this;
        }

        @SafeVarargs
        public final Builder setItem(Class<? extends ItemLike>... quickItems) {
            this.quickItems.addAll(List.of(quickItems));
            return this;
        }

        public Builder setOpenAction(BiConsumer<Player, ItemStack> openAction) {
            qsdata.openConsumer = openAction;
            return this;
        }

        public Builder getSound(BiFunction<ItemStack, Boolean, SoundEvent> getSound){
            qsdata.soundGetter = getSound;
            return this;
        }

        public Builder supportsBundleing(Boolean supportsBundleing) {
            qsdata.supportsBundleing = supportsBundleing;
            return this;
        }

        public Builder getBundleInv(BiFunction<Player, ItemStack, Container> getBundleInv) {
            qsdata.bundleInvGetter = getBundleInv;
            return this;
        }

        public Builder canBundleInsertItem(CanBundleInsertItemFunction canBundleInsertItem) {
            qsdata.canBundleInsertItem = canBundleInsertItem;
            return this;
        }

        public Builder canOpenInHand(boolean canOpenInHand) {
            qsdata.canOpenInHand = canOpenInHand;
            return this;
        }

        /** 该容器只在创造模式可用；生存模式下客户端与服务端都不响应打开。 */
        public Builder creativeOnly() {
            qsdata.creativeOnly = true;
            return this;
        }

        /** 右键放置优先：准星对着可放置目标时让原版放置（运输船/矿车），否则才快捷打开。 */
        public Builder placementFirst() {
            qsdata.placementFirst = true;
            return this;
        }

        /** 仅允许装了本模组并能接收自定义界面包的客户端打开（收纳袋）。 */
        public Builder requiresOurClient() {
            qsdata.requiresOurClient = true;
            return this;
        }

        /** 彩蛋额外容器：受 unperGG 门控，unperGG 为 false 时任何游戏模式都不能快捷打开。 */
        public Builder extraContainer() {
            qsdata.extraContainer = true;
            return this;
        }

        /** Predicate read on every lookup; return false to make the item behave as if it were not registered. */
        public Builder canOpen(java.util.function.BooleanSupplier canOpen) {
            qsdata.canOpen = canOpen;
            return this;
        }

        /**
         * Kept so existing addons still compile. Has no effect any more: {@code Util.isOpenableItem} requires exactly
         * one item in the stack for every container, regardless of this flag.
         */
        @SuppressWarnings("deprecation")
        public Builder ignoreSingleStackCheck(Boolean ignoreSingleStackCheck) {
            qsdata.ignoreSingleStackCheck = ignoreSingleStackCheck;
            return this;
        }
    }
}
