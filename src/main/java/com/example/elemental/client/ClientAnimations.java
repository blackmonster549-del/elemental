package com.example.elemental.client;

import com.example.elemental.Elemental;
import com.example.elemental.SkillAnimationPayload;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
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
    private static final ResourceLocation ATTACKS = id("attacks");
    private static final ResourceLocation MOVEMENT = id("movement");
    private static final ResourceLocation SKILLS = id("skills");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Elemental.ID, path);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // ходьба и прыжки: только от третьего лица, чтобы не мешать камере
            PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(MOVEMENT, 900,
                    player -> new PlayerAnimationController(player,
                            (c, state, animSetter) -> PlayState.STOP));
            register(ATTACKS, 1500);
            register(SKILLS, 1600);
        });
    }

    /** Слой анимаций, который виден и от третьего, и от первого лица */
    private static void register(ResourceLocation layer, int priority) {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(layer, priority, player -> {
            PlayerAnimationController controller = new PlayerAnimationController(player,
                    (c, state, animSetter) -> PlayState.STOP);
            controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            controller.setFirstPersonConfiguration(new FirstPersonConfiguration()
                    .setShowRightArm(true).setShowLeftArm(true).setShowArmor(true));
            return controller;
        });
    }

    private static void trigger(AbstractClientPlayer player, ResourceLocation layer, String animation) {
        if (PlayerAnimationAccess.getPlayerAnimationLayer(player, layer)
                instanceof PlayerAnimationController controller) {
            controller.triggerAnimation(id(animation));
        }
    }

    public static void attack(AbstractClientPlayer player, String animation) {
        trigger(player, ATTACKS, animation);
    }

    public static void movement(AbstractClientPlayer player, String animation) {
        trigger(player, MOVEMENT, animation);
    }

    public static void play(SkillAnimationPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(payload.entityId()) instanceof AbstractClientPlayer player) {
            trigger(player, SKILLS, payload.animation());
        }
    }
}
