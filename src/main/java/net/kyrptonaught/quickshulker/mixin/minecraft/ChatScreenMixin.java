// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.client.UqsClientCommand;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在聊天输入发送给连接/命令调度器之前，先截获不进命令树的客户端输入：彩蛋 {@code /uqs UnperGG}（及
 * {@code /uqsc UnperGG}）与旧写法 {@code /uqs client UseSound ...}。客户端命令根固定为 {@code /uqsc}，
 * 不占用服务端的 {@code /uqs} 根，服务端 list/set/info 等可直接在聊天执行。
 */
@Mixin(ChatScreen.class)
@Environment(EnvType.CLIENT)
public abstract class ChatScreenMixin {
    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void QS$handleClientCommands(String message, boolean addToHistory, CallbackInfo ci) {
        if (UqsClientCommand.handleChatInput(message)) {
            ci.cancel();
        }
    }
}
