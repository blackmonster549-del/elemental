package com.example.elemental;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class SetBonus {
    private static boolean wears(Player p, Element element) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(p.getItemBySlot(slot).getItem() instanceof ElementArmor a) || a.element != element) return false;
        }
        return true;
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 20 != 0) return;
        if (wears(p, Element.FIRE)) p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false));
        if (wears(p, Element.ICE)) p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
        if (wears(p, Element.LIGHTNING)) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, false));
        if (wears(p, Element.WATER)) p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
        if (wears(p, Element.EARTH)) p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false));
        if (wears(p, Element.TECH)) p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 1, true, false));
        if (wears(p, Element.BLAST)) p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false));
        if (wears(p, Element.WARRIOR)) p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, true, false));
        if (wears(p, Element.RANGER)) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
        if (wears(p, Element.MAGE)) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false));
        if (wears(p, Element.ROGUE)) p.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 1, true, false));
    }

    /** Ледяная броня замедляет нападающих */
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Player p && wears(p, Element.ICE)
                && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != p) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        }
    }
}
