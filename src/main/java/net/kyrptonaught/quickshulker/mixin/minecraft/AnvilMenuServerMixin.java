// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.api.AnvilDamage;
import net.kyrptonaught.quickshulker.api.AnvilDebug;
import net.kyrptonaught.quickshulker.api.ClientSwitches;
import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Server-side fallback for the item-form anvil break, for players whose client is not this branch.
 * <p>
 * The roll normally happens on the client, because the anvil is an item and there is no block for vanilla to damage.
 * A client from another branch (or an older build) never reports a break, so this mixin applies the same rule on the
 * server instead: it takes exactly one anvil out of the slot it was opened from and hands back one of the next stage,
 * with no menu work and no sound.
 * <p>
 * It runs at {@code onTake} TAIL, after the vanilla take finished, so the crafted result and the experience cost are
 * settled before the anvil is touched. Players running this branch are skipped - their own client already rolled.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuServerMixin {

    /** Same chance vanilla uses in {@code AnvilMenu#onTake}. */
    private static final float VANILLA_BREAK_CHANCE = 0.12F;

    @Inject(method = "onTake", at = @At("TAIL"))
    private void QS$serverFallbackBreak(Player player, ItemStack stack, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        AbstractContainerMenu menu = serverPlayer.containerMenu;
        if (!(menu instanceof ItemInventoryContainer quickOpened) || !quickOpened.QS$isQuickOpened()) return;

        // A negative marker means the anvil came from another container, not from this player's inventory.
        int slot = quickOpened.QS$getUsedSlotInPlayerInv();
        if (slot < 0) return;

        // Our own client already rolled the dice and sent its report. Two independent signals, because the switches
        // packet only arrives a moment after join: the player was recorded when it arrived, or its client declares the
        // sync channel this branch registers.
        if (ClientSwitches.isOurClient(serverPlayer)
                || net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(
                        serverPlayer, net.kyrptonaught.quickshulker.network.AnvilDebugSyncPacket.ANVIL_DEBUG_SYNC_ID)) {
            return;
        }

        if (!AnvilDamage.isAnvil(serverPlayer.getInventory().getItem(slot))) return;

        int percent = AnvilDebug.anvilBreakPercent();
        float chance = percent < 0 ? VANILLA_BREAK_CHANCE : percent / 100.0F;
        if (serverPlayer.getRandom().nextFloat() >= chance) {
            return;
        }

        AnvilDamage.applyServerSide(serverPlayer, slot);
    }
}
