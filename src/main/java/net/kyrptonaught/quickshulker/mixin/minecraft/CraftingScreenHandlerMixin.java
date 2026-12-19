// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.kyrptonaught.quickshulker.api.Util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {CraftingMenu.class, StonecutterMenu.class, ItemCombinerMenu.class, GrindstoneMenu.class, LoomMenu.class, CartographyTableMenu.class})
public abstract class CraftingScreenHandlerMixin extends AbstractContainerMenu {

    protected CraftingScreenHandlerMixin(@Nullable MenuType<?> type, int syncId) {
        super(type, syncId);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    public void overrideCanUse(Player player, CallbackInfoReturnable<Boolean> cir) {
        // Any menu QuickShulker opened is valid on its own: a block menu validates the player's position against
        // a real block, which never matches when the block came out of an item.
        if (((ItemInventoryContainer) this).QS$isQuickOpened()) {
            cir.setReturnValue(true);
            return;
        }
        if (((ItemInventoryContainer) this).hasItem()) {
            ItemStack stack = Util.getItemInUsedSlot(player, ((ItemInventoryContainer) this).QS$getUsedSlotInPlayerInv());
            if (Util.isOpenableItem(stack))
                cir.setReturnValue(true);
        }
    }
}
