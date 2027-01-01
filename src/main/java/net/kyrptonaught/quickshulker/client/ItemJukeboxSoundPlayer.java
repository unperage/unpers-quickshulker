// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.client;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.resources.sounds.AbstractSoundInstance;
//$$ import net.minecraft.client.resources.sounds.SoundInstance;
//$$ import net.minecraft.client.resources.sounds.TickableSoundInstance;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.sounds.SoundSource;
//$$ import net.minecraft.world.entity.Entity;
//$$
//$$ import java.util.ArrayList;
//$$ import java.util.HashMap;
//$$ import java.util.Map;
//$$
//$$ /**
//$$  * 客户端：物品唱片机音效。每个音源实体一个 {@link ItemJukeboxSound}，
//$$  * 其 getX/getY/getZ 每 tick 直接读实体坐标 → 播放原点跟随播放者移动；
//$$  * 服务端广播给同世界玩家，各自本地播放。
//$$  */
//$$ @Environment(EnvType.CLIENT)
//$$ public final class ItemJukeboxSoundPlayer {
//$$     private static final Map<Integer, ItemJukeboxSound> ACTIVE = new HashMap<>();
//$$
//$$     private ItemJukeboxSoundPlayer() {
//$$     }
//$$
//$$     public static void play(int entityId, Identifier soundId, Entity follower) {
//$$         stop(entityId);
//$$         ItemJukeboxSound sound = new ItemJukeboxSound(soundId, follower);
//$$         ACTIVE.put(entityId, sound);
//$$         Minecraft.getInstance().getSoundManager().play(sound);
//$$     }
//$$
//$$     public static void stop(int entityId) {
//$$         ItemJukeboxSound sound = ACTIVE.remove(entityId);
//$$         if (sound == null) return;
//$$         sound.stopSound();
//$$         Minecraft.getInstance().getSoundManager().stop(sound);
//$$     }
//$$
//$$     public static void stopAll() {
//$$         for (Integer id : new ArrayList<>(ACTIVE.keySet())) stop(id);
//$$     }
//$$
//$$     private static final class ItemJukeboxSound extends AbstractSoundInstance implements TickableSoundInstance {
//$$         private final Entity follower;
//$$         private boolean stopped;
//$$
//$$         ItemJukeboxSound(Identifier soundId, Entity follower) {
//$$             super(soundId, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
//$$             this.follower = follower;
//$$             this.volume = 1.0F;
//$$             this.pitch = 1.0F;
//$$             this.attenuation = SoundInstance.Attenuation.LINEAR;
//$$         }
//$$
//$$         @Override
//$$         public boolean isStopped() {
//$$             return this.stopped || this.follower.isRemoved();
//$$         }
//$$
//$$         @Override
//$$         public void tick() {
//$$         }
//$$
//$$         void stopSound() {
//$$             this.stopped = true;
//$$         }
//$$
//$$         @Override
//$$         public double getX() {
//$$             return this.follower.getX();
//$$         }
//$$
//$$         @Override
//$$         public double getY() {
//$$             return this.follower.getY();
//$$         }
//$$
//$$         @Override
//$$         public double getZ() {
//$$             return this.follower.getZ();
//$$         }
//$$
//$$         @Override
//$$         public boolean canStartSilent() {
//$$             return true;
//$$         }
//$$     }
//$$ }
//#endif
