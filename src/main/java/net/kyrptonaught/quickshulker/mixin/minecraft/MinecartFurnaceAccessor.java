// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.x 的动力矿车推力/燃料字段访问器：放置后由 ServerEntityEvents.ENTITY_LOAD 按放置玩家朝向设置 push。 */
@Mixin(MinecartFurnace.class)
public interface MinecartFurnaceAccessor {
    @Accessor("push")
    Vec3 QS$getPush();

    @Accessor("push")
    void QS$setPush(Vec3 push);

    @Accessor("fuel")
    int QS$getFuel();
}
