// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

/**
 * One integer testing knob, exposed as {@code /uqs info <name> [value]}.
 * <p>
 * Knobs are registered rather than hand-written into the command tree: adding another one is a subclass plus one
 * {@link DebugKnobs#register} call, and the command, its range, its tab completion and its reply all follow from that.
 * <p>
 * The range is the contract - brigadier rejects anything outside {@code [min, max]} in red before {@link #apply} runs,
 * so an implementation never has to defend against out-of-range values. {@link #defaultValue()} is what
 * {@code /uqs info <name>} with no argument resets to.
 */
public abstract class DebugKnob {

    private final String name;
    private final int min;
    private final int max;
    private final int defaultValue;

    protected DebugKnob(String name, int min, int max, int defaultValue) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.defaultValue = defaultValue;
    }

    /** Literal the operator types after {@code /uqs info}. */
    public String name() {
        return this.name;
    }

    public int min() {
        return this.min;
    }

    public int max() {
        return this.max;
    }

    public int defaultValue() {
        return this.defaultValue;
    }

    /** Applies the value and returns what was actually stored, so the caller can report the real state. */
    public abstract int apply(MinecraftServer server, int value);

    /** One line describing the current state; shown after a change. */
    public abstract Component describe();

    /** Completion for the value argument. Defaults to the ends of the range plus a few round numbers. */
    public java.util.List<String> suggestions() {
        java.util.LinkedHashSet<String> values = new java.util.LinkedHashSet<>();
        values.add(String.valueOf(this.defaultValue));
        values.add(String.valueOf(this.min));
        for (int percent : new int[]{0, 25, 50, 75}) {
            if (percent > this.min && percent < this.max) values.add(String.valueOf(percent));
        }
        values.add(String.valueOf(this.max));
        return java.util.List.copyOf(values);
    }
}
