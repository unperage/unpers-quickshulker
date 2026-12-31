// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.network.OpenInventoryPacket;
import net.kyrptonaught.quickshulker.util.NestedMenus;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public class Util {

    public static void openItem(Player player, int invSlot, boolean nest, boolean fromScreen) {
        if (ItemInventoryContainer.isMenuSlot(invSlot)) {
            openItemFromMenuSlot(player, ItemInventoryContainer.menuSlotOf(invSlot), nest, fromScreen);
            return;
        }
        if (invSlot < 0 || invSlot >= player.containerMenu.slots.size()) {
            System.out.println("[Unper's QuickShulker]: unknown slot opened");
            return;
        }
        openItem(player, invSlot, player.containerMenu.slots.get(invSlot).getContainerSlot(), nest, fromScreen);
    }

    /**
     * Opens an openable item that sits in any slot of the current menu instead of the player inventory: a
     * chest, an ender chest, or a container that was itself quick-opened. The stack is read from the menu
     * slot, and the used-slot marker stores that menu slot, so closing and the "item vanished" guard keep
     * working the same way they do for the inventory path.
     */
    /** TEMPORARY: guard tracing is on by default while the container-drop issue is being chased. */
    private static final boolean DEBUG_GUARD = false;

    public static void openItemFromMenuSlot(Player player, int menuSlotIndex, boolean nest, boolean fromScreen) {
        if (menuSlotIndex < 0 || menuSlotIndex >= player.containerMenu.slots.size()) {
            return;
        }
        Slot sourceSlot = player.containerMenu.slots.get(menuSlotIndex);
        ItemStack stack = sourceSlot.getItem();
        if (stack.isEmpty()) {
            return;
        }
        int marker = ItemInventoryContainer.encodeMenuSlot(menuSlotIndex);
        // The used-slot marker only makes sense for the player inventory path, where it is a real inventory
        // index. A menu slot marker is negative; comparing two of them made every click on the same index look
        // like "right click to close", which closed the container and dropped the player into their inventory.
        int usedSlot = ((ItemInventoryContainer) player.containerMenu).QS$getUsedSlotInPlayerInv();
        if (usedSlot >= 0 && marker == usedSlot) {
            ((ServerPlayer) player).closeContainer();
            OpenInventoryPacket.send((ServerPlayer) player);
            return;
        }
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
        if (qsData == null) {
            return;
        }
        // 仅创造模式可用的容器（额外容器）：生存模式直接拒绝打开
        if (qsData.creativeOnly && !player.isCreative()) {
            return;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            // 一次 getKey/toString 供两项校验共用（高频打开时不再重复分配标识符字符串）
            String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (!ServerRules.isAllowed(itemId)) {
                return;
            }
            if (!ClientSwitches.allowsItem(serverPlayer, stack.getItem())) {
                if (DEBUG_GUARD) {
                    System.out.println("[QS-GUARD] server denied by client switches: " + itemId);
                }
                return;
            }
        }
        if (player instanceof ServerPlayer sp) {
            if (nest) {
                NestedMenus.captureCurrent(sp, nest, fromScreen);
                NestedMenus.beginOpening(sp);
            } else {
                // 记忆容器关闭是默认情况：等价于原来 captureCurrent(nest=false) 的清理，但省去一次方法调用
                NestedMenus.clear(sp);
            }
        }
        try {
            qsData.openConsumer.accept(player, stack);
        } finally {
            if (player instanceof ServerPlayer sp && nest) NestedMenus.endOpening(sp);
        }
        // A container opened from another container has no player-inventory slot, so the "right click the
        // opened shulker to close it" gesture must stay off for this menu.
        ((ItemInventoryContainer) player.containerMenu).QS$setUsedSlot(-1);
        ((ItemInventoryContainer) player.containerMenu).QS$setQuickOpened(true);
        // No "item vanished" listener here: sourceSlot belongs to the menu that openMenu just closed, so its
        // getItem() reads empty right away and the guard would close the new container on the spot. The stack
        // lives in another container, which cannot lose it by opening it, so the guard is not needed at all.
    }

    /**
     * Re-opens a stack that sits in a plain {@link Container} - used when the nested screen stack restores a
     * previous level that was itself a quick-opened container.
     */
    public static void openItemFromContainer(ServerPlayer player, Container container, int containerSlot, boolean restoring) {
        if (container == null || containerSlot < 0 || containerSlot >= container.getContainerSize()) return;
        ItemStack stack = container.getItem(containerSlot);
        if (stack.isEmpty()) return;
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsData == null) return;
        if (qsData.creativeOnly && !player.isCreative()) return;
        if (!restoring) NestedMenus.captureCurrent(player, true, true);
        NestedMenus.beginOpening(player);
        try {
            qsData.openConsumer.accept(player, stack);
        } finally {
            NestedMenus.endOpening(player);
        }
    }

    public static void openItem(Player player, int invSlot, int playerInvIndex, boolean nest, boolean fromScreen) {
        if (DEBUG_GUARD) {
            System.out.println("[QS-GUARD] server Util.openItem ENTER invSlot=" + invSlot
                    + " playerInvIndex=" + playerInvIndex + " nest=" + nest + " fromScreen=" + fromScreen
                    + " menu=" + player.containerMenu.getClass().getSimpleName());
        }
        if (playerInvIndex == ((ItemInventoryContainer) player.containerMenu).QS$getUsedSlotInPlayerInv()) {
            ((ServerPlayer) player).closeContainer();
            OpenInventoryPacket.send((ServerPlayer) player);
            return;
        }
        ItemStack stack = player.getInventory().getItem(playerInvIndex);
        //stack.removeSubNbt(QuickShulkerMod.MOD_ID);
        // The server's own allow list, managed by /qs. Independent of the client config: the player decides what
        // they want, the server decides what is permitted here, and either can say no.
        if (player instanceof ServerPlayer serverPlayer) {
            // 一次 getKey/toString 供两项校验共用（高频打开时不再重复分配标识符字符串）
            String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (!ServerRules.isAllowed(itemId)) {
                if (DEBUG_GUARD) {
                    System.out.println("[QS-GUARD] server denied by /qs rules: " + stack.getItem());
                }
                return;
            }
            if (!ClientSwitches.allowsItem(serverPlayer, stack.getItem())) {
                if (DEBUG_GUARD) {
                    System.out.println("[QS-GUARD] server denied by client switches: " + itemId);
                }
                return;
            }
        }
        // Deliberately the raw lookup: the enabled switches live in each player's own config file, and this is the
        // server. The server's say comes from /uqs (ServerRules) and nothing else - reading getQuickie() here made the
        // server obey its own copy of the client's switches, which is why a client-disabled item still opened.
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
        if (DEBUG_GUARD) {
            System.out.println("[QS-GUARD] server Util.openItem stack=" + stack.getItem()
                    + " count=" + stack.getCount() + " qsData=" + (qsData == null ? "NULL(unregistered)" : "present")
                    + " serverAllowed=" + ServerRules.isAllowed(stack));
        }
        if (qsData != null) {
            // 仅创造模式可用的容器（额外容器）：生存模式直接拒绝打开（不能继续去标记菜单与挂监听器）
            if (qsData.creativeOnly && !player.isCreative()) {
                return;
            }
            if (player instanceof ServerPlayer sp) {
                if (nest) {
                    NestedMenus.captureCurrent(sp, nest, fromScreen);
                    NestedMenus.beginOpening(sp);
                } else {
                    // 记忆容器关闭是默认情况：等价于原来 captureCurrent(nest=false) 的清理，但省去一次方法调用
                    NestedMenus.clear(sp);
                }
            }
            try {
                qsData.openConsumer.accept(player, stack);
            } finally {
                if (player instanceof ServerPlayer sp && nest) NestedMenus.endOpening(sp);
            }
            ((ItemInventoryContainer) player.containerMenu).QS$setUsedSlot(playerInvIndex);
            ((ItemInventoryContainer) player.containerMenu).QS$setQuickOpened(true);
            player.containerMenu.addSlotListener(forceCloseScreenIfNotPresent(player, playerInvIndex, stack));
        }
    }

    public static Boolean isOpenableItem(ItemStack stack) {
        QuickShulkerData qsdata = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsdata == null) {
            if (DEBUG_GUARD) {
                System.out.println("[QS-GUARD] isOpenableItem " + stack.getItem()
                        + " -> FALSE (not registered, disabled, or unsupported menu)");
            }
            return false;
        }
        // 硬编码规则：只有单个物品的堆叠才能快捷打开（1 件，不可配置、不可用命令放宽）
        boolean result = stack.getCount() == 1;
        if (DEBUG_GUARD) {
            System.out.println("[QS-GUARD] isOpenableItem " + stack.getItem()
                    + " count=" + stack.getCount() + " -> " + result);
        }
        return result;
    }

    /**
     * 带玩家判断的可打开检查：{@code creativeOnly} 的容器只在创造模式可用。客户端所有“按键/点击打开”的入口都走这里。
     */
    public static boolean isOpenableItem(Player player, ItemStack stack) {
        if (!Boolean.TRUE.equals(isOpenableItem(stack))) return false;
        return !creativeOnlyBlocked(player, stack);
    }

    /**
     * 仅对 {@code placementFirst} 的实体容器（运输船、矿车）生效：玩家准星当前是否正对着原版能够放置的目标。
     * <ul>
     *   <li>运输船：对着方块或水面（射线命中 BLOCK）—— 原版会把船放到地面/水里；</li>
     *   <li>矿车：命中的方块是铁轨 —— 原版会把矿车放到铁轨上。</li>
     * </ul>
     * 返回 true 时右键必须交还原版放置，不能快捷打开；两边判定一致（客户端 let vanilla 执行，服务端收到 use 包同样放行）。
     */
    public static boolean vanillaPlacementAvailable(Player player, ItemStack stack) {
        QuickShulkerData data = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
        if (data == null || !data.placementFirst || player == null) return false;
        // 与虚拟原版 Item.getPlayerPOVHitResult 完全一致：视线向量用 calculateViewVector(xRot, yRot)，距离取玩家当前的方块交互距离
        // player.blockInteractionRange()（属性/客户端模组改了交互距离，这里跟着变，不写死格数）
        net.minecraft.world.phys.Vec3 from = player.getEyePosition();
        net.minecraft.world.phys.Vec3 to = from.add(player.calculateViewVector(player.getXRot(), player.getYRot()).scale(player.blockInteractionRange()));
        net.minecraft.world.phys.BlockHitResult hit = player.level().clip(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.ANY, player));
        boolean hitBlock = hit != null && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        boolean minecart = id != null && id.getPath().endsWith("_minecart");
        // 矿车只有对着铁轨时原版才会放置
        boolean rail = hitBlock && player.level().getBlockState(hit.getBlockPos()).getBlock() instanceof net.minecraft.world.level.block.BaseRailBlock;
        // 运输船：对着方块或水面即交给原版
        boolean result = hitBlock && (!minecart || rail);
        // TEMPORARY 诊断：确认右键时双端各自看到了什么（定位“船/矿车放不出来”）
        net.kyrptonaught.quickshulker.QuickShulkerMod.LOGGER.info("[QS-PLACE] side={} item={} reach={} rot=({},{}) eye={} to={} hit={} minecart={} rail={} -> {}",
                player.level().isClientSide() ? "client" : "server", id, player.blockInteractionRange(),
                player.getXRot(), player.getYRot(), from, to,
                hit == null ? "null" : (hit.getType() + "@" + hit.getBlockPos()), minecart, rail, result);
        return result;
    }

    /** 该物品是仅创造模式可用的容器，而玩家此刻不在创造模式：它应像普通物品一样工作（不打开、不吞右键）。 */
    public static boolean creativeOnlyBlocked(Player player, ItemStack stack) {
        QuickShulkerData data = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
        return data != null && data.creativeOnly && (player == null || !player.isCreative());
    }

    public static Container getQuickItemInventory(Player player, ItemStack stack) {
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsData != null) {
            if (qsData.supportsBundleing)
                return qsData.getInventory(player, stack);
        }
        return null;
    }

    public static boolean canOpenInHand(ItemStack stack) {
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsData != null) {
            return qsData.canOpenInHand;
        }
        return false;
    }

    public static void playOpenSound(Player player, int selectedInvIndex){
        ItemStack stack = player.getInventory().getItem(selectedInvIndex);
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsData != null) {
        }
    }

    public static void playCloseSound(Player player, int usedSlot){
        ItemStack stack = getItemInUsedSlot(player, usedSlot);
        QuickShulkerData qsData = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (qsData != null) {
            playSound(player, qsData.getSound(stack, false));
        }
    }

    /** Resolves a used-slot marker back to the stack it refers to (inventory slot or menu slot). */
    public static ItemStack getItemInUsedSlot(Player player, int usedSlot) {
        if (ItemInventoryContainer.isMenuSlot(usedSlot)) {
            int index = ItemInventoryContainer.menuSlotOf(usedSlot);
            if (index < 0 || index >= player.containerMenu.slots.size()) return ItemStack.EMPTY;
            return player.containerMenu.slots.get(index).getItem();
        }
        if (usedSlot < 0 || usedSlot >= player.getInventory().getContainerSize()) return ItemStack.EMPTY;
        return player.getInventory().getItem(usedSlot);
    }

    public static void playSound(Player player, SoundEvent sound){
        if(sound != null){
//            player.level().playSound(null, player.blockPosition(), sound, player.getSoundSource());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.BLOCKS);
        }
    }

    public static boolean areItemsEqual(ItemStack stack1, ItemStack stack2) {
        return ItemStack.isSameItem(stack1, stack2) && ItemStack.matches(stack1, stack2) && stack1.getCount() == stack2.getCount();
    }

    /** Same guard as the inventory variant, but for a stack that lives in another container. */
    public static ContainerListener forceCloseScreenIfNotPresent(Player player, Slot sourceSlot, ItemStack stack) {
        return new ContainerListener() {
            @Override
            public void slotChanged(@NotNull AbstractContainerMenu handler, int slotId, @NotNull ItemStack changed) {
                isValid();
            }

            @Override
            public void dataChanged(@NotNull AbstractContainerMenu handler, int property, int value) {
                isValid();
            }

            public void isValid() {
                ItemStack stackInSlot = sourceSlot.getItem();
                if (stackInSlot.isEmpty() || !areItemsEqual(stack, stackInSlot)) {
                    ((ServerPlayer) player).closeContainer();
                }
            }
        };
    }

    public static ContainerListener forceCloseScreenIfNotPresent(Player player, int slotID, ItemStack stack) {        return new ContainerListener() {
            @Override
            public void slotChanged(@NotNull AbstractContainerMenu handler, int slotId, @NotNull ItemStack stack) {
                isValid();
            }

            @Override
            public void dataChanged(@NotNull AbstractContainerMenu handler, int property, int value) {
                isValid();
            }

            public void isValid() {
                ItemStack stackInSlot = player.getInventory().getItem(slotID);
                if (stackInSlot.isEmpty() || !areItemsEqual(stack, stackInSlot)) {
                    if (DEBUG_GUARD) {
                        System.out.println("[QS-GUARD] force close (inventory) slot=" + slotID
                                + " opened=" + stack.getItem().getDescriptionId() + "x" + stack.getCount()
                                + " now=" + (stackInSlot.isEmpty() ? "empty" : stackInSlot.getItem().getDescriptionId() + "x" + stackInSlot.getCount())
                                + " sameItem=" + ItemStack.isSameItem(stack, stackInSlot)
                                + " matches=" + ItemStack.matches(stack, stackInSlot));
                    }
                    ((ServerPlayer) player).closeContainer();
                }
            }
        };
    }
}
