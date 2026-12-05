// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

/**
 * {@code /uqs info AnvilBroken [-1 | 0..100]} - the item-form anvil break chance, for testing the break path.
 * <p>
 * -1 keeps vanilla's 0.12; 0..100 is that many percent. The roll is made on the client, so applying a value also pushes
 * it to every connected client (see {@link AnvilDebug}).
 */
public final class AnvilBrokenKnob extends DebugKnob {

    public AnvilBrokenKnob() {
        super("AnvilBroken", AnvilDebug.VANILLA, 100, AnvilDebug.VANILLA);
    }

    @Override
    public int apply(MinecraftServer server, int value) {
        AnvilDebug.set(server, value);
        return AnvilDebug.anvilBreakPercent();
    }

    @Override
    public Component describe() {
        int percent = AnvilDebug.anvilBreakPercent();
        Component shown = percent < 0
                ? Component.translatable("key.quickshulker.command.anvilBroken.default")
                : Component.literal(percent + "%");
        return Component.translatable("key.quickshulker.command.anvilBroken", shown);
    }
}
