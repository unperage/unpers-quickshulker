// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Server half of the item-form anvil damage: the client rolls the break chance (it is the side that plays the anvil
 * interaction) and this only writes the result into the player's inventory.
 * <p>
 * Stages mirror {@code AnvilBlock.damage}: anvil -&gt; chipped -&gt; damaged -&gt; gone. The last stage loses a single
 * anvil instead of the whole stack, which is what "one anvil broke" means when the player holds several.
 * <p>
 * The write is deferred by one tick on purpose. The client sends its break report from {@code onTake}, which runs
 * <em>before</em> it sends the click that actually takes the result, so applying immediately made the menu close
 * (the item in the inventory changed, the "item vanished" guard fires) while the take was still in flight - the
 * player got the inputs back and never received the crafted item. Waiting one tick lets the take finish first.
 */
public final class AnvilDamage {

    private static final Map<ServerPlayer, Integer> PENDING = new WeakHashMap<>();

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

    /** Queues the break for the end of the next tick; the take that caused it gets processed first. */
    public static void schedule(ServerPlayer player, int invIndex) {
        if (player == null) return;
        PENDING.put(player, invIndex);
    }

    /** Called at the end of every server tick. */
    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        Iterator<Map.Entry<ServerPlayer, Integer>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ServerPlayer, Integer> entry = it.next();
            ServerPlayer player = entry.getKey();
            it.remove();
            if (player == null || player.hasDisconnected()) continue;
            apply(player, entry.getValue());
        }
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
