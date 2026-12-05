/*
 * MIT License
 *
 * Copyright (c) 2019 kyrptonaught
 * Copyright (c) 2024 Haocen2004
 * Copyright (c) 2025 MoRanpcy
 * Copyright (c) 2025 EnderPhantomWing
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.kyrptonaught.quickshulker.api;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Server half of the item-form anvil damage: the client rolls the break chance (it is the side that plays the anvil
 * interaction) and this only writes the result into the player's inventory.
 * <p>
 * Stages mirror {@code AnvilBlock.damage}: anvil -&gt; chipped -&gt; damaged -&gt; gone. The last stage loses a single
 * anvil instead of the whole stack, which is what "one anvil broke" means when the player holds several.
 */
public final class AnvilDamage {

    private AnvilDamage() {
    }

    public static boolean isAnvil(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(Items.ANVIL) || stack.is(Items.CHIPPED_ANVIL) || stack.is(Items.DAMAGED_ANVIL));
    }

    /** The item this anvil turns into when it breaks, or null when it is already the last stage. */
    private static Item nextStage(ItemStack stack) {
        if (stack.is(Items.ANVIL)) return Items.CHIPPED_ANVIL;
        if (stack.is(Items.CHIPPED_ANVIL)) return Items.DAMAGED_ANVIL;
        return null;
    }

    /**
     * Applies one break to the anvil sitting in the given player inventory slot.
     *
     * @return true when something changed, so the caller could log it if it ever needs to
     */
    public static boolean apply(ServerPlayer player, int invIndex) {
        if (invIndex < 0 || invIndex >= player.getInventory().getContainerSize()) return false;

        ItemStack stack = player.getInventory().getItem(invIndex);
        // The client's report is not trusted: if the slot no longer holds an anvil (moved, renamed, already broken)
        // the request is simply dropped.
        if (!isAnvil(stack)) return false;

        Item next = nextStage(stack);
        if (next == null) {
            // Last stage: exactly one anvil breaks. A stack of several keeps the rest.
            if (stack.getCount() > 1) {
                stack.shrink(1);
                player.getInventory().setItem(invIndex, stack);
            } else {
                player.getInventory().setItem(invIndex, ItemStack.EMPTY);
            }
            // The client plays the "anvil used" sound on every take; the destruction sound is a world event, which the
            // server owns - this is the item-form stand-in for vanilla's levelEvent(1029) on a broken block anvil.
            player.level().levelEvent(1029, player.blockPosition(), 0);
        } else {
            player.getInventory().setItem(invIndex, new ItemStack(next, stack.getCount()));
        }

        player.getInventory().setChanged();
        // Push it out now: the client closed the anvil screen when the item changed, and it reopens one tick later.
        player.containerMenu.broadcastChanges();
        return true;
    }
}
