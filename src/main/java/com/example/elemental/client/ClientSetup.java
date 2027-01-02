package com.example.elemental.client;

import com.example.elemental.ChargePayload;
import com.example.elemental.Element;
import com.example.elemental.ElementArmor;
import com.example.elemental.Elemental;
import com.example.elemental.ModItems;
import com.example.elemental.RangedWeaponItem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Elemental.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyMapping ULTIMATE_KEY =
            new KeyMapping("key.elemental.ultimate", GLFW.GLFW_KEY_R, "key.categories.elemental");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(ULTIMATE_KEY);
    }

    @SubscribeEvent
    public static void bow(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.HUNTER_BOW.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> entity == null || entity.getUseItem() != stack ? 0.0F
                            : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(ModItems.HUNTER_BOW.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                            && entity.getUseItem() == stack ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void hud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                ResourceLocation.fromNamespaceAndPath(Elemental.ID, "ultimate"),
                (graphics, delta) -> drawCharge(graphics));
    }

    /** Шкала супер атаки над сытостью */
    private static void drawCharge(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        float charge = ChargePayload.clientCharge;
        if (charge < 0 || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        int x = g.guiWidth() / 2 + 10;
        int y = g.guiHeight() - mc.gui.rightHeight + 2;
        boolean full = charge >= 1.0F;
        int color = !full ? 0xFF3FA9F5 : (System.currentTimeMillis() / 250 % 2 == 0 ? 0xFFFFD23F : 0xFFFF8A1F);
        g.fill(x, y, x + 81, y + 7, 0xFF101018);
        g.fill(x + 1, y + 1, x + 1 + (int) (79 * Math.min(charge, 1.0F)), y + 6, color);
        for (int i = 1; i < 10; i++) g.fill(x + i * 8, y + 1, x + i * 8 + 1, y + 6, 0x80000000);
        if (full) {
            g.drawCenteredString(mc.font, ULTIMATE_KEY.getTranslatedKeyMessage(), x + 88, y - 1, 0xFFFFD23F);
        }
        mc.gui.rightHeight += 10;
    }

    @SubscribeEvent
    public static void armor(RegisterClientExtensionsEvent event) {
        // ружья и арбалеты держим как заряженный арбалет
        ModItems.ITEMS.getEntries().forEach(entry -> {
            if (entry.get() instanceof RangedWeaponItem weapon) {
                event.registerItem(new IClientItemExtensions() {
                    @Override
                    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand,
                            ItemStack stack) {
                        return entity.isUsingItem() && stack.getUseAnimation() == UseAnim.BOW
                                ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.CROSSBOW_HOLD;
                    }
                }, weapon);
            }
        });
        ModItems.ITEMS.getEntries().forEach(entry -> {
            if (entry.get() instanceof ElementArmor armor) {
                event.registerItem(new IClientItemExtensions() {
                    private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> models = new HashMap<>();

                    @Override
                    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                            EquipmentSlot slot, HumanoidModel<?> original) {
                        Element element = armor.element;
                        return models.computeIfAbsent(slot, s -> ArmorModels.create(element, s));
                    }
                }, armor);
            }
        });
    }
}
