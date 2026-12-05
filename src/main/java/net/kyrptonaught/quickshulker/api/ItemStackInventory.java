// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.world.item.ItemStack;

//Dummy to restore compat to mods already using this
public class ItemStackInventory extends net.kyrptonaught.shulkerutils.ItemStackInventory {
    public ItemStackInventory(ItemStack stack, int SIZE) {
        super(stack, SIZE);
    }
}
