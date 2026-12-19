// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.network.AllowMaxNumSyncPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /uqs info AllowMaxNum [-1 | 0..Integer.MAX_VALUE]} - how large a stack may still be opened in hand.
 * <p>
 * -1 keeps the default rule (only a single item can be opened), 0 means no limit at all (any stack may be opened) and
 * 1..max lets any stack of at most that many items be opened. The check runs on the client (it decides whether the
 * click is ours), so a change is pushed to every connected client, exactly like the anvil chance.
 */
public final class AllowMaxNum {

    /** -1 = default, only a single item may be opened. */
    public static final int DEFAULT = -1;

    /** 0 = no upper limit. */
    public static final int UNLIMITED = 0;

    private static final String KEY = "AllowMaxNum";

    private static volatile int allowMaxNum = DEFAULT;

    private AllowMaxNum() {
    }

    public static int get() {
        return allowMaxNum;
    }

    /** Whether a stack of this many items may be opened in hand under the current limit. */
    public static boolean allows(int count) {
        int limit = allowMaxNum;
        if (limit < 0) return count == 1;
        if (limit == UNLIMITED) return true;
        return count <= limit;
    }

    private static int clamp(int value) {
        return Math.max(DEFAULT, value);
    }

    /** Reads the persisted value; called once on server start. */
    public static void load() {
        allowMaxNum = clamp(DebugStore.load(KEY, DEFAULT));
    }

    /** Operator change: store, persist and push to every client. */
    public static void set(MinecraftServer server, int value) {
        allowMaxNum = clamp(value);
        DebugStore.save(KEY, allowMaxNum);
        broadcast(server);
    }

    /** Client side: value received from the server. */
    public static void setClient(int value) {
        allowMaxNum = clamp(value);
    }

    /** Sends the current value to one player (on join). */
    public static void send(ServerPlayer player) {
        ServerPlayNetworking.send(player, new AllowMaxNumSyncPacket(allowMaxNum));
    }

    public static void broadcast(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player);
        }
    }
}
