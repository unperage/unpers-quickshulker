// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.util;
//$$
//$$ import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
//$$ import net.minecraft.world.phys.Vec3;
//$$
//$$ import java.lang.reflect.Field;
//$$
//$$ /**
//$$  * 动力矿车“放置时朝玩家朝向启动”：物品 entity_data 只带 Fuel；矿车进入世界时若带燃料且推力为零，
//$$  * 就取放置者（附近最近的玩家）的视线水平方向 × 玩家到矿车的水平距离写入原版 {@code push} 字段。
//$$  * <p>
//$$  * 26.3 的 {@code MinecartFurnace.fuel} 是 private、{@code push} 是 public，这里用缓存的反射 Field 访问，
//$$  * 不引入 mixin（accessor mixin 一旦漏注册会在每次实体加载时抛 ClassCastException，319 就是这么坏的）。
//$$  */
//$$ public final class FurnaceMinecartLaunch {
//$$     private static final double SEARCH_RADIUS = 16.0D;
//$$     private static final double MIN_PUSH_SQR = 1.0E-6D;
//$$     private static Field fuelField;
//$$     private static Field pushField;
//$$
//$$     private FurnaceMinecartLaunch() {
//$$     }
//$$
//$$     public static void register() {
//$$         ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
//$$             if (entity instanceof MinecartFurnace furnace) launchOnPlacement(furnace, world);
//$$         });
//$$     }
//$$
//$$     private static void launchOnPlacement(MinecartFurnace furnace, ServerLevel world) {
//$$         try {
//$$             if (fuelField().getInt(furnace) <= 0) return;
//$$             Field push = pushField();
//$$             Object raw = push.get(furnace);
//$$             if (raw instanceof Vec3 existing && existing.lengthSqr() > MIN_PUSH_SQR) return;
//$$             Player placer = world.getNearestPlayer(furnace, SEARCH_RADIUS);
//$$             if (placer == null) return;
//$$             Vec3 look = placer.getLookAngle();
//$$             double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
//$$             if (horizontal <= 1.0E-4D) return;
//$$             double distance = furnace.position().subtract(placer.position()).horizontalDistance();
//$$             double magnitude = distance > 0.5D ? distance : 1.0D;
//$$             push.set(furnace, new Vec3(look.x / horizontal * magnitude, 0.0D, look.z / horizontal * magnitude));
//$$         } catch (ReflectiveOperationException e) {
//$$             QuickShulkerMod.LOGGER.warn("[QS-MINECART] placement direction hook failed", e);
//$$         }
//$$     }
//$$
//$$     private static Field fuelField() throws NoSuchFieldException {
//$$         if (fuelField == null) {
//$$             fuelField = MinecartFurnace.class.getDeclaredField("fuel");
//$$             fuelField.setAccessible(true);
//$$         }
//$$         return fuelField;
//$$     }
//$$
//$$     private static Field pushField() throws NoSuchFieldException {
//$$         if (pushField == null) {
//$$             pushField = MinecartFurnace.class.getField("push");
//$$         }
//$$         return pushField;
//$$     }
//$$ }
//#endif
