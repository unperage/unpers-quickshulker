// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/**
 * Imports the sorting settings from an Inventory Profiles Next config file.
 * <p>
 * IPN stores its config as {@code config/inventoryprofilesnext/inventoryprofiles.json}; only keys that differ from the
 * defaults are written there, and the keys are the lower-case config names ({@code sort_order}, {@code custom_rule},
 * ...). The values are the IPN enum names: {@code DEFAULT} (creative menu order), {@code ITEM_NAME}, {@code ITEM_ID},
 * {@code RAW_ID}, {@code ACCUMULATED_COUNT_DESCENDING}, {@code ACCUMULATED_COUNT_ASCENDING}, {@code CUSTOM}.
 * <p>
 * The file layout has changed between IPN versions, so the lookup walks the whole JSON tree instead of assuming a
 * fixed nesting. Unknown modes fall back to the default creative-inventory order.
 */
public final class IpnSortingImport {

    private static final String[] CANDIDATES = {
            "inventoryprofilesnext/inventoryprofiles.json",
            "inventoryprofilesnext.json",
            "inventoryprofiles.json"
    };

    private IpnSortingImport() {
    }

    /** Reads the IPN config (if present) and applies its sorting settings to the given options. */
    public static boolean importSorting(ConfigOptions options) {
        JsonObject root = readIpn();
        if (root == null) return false;
        String order = findString(root, "sort_order");
        if (order == null) order = findString(root, "regular_sort_order");
        if (order == null) return false;
        order = order.toUpperCase(Locale.ROOT);
        switch (order) {
            case "CUSTOM" -> {
                options.sortCustom = true;
                options.sortById = false;
                options.sortCustomOrder = ruleToIds(findString(root, "custom_rule"));
            }
            case "ITEM_ID", "RAW_ID", "ITEM_NAME" -> {
                options.sortCustom = false;
                options.sortById = true;
            }
            // DEFAULT (creative menu order); the count based modes have no counterpart here and use the default too.
            default -> {
                options.sortCustom = false;
                options.sortById = false;
            }
        }
        return true;
    }

    private static JsonObject readIpn() {
        try {
            Path configDir = FabricLoader.getInstance().getConfigDir();
            for (String candidate : CANDIDATES) {
                Path file = configDir.resolve(candidate);
                if (!Files.isRegularFile(file)) continue;
                JsonElement element = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
                if (element.isJsonObject()) return element.getAsJsonObject();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String findString(JsonObject object, String key) {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(key) && entry.getValue().isJsonPrimitive()) {
                return entry.getValue().getAsString();
            }
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                String found = findString(entry.getValue().getAsJsonObject(), key);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Keeps only the item ids out of an IPN rule text, in their original order (rule keywords are dropped). */
    private static String ruleToIds(String rule) {
        if (rule == null) return "";
        StringBuilder ids = new StringBuilder();
        for (String token : rule.split("[\\s,;]+")) {
            String text = token.trim();
            if (text.isEmpty() || text.startsWith("@") || text.startsWith("::") || text.startsWith("#")
                    || text.startsWith("//")) continue;
            int colon = text.indexOf(':');
            if (colon <= 0 || text.indexOf(':', colon + 1) >= 0) continue;
            if (ids.length() > 0) ids.append(", ");
            ids.append(text);
        }
        return ids.toString();
    }
}
