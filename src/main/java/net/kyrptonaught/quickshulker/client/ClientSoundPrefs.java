// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This client's own list of players whose item interaction sounds it does not want to hear.
 * <p>
 * Set with the client command {@code /uqs client UseSound <player> true|false}: true accepts that player's sounds
 * (plays them again), false refuses them (this client stays silent for that player's quick-open / quick-close
 * sounds). Persisted in {@code config/quickshulker-client-sound.json} as {@code {"muted": ["<uuid>", ...]}}.
 * Default: accept everyone - only refused players are stored.
 */
@Environment(EnvType.CLIENT)
public final class ClientSoundPrefs {

    private static final Set<UUID> MUTED = ConcurrentHashMap.newKeySet();
    private static boolean loaded = false;

    private ClientSoundPrefs() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("quickshulker-client-sound.json");
    }

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            Path path = file();
            if (!Files.isRegularFile(path)) return;
            JsonElement root = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) return;
            JsonElement muted = root.getAsJsonObject().get("muted");
            if (muted == null || !muted.isJsonArray()) return;
            for (JsonElement element : muted.getAsJsonArray()) {
                try {
                    MUTED.add(UUID.fromString(element.getAsString()));
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static synchronized void save() {
        try {
            JsonObject root = new JsonObject();
            JsonArray muted = new JsonArray();
            for (UUID id : MUTED) muted.add(id.toString());
            root.add("muted", muted);
            Files.writeString(file(), root.toString(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    /** True when this client should play the item sound that came from that player. */
    public static boolean accepts(UUID source) {
        load();
        return source == null || !MUTED.contains(source);
    }

    /** true: accept that player's item interaction sounds again; false: stop playing them on this client. */
    public static void setAccepted(UUID source, boolean accepted) {
        load();
        if (accepted) MUTED.remove(source);
        else MUTED.add(source);
        save();
    }
}
