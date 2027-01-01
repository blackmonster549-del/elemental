package com.example.elemental;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Заполнение шкалы от 0 до 1, -1 если класс не выбран */
public record ChargePayload(float charge) implements CustomPacketPayload {
    public static final Type<ChargePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Elemental.ID, "charge"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChargePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, ChargePayload::charge, ChargePayload::new);

    /** Последнее значение, полученное клиентом */
    public static float clientCharge = -1;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
