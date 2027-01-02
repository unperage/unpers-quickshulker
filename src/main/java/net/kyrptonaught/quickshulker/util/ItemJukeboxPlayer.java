// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

 package net.kyrptonaught.quickshulker.util;

 import net.kyrptonaught.quickshulker.network.ItemJukeboxPacket;
 import net.minecraft.core.Holder;
 import net.minecraft.core.NonNullList;
 import net.minecraft.core.component.DataComponents;
 import net.minecraft.resources.Identifier;
 import net.minecraft.server.MinecraftServer;
 import net.minecraft.server.level.ServerLevel;
 import net.minecraft.server.level.ServerPlayer;
 import net.minecraft.world.item.ItemStack;
 import net.minecraft.world.item.JukeboxSong;
 import net.minecraft.world.item.component.ItemContainerContents;

 import java.util.HashMap;
 import java.util.Iterator;
 import java.util.Map;
 import java.util.Optional;
 import java.util.UUID;

 /**
  * 物品形式唱片机的播放会话（服务端）。
  * <p>
  * 快捷界面里放进唱片后开始：把曲目音效广播给播放者同世界所有玩家，由各客户端创建一个跟随播放者位置的
  * {@code TickableSoundInstance}；会话在曲目长度 + 20gt 后、或唱片被取出时结束并通知各客户端停止。
  * 关闭界面不停止，只有“取出唱片 / 播完 / 播放者离线或切维”才停止。
  */
 public final class ItemJukeboxPlayer {
     private static final Map<UUID, Session> ACTIVE = new HashMap<>();
     /** 原版 JukeboxSong.hasFinished 的收尾余量：lengthInTicks() + 20gt 才算放完。 */
     private static final long SONG_END_PADDING_TICKS = 20L;

     private static final class Session {
         final ServerPlayer player;
         final ServerLevel level;
         final Identifier soundId;
         final int entityId;
         final long endTick;
         /** 触发播放的唱片机物品堆快照；按内容匹配，创造模式同步/点击生成的等值新对象或挪到光标上不算离开。 */
         ItemStack sourceStack;

         Session(ServerPlayer player, ServerLevel level, Identifier soundId, int entityId, long endTick, ItemStack sourceStack) {
             this.player = player;
             this.level = level;
             this.soundId = soundId;
             this.entityId = entityId;
             this.endTick = endTick;
             this.sourceStack = sourceStack;
         }
     }

     private ItemJukeboxPlayer() {
     }

     /** 唱片机槽位变化（放入 / 更换 / 取出唱片）时调用；参数是写回了 components 的唱片机物品。 */
     public static void update(ServerPlayer player, ItemStack jukeboxStack) {
         if (player == null || player.hasDisconnected() || jukeboxStack.isEmpty()) return;
         ItemStack record = ItemStack.EMPTY;
         ItemContainerContents contents = jukeboxStack.getComponents().get(DataComponents.CONTAINER);
         if (contents != null) {
             NonNullList<ItemStack> list = NonNullList.withSize(1, ItemStack.EMPTY);
             contents.copyInto(list);
             record = list.get(0);
         }
 //#if MC >= 26.1
//$$         Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(record);
//#else
        Optional<Holder<JukeboxSong>> song = record.isEmpty() ? Optional.empty() : JukeboxSong.fromStack(player.level().registryAccess(), record);
//#endif
         if (song.isEmpty()) {
             stopFor(player, true);
             return;
         }
         Holder<JukeboxSong> holder = song.get();
         Identifier soundId = holder.value().soundEvent().value().location();
         Session existing = ACTIVE.get(player.getUUID());
         if (existing != null && existing.soundId.equals(soundId) && existing.player == player && existing.level == player.level()) {
             // 同一首还在放：不重新开始，只刷新物品快照（组件可能因本次保存而更新）
             existing.sourceStack = jukeboxStack.copy();
             return;
         }
         stopFor(player, true);
         ServerLevel level = player.level();
         long endTick = level.getGameTime() + holder.value().lengthInTicks() + SONG_END_PADDING_TICKS;
         Session session = new Session(player, level, soundId, player.getId(), endTick, jukeboxStack.copy());
         ACTIVE.put(player.getUUID(), session);
         for (ServerPlayer listener : level.players()) {
             ItemJukeboxPacket.sendStart(listener, session.entityId, soundId);
         }
     }

     private static void stopFor(ServerPlayer player, boolean notify) {
         Session session = ACTIVE.remove(player.getUUID());
         if (session == null) return;
         if (notify) notifyStop(session);
     }

     private static void notifyStop(Session session) {
         for (ServerPlayer listener : session.level.players()) {
             ItemJukeboxPacket.sendStop(listener, session.entityId);
         }
     }

     /** 每个服务端 tick：到时长 / 播放者离线、被移除、换维度、或唱片机物品已不在背包 → 结束会话并通知停止。 */
     public static void tick(MinecraftServer server) {
         if (ACTIVE.isEmpty()) return;
         Iterator<Map.Entry<UUID, Session>> iterator = ACTIVE.entrySet().iterator();
         while (iterator.hasNext()) {
             Session session = iterator.next().getValue();
             boolean ended = session.player.hasDisconnected()
                     || session.player.isRemoved()
                     || session.player.level() != session.level
                     || session.level.getGameTime() >= session.endTick
                     || !stillInInventory(session.player, session.sourceStack);
             if (!ended) continue;
             iterator.remove();
             notifyStop(session);
         }
     }

     /**
      * 唱片机是否仍在播放者身上：按物品+组件内容匹配背包所有槽位以及当前菜单光标上的物品。
      * 这样创造模式同步生成的新等值对象、点击吸附光标、在背包内挪位置都不会停播；
      * 丢弃到世界、放进箱子、被销毁或替换成别的内容时找不到匹配项，就会停止。
      */
     private static boolean stillInInventory(ServerPlayer player, ItemStack snapshot) {
         if (snapshot == null || snapshot.isEmpty()) return false;
         var inventory = player.getInventory();
         for (int i = 0; i < inventory.getContainerSize(); i++) {
             if (ItemStack.isSameItemSameComponents(inventory.getItem(i), snapshot)) return true;
         }
         if (player.containerMenu != null) {
             return ItemStack.isSameItemSameComponents(player.containerMenu.getCarried(), snapshot);
         }
         return false;
     }

     public static void onDisconnect(ServerPlayer player) {
         stopFor(player, true);
     }
 }
