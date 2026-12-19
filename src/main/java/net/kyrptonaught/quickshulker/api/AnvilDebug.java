// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.network.AnvilDebugSyncPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;


/**
 * Test knob for the item-form anvil break: lets an operator override the break chance while testing.
 * <p>
 * The roll itself happens on the client (the anvil is an item, so there is no block for vanilla to damage), which is
 * why the value has to be pushed down: {@code /uqs info AnvilBroken <percent>} sets it here and every client is told.
 * <p>
 * The value is persisted, because a test server gets restarted between runs and losing it silently meant the next
 * session tested with vanilla's 12% while the operator believed it was 100%.
 */
public final class AnvilDebug {

    /** -1 = leave the roll at vanilla's 0.12; 0..100 = that many percent. */
    public static final int VANILLA = -1;

    private static final String KEY = "AnvilBroken";

    private static int anvilBreakPercent = VANILLA;

    private AnvilDebug() {
    }

    public static int anvilBreakPercent() {
        return anvilBreakPercent;
    }

    /** Reads the persisted value; called once on server start. */
    public static void load() {
        anvilBreakPercent = Math.max(VANILLA, Math.min(100, DebugStore.load(KEY, VANILLA)));
    }

    public static void set(MinecraftServer server, int percent) {
        anvilBreakPercent = Math.max(VANILLA, Math.min(100, percent));
        DebugStore.save(KEY, anvilBreakPercent);
        broadcast(server);
    }

    /** Sends the current value to one player (on join) or to everyone (after a change). */
    public static void send(ServerPlayer player) {
        ServerPlayNetworking.send(player, new AnvilDebugSyncPacket(anvilBreakPercent));
    }

    public static void broadcast(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player);
        }
    }
}
