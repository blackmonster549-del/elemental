package com.example.elemental;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public enum Element {
    FIRE, WATER, ICE, LIGHTNING, EARTH, TECH;

    public void onHit(LivingEntity target) {
        switch (this) {
            case FIRE -> target.igniteForSeconds(5);
            case WATER -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            case ICE -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            case LIGHTNING -> { if (target.getRandom().nextFloat() < 0.25F) strike(target.level(), target); }
            case EARTH -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
            case TECH -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        }
    }

    public static void strike(Level level, LivingEntity target) {
        if (level.isClientSide) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) { bolt.moveTo(target.position()); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
        target.invulnerableTime = 0;
        target.hurt(level.damageSources().lightningBolt(), 6.0F);
    }
}
