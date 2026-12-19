// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side switch for the item interaction sound broadcast, one flag per player.
 * <p>
 * The sound is requested by the client (only when its own "item interaction sound" option is on) and the server
 * decides whether to broadcast it. Default is allowed; {@code /uqs info UsingSound <targets> <true|false>} flips it.
 */
public final class UsingSound {

    private static final Map<UUID, Boolean> ALLOWED = new ConcurrentHashMap<>();

    private UsingSound() {
    }

    /** True when this player's sound requests may be broadcast. */
    public static boolean allowed(ServerPlayer player) {
        return ALLOWED.getOrDefault(player.getUUID(), true);
    }

    public static void set(ServerPlayer player, boolean allowed) {
        ALLOWED.put(player.getUUID(), allowed);
    }

    public static void clear(ServerPlayer player) {
        ALLOWED.remove(player.getUUID());
    }
}
