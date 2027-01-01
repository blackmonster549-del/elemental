package com.example.elemental;

import java.util.function.BiConsumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Летящие снаряды из частиц: без сущностей и без урона по блокам */
public class Bolts {
    public static boolean valid(ServerPlayer player, ServerLevel level) {
        return player.isAlive() && !player.hasDisconnected() && player.level() == level;
    }

    public static void shoot(ServerPlayer player, Vec3 direction, double speed, double gravity,
            ParticleOptions core, ParticleOptions trail, BiConsumer<Vec3, LivingEntity> onHit) {
        step(player, player.serverLevel(), player.getEyePosition().add(0, -0.2, 0),
                direction.normalize().scale(speed), gravity, 40, core, trail, onHit);
    }

    private static void step(ServerPlayer player, ServerLevel level, Vec3 from, Vec3 velocity, double gravity,
            int life, ParticleOptions core, ParticleOptions trail, BiConsumer<Vec3, LivingEntity> onHit) {
        if (!valid(player, level)) return;
        Vec3 next = from.add(velocity);
        HitResult block = level.clip(new ClipContext(from, next, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        Vec3 end = block.getType() == HitResult.Type.MISS ? next : block.getLocation();
        LivingEntity target = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(0.6),
                e -> Combat.isEnemy(player, e))) {
            AABB box = e.getBoundingBox().inflate(0.35);
            if ((box.contains(from) || box.clip(from, end).isPresent())
                    && (target == null || e.distanceToSqr(from) < target.distanceToSqr(from))) target = e;
        }
        for (int i = 0; i < 4; i++) {
            Vec3 at = from.add(end.subtract(from).scale(i / 4.0));
            Combat.particles(player, core, at, 3, 0.08);
            Combat.particles(player, trail, at, 1, 0.15);
        }
        if (target != null || block.getType() != HitResult.Type.MISS || life <= 0) {
            onHit.accept(target != null ? target.getBoundingBox().getCenter() : end, target);
            return;
        }
        Tasks.later(1, () -> step(player, level, next, velocity.add(0, -gravity, 0), gravity, life - 1,
                core, trail, onHit));
    }
}
