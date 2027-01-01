package com.example.elemental;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Скиллы стрелка, мага и разбойника */
public class ClassSkills {
    private static boolean noTarget(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.elemental.no_target"), true);
        return false;
    }

    private static Vec3 flatLook(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        return flat.lengthSqr() < 0.001 ? Vec3.directionFromRotation(0, player.getYRot()) : flat.normalize();
    }

    // Стрелок
    public static boolean volley(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (int i = -2; i <= 2; i++) {
            Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), null);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + i * 7, 0, 2.5F, 0.5F);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(arrow);
        }
        Combat.sound(player, SoundEvents.ARROW_SHOOT, 0.8F);
        SkillAnimationPayload.send(player, "volley");
        return true;
    }

    public static boolean tumble(ServerPlayer player) {
        WarriorSkills.move(player, flatLook(player).scale(-6), 10, 1.6, null);
        Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F);
        SkillAnimationPayload.send(player, "flip");
        return true;
    }

    public static boolean trap(ServerPlayer player) {
        for (LivingEntity e : Combat.enemies(player, player.position(), 5)) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 5));
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        Combat.ring(player, ParticleTypes.HAPPY_VILLAGER, player.position(), 5);
        Combat.sound(player, SoundEvents.EVOKER_CAST_SPELL, 1.4F);
        SkillAnimationPayload.send(player, "trap");
        return true;
    }

    // Маг
    public static boolean burst(ServerPlayer player) {
        Vec3 point = player.pick(24, 1.0F, false).getLocation();
        LivingEntity target = Combat.aimed(player, 24);
        if (target != null) point = target.position();
        Vec3 center = point;
        Combat.ring(player, ParticleTypes.WITCH, center, 3);
        Tasks.later(12, () -> {
            Combat.particles(player, ParticleTypes.END_ROD, center.add(0, 1, 0), 80, 1.2);
            Combat.particles(player, ParticleTypes.EXPLOSION, center.add(0, 0.5, 0), 6, 1.0);
            Combat.enemies(player, center, 3.5).forEach(e -> Combat.magic(player, e, 12));
        });
        Combat.sound(player, SoundEvents.EVOKER_CAST_SPELL, 1.0F);
        SkillAnimationPayload.send(player, "cast");
        return true;
    }

    public static boolean blink(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        for (double d = 12; d >= 2; d -= 0.5) {
            Vec3 to = player.position().add(look.scale(d));
            if (player.level().noCollision(player, player.getBoundingBox().move(to.subtract(player.position())))) {
                Combat.particles(player, ParticleTypes.PORTAL, player.position().add(0, 1, 0), 40, 0.4);
                player.teleportTo(to.x, to.y, to.z);
                player.resetFallDistance();
                Combat.particles(player, ParticleTypes.PORTAL, to.add(0, 1, 0), 40, 0.4);
                Combat.sound(player, SoundEvents.ENDERMAN_TELEPORT, 1.2F);
                SkillAnimationPayload.send(player, "blink");
                return true;
            }
        }
        return false;
    }

    public static boolean barrier(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
        for (LivingEntity e : Combat.enemies(player, player.position(), 5)) {
            e.knockback(1.6, player.getX() - e.getX(), player.getZ() - e.getZ());
            e.hurtMarked = true;
        }
        Combat.ring(player, ParticleTypes.END_ROD, player.position(), 2);
        Combat.sound(player, SoundEvents.EVOKER_CAST_SPELL, 1.6F);
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Разбойник
    public static boolean shadowStrike(ServerPlayer player) {
        LivingEntity target = Combat.aimed(player, 12);
        if (target == null) return noTarget(player);
        Vec3 facing = Vec3.directionFromRotation(0, target.getYRot());
        Vec3 behind = target.position().subtract(facing.scale(1.3));
        if (player.level().noCollision(player, player.getBoundingBox().move(behind.subtract(player.position())))) {
            player.connection.teleport(behind.x, behind.y, behind.z, target.getYRot(), player.getXRot());
        } else if (player.distanceToSqr(target) > 16) {
            return noTarget(player);
        }
        Combat.melee(player, target, 11);
        Combat.particles(player, ParticleTypes.SWEEP_ATTACK, target.position().add(0, 1, 0), 2, 0.3);
        Combat.sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.2F);
        SkillAnimationPayload.send(player, "stab2");
        return true;
    }

    public static boolean shadowDash(ServerPlayer player) {
        WarriorSkills.move(player, flatLook(player).scale(7), 5, 0.2, null);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
        Combat.particles(player, ParticleTypes.LARGE_SMOKE, player.position().add(0, 1, 0), 20, 0.4);
        Combat.sound(player, SoundEvents.ENDERMAN_TELEPORT, 1.8F);
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean smoke(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0));
        for (LivingEntity e : Combat.enemies(player, player.position(), 8)) {
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            if (e instanceof Mob mob) mob.setTarget(null);
        }
        Combat.particles(player, ParticleTypes.LARGE_SMOKE, player.position().add(0, 1, 0), 120, 1.5);
        Combat.sound(player, SoundEvents.BLAZE_SHOOT, 0.6F);
        SkillAnimationPayload.send(player, "smoke");
        return true;
    }
    /** Универсальные элементальные умения. Новые классы подключаются через PlayerClass и реестр предметов. */
    public static boolean elemental(ServerPlayer player, Element element, int ability) {
        if (element == null) return false;
        Vec3 center = player.position();
        switch (ability) {
            case 1 -> {
                LivingEntity target = Combat.aimed(player, 22);
                if (target == null) return noTarget(player);
                Combat.magic(player, target, 9.0F);
                element.onHit(target);
                Combat.particles(player, particle(element), target.position().add(0, 1, 0), 28, 0.45);
                Combat.sound(player, castSound(element), 1.15F);
                SkillAnimationPayload.send(player, "cast");
            }
            case 2 -> {
                Vec3 direction = flatLook(player);
                WarriorSkills.move(player, direction.scale(6.0), 7, 0.8, null);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
                Combat.particles(player, particle(element), player.position().add(0, 1, 0), 36, 0.65);
                Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F);
                SkillAnimationPayload.send(player, "dash");
            }
            case 3 -> {
                center = player.position();
                Combat.ring(player, particle(element), center, 5.0);
                for (LivingEntity target : Combat.enemies(player, center, 5.0)) {
                    Combat.magic(player, target, 7.0F);
                    element.onHit(target);
                }
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
                Combat.particles(player, ParticleTypes.EXPLOSION, center.add(0, 0.5, 0), 4, 1.0);
                Combat.sound(player, castSound(element), 1.35F);
                SkillAnimationPayload.send(player, "barrier");
            }
            default -> { return false; }
        }
        return true;
    }

    private static net.minecraft.core.particles.SimpleParticleType particle(Element element) {
        return switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case WATER -> ParticleTypes.BUBBLE;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING -> ParticleTypes.ELECTRIC_SPARK;
            case EARTH -> ParticleTypes.CRIT;
            case TECH -> ParticleTypes.END_ROD;
        };
    }

    private static net.minecraft.sounds.SoundEvent castSound(Element element) {
        return switch (element) {
            case FIRE -> SoundEvents.FIRECHARGE_USE;
            case WATER -> SoundEvents.GLASS_BREAK;
            case ICE -> SoundEvents.GLASS_BREAK;
            case LIGHTNING -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case EARTH -> SoundEvents.ANVIL_LAND;
            case TECH -> SoundEvents.EVOKER_CAST_SPELL;
        };
    }

}
