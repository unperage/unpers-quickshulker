// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry behind {@code /uqs info}: every {@link DebugKnob} registered here becomes a sub-command of its own.
 * <p>
 * Registration has to happen before the command is built, which is why the mod registers its built-in knobs
 * ({@link #registerBuiltins()}) right before handing the command to the dispatcher.
 */
public final class DebugKnobs {

    private static final Map<String, DebugKnob> KNOBS = new LinkedHashMap<>();

    private DebugKnobs() {
    }

    public static void register(DebugKnob knob) {
        if (knob == null) return;
        KNOBS.put(knob.name(), knob);
    }

    /** Registered knobs in registration order, which is the order they appear in tab completion. */
    public static Collection<DebugKnob> knobs() {
        return KNOBS.values();
    }

    /** Registers the knobs this mod ships with. Call once, before the command tree is built. */
    public static void registerBuiltins() {
        register(new AnvilBrokenKnob());
        register(new AllowMaxNumKnob());
    }
}
