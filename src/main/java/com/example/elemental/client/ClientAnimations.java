package com.example.elemental.client;

import com.example.elemental.Elemental;
import com.example.elemental.SkillAnimationPayload;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Elemental.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientAnimations {
    private static final ResourceLocation LAYER =
            ResourceLocation.fromNamespaceAndPath(Elemental.ID, "skills");

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500,
                player -> new PlayerAnimationController(player,
                        (controller, state, animSetter) -> PlayState.STOP)));
    }

    public static void play(SkillAnimationPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(payload.entityId()) instanceof AbstractClientPlayer player
                && PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER)
                        instanceof PlayerAnimationController controller) {
            controller.triggerAnimation(ResourceLocation.fromNamespaceAndPath(Elemental.ID, payload.animation()));
        }
    }
}
