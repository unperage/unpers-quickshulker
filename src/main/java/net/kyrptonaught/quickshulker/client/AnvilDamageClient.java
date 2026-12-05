// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.AnvilDamage;
import net.kyrptonaught.quickshulker.network.AnvilDamagePacket;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Client side of the item-form anvil break.
 * <p>
 * The anvil being used is an inventory item, so there is no block for vanilla to damage and nothing for the server to
 * roll. The client rolls vanilla's 0.12 chance when the result slot is taken, tells the server which anvil broke, and
 * reopens the anvil one game tick later when - because that item was just swapped - the screen has closed.
 */
@Environment(EnvType.CLIENT)
public final class AnvilDamageClient {

    /** Same chance vanilla uses in {@code AnvilMenu#onTake}; kept as the fallback when no override is set. */
    private static final float BREAK_CHANCE = 0.12F;

    /** -1 = vanilla chance, otherwise the percent the operator set with {@code /uqs info AnvilBroken}. */
    private static int breakPercentOverride = -1;

    /** How long to keep watching for the screen to close after a break, so a slow close still reopens it. */
    private static final int REOPEN_WAIT_TICKS = 10;

    private static int trackedMenuSlot = -1;
    private static int trackedInvIndex = -1;
    private static int reopenAtTick = -1;
    private static int damageAtTick = -100;
    /** When the current anvil was recorded; the "screen gone" cleanup must not fire before this. */
    private static int trackedAtTick = -100;
    private static int ticks;

    private AnvilDamageClient() {
    }

    /**
     * Remembers which slot the currently open anvil came from. Called for every quick-open, and cleared for anything
     * that is not an anvil, so the break roll can never hit an unrelated item.
     */
    public static void track(ItemStack stack, int menuSlot, int invIndex) {
        if (!AnvilDamage.isAnvil(stack)) {
            clear();
            return;
        }
        trackedMenuSlot = menuSlot;
        trackedInvIndex = invIndex;
        trackedAtTick = ticks;
        reopenAtTick = -1;

    }

    private static void clear() {
        trackedMenuSlot = -1;
        trackedInvIndex = -1;
        reopenAtTick = -1;
    }

    /** Called from the sync packet: -1 restores vanilla's chance, 0..100 overrides it for testing. */
    public static void setBreakPercent(int percent) {
        breakPercentOverride = percent < 0 ? -1 : Math.min(100, percent);

    }

    private static float breakChance() {
        return breakPercentOverride < 0 ? BREAK_CHANCE : breakPercentOverride / 100.0F;
    }

    /** Applies vanilla's break roll; called from the client side of {@code AnvilMenu#onTake}. */
    public static void onTake(Player player) {
        // Handheld opens (right click, or the open key with the anvil held) never go through the inventory-slot
        // recording path, so fall back to the hand slot for this roll instead of dropping the report.
        int invIndex = trackedInvIndex >= 0 ? trackedInvIndex : resolveHandSlot(player);
        float chance = breakChance();
        float roll = player.getRandom().nextFloat();


        if (invIndex < 0) return;
        // Creative cannot break anvils in vanilla, but the debug override exists to exercise the break path, so it
        // wins over that rule - otherwise "/uqs info AnvilBroken 100" looks like it does nothing in creative.
        if (breakPercentOverride < 0 && player.getAbilities().instabuild) return;
        if (!AnvilDamage.isAnvil(player.getInventory().getItem(invIndex))) return;
        if (roll >= chance) return;

        damageAtTick = ticks;
        AnvilDamagePacket.send(invIndex);
        // One game tick: enough for the server to swap the item, short enough that the screen comes straight back.
        reopenAtTick = ticks + 1;
    }

    /**
     * Which inventory slot a handheld anvil came from: the selected hotbar slot, or the offhand. Returns -1 when
     * neither holds an anvil, which keeps the report from being sent for any other container.
     */
    private static int resolveHandSlot(Player player) {
        //#if MC >= 1.21.5
        int selected = player.getInventory().getSelectedSlot();
        //#else
        //$$ int selected = player.getInventory().selected;
        //#endif
        if (AnvilDamage.isAnvil(player.getInventory().getItem(selected))) return selected;
        if (AnvilDamage.isAnvil(player.getOffhandItem())) return Inventory.SLOT_OFFHAND;
        return -1;
    }

    /** Drives the reopen (and drops tracking once the anvil screen has really been left). Ticked every client tick. */
    public static void tick(Minecraft client) {
        ticks++;

        if (reopenAtTick >= 0) {
            if (isAnvilScreenOpen(client)) {
                // Either the server kept the menu (nothing to do) or the close packet has not arrived yet.
                if (ticks > reopenAtTick + REOPEN_WAIT_TICKS) reopenAtTick = -1;
            } else {
                reopenAtTick = -1;
                reopenNow(client);
            }
            return;
        }

        // Screen gone for good means the player left the anvil; the next anvil open re-arms this. The reference tick
        // is the later of "just recorded" and "just broke" - using only the break tick made the cleanup fire the
        // moment the anvil was recorded, because that tick could be long before the previous break.
        if (trackedMenuSlot >= 0 && !isAnvilScreenOpen(client)
                && ticks - Math.max(damageAtTick, trackedAtTick) > REOPEN_WAIT_TICKS) {
            clear();
        }
    }

    private static void reopenNow(Minecraft client) {
        Player player = client.player;
        if (player == null || trackedMenuSlot < 0) {
            clear();
            return;
        }

        // The last stage removes the anvil; opening it again would be a no-op, so stop tracking instead.
        if (!AnvilDamage.isAnvil(player.getInventory().getItem(trackedInvIndex))) {
            clear();
            return;
        }

        // Same shape as the original open: it came from a screen, so closing it returns to the inventory.
        OpenShulkerPacket.sendOpenPacket(
                trackedMenuSlot, QuickShulkerMod.getConfig().nestedScreens, true);
    }

    private static boolean isAnvilScreenOpen(Minecraft client) {
        //#if MC >= 26.2
        //$$ if (!(client.gui.screen() instanceof AbstractContainerScreen<?> screen)) return false;
        //#else
        if (!(client.screen instanceof AbstractContainerScreen<?> screen)) return false;
        //#endif
        return screen.getMenu() instanceof AnvilMenu;
    }
}
