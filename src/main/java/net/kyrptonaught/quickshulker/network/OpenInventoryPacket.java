// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class OpenInventoryPacket implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation OPEN_INV = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "open_inv");
    //#elseif MC >= 1.21.11
    public static final Identifier OPEN_INV = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "open_inv");
    //#else
    //$$ public static final ResourceLocation OPEN_INV = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "open_inv");
    //#endif

    public static final Type<OpenInventoryPacket> OPEN_INV_ID = new CustomPacketPayload.Type<>(OPEN_INV);

    public static final StreamCodec<FriendlyByteBuf, OpenInventoryPacket> CODEC = StreamCodec.ofMember(OpenInventoryPacket::write, buf -> new OpenInventoryPacket());

    public static void send(ServerPlayer player) {
        // Guarded the same way as the ender chest sync: only clients that actually registered QuickShulker's channel
        // get the packet. Without this the server pushed mod-only payloads at vanilla clients.
        if (!ServerPlayNetworking.canSend(player, OPEN_INV_ID)) return;
        ServerPlayNetworking.send(player, new OpenInventoryPacket());
    }

    private void write(FriendlyByteBuf buf) {}

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return OPEN_INV_ID;
    }

}
