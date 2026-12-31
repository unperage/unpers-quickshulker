// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player copy of the client's own "enabled items" switches, sent on join and after every change.
 * <p>
 * The switches belong to the player, but vanilla sends {@code ServerboundUseItemPacket} regardless of anything the
 * client decides - {@code MultiPlayerGameMode.useItem} builds that packet before {@code ItemStack.use} runs, so a
 * client-side callback cannot suppress it. The server is therefore the only place an item can actually be kept shut,
 * and to do that it has to know what this particular player turned off.
 * <p>
 * A player with no report (older client, or a vanilla client that cannot open these items anyway) is treated as
 * "everything on", which keeps the previous behaviour.
 */
public final class ClientSwitches {

    /** Must mirror the order used by {@link ConfigOptions#switchArray()} and the packet's {@code SIZE}. */
    public static final int SHULKER_BOX = 0;
    public static final int CRAFTING_TABLE = 1;
    public static final int STONECUTTER = 2;
    public static final int ENDER_CHEST = 3;
    public static final int SMITHING_TABLE = 4;
    public static final int LOOM = 5;
    public static final int ANVIL = 6;
    public static final int GRINDSTONE = 7;
    public static final int CARTOGRAPHY_TABLE = 8;
    public static final int BUNDLE = 29;
    // 额外容器（第一批）：索引必须与 ConfigOptions.switchArray() 的顺序一致
    public static final int CHEST = 9;
    public static final int TRAPPED_CHEST = 10;
    public static final int HOPPER = 11;
    public static final int DROPPER = 12;
    public static final int DISPENSER = 13;
    public static final int BARREL = 14;
    // 额外容器（第二批）
    public static final int COPPER_CHEST = 15;
    public static final int HOPPER_MINECART = 16;
    public static final int CHEST_MINECART = 17;
    public static final int CHEST_BOAT = 18;
    // 额外容器（第三批）
    public static final int SHELF = 19;
    public static final int LECTERN = 20;
    public static final int CHISELED_BOOKSHELF = 21;
    public static final int JUKEBOX = 22;
    public static final int DECORATED_POT = 23;
    public static final int ARMOR_STAND = 24;
    public static final int FURNACE_MINECART = 25;
    // 额外容器（第四批）
    public static final int CRAFTER = 26;
    public static final int COMPOSTER = 27;
    public static final int CAULDRON = 28;

    /** 以玩家 UUID 为键的服务器端副本；登出时在 DISCONNECT 中清除。 */
    private static final Map<UUID, boolean[]> SWITCHES = new ConcurrentHashMap<>();

    /**
     * 以玩家 UUID 为键的服务器端副本：该玩家客户端配置里的 {@code unperGG} 是否为 true。
     * 未上报（原版客户端/旧客户端）按 false 处理：彩蛋额外容器一律不开放。
     */
    private static final Set<UUID> UNPER_GG = ConcurrentHashMap.newKeySet();

    /**
     * Players whose client is this branch - known because only this branch's client sends the switches packet on
     * join. Used to decide who owns the anvil break roll: our client rolls it locally, everyone else is handled by
     * the server fallback.
     */
    private static final Set<UUID> BRANCH_CLIENTS = ConcurrentHashMap.newKeySet();

    private ClientSwitches() {
    }

    public static void update(ServerPlayer player, boolean[] values, boolean unperGG) {
        SWITCHES.put(player.getUUID(), values.clone());
        BRANCH_CLIENTS.add(player.getUUID());
        if (unperGG) UNPER_GG.add(player.getUUID());
        else UNPER_GG.remove(player.getUUID());
    }

    public static void clear(ServerPlayer player) {
        SWITCHES.remove(player.getUUID());
        BRANCH_CLIENTS.remove(player.getUUID());
        UNPER_GG.remove(player.getUUID());
    }

    /** 该玩家客户端是否已解锁彩蛋额外容器（unperGG）。 */
    public static boolean isUnperGG(ServerPlayer player) {
        return player != null && UNPER_GG.contains(player.getUUID());
    }

    /** True when this player runs a client build of this branch (it reported its switches on join). */
    public static boolean isOurClient(ServerPlayer player) {
        return player != null && BRANCH_CLIENTS.contains(player.getUUID());
    }

    /** True when this player's client has the given switch on, or when the client never reported. */
    public static boolean allows(ServerPlayer player, int switchIndex) {
        boolean[] values = SWITCHES.get(player.getUUID());
        if (values == null || switchIndex < 0 || switchIndex >= values.length) return true;
        return values[switchIndex];
    }

    /** Which switch governs a given item, or -1 when the item has none (shulker box handled separately). */
    public static int switchFor(String itemId) {
        // 动态变体：所有铜箱子（copper_chest / exposed_copper_chest / waxed_* 等）共用一个开关；所有运输船/竹筏共用一个开关
        if (itemId.endsWith("copper_chest")) return COPPER_CHEST;
        if (itemId.endsWith("_chest_boat") || itemId.endsWith("_chest_raft")) return CHEST_BOAT;
        if (itemId.endsWith("_shelf") && !itemId.endsWith("bookshelf")) return SHELF;
        if (itemId.equals("minecraft:bundle") || itemId.endsWith("_bundle")) return BUNDLE;
        return switch (itemId) {
            case "minecraft:shulker_box", "minecraft:white_shulker_box", "minecraft:orange_shulker_box",
                 "minecraft:magenta_shulker_box", "minecraft:light_blue_shulker_box", "minecraft:yellow_shulker_box",
                 "minecraft:lime_shulker_box", "minecraft:pink_shulker_box", "minecraft:gray_shulker_box",
                 "minecraft:light_gray_shulker_box", "minecraft:cyan_shulker_box", "minecraft:purple_shulker_box",
                 "minecraft:blue_shulker_box", "minecraft:brown_shulker_box", "minecraft:green_shulker_box",
                 "minecraft:red_shulker_box", "minecraft:black_shulker_box" -> SHULKER_BOX;
            case "minecraft:crafting_table" -> CRAFTING_TABLE;
            case "minecraft:stonecutter" -> STONECUTTER;
            case "minecraft:ender_chest" -> ENDER_CHEST;
            case "minecraft:smithing_table" -> SMITHING_TABLE;
            case "minecraft:loom" -> LOOM;
            case "minecraft:anvil", "minecraft:chipped_anvil", "minecraft:damaged_anvil" -> ANVIL;
            case "minecraft:grindstone" -> GRINDSTONE;
            case "minecraft:cartography_table" -> CARTOGRAPHY_TABLE;
            case "minecraft:chest" -> CHEST;
            case "minecraft:trapped_chest" -> TRAPPED_CHEST;
            case "minecraft:hopper" -> HOPPER;
            case "minecraft:dropper" -> DROPPER;
            case "minecraft:dispenser" -> DISPENSER;
            case "minecraft:barrel" -> BARREL;
            case "minecraft:hopper_minecart" -> HOPPER_MINECART;
            case "minecraft:chest_minecart" -> CHEST_MINECART;
            case "minecraft:lectern" -> LECTERN;
            case "minecraft:chiseled_bookshelf" -> CHISELED_BOOKSHELF;
            case "minecraft:jukebox" -> JUKEBOX;
            case "minecraft:decorated_pot" -> DECORATED_POT;
            case "minecraft:armor_stand" -> ARMOR_STAND;
            case "minecraft:furnace_minecart" -> FURNACE_MINECART;
            case "minecraft:crafter" -> CRAFTER;
            case "minecraft:composter" -> COMPOSTER;
            case "minecraft:cauldron" -> CAULDRON;
            default -> -1;
        };
    }

    /** Convenience for tests and diagnostics. */
    public static boolean allowsItem(ServerPlayer player, String itemId) {
        int index = switchFor(itemId);
        return index < 0 || allows(player, index);
    }

    /** id→switch index, computed once per item: the per-open check no longer hashes the id string every time. */
    private static final java.util.Map<net.minecraft.world.item.Item, Integer> SWITCH_INDEX = new java.util.concurrent.ConcurrentHashMap<>();

    /** Same as {@link #allowsItem(ServerPlayer, String)}, keyed by the item instead of its id. */
    public static boolean allowsItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        int index = SWITCH_INDEX.computeIfAbsent(item, it -> switchFor(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it).toString()));
        return index < 0 || allows(player, index);
    }
}
