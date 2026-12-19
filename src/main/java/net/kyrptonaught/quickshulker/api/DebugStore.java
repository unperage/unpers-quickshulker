// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Shared storage for the {@code /uqs info} knobs: one properties file, one key per knob.
 * <p>
 * Each knob used to write the whole file itself, which meant setting one knob silently erased the others. Reading and
 * writing a single key keeps every knob independent while they still live together in
 * {@code config/quickshulker-debug.properties}.
 */
final class DebugStore {

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("quickshulker-debug.properties");
    }

    private static Properties read() {
        Properties props = new Properties();
        Path path = file();
        if (!Files.isRegularFile(path)) return props;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException ignored) {
        }
        return props;
    }

    private static void write(Properties props) {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                props.store(writer, "quickshulker /uqs info knobs");
            }
        } catch (IOException ignored) {
        }
    }

    private DebugStore() {
    }

    /** Reads one key, or {@code fallback} when the file or the key is missing or unreadable. */
    static int load(String key, int fallback) {
        String raw = read().getProperty(key);
        if (raw == null) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Replaces one key and keeps every other key in the file untouched. */
    static void save(String key, int value) {
        Properties props = read();
        props.setProperty(key, String.valueOf(value));
        write(props);
    }
}
