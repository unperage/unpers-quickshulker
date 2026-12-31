// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

//#if MC >= 26.1
//$$ import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
//#else
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//#endif

/**
 * Client-side {@code /uqs client ...} command tree. Everything here runs on this client only and is never sent to
 * the server.
 * <pre>
 * /uqs client UseSound &lt;player&gt; true|false
 * </pre>
 * controls whether this client accepts (plays) item interaction sounds coming from that player. The sound itself is
 * relayed per receiving client in {@code PlayItemSoundPacket}; the actual filter lives in {@code ClientSoundPrefs}.
 */
@Environment(EnvType.CLIENT)
public final class UqsClientCommand {

    private UqsClientCommand() {
    }

    public static void register() {
        //#if MC >= 26.1
        //$$ ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(build()));
        //#else
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(build()));
        //#endif
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        //#if MC >= 26.1
        //$$ LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommands.literal("uqs")
        //$$         .then(ClientCommands.literal("client")
        //$$                 .then(ClientCommands.literal("UseSound")
        //$$                         .then(ClientCommands.argument("player", StringArgumentType.word())
        //$$                                 .suggests(UqsClientCommand::suggestPlayers)
        //$$                                 .then(ClientCommands.argument("enabled", BoolArgumentType.bool())
        //$$                                         .suggests(UqsClientCommand::suggestBoolean)
        //$$                                         .executes(UqsClientCommand::setUseSound)))));
        //#else
        LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommandManager.literal("uqs")
                .then(ClientCommandManager.literal("client")
                        .then(ClientCommandManager.literal("UseSound")
                                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                        .suggests(UqsClientCommand::suggestPlayers)
                                        .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                                                .suggests(UqsClientCommand::suggestBoolean)
                                                .executes(UqsClientCommand::setUseSound)))));
        //#endif
        // Single client root: hang the easter egg (/uqs UnperGG) under the same tree instead of registering /uqs twice.
        return UnperGGCommand.appendTo(root);
    }

    /** Tab completion for the boolean argument: true / false (Brigadier's BoolArgumentType has none of its own). */
    private static CompletableFuture<Suggestions> suggestBoolean(CommandContext<FabricClientCommandSource> ctx, SuggestionsBuilder builder) {
        String typed = builder.getRemainingLowerCase();
        if ("true".startsWith(typed)) builder.suggest("true");
        if ("false".startsWith(typed)) builder.suggest("false");
        return builder.buildFuture();
    }

    /** Tab completion for the player argument: the names of the players currently listed on this connection. */
    /**
     * GameProfile is a record (name()/id()) from MC 1.21.10 on (authlib 7.0.61+); older versions use the plain
     * class (getName()/getId()). The record form is the ordinary line so the un-preprocessed 1.21.11 root source
     * compiles too.
     */
    private static String profileName(PlayerInfo info) {
        //#if MC >= 1.21.10
        return info.getProfile().name();
        //#else
        //$$ return info.getProfile().getName();
        //#endif
    }

    private static java.util.UUID profileId(PlayerInfo info) {
        //#if MC >= 1.21.10
        return info.getProfile().id();
        //#else
        //$$ return info.getProfile().getId();
        //#endif
    }

    private static CompletableFuture<Suggestions> suggestPlayers(CommandContext<FabricClientCommandSource> ctx, SuggestionsBuilder builder) {
        Minecraft client = ctx.getSource().getClient();
        if (client.getConnection() != null) {
            String typed = builder.getRemainingLowerCase();
            for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
                String name = profileName(info);
                if (name.toLowerCase(Locale.ROOT).startsWith(typed)) builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    private static int setUseSound(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource source = ctx.getSource();
        Minecraft client = source.getClient();
        String name = StringArgumentType.getString(ctx, "player");
        boolean accept = BoolArgumentType.getBool(ctx, "enabled");
        if (client.getConnection() == null) {
            source.sendError(Component.translatable("key.quickshulker.command.client.notConnected"));
            return 0;
        }
        UUID id = null;
        String realName = name;
        for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
            if (profileName(info).equalsIgnoreCase(name)) {
                id = profileId(info);
                realName = profileName(info);
                break;
            }
        }
        if (id == null) {
            source.sendError(Component.translatable("key.quickshulker.command.client.unknownPlayer", name));
            return 0;
        }
        ClientSoundPrefs.setAccepted(id, accept);
        source.sendFeedback(Component.translatable(accept
                ? "key.quickshulker.command.client.useSound.accept"
                : "key.quickshulker.command.client.useSound.deny", realName));
        return 1;
    }
}
