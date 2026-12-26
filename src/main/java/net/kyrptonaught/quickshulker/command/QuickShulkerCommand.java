// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.kyrptonaught.quickshulker.api.DebugKnob;
import net.kyrptonaught.quickshulker.api.DebugKnobs;
import net.kyrptonaught.quickshulker.api.ServerRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//#if MC >= 26.4
//$$ import net.minecraft.server.permissions.Permissions;
//#endif
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * {@code /uqs} - the server operator's allow list for quick-opened containers.
 * <p>
 * This is the server half of the split: the client config decides what a player wants, and this decides what the
 * server permits. Either side turning an item off makes it unusable.
 *
 * <pre>
 * /uqs list
 * /uqs set all                 true|false   every container
 * /uqs set all_anvil           true|false   the three anvils
 * /uqs set all_shulker_box     true|false   every shulker box
 * /uqs set item &lt;id&gt;        true|false   one item
 * </pre>
 */
public final class QuickShulkerCommand {

    /**
     * The three anvils are separate items, not block states, so "anvil" alone leaves chipped and damaged behind.
     * Matching on the path (after the namespace) also picks up modded anvil variants, which is what an operator
     * expects from "all".
     */
    private static final Predicate<String> GROUP_ANVIL = id -> {
        String path = id.substring(id.indexOf(':') + 1);
        return path.equals("anvil") || path.endsWith("_anvil");
    };

    /** The plain shulker box plus every dyed one, including any a mod adds. */
    private static final Predicate<String> GROUP_SHULKER = id -> id.endsWith("shulker_box");

    private QuickShulkerCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("uqs")
                //#if MC >= 26.4
                //$$ .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                //#elseif MC >= 1.21.11
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                //#else
                //$$ .requires(source -> source.hasPermission(2))
                //#endif
                // No handler on the bare command: "/uqs" on its own only shows the sub-command list, the operator has
                // to say what they want ("/uqs list", "/uqs set ...").
                .then(Commands.literal("list").executes(QuickShulkerCommand::list))
                .then(Commands.literal("set")
                        .then(Commands.literal("all")
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(QuickShulkerCommand::setAll)))
                        .then(Commands.literal("all_anvil")
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(ctx -> setGroup(ctx, "all_anvil", GROUP_ANVIL))))
                        .then(Commands.literal("all_shulker_box")
                                .then(Commands.argument("enabled", BoolArgumentType.bool())
                                        .executes(ctx -> setGroup(ctx, "all_shulker_box", GROUP_SHULKER))))
                        .then(Commands.literal("item")
                                .then(Commands.argument("item", StringArgumentType.word())
                                        .suggests(QuickShulkerCommand::suggestItems)
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(QuickShulkerCommand::setOne)))))
                // Testing knobs. "/uqs info" on its own does nothing: every knob supplies its own sub-command, range,
                // completion and reply, so adding a knob never touches this class.
                .then(buildInfo()));
    }

    /** Builds {@code /uqs info <knob> [value]} out of {@link DebugKnobs}. */
    private static LiteralArgumentBuilder<CommandSourceStack> buildInfo() {
        LiteralArgumentBuilder<CommandSourceStack> info = Commands.literal("info");
        for (DebugKnob knob : DebugKnobs.knobs()) {
            info.then(Commands.literal(knob.name())
                    // No argument only reports the current value - it never resets anything.
                    .executes(ctx -> showKnob(ctx, knob))
                    .then(Commands.argument("value", IntegerArgumentType.integer(knob.min(), knob.max()))
                            .suggests((ctx, builder) -> {
                                for (String suggestion : knob.suggestions()) builder.suggest(suggestion);
                                return builder.buildFuture();
                            })
                            .executes(ctx -> applyKnob(ctx, knob, IntegerArgumentType.getInteger(ctx, "value")))));
        }
        // Not a numeric knob: picks players and flips their sound-broadcast permission.
        info.then(Commands.literal("UseSound")
                .then(Commands.argument("targets", EntityArgument.players())
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(QuickShulkerCommand::setUsingSound))));
        return info;
    }

    private static int setUsingSound(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "targets");
        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
        if (players.isEmpty()) return 0;
        for (ServerPlayer player : players) {
            net.kyrptonaught.quickshulker.api.UsingSound.set(player, enabled);
        }
        // "@a" asks for everyone at once, so it gets a single collective reply instead of one line per player.
        if (ctx.getInput().contains("@a")) {
            ctx.getSource().sendSuccess(() -> Component.translatable(enabled
                    ? "key.quickshulker.command.usingSound.all.enabled"
                    : "key.quickshulker.command.usingSound.all.disabled"), true);
        } else {
            for (ServerPlayer player : players) {
                ctx.getSource().sendSuccess(() -> Component.translatable(enabled
                        ? "key.quickshulker.command.usingSound.enabled"
                        : "key.quickshulker.command.usingSound.disabled", player.getDisplayName()), true);
            }
        }
        return players.size();
    }

    /** No value typed: report the current state and change nothing. */
    private static int showKnob(CommandContext<CommandSourceStack> ctx, DebugKnob knob) {
        ctx.getSource().sendSuccess(knob::describe, false);
        return 1;
    }

    private static int applyKnob(CommandContext<CommandSourceStack> ctx, DebugKnob knob, int value) {
        int applied = knob.apply(ctx.getSource().getServer(), value);
        ctx.getSource().sendSuccess(knob::describe, true);
        return applied;
    }

    /** Item ids without the namespace: everyone types {@code stonecutter}, nobody types {@code minecraft:stonecutter}. */
    private static CompletableFuture<Suggestions> suggestItems(
            CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder) {
        List<String> options = new ArrayList<>();
        ServerRules.registered().keySet().stream()
                .map(id -> id.replace("minecraft:", ""))
                .sorted()
                .forEach(options::add);
        for (String option : options) builder.suggest(option);
        return builder.buildFuture();
    }

    private static int setAll(CommandContext<CommandSourceStack> ctx) {
        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
        ServerRules.setAll(enabled);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "key.quickshulker.command.all", enabled ? on() : off()), true);
        return 1;
    }

    private static int setGroup(CommandContext<CommandSourceStack> ctx, String group, Predicate<String> filter) {
        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
        int matched = ServerRules.setMatching(filter, enabled);
        if (matched == 0) {
            ctx.getSource().sendFailure(Component.translatable("key.quickshulker.command.unknown", group));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "key.quickshulker.command.group", group, enabled ? on() : off(), matched), true);
        return matched;
    }

    private static int setOne(CommandContext<CommandSourceStack> ctx) {
        String item = StringArgumentType.getString(ctx, "item");
        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
        CommandSourceStack source = ctx.getSource();

        String id = item.contains(":") ? item : "minecraft:" + item;
        if (!ServerRules.registered().containsKey(id)) {
            source.sendFailure(Component.translatable("key.quickshulker.command.unknown", id));
            return 0;
        }
        ServerRules.set(id, enabled);
        source.sendSuccess(() -> Component.translatable(
                "key.quickshulker.command.one", id, enabled ? on() : off()), true);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        Map<String, Item> items = ServerRules.registered();
        if (items.isEmpty()) {
            source.sendFailure(Component.translatable("key.quickshulker.command.empty"));
            return 0;
        }
        for (Map.Entry<String, Item> entry : items.entrySet()) {
            String id = entry.getKey();
            Component name = Component.translatable(entry.getValue().getDescriptionId());
            String state = ServerRules.isAllowed(id) ? on() : off();
            // id, then the localised item name, then the current state - the name is what the operator recognises,
            // the id is what has to be typed.
            source.sendSuccess(() -> Component.literal(id + " ").append(name).append(Component.literal(" " + state)), false);
        }
        return items.size();
    }

    private static String on() {
        return Component.translatable("key.quickshulker.command.enabled").getString();
    }

    private static String off() {
        return Component.translatable("key.quickshulker.command.disabled").getString();
    }
}
