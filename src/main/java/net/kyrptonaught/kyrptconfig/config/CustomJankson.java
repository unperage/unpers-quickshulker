// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config;

import lib.blue.endless.jankson.Jankson;

import java.lang.reflect.Field;

public class CustomJankson {
    public static Jankson.Builder customJanksonBuilder() {
        return new Jankson.Builder();
    }

    public static Boolean shouldSerializeField(Object t, Field field) {
        if (t instanceof CustomSerializable customSerializable)
            return customSerializable.shouldSerializeField(field);
        return true;
    }
}
