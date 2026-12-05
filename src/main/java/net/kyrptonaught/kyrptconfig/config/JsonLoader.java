// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config;


import java.io.InputStream;

public interface JsonLoader {

    AbstractConfigFile loadFromString(String input, Class<? extends AbstractConfigFile> output) throws Exception;

    AbstractConfigFile loadFromInputStream(InputStream input, Class<? extends AbstractConfigFile> output) throws Exception;

    String toString(AbstractConfigFile config) throws Exception;
}
