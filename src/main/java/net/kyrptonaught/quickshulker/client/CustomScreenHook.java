// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;

import java.lang.reflect.Method;

/**
 * 版本无关的桥：客户端 OpenScreen 拦截 mixin（所有版本共用）通过反射调用 26.3+ 才存在的
 * {@code CustomScreenOpener.tryOpen}；旧版本没有这个类，直接返回 false 交给原版处理。
 */
@Environment(EnvType.CLIENT)
public final class CustomScreenHook {
    private static boolean resolved;
    private static Method tryOpen;

    private CustomScreenHook() {
    }

    public static boolean tryOpen(ClientboundOpenScreenPacket packet, Minecraft client) {
        if (!resolved) {
            resolved = true;
            try {
                Class<?> opener = Class.forName("net.kyrptonaught.quickshulker.client.CustomScreenOpener");
                tryOpen = opener.getMethod("tryOpen", ClientboundOpenScreenPacket.class, Minecraft.class);
            } catch (Throwable ignored) {
                tryOpen = null;
            }
        }
        if (tryOpen == null) return false;
        try {
            return Boolean.TRUE.equals(tryOpen.invoke(null, packet, client));
        } catch (Throwable t) {
            QuickShulkerMod.LOGGER.warn("[QS-SCREEN] custom screen open failed", t);
            return false;
        }
    }
}
