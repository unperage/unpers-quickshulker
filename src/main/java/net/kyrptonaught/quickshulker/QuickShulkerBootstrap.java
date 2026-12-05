/*
 * MIT License
 *
 * Copyright (c) 2019 kyrptonaught
 * Copyright (c) 2024 Haocen2004
 * Copyright (c) 2025 MoRanpcy
 * Copyright (c) 2025 EnderPhantomWing
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.kyrptonaught.quickshulker;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.api.ClientSwitches;
import net.kyrptonaught.quickshulker.command.QuickShulkerCommand;
import net.kyrptonaught.quickshulker.network.ClientSwitchesPacket;

/**
 * Networking, command and lifecycle wiring, kept out of {@link QuickShulkerMod#onInitialize}.
 * <p>
 * This is not cosmetic. QuickCraft injects into {@code QuickShulkerMod} at the hard-coded name
 * {@code lambda$onInitialize$0}, which is the lambda javac emits for the {@code UseItemCallback} registration when it
 * is the first lambda in that method. Adding registrations directly to {@code onInitialize} shifts that numbering, so
 * the injector lands on the wrong lambda and Mixin aborts the whole class with
 * {@code Invalid descriptor ... Expected (ClientSwitchesPacket, ...) but found (Player, Level, ...)}, crashing the game
 * on startup. Keeping every other registration in a separate class leaves {@code onInitialize} with a single lambda,
 * so the name QuickCraft expects still points at the right one.
 */
final class QuickShulkerBootstrap {

    private QuickShulkerBootstrap() {
    }

    static void registerNetworking() {
        ClientSwitchesPacket.register();
        ServerPlayNetworking.registerGlobalReceiver(
                ClientSwitchesPacket.TYPE,
                (payload, context) -> context.server().execute(() ->
                        ClientSwitches.update(context.player(), payload.switches())));
        // The anvil break is reported by the client (the anvil is an item, so there is no block state to damage) and
        // only applied here.
        net.kyrptonaught.quickshulker.network.AnvilDamagePacket.registerReceivePacket();
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> ClientSwitches.clear(handler.player));
    }

    static void registerCommands() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> QuickShulkerCommand.register(dispatcher));
    }
}
