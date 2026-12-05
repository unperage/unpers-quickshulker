// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.event.EventListeners;
import net.kyrptonaught.quickshulker.util.NestedMenus;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ContainerOpenMixin {
    @Inject(method = "openMenu", at = @At("TAIL"))
    private void onOpenHandledScreen(MenuProvider provider, CallbackInfoReturnable<Boolean> cir){
        EventListeners.containerOpenedListener((ServerPlayer) (Object) this);
    }

    @Inject(method = "doCloseContainer()V", at = @At("HEAD"))
    private void onCloseContainer(CallbackInfo ci) {
        EventListeners.containerClosedListener((ServerPlayer) (Object) this);
    }

    /** Puts the previous screen back once the container is really closed, so no recursion happens. */
    @Inject(method = "doCloseContainer()V", at = @At("TAIL"))
    private void onCloseContainerTail(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NestedMenus.trace(player, "close TAIL");
        if (player.hasDisconnected() || !NestedMenus.enabled()) {
            NestedMenus.clear(player);
            return;
        }
        if (!NestedMenus.isRestoring(player) && !NestedMenus.isOpening(player)) {
            NestedMenus.restoreOne(player);
        }
    }
}
