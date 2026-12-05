// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.BiFunction;

public class ModContainerLevelAccess implements ContainerLevelAccess {
    public ItemStack stack;
    public Player player;
    public Level level;
    public BlockPos pos;

    public ModContainerLevelAccess(Player player, ItemStack itemStack) {
        this.stack = itemStack;
        this.player = player;
        this.level = player.level();
        this.pos = player.blockPosition();
    }

    @Override
    public <T> @NotNull Optional<T> evaluate(BiFunction<Level, BlockPos, T> getter) {
        return Optional.of(getter.apply(level, pos));
    }
}