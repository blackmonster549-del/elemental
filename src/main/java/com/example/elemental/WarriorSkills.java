package com.example.elemental;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class WarriorSkills {
    private static final double LEAP_RANGE = 12;
    private static final int LEAP_TICKS = 14;
    private static final double LEAP_HEIGHT = 3;
    private static final float LEAP_DAMAGE = 10;
    private static final double DASH_RANGE = 10;
    private static final double DASH_SPEED = 1.4;
    private static final int WALL_TICKS = 100;

    /** Текущий прыжок или рывок игрока */
    private static final Map<UUID, Motion> MOTIONS = new HashMap<>();

    private static class Motion {
        final Vec3 path;
        final int ticks;
        final double height;
        final LivingEntity target;
        int age;
        java.util.function.IntFunction<Vec3> curve;
        Runnable onEnd;

        Motion(Vec3 path, int ticks, double height, LivingEntity target) {
            this.path = path;
            this.ticks = ticks;
            this.height = height;
            this.target = target;
        }

        /** Смещение от начала пути на тике t: прямая плюс парабола */
        Vec3 at(int t) {
            if (curve != null) return curve.apply(t);
            double k = (double) t / ticks;
            return path.scale(k).add(0, 4 * height * k * (1 - k), 0);
        }
    }

    /** Движение по дуге для любых скиллов */
    static void move(ServerPlayer player, Vec3 path, int ticks, double height, LivingEntity target) {
        MOTIONS.put(player.getUUID(), new Motion(path, ticks, height, target));
    }

    /** Полёт по произвольной траектории (смещение от старта на каждом тике) */
    static void fly(ServerPlayer player, java.util.function.IntFunction<Vec3> curve, int ticks, Runnable onEnd) {
        Motion motion = new Motion(Vec3.ZERO, ticks, 0, null);
        motion.curve = curve;
        motion.onEnd = onEnd;
        MOTIONS.put(player.getUUID(), motion);
    }

    public static boolean leap(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.pick(LEAP_RANGE, 1.0F, false).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end,
                player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && e.isPickable() && !player.isAlliedTo(e),
                LEAP_RANGE * LEAP_RANGE);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            player.displayClientMessage(Component.translatable("message.elemental.no_target"), true);
            return false;
        }
        Vec3 path = target.position().subtract(player.position());
        // приземляемся чуть перед целью, а не внутри неё
        Vec3 flat = new Vec3(path.x, 0, path.z);
        if (flat.length() > 1.2) path = path.subtract(flat.normalize().scale(1.2));
        MOTIONS.put(player.getUUID(), new Motion(path, LEAP_TICKS, LEAP_HEIGHT, target));
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
        SkillAnimationPayload.send(player, "leap");
        return true;
    }

    public static boolean dash(ServerPlayer player) {
        Vec3 path = player.pick(DASH_RANGE, 1.0F, false).getLocation().subtract(player.position());
        if (path.length() < 1) return false;
        if (path.length() > DASH_RANGE) path = path.normalize().scale(DASH_RANGE);
        int ticks = (int) Math.ceil(path.length() / DASH_SPEED);
        MOTIONS.put(player.getUUID(), new Motion(path, ticks, 0.3, null));
        sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.3F);
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean wall(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Direction forward = player.getDirection();
        Direction side = forward.getClockWise();
        BlockPos center = player.blockPosition().relative(forward, 2);
        BlockState state = ModItems.MAGIC_OBSIDIAN.get().defaultBlockState();
        int placed = 0;
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < 3; y++) {
                BlockPos pos = center.relative(side, x).above(y);
                BlockState old = level.getBlockState(pos);
                if (old.canBeReplaced() && old.getFluidState().isEmpty()
                        && level.isUnobstructed(state, pos, CollisionContext.empty())
                        && level.mayInteract(player, pos)
                        && level.setBlockAndUpdate(pos, state)) {
                    level.scheduleTick(pos, state.getBlock(), WALL_TICKS);
                    level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.5,
                            pos.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0.1);
                    placed++;
                }
            }
        }
        if (placed > 0) {
            sound(player, SoundEvents.ANVIL_LAND, 0.6F);
            SkillAnimationPayload.send(player, "wall");
        }
        return placed > 0;
    }

    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Motion motion = MOTIONS.get(player.getUUID());
        if (motion == null) return;
        if (!player.isAlive() || player.isPassenger()) {
            MOTIONS.remove(player.getUUID());
            return;
        }
        player.resetFallDistance();
        if (motion.age < motion.ticks) {
            player.setDeltaMovement(motion.at(motion.age + 1).subtract(motion.at(motion.age)));
            player.hurtMarked = true;
            player.serverLevel().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2,
                    player.getZ(), 6, 0.3, 0.1, 0.3, 0.02);
            PlayerClass playerClass = PlayerClass.of(player);
            if (playerClass != null) {
                Combat.particles(player, Fx.dust(playerClass), player.position().add(0, 1, 0), 10, 0.35);
                Combat.particles(player, Fx.main(playerClass), player.position().add(0, 0.5, 0), 5, 0.3);
            }
        } else if (motion.age == motion.ticks) {
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            if (motion.target != null) land(player, motion.target);
            if (motion.onEnd != null) motion.onEnd.run();
        } else if (motion.age > motion.ticks + 15) {
            MOTIONS.remove(player.getUUID());
        }
        motion.age++;
    }

    private static void land(ServerPlayer player, LivingEntity target) {
        if (!target.isAlive() || target.level() != player.level() || player.distanceToSqr(target) > 16) return;
        target.hurt(player.damageSources().playerAttack(player), LEAP_DAMAGE);
        target.knockback(0.8, player.getX() - target.getX(), player.getZ() - target.getZ());
        target.hurtMarked = true;
        Combat.ring(player, ParticleTypes.CLOUD, target.position(), 2);
        Fx.hit(player, target);
        sound(player, SoundEvents.ANVIL_LAND, 0.9F);
        player.serverLevel().sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5,
                target.getZ(), 1, 0, 0, 0, 0);
        sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 0.8F);
    }

    /** Пока идёт прыжок или рывок, урон от падения не получаем */
    public static void onFall(LivingFallEvent event) {
        if (MOTIONS.containsKey(event.getEntity().getUUID())) event.setCanceled(true);
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        MOTIONS.remove(event.getEntity().getUUID());
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound,
                SoundSource.PLAYERS, 1.0F, pitch);
    }
}
