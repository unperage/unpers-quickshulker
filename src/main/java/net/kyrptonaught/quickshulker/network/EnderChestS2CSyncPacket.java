// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.util.PacketUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class EnderChestS2CSyncPacket {

    public record S2CEChestContentPacket(List<ItemStack> itemStacks) implements CustomPacketPayload {

        //#if MC <= 1.20.6
        //$$ public static final Type<S2CEChestContentPacket> S2C_ECHEST_CONTENT_PACKET_ID = new Type<>(ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "s2c_echest_content_packet"));
        //#elseif MC >= 1.21.11
        public static final Type<S2CEChestContentPacket> S2C_ECHEST_CONTENT_PACKET_ID = new Type<>(Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "s2c_echest_content_packet"));
        //#else
        //$$ public static final Type<S2CEChestContentPacket> S2C_ECHEST_CONTENT_PACKET_ID = new Type<>(ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "s2c_echest_content_packet"));
        //#endif
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CEChestContentPacket> CODEC = StreamCodec.composite(ItemStack.OPTIONAL_LIST_STREAM_CODEC, S2CEChestContentPacket::itemStacks, S2CEChestContentPacket::new);

        public static void send(ServerPlayer player, List<ItemStack> itemStacks) {
            // Players without QuickShulker (vanilla clients, or some other fork) must never receive this: it is sent
            // unprompted on join, so unlike the request/response packets there is no client action gating it.
            if (!ServerPlayNetworking.canSend(player, S2C_ECHEST_CONTENT_PACKET_ID)) return;
            ServerPlayNetworking.send(player, new S2CEChestContentPacket(itemStacks));
        }

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return S2C_ECHEST_CONTENT_PACKET_ID;
        }
    }

    public record S2CEChestSlotPacket(int slotId, ItemStack itemStack) implements CustomPacketPayload {
        //#if MC <= 1.20.6
        //$$ public static final Type<S2CEChestSlotPacket> S2C_ECHEST_SLOT_PACKET_ID = new Type<>(ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "s2c_echest_slot_packet"));
        //#else
        public static final Type<S2CEChestSlotPacket> S2C_ECHEST_SLOT_PACKET_ID = new Type<>(Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "s2c_echest_slot_packet"));
        //#endif
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CEChestSlotPacket> CODEC = StreamCodec.ofMember(
                (value, buf) -> {
                    buf.writeInt(value.slotId);
                    PacketUtils.writeItemStack(buf, value.itemStack);
                },
                buf -> new S2CEChestSlotPacket(buf.readInt(), PacketUtils.readItemStack(buf)));

        public static void send(ServerPlayer player, int slotId, ItemStack itemStack) {
            if (!ServerPlayNetworking.canSend(player, S2C_ECHEST_SLOT_PACKET_ID)) return;
            ServerPlayNetworking.send(player, new S2CEChestSlotPacket(slotId, itemStack));
        }

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return S2C_ECHEST_SLOT_PACKET_ID;
        }
    }
}
