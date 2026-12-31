// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.util;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 统一的“给予物品”规则：优先吸附光标（光标为空，或是有相同物品且未满的堆叠）；
 * 光标接不住（已有其它物品/已满）则进玩家背包；背包也放不下则溢出部分掉落在玩家脚下。
 * 传入的 stack 会被消耗掉已交付的数量。
 */
public final class CursorGive {

    private CursorGive() {
    }

    public static void give(Player player, ItemStack stack) {
        if (player == null || stack.isEmpty()) return;
        ItemStack carried = player.containerMenu.getCarried();
        if (carried.isEmpty()) {
            player.containerMenu.setCarried(stack.copy());
            stack.setCount(0);
            return;
        }
        if (ItemStack.isSameItemSameComponents(carried, stack)) {
            int space = carried.getMaxStackSize() - carried.getCount();
            if (space > 0) {
                int moved = Math.min(space, stack.getCount());
                carried.grow(moved);
                stack.shrink(moved);
            }
        }
        if (stack.isEmpty()) return;
        player.getInventory().add(stack);
        if (!stack.isEmpty()) {
            // 背包也满了：剩余部分作为掉落物放在玩家脚下（add 会把放不下的数量留在 stack 里）。
            ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), stack.copy());
            player.level().addFreshEntity(drop);
            stack.setCount(0);
        }
    }
}
