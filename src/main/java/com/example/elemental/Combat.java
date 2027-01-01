package com.example.elemental;

import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Общие помощники для скиллов */
public class Combat {
    public static boolean isEnemy(ServerPlayer player, LivingEntity e) {
        if (e == player || !e.isAlive() || e instanceof ArmorStand || player.isAlliedTo(e)) return false;
        if (e instanceof TamableAnimal pet && pet.isOwnedBy(player)) return false;
        return !(e instanceof Player other) || player.canHarmPlayer(other);
    }

    public static List<LivingEntity> enemies(ServerPlayer player, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, box,
                e -> isEnemy(player, e) && e.position().distanceToSqr(center) <= radius * radius);
    }

    public static LivingEntity aimed(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.pick(range, 1.0F, false).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end,
                player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                e -> e instanceof LivingEntity living && e.isPickable() && isEnemy(player, living),
                range * range);
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    public static void magic(ServerPlayer player, LivingEntity target, float damage) {
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().indirectMagic(player, player), damage);
        Fx.hit(player, target);
    }

    public static void melee(ServerPlayer player, LivingEntity target, float damage) {
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().playerAttack(player), damage);
        Fx.hit(player, target);
    }

    public static void particles(ServerPlayer player, ParticleOptions type, Vec3 at, int count, double spread) {
        player.serverLevel().sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, 0.02);
    }

    public static void ring(ServerPlayer player, ParticleOptions type, Vec3 center, double radius) {
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            particles(player, type, center.add(Math.cos(a) * radius, 0.2, Math.sin(a) * radius), 2, 0.1);
        }
    }

    public static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound,
                SoundSource.PLAYERS, 1.0F, pitch);
    }
}
