package com.example.elemental;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Клиент нажал клавишу супер атаки */
public record UltimatePayload() implements CustomPacketPayload {
    public static final Type<UltimatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Elemental.ID, "ultimate"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UltimatePayload> CODEC =
            StreamCodec.unit(new UltimatePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
