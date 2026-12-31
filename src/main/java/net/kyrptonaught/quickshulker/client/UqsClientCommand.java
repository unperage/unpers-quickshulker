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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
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
 * 客户端专属命令，根命令固定为 {@code /uqsc}（与服务端 {@code /uqs} 分开，避免 Fabric 客户端命令合并时覆盖服务端
 * {@code /uqs} 命令树——同名根节点会被整体替换，导致 {@code /uqs list}/{@code /uqs set} 在聊天里永远到不了服务端）。
 * <pre>
 * /uqsc UseSound &lt;player&gt; true|false            （别名：/uqsc client UseSound ...）
 * /uqsc UnperGG（彩蛋，严格大小写、无 Tab 补全，由 ChatScreenMixin 在发送前截获）
 * </pre>
 * controls whether this client accepts (plays) item interaction sounds coming from that player. The sound itself is
 * relayed per receiving client in {@code PlayItemSoundPacket}; the actual filter lives in {@code ClientSoundPrefs}.
 * <p>
 * 兼容旧写法：{@code /uqs client UseSound ...} 由 {@code ChatScreenMixin} 在聊天发送前本地截获（无补全），
 * 彩蛋仍可写成 {@code /uqs UnperGG}（同样本地截获，不发给服务端）。
 */
@Environment(EnvType.CLIENT)
public final class UqsClientCommand {

    public static final String ROOT = "uqsc";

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
        //$$ return ClientCommands.literal(ROOT)
        //$$         .then(useSoundLiteral())
        //$$         .then(ClientCommands.literal("client").then(useSoundLiteral()));
        //#else
        return ClientCommandManager.literal(ROOT)
                .then(useSoundLiteral())
                .then(ClientCommandManager.literal("client").then(useSoundLiteral()));
        //#endif
    }

    /** {@code UseSound <player> <true|false>} 子树（根下与 client 别名下各建一份，Brigadier 节点不能共用）。 */
    private static LiteralArgumentBuilder<FabricClientCommandSource> useSoundLiteral() {
        //#if MC >= 26.1
        //$$ return ClientCommands.literal("UseSound")
        //$$         .then(ClientCommands.argument("player", StringArgumentType.word())
        //$$                 .suggests(UqsClientCommand::suggestPlayers)
        //$$                 .then(ClientCommands.argument("enabled", BoolArgumentType.bool())
        //$$                         .suggests(UqsClientCommand::suggestBoolean)
        //$$                         .executes(UqsClientCommand::setUseSound)));
        //#else
        return ClientCommandManager.literal("UseSound")
                .then(ClientCommandManager.argument("player", StringArgumentType.word())
                        .suggests(UqsClientCommand::suggestPlayers)
                        .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                                .suggests(UqsClientCommand::suggestBoolean)
                                .executes(UqsClientCommand::setUseSound)));
        //#endif
    }

    /**
     * 在聊天输入被发送/解析之前调用（ChatScreenMixin）。只截获那些不适合进入命令树的客户端输入：
     * 彩蛋 {@code /uqs UnperGG}（精确、严格大小写、无补全）、{@code /uqsc UnperGG}，以及旧写法
     * {@code /uqs client UseSound ...}。返回 true 表示已本地处理、应取消原版后续处理；其余输入原样放行
     * （{@code /uqsc UseSound ...} 由已注册的客户端命令树执行，服务端 {@code /uqs ...} 交给服务端）。
     */
    public static boolean handleChatInput(String message) {
        if (message == null) return false;
        String normalized = message.trim().replaceAll("\\s+", " ");
        if (!normalized.startsWith("/")) return false;
        String body = normalized.substring(1);
        // 彩蛋：严格区分大小写、精确匹配，无补全
        if (body.equals("uqs UnperGG") || body.equals(ROOT + " UnperGG")) {
            UnperGGCommand.trigger(Minecraft.getInstance());
            return true;
        }
        // 旧写法 /uqs client UseSound ...：本地处理（无补全），避免落入服务端命令树报参数错误
        if (body.startsWith("uqs client")) {
            String[] parts = body.split(" ");
            if (parts.length < 2 || !parts[1].equals("client")) return false;
            handleLegacyClientCommand(parts);
            return true;
        }
        return false;
    }

    /** 旧写法 {@code /uqs client UseSound <player> <true|false>}；格式不对或缺在线玩家时报错，不发任何网络包。 */
    private static void handleLegacyClientCommand(String[] parts) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;
        if (parts.length != 5 || !parts[2].equals("UseSound")
                || !("true".equalsIgnoreCase(parts[4]) || "false".equalsIgnoreCase(parts[4]))) {
            tell(player, Component.translatable("key.quickshulker.command.client.usage").withStyle(ChatFormatting.RED));
            return;
        }
        Result result = applyUseSound(client, parts[3], "true".equalsIgnoreCase(parts[4]));
        tell(player, result.message());
    }

    /** {@code /uqsc UseSound <player> <true|false>} 的命令执行体。 */
    private static int setUseSound(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource source = ctx.getSource();
        Minecraft client = source.getClient();
        String name = StringArgumentType.getString(ctx, "player");
        boolean accept = BoolArgumentType.getBool(ctx, "enabled");
        Result result = applyUseSound(client, name, accept);
        if (result.ok()) {
            source.sendFeedback(result.message());
            return 1;
        }
        source.sendError(result.message());
        return 0;
    }

    private record Result(boolean ok, Component message) {
    }

    private static Result applyUseSound(Minecraft client, String name, boolean accept) {
        if (client.getConnection() == null) {
            return new Result(false, Component.translatable("key.quickshulker.command.client.notConnected"));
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
            return new Result(false, Component.translatable("key.quickshulker.command.client.unknownPlayer", name));
        }
        ClientSoundPrefs.setAccepted(id, accept);
        return new Result(true, Component.translatable(accept
                ? "key.quickshulker.command.client.useSound.accept"
                : "key.quickshulker.command.client.useSound.deny", realName));
    }

    /** 26.1+ 移除了 LocalPlayer.displayClientMessage，统一走 sendSystemMessage；旧版本保持原方法。 */
    private static void tell(LocalPlayer player, Component message) {
        //#if MC >= 26.1
        //$$ player.sendSystemMessage(message);
        //#else
        player.displayClientMessage(message, false);
        //#endif
    }

    /** Tab completion for the boolean argument: true / false (Brigadier's BoolArgumentType has none of its own). */
    private static CompletableFuture<Suggestions> suggestBoolean(CommandContext<FabricClientCommandSource> ctx, SuggestionsBuilder builder) {
        String typed = builder.getRemainingLowerCase();
        if ("true".startsWith(typed)) builder.suggest("true");
        if ("false".startsWith(typed)) builder.suggest("false");
        return builder.buildFuture();
    }

    /** Tab completion for the player argument: the names of the players currently listed on this connection. */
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

    private static UUID profileId(PlayerInfo info) {
        //#if MC >= 1.21.10
        return info.getProfile().id();
        //#else
        //$$ return info.getProfile().getId();
        //#endif
    }
}
