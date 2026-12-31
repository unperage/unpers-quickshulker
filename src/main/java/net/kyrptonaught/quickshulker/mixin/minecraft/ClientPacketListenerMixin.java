// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.client.CustomScreenHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在客户端处理原版 OpenScreen 包的最开头拦截：若服务端刚通过 {@code OpenCustomScreenPacket} 预告了自定义界面，
 * 就直接创建对应的自定义菜单/界面并取消原版处理，保证紧随其后的初始槽位/数据同步包落到正确的菜单上。
 */
@Mixin(ClientPacketListener.class)
@Environment(EnvType.CLIENT)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleOpenScreen", at = @At("HEAD"), cancellable = true)
    private void QS$handleOpenScreen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
        if (CustomScreenHook.tryOpen(packet, Minecraft.getInstance())) {
            ci.cancel();
        }
    }
}
