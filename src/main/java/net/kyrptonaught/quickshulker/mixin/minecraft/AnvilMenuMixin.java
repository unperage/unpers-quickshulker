// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.client.AnvilDamageClient;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs the anvil break roll on the client for the item-form anvil.
 * <p>
 * Vanilla does the same check inside {@code AnvilMenu#onTake}, but through the menu's level access, which points at a
 * block. For a quick-opened anvil there is no block: the item is in the player's inventory, so the client rolls it and
 * reports the result instead. The mixin is client-only; on a server there is nothing to do here.
 * <p>
 * The menu is opened with a null level access so vanilla cannot touch a block, which also means vanilla's "anvil used"
 * sound no longer plays - it is played here instead, on every take, exactly like the block version does.
 */
@Mixin(AnvilMenu.class)
@Environment(EnvType.CLIENT)
public abstract class AnvilMenuMixin {

    @Inject(method = "onTake", at = @At("HEAD"))
    private void QS$anvilBreak(Player player, ItemStack stack, CallbackInfo ci) {
        // TEMPORARY: one line per take, to see whether this hook fires on the client at all.
        System.out.println("[QS-ANVIL] onTake client=" + player.level().isClientSide()
                + " instabuild=" + player.getAbilities().instabuild);
        if (!player.level().isClientSide()) return;
        AnvilDamageClient.onTake(player);
        player.level().playLocalSound(player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
    }
}
