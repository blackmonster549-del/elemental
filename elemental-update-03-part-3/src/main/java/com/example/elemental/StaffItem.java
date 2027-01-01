package com.example.elemental;

import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Elemental staff with a distinct primary attack for each element. */
public class StaffItem extends Item {
    private static final int COOLDOWN_TICKS = 32;
    private final Element element;

    public StaffItem(Element element) {
        super(new Properties().durability(300));
        this.element = element;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition();

        if (level.isClientSide) {
            showCastParticles(level, origin, look);
        } else {
            switch (element) {
                case FIRE -> castFire(level, player, look);
                case WATER -> castWater(level, player, look);
                case ICE -> castIce(level, player, look);
                case LIGHTNING -> castLightning(level, player, origin, look);
                case EARTH -> castEarth(level, player);
                case TECH -> castLightning(level, player, origin, look);
            }
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void castFire(Level level, Player player, Vec3 look) {
        SmallFireball fireball = new SmallFireball(level, player, look);
        Vec3 spawn = player.getEyePosition().add(look.scale(0.8));
        fireball.setPos(spawn.x, spawn.y, spawn.z);
        level.addFreshEntity(fireball);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE,
                SoundSource.PLAYERS, 0.9F, 0.9F + player.getRandom().nextFloat() * 0.2F);
    }

    private void castWater(Level level, Player player, Vec3 look) {
        Vec3 origin = player.getEyePosition();
        AABB area = player.getBoundingBox().inflate(9.0, 4.0, 9.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == player || !target.isAlive()) continue;
            Vec3 delta = target.getBoundingBox().getCenter().subtract(origin);
            if (delta.length() > 9.0 || delta.lengthSqr() < 0.001) continue;
            if (look.dot(delta.normalize()) < 0.72 || !player.hasLineOfSight(target)) continue;
            target.hurt(level.damageSources().indirectMagic(player, player), 5.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void castEarth(Level level, Player player) {
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5.0))) {
            if (target != player && target.isAlive()) {
                target.hurt(level.damageSources().playerAttack(player), 7.0F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.8F);
    }

    /** Short-range frost cone: damage plus a brief, strong slow. */
    private void castIce(Level level, Player player, Vec3 look) {
        Vec3 origin = player.getEyePosition();
        AABB area = player.getBoundingBox().inflate(10.0, 5.0, 10.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == player || !target.isAlive()) continue;
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(origin);
            double distance = toTarget.length();
            if (distance > 10.0 || distance < 0.001) continue;
            if (look.dot(toTarget.normalize()) < 0.78 || !player.hasLineOfSight(target)) continue;

            target.hurt(level.damageSources().indirectMagic(player, player), 6.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), 60));
            level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK,
                    SoundSource.PLAYERS, 0.55F, 0.7F);
        }
    }

    /** A precise lightning strike on the closest living target along the aimed ray. */
    private void castLightning(Level level, Player player, Vec3 origin, Vec3 look) {
        Vec3 end = origin.add(look.scale(28.0));
        AABB search = player.getBoundingBox().expandTowards(look.scale(28.0)).inflate(2.0);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, search,
                        entity -> entity != player && entity.isAlive() && player.hasLineOfSight(entity))
                .stream()
                .filter(entity -> entity.getBoundingBox().inflate(0.65).clip(origin, end).isPresent())
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(origin)))
                .orElse(null);

        if (target != null) {
            Element.strike(level, target);
            if (player instanceof net.minecraft.server.level.ServerPlayer caster) {
                Ultimate.addCharge(caster, 6);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.PLAYERS, 0.55F, 1.65F);
    }

    private void showCastParticles(Level level, Vec3 origin, Vec3 look) {
        switch (element) {
            case FIRE -> {
                for (int i = 1; i <= 12; i++) {
                    Vec3 point = origin.add(look.scale(i * 0.35));
                    level.addParticle(ParticleTypes.FLAME, point.x, point.y, point.z, 0, 0.015, 0);
                    if (i % 3 == 0) {
                        level.addParticle(ParticleTypes.SMOKE, point.x, point.y, point.z, 0, 0.025, 0);
                    }
                }
            }
            case WATER -> {
                for (int i = 1; i <= 16; i++) {
                    Vec3 point = origin.add(look.scale(i * 0.45));
                    level.addParticle(ParticleTypes.BUBBLE, point.x, point.y, point.z, 0, 0.02, 0);
                }
            }
            case ICE -> {
                for (int i = 1; i <= 18; i++) {
                    double distance = i * 0.45;
                    Vec3 center = origin.add(look.scale(distance));
                    for (int side = -1; side <= 1; side++) {
                        Vec3 point = center.add(look.cross(new Vec3(0, 1, 0)).normalize().scale(side * distance * 0.10));
                        level.addParticle(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z, 0, 0.01, 0);
                    }
                }
            }
            case EARTH -> {
                for (int i = 1; i <= 14; i++) {
                    Vec3 point = origin.add(look.scale(i * 0.4));
                    level.addParticle(ParticleTypes.CRIT, point.x, point.y, point.z, 0, 0.02, 0);
                }
            }
            case TECH -> {
                for (int i = 1; i <= 22; i++) {
                    Vec3 point = origin.add(look.scale(i * 0.5));
                    level.addParticle(ParticleTypes.END_ROD, point.x, point.y, point.z, 0, 0, 0);
                }
            }
            case LIGHTNING -> {
                for (int i = 1; i <= 28; i++) {
                    Vec3 point = origin.add(look.scale(i));
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 0, 0, 0);
                    if (i % 3 == 0) {
                        level.addParticle(ParticleTypes.END_ROD, point.x, point.y, point.z, 0, 0, 0);
                    }
                }
            }
        }
    }
}
