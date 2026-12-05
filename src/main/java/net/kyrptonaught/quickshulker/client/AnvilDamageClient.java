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

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.AnvilDamage;
import net.kyrptonaught.quickshulker.network.AnvilDamagePacket;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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

    /** Same chance vanilla uses in {@code AnvilMenu#onTake}. */
    private static final float BREAK_CHANCE = 0.12F;

    /** How long to keep watching for the screen to close after a break, so a slow close still reopens it. */
    private static final int REOPEN_WAIT_TICKS = 10;

    private static int trackedMenuSlot = -1;
    private static int trackedInvIndex = -1;
    private static int reopenAtTick = -1;
    private static int damageAtTick = -100;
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
        reopenAtTick = -1;
    }

    private static void clear() {
        trackedMenuSlot = -1;
        trackedInvIndex = -1;
        reopenAtTick = -1;
    }

    /** Applies vanilla's break roll; called from the client side of {@code AnvilMenu#onTake}. */
    public static void onTake(Player player) {
        if (trackedInvIndex < 0) return;
        if (player.getAbilities().instabuild) return;           // creative cannot break anvils either
        if (!AnvilDamage.isAnvil(player.getInventory().getItem(trackedInvIndex))) return;

        if (player.getRandom().nextFloat() >= BREAK_CHANCE) return;

        damageAtTick = ticks;
        AnvilDamagePacket.send(trackedInvIndex);
        // One game tick: enough for the server to swap the item, short enough that the screen comes straight back.
        reopenAtTick = ticks + 1;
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

        // Screen gone for good means the player left the anvil; the next anvil open re-arms this.
        if (trackedMenuSlot >= 0 && !isAnvilScreenOpen(client) && ticks - damageAtTick > REOPEN_WAIT_TICKS) {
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
