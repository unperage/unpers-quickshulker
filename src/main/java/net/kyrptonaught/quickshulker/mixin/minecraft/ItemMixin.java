// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.util.BundleHelper;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.client.ClientUtil;
import net.kyrptonaught.quickshulker.network.QuickBundlePacket;
import net.kyrptonaught.shulkerutils.ShulkerUtils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ClickAction;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {

    @Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true)
    public void QS$onClicked(ItemStack hostStack, ItemStack insertStack, Slot slot, ClickAction clickType, Player player, SlotAccess cursorStackReference, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (BundleHelper.shouldAttemptBundle(player, clickType, hostStack, insertStack, QuickShulkerMod.getConfig().supportsBundlingInsert)) {
                if (ShulkerUtils.isShulkerItem(hostStack) || !player.level().isClientSide()) {
                    BundleHelper.bundleItemIntoStack(player, hostStack, insertStack, cir);
                } else if (player.level().isClientSide() && slot.container instanceof Inventory && ClientUtil.isCreativeScreen(player)) {//stupid creative menu shiz
                    QuickBundlePacket.sendPacket(ClientUtil.getPlayerInvSlot(player.containerMenu, slot), insertStack);
                    BundleHelper.bundleItemIntoStack(player, hostStack, insertStack, cir);
                }
            } else if (BundleHelper.shouldAttemptTransfer(player, clickType, hostStack, insertStack, QuickShulkerMod.getConfig().supportsBundlingTransfer)) {
                BundleHelper.transferItemsToShulker(player, hostStack, insertStack, cir);
            }
        } catch (Throwable t) {
            // This hook runs for every player, modded or not, and an exception here kills the whole server.
            // Nothing QuickShulker does is worth that, so log and let vanilla carry on.
            System.err.println("[QuickShulker] overrideOtherStackedOnMe failed, ignoring: " + t);
            t.printStackTrace();
        }
    }

    @Inject(method = "overrideStackedOnOther", at = @At("HEAD"), cancellable = true)
    public void QS$onStackClicked(ItemStack hostStack, Slot slot, ClickAction clickType, Player player, CallbackInfoReturnable<Boolean> cir) {
        try {
            ItemStack insertStack = slot.getItem();
            if (BundleHelper.shouldAttemptBundle(player, clickType, hostStack, insertStack, QuickShulkerMod.getConfig().supportsBundlingPickup)) {//bundle stack into held item
                if (ShulkerUtils.isShulkerItem(hostStack) || !player.level().isClientSide()) {
                    BundleHelper.bundleItemIntoStack(player, hostStack, insertStack, slot, cir);
                } else if (player.level().isClientSide() && slot.container instanceof Inventory && ClientUtil.isCreativeScreen(player)) { //stupid creative menu shiz
                    QuickBundlePacket.BundleIntoHeld.sendPacket(insertStack, hostStack, ClientUtil.getPlayerInvSlot(player.containerMenu, slot));
                    BundleHelper.bundleItemIntoStack(player, hostStack, insertStack, slot, cir);
                }
            } else if (BundleHelper.shouldAttemptUnBundle(player, clickType, hostStack, insertStack, QuickShulkerMod.getConfig().supportsBundlingExtract)) {//unbundle held stack into slot
                if (ShulkerUtils.isShulkerItem(hostStack) || !player.level().isClientSide()) {
                    BundleHelper.unbundleStackIntoSlot(player, hostStack, slot, cir);
                } else if (player.level().isClientSide() && slot.container instanceof Inventory && ClientUtil.isCreativeScreen(player)) { //stupid creative menu shiz
                    QuickBundlePacket.UnbundlePacket.sendPacket(ClientUtil.getPlayerInvSlot(player.containerMenu, slot), hostStack);
                    BundleHelper.unbundleStackIntoSlot(player, hostStack, slot, cir);
                }
            } else if (QuickShulkerMod.getConfig().supportsBundlingExtract
                    && clickType == ClickAction.SECONDARY
                    && insertStack.isEmpty()
                    && Boolean.TRUE.equals(net.kyrptonaught.quickshulker.api.Util.isOpenableItem(hostStack))
                    // 等价于原来的 getQuickItemInventory(...) != null，但不再为此构造一次 27 格容器视图
                    && net.kyrptonaught.quickshulker.api.QuickOpenableRegistry.getQuickie(hostStack.getItem()) != null
                    && net.kyrptonaught.quickshulker.api.QuickOpenableRegistry.getQuickie(hostStack.getItem()).supportsBundleing) {
                // The container on the cursor ran dry: shouldAttemptUnBundle() refuses once its inventory is empty,
                // and the click then falls through to vanilla - which simply puts the carried container into the
                // empty slot. That is what emptied the player's hand mid-drag and killed the rest of the transfer
                // ("takes one out, immediately puts it back, then nothing works"). Swallow the click instead; the
                // drag continues and the next slot gets a chance.
                if (cir != null) cir.setReturnValue(true);
            }
        } catch (Throwable t) {
            System.err.println("[QuickShulker] overrideStackedOnOther failed, ignoring: " + t);
            t.printStackTrace();
        }
    }
}
