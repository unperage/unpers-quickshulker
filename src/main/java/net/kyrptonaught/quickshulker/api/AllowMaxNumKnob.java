// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

/**
 * {@code /uqs info AllowInGameMaxNum [-1 | 0..Integer.MAX_VALUE]} - how large a stack may still be opened in hand.
 * <p>
 * -1 keeps the default rule (only a single item), 0..max allows a stack of at most that many items. Applying a value
 * pushes it to every connected client (see {@link AllowMaxNum}), because the check runs on the client.
 */
public final class AllowMaxNumKnob extends DebugKnob {

    public AllowMaxNumKnob() {
        super("AllowInGameMaxNum", AllowMaxNum.DEFAULT, Integer.MAX_VALUE, AllowMaxNum.DEFAULT);
    }

    @Override
    public int apply(MinecraftServer server, int value) {
        AllowMaxNum.set(server, value);
        return AllowMaxNum.get();
    }

    /** Only -1 is offered: the range above it is 0..Integer.MAX_VALUE, which no list can meaningfully suggest. */
    @Override
    public java.util.List<String> suggestions() {
        return java.util.List.of(String.valueOf(AllowMaxNum.DEFAULT));
    }

    @Override
    public Component describe() {
        int value = AllowMaxNum.get();
        Component shown;
        if (value < 0) {
            shown = Component.translatable("key.quickshulker.command.allowMaxNum.default");
        } else if (value == AllowMaxNum.UNLIMITED) {
            shown = Component.translatable("key.quickshulker.command.allowMaxNum.unlimited");
        } else {
            shown = Component.literal(String.valueOf(value));
        }
        return Component.translatable("key.quickshulker.command.allowMaxNum", shown);
    }
}
