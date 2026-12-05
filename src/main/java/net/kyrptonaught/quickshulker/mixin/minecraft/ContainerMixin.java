// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
//#if MC >= 26.1
//$$ import net.minecraft.world.inventory.ContainerInput;
//#else
import net.minecraft.world.inventory.ClickType;
//#endif
import net.minecraft.core.NonNullList;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(AbstractContainerMenu.class)
public abstract class ContainerMixin implements ItemInventoryContainer {

    @Shadow
    @Final
    public NonNullList<Slot> slots;
    @Unique
    int playerInvSlot = -1;

    public int QS$getUsedSlotInPlayerInv() {
        return playerInvSlot;
    }

    public void QS$setUsedSlot(int playerInvSlotID) {
        this.playerInvSlot = playerInvSlotID;
    }

    @Unique
    boolean quickOpened = false;

    public boolean QS$isQuickOpened() {
        return quickOpened;
    }

    public void QS$setQuickOpened(boolean opened) {
        this.quickOpened = opened;
    }

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    //#if MC >= 26.1
    //$$ public void QS$onClick(int slotId, int button, ContainerInput actionType, Player player, CallbackInfo ci) {
    //#else
    public void QS$onClick(int slotId, int button, ClickType actionType, Player player, CallbackInfo ci) {
    //#endif
        if (slotId > 0 && slotId < slots.size()) {
            if (hasItem())
                if (slots.get(slotId).container instanceof Inventory && slots.get(slotId).getContainerSlot() == playerInvSlot)
                    ci.cancel();
        }
    }
}