// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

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
                        ClientSwitches.update(context.player(), payload.switches(), payload.unperGG())));
        // The anvil break is reported by the client (the anvil is an item, so there is no block state to damage) and
        // only applied here.
        net.kyrptonaught.quickshulker.network.AnvilDamagePacket.registerReceivePacket();
        // Item interaction sounds are requested by the client and broadcast by the server (UsingSound gates it).
        net.kyrptonaught.quickshulker.network.ItemSoundPacket.registerReceivePacket();
        // ... and the break chance override for testing travels the other way. Loaded from disk first, so a test
        // server restart does not silently drop back to the vanilla chance.
        net.kyrptonaught.quickshulker.api.AnvilDebug.load();
        net.kyrptonaught.quickshulker.network.AnvilDebugSyncPacket.register();
        // 物品交互音效按接收者逐个下发，由各客户端自行按 /uqsc UseSound 过滤
        net.kyrptonaught.quickshulker.network.PlayItemSoundPacket.register();
        // 手持快捷打开只允许单件堆叠：硬编码规则，不再有服务端可调 / 同步的堆叠上限
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            net.kyrptonaught.quickshulker.api.AnvilDebug.send(handler.player);
        });
        // Anvil breaks are applied one tick after the report, so the take that caused them finishes first.
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(
                net.kyrptonaught.quickshulker.api.AnvilDamage::tick);
        // 物品形式唱片机的播放会话：开始/停止包广播 + 每 tick 到期收尾
        net.kyrptonaught.quickshulker.network.ItemJukeboxPacket.register();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(
                net.kyrptonaught.quickshulker.util.ItemJukeboxPlayer::tick);
        //#if MC >= 26.3
        //$$ // 堆肥桶物品的 20gt 到期表
        //$$ net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(
        //$$         net.kyrptonaught.quickshulker.util.ComposterTimers::tick);
        //$$ // 收纳袋界面包（S2C）类型注册
        //$$ net.kyrptonaught.quickshulker.bundle.BundleSupport.registerNetworking();
        //#endif
        //#if MC < 26.3
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(
                net.kyrptonaught.quickshulker.util.ComposterTimers::tick);
        //#endif
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ClientSwitches.clear(handler.player);
            net.kyrptonaught.quickshulker.api.UsingSound.clear(handler.player);
            net.kyrptonaught.quickshulker.util.ItemJukeboxPlayer.onDisconnect(handler.player);
        });
    }

    static void registerCommands() {
        // Knobs have to exist before the command tree is built - /uqs info is generated from the registry.
        net.kyrptonaught.quickshulker.api.DebugKnobs.registerBuiltins();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> QuickShulkerCommand.register(dispatcher));
    }
}
