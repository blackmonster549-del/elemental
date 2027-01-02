package com.example.elemental;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public enum Element {
    FIRE, ICE, LIGHTNING, WATER, EARTH, TECH, BLAST, WARRIOR, RANGER, MAGE, ROGUE;

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** true для стихий: у них есть свой меч и посох */
    public boolean elemental() {
        return ordinal() < WARRIOR.ordinal();
    }

    /** Эффект при ударе мечом */
    public void onHit(LivingEntity target) {
        switch (this) {
            case FIRE -> target.igniteForSeconds(5);
            case ICE -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            case LIGHTNING -> {
                if (target.getRandom().nextFloat() < 0.25F) strike(target.level(), target);
            }
            case WATER -> {
                target.clearFire();
                target.knockback(0.6, -target.getLookAngle().x, -target.getLookAngle().z);
            }
            case EARTH -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            case TECH -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            case BLAST -> {
                if (target.getRandom().nextFloat() < 0.2F && target.level() instanceof net.minecraft.server.level.ServerLevel level) {
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                            target.getX(), target.getY() + 1, target.getZ(), 3, 0.3, 0.3, 0.3, 0);
                    target.setDeltaMovement(target.getDeltaMovement().add(0, 0.5, 0));
                    target.hurtMarked = true;
                }
            }
            default -> {}
        }
    }

    /** Молния только визуальная, урон наносим сами, чтобы не задеть игрока */
    public static void strike(Level level, LivingEntity target) {
        if (level.isClientSide) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.position());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        target.invulnerableTime = 0;
        target.hurt(level.damageSources().lightningBolt(), 6.0F);
    }
}
