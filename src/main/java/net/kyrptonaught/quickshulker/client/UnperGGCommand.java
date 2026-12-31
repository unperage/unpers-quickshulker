// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/**
 * {@code /uqs UnperGG} - a client-side easter egg command.
 * <p>
 * Only runs on the client (never sent to the server), only matches the exact spelling with strict case, and has no tab
 * completion at all. It is matched by {@link UqsClientCommand#handleChatInput(String)} before the chat input reaches
 * the command dispatcher, so it never registers a client-side {@code /uqs} root that would shadow the server's
 * {@code /uqs} command tree. It fires once: after the first successful run the {@code unperGG} flag is written as
 * {@code true} into the config file; typing the command again prints nothing and does nothing. Putting the flag back
 * to its default {@code false} in the config file (the only place it can be changed - there is no menu switch for it)
 * re-arms it, no matter which world is or was loaded in between.
 */
@Environment(EnvType.CLIENT)
public final class UnperGGCommand {

    private static final String MESSAGE = "GG! Bro! This is Unperage!";

    private UnperGGCommand() {
    }

    /** Runs the easter egg locally; returns 1 if it fired this time, 0 if it had already fired before. */
    public static int trigger(Minecraft client) {
        ConfigOptions options = QuickShulkerMod.getConfig();
        // Already triggered: completely silent. Only editing the config file back to the default re-arms it.
        if (options.unperGG) return 0;

        options.unperGG = true;
        QuickShulkerMod.config.save();
        // 立刻把新的 unperGG 状态同步给服务端，无需重连即可使用彩蛋额外容器
        if (client.player != null) QuickShulkerModClient.sendSwitches();

        LocalPlayer player = client.player;
        if (player != null) {
            // The level-up sound the player hears when their experience level reaches a multiple of 5.
            player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
            //#if MC >= 26.1
            //$$ player.sendSystemMessage(Component.literal(MESSAGE));
            //#else
            player.displayClientMessage(Component.literal(MESSAGE), false);
            //#endif
        }
        return 1;
    }
}
