package com.example.elemental;

import com.example.elemental.client.ClientAnimations;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Сервер сообщает клиентам, какой игрок какую анимацию начал */
public record SkillAnimationPayload(int entityId, String animation) implements CustomPacketPayload {
    public static final Type<SkillAnimationPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Elemental.ID, "skill_animation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkillAnimationPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SkillAnimationPayload::entityId,
            ByteBufCodecs.STRING_UTF8, SkillAnimationPayload::animation,
            SkillAnimationPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(ChargePayload.TYPE, ChargePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> { ChargePayload.clientCharge = payload.charge(); }));
        event.registrar("1").playToServer(UltimatePayload.TYPE, UltimatePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) Ultimate.use(player);
                }));
        event.registrar("1").playToClient(TYPE, CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientAnimations.play(payload)));
    }

    public static void send(ServerPlayer player, String animation) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new SkillAnimationPayload(player.getId(), animation));
    }
}
