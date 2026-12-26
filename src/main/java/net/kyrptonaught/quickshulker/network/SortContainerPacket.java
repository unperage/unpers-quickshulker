// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.ContainerSorter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#if MC >= 1.21.11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.jetbrains.annotations.NotNull;

/**
 * Client request to sort something: {@code target >= 0} is the menu slot of a hovered container item (hover
 * pre-sort), {@code target < 0} asks for the one-key sort of the currently open container (or main inventory).
 */
public record SortContainerPacket(int target) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation SORT_CONTAINER = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "sort_container");
    //#elseif MC >= 1.21.11
    public static final Identifier SORT_CONTAINER = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "sort_container");
    //#else
    //$$ public static final ResourceLocation SORT_CONTAINER = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "sort_container");
    //#endif

    public static final Type<SortContainerPacket> SORT_CONTAINER_ID = new Type<>(SORT_CONTAINER);

    public static final StreamCodec<FriendlyByteBuf, SortContainerPacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> buf.writeVarInt(value.target),
            buf -> new SortContainerPacket(buf.readVarInt()));

    public static void registerReceivePacket() {
        PayloadTypeRegistry.playC2S().register(SortContainerPacket.SORT_CONTAINER_ID, SortContainerPacket.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SortContainerPacket.SORT_CONTAINER_ID, (payload, context) ->
                context.server().execute(() -> ContainerSorter.handleRequest(context.player(), payload.target())));
    }

    @Environment(EnvType.CLIENT)
    public static void send(int target) {
        ClientPlayNetworking.send(new SortContainerPacket(target));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return SORT_CONTAINER_ID;
    }
}
