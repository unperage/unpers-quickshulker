// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.UUID;

/**
 * 客户端专属的 {@code /uqs ...} 子命令。
 * <p>
 * 之前通过 Fabric 客户端命令 API 注册本地 {@code /uqs} 根节点，但 Fabric 把客户端命令树合并进服务端命令树时
 * 会用同名根节点整体覆盖服务端的 {@code /uqs}（{@code CommandNode.addChild} 覆盖同名子节点），于是聊天里
 * {@code /uqs list}、{@code /uqs set ...} 等全被本地解析失败拦下（“错误的命令参数”），永远到不了服务端。
 * 现在不再注册任何客户端命令根，改为在 {@code ChatScreen.handleChatInput} 最开头拦截并本地处理
 * {@code /uqs client ...} 与彩蛋 {@code /uqs UnperGG}；其余 {@code /uqs ...} 原样交给服务端命令树执行。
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

    /**
     * 在聊天输入被发送/解析之前调用。返回 true 表示这是客户端本地命令、已处理完毕，调用方应取消原版后续处理；
     * 返回 false 表示按普通聊天/服务端命令继续。
     */
    public static boolean handleChatInput(String message) {
        if (message == null) return false;
        String normalized = message.trim().replaceAll("\\s+", " ");
        if (!normalized.startsWith("/")) return false;
        String body = normalized.substring(1);
        // 彩蛋：严格区分大小写、精确匹配，无补全
        if (body.equals("uqs UnperGG")) {
            UnperGGCommand.trigger(Minecraft.getInstance());
            return true;
        }
        if (!body.startsWith("uqs ")) return false;
        String[] parts = body.split(" ");
        if (parts.length >= 2 && parts[1].equals("client")) {
            handleClientCommand(parts);
            return true;
        }
        // 其余 /uqs 子命令（list / set / info ...）交给服务端命令树
        return false;
    }

    /** {@code /uqs client UseSound <player> <true|false>}；格式不对或缺在线玩家时报错，不发任何网络包。 */
    private static void handleClientCommand(String[] parts) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;
        if (parts.length != 5 || !parts[2].equals("UseSound")
                || !("true".equalsIgnoreCase(parts[4]) || "false".equalsIgnoreCase(parts[4]))) {
            error(player, "key.quickshulker.command.client.usage");
            return;
        }
        if (client.getConnection() == null) {
            error(player, "key.quickshulker.command.client.notConnected");
            return;
        }
        String name = parts[3];
        boolean accept = "true".equalsIgnoreCase(parts[4]);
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
            tell(player, Component.translatable("key.quickshulker.command.client.unknownPlayer", name).withStyle(ChatFormatting.RED));
            return;
        }
        ClientSoundPrefs.setAccepted(id, accept);
        tell(player, Component.translatable(accept
                ? "key.quickshulker.command.client.useSound.accept"
                : "key.quickshulker.command.client.useSound.deny", realName));
    }

    private static void error(LocalPlayer player, String key) {
        tell(player, Component.translatable(key).withStyle(ChatFormatting.RED));
    }

    /** 26.1+ 移除了 LocalPlayer.displayClientMessage，统一走 sendSystemMessage；旧版本保持原方法。 */
    private static void tell(LocalPlayer player, Component message) {
        //#if MC >= 26.1
        //$$ player.sendSystemMessage(message);
        //#else
        player.displayClientMessage(message, false);
        //#endif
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
