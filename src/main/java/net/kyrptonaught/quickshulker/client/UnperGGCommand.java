// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
//#if MC >= 26.1
//$$ import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
//#else
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//#endif
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.concurrent.CompletableFuture;

/**
 * {@code /uqs UnperGG} - a client-side easter egg command.
 * <p>
 * Only runs on the client (never sent to the server), only matches the exact spelling with strict case, and has no tab
 * completion at all. It fires once: after the first successful run the {@code unperGG} flag is written as {@code true}
 * into the config file; typing the command again prints nothing and does nothing. Putting the flag back to its default
 * {@code false} in the config file (the only place it can be changed - there is no menu switch for it) re-arms it, no
 * matter which world is or was loaded in between.
 */
@Environment(EnvType.CLIENT)
public final class UnperGGCommand {

    private static final String TRIGGER = "UnperGG";
    private static final String MESSAGE = "GG! Bro! This is Unperage!";

    private UnperGGCommand() {
    }

    public static void register() {
        //#if MC >= 26.1
        //$$ ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
        //$$         dispatcher.register(build()));
        //#else
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(build()));
        //#endif
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        //#if MC >= 26.1
        //$$ return ClientCommands.literal("uqs").then(ClientCommands.argument("egg", TOKEN).executes(UnperGGCommand::run));
        //#else
        return ClientCommandManager.literal("uqs").then(ClientCommandManager.argument("egg", TOKEN).executes(UnperGGCommand::run));
        //#endif
    }

    private static int run(CommandContext<FabricClientCommandSource> ctx) {
        Minecraft client = ctx.getSource().getClient();
        ConfigOptions options = QuickShulkerMod.getConfig();
        // Already triggered: completely silent. Only editing the config file back to the default re-arms it.
        if (options.unperGG) return 0;

        options.unperGG = true;
        QuickShulkerMod.config.save();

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

    /** Strict, case-sensitive token with no completion suggestions. */
    private static final ArgumentType<String> TOKEN = new ArgumentType<>() {
        @Override
        public String parse(com.mojang.brigadier.StringReader reader) throws CommandSyntaxException {
            int start = reader.getCursor();
            String word = reader.readUnquotedString();
            if (!TRIGGER.equals(word)) {
                reader.setCursor(start);
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
            }
            return word;
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            // No completion for the easter egg: it is never suggested.
            return Suggestions.empty();
        }
    };
}
