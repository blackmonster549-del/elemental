package com.example.elemental;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Подрывник: бур с неба, прыжок на взрывчатке, мины и ковровая бомбардировка */
public class BomberSkills {
    private static final int RISE = 16;
    private static final int HOVER = 8;
    private static final int DIVE = 18;

    private static void soundAt(ServerPlayer player, Vec3 at, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void later(ServerPlayer player, int delay, Runnable action) {
        ServerLevel level = player.serverLevel();
        Tasks.later(delay, () -> {
            if (Bolts.valid(player, level)) action.run();
        });
    }

    private static void boom(ServerPlayer player, Vec3 at, double radius, float damage) {
        Combat.particles(player, ParticleTypes.EXPLOSION_EMITTER, at, 1, 0);
        Combat.particles(player, ParticleTypes.FLAME, at, 60, radius / 3);
        Combat.particles(player, ParticleTypes.LAVA, at, 20, radius / 3);
        Combat.particles(player, ParticleTypes.LARGE_SMOKE, at, 40, radius / 3);
        soundAt(player, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 3.0F, 0.6F);
        soundAt(player, at, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.5F, 0.5F);
        for (LivingEntity e : Combat.enemies(player, at, radius)) {
            Combat.magic(player, e, damage);
            e.knockback(1.2, at.x - e.getX(), at.z - e.getZ());
            e.hurtMarked = true;
        }
    }

    public static boolean drill(ServerPlayer player) {
        LivingEntity target = Combat.aimed(player, 40);
        Vec3 aim = target != null ? target.position() : player.pick(40, 1.0F, false).getLocation();
        Vec3 start = player.position();
        Vec3 end = aim.subtract(start);
        // не пробиваем потолок: поднимаемся, пока есть свободное место
        double free = 0;
        while (free < 40 && player.level().noCollision(player, player.getBoundingBox().move(0, free + 1, 0))) free++;
        if (free < 4) return false;
        double height = free;
        Vec3 apex = new Vec3(end.x * 0.2, Math.max(height, end.y + 4), end.z * 0.2);

        WarriorSkills.fly(player, t -> {
            if (t <= RISE) return apex.scale(1 - Math.pow(1 - (double) t / RISE, 1.5));
            if (t <= RISE + HOVER) return apex;
            double k = Math.pow((double) (t - RISE - HOVER) / DIVE, 1.3);
            return apex.add(end.subtract(apex).scale(k));
        }, RISE + HOVER + DIVE, () -> {
            boom(player, player.position(), 6, 22);
            for (int r = 2; r <= 6; r += 2) Combat.ring(player, ParticleTypes.CLOUD, player.position(), r);
        });

        soundAt(player, start, SoundEvents.FIREWORK_ROCKET_LAUNCH, 3.0F, 0.5F);
        boom(player, start, 2.5, 4);
        for (int i = 1; i < RISE + HOVER + DIVE; i++) {
            int t = i;
            later(player, t, () -> {
                Vec3 at = player.position();
                if (t <= RISE) {
                    Combat.particles(player, ParticleTypes.FLAME, at, 14, 0.15);
                    Combat.particles(player, ParticleTypes.LARGE_SMOKE, at, 8, 0.25);
                } else if (t <= RISE + HOVER) {
                    Combat.ring(player, Fx.dust(PlayerClass.BOMBER), at, 2.5 - (t - RISE) * 0.2);
                    soundAt(player, at, SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F + (t - RISE) * 0.15F);
                } else {
                    // спираль сверла
                    for (int arm = 0; arm < 3; arm++) {
                        for (int s = 0; s < 4; s++) {
                            double a = t * 1.1 + arm * 2.094 + s * 0.4;
                            double r = 0.4 + s * 0.35;
                            Vec3 p = at.add(Math.cos(a) * r, 1 + s * 0.6, Math.sin(a) * r);
                            Combat.particles(player, ParticleTypes.FLAME, p, 2, 0.04);
                            Combat.particles(player, Fx.dust(PlayerClass.BOMBER), p, 2, 0.08);
                        }
                    }
                    Combat.particles(player, ParticleTypes.CRIT, at, 15, 0.6);
                    if (t % 2 == 0) {
                        soundAt(player, at, SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F + (t % 10) * 0.1F);
                        soundAt(player, at, SoundEvents.FIRECHARGE_USE, 1.5F, 1.4F);
                    }
                }
            });
        }
        SkillAnimationPayload.send(player, "drill");
        return true;
    }

    public static boolean blastJump(ServerPlayer player) {
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        boom(player, player.position(), 3.5, 6);
        WarriorSkills.move(player, forward.scale(10), 16, 4, null);
        for (int i = 1; i < 14; i++) {
            later(player, i, () -> Combat.particles(player, ParticleTypes.LARGE_SMOKE, player.position(), 12, 0.2));
        }
        SkillAnimationPayload.send(player, "flip");
        return true;
    }

    public static boolean mines(ServerPlayer player) {
        Vec3 center = player.position();
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6;
            Vec3 mine = center.add(Math.cos(a) * 3.5, 0.1, Math.sin(a) * 3.5);
            Set<Vec3> used = new HashSet<>();
            for (int t = 5; t <= 200; t += 4) {
                Tasks.later(t, () -> {
                    if (used.contains(mine) || !Bolts.valid(player, level)) return;
                    Combat.particles(player, Fx.dust(PlayerClass.BOMBER), mine, 8, 0.15);
                    Combat.particles(player, ParticleTypes.SMOKE, mine, 2, 0.1);
                    if (!Combat.enemies(player, mine, 1.8).isEmpty()) {
                        used.add(mine);
                        boom(player, mine, 3, 10);
                    }
                });
            }
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        soundAt(player, center, SoundEvents.PISTON_EXTEND, 1.5F, 1.6F);
        SkillAnimationPayload.send(player, "trap");
        return true;
    }

    /** Ульта: бомбы сыплются на точку прицела, в конце огромный взрыв */
    static void bigBang(ServerPlayer player) {
        Vec3 center = player.pick(36, 1.0F, false).getLocation();
        Combat.ring(player, Fx.dust(PlayerClass.BOMBER), center, 8);
        for (int i = 0; i < 12; i++) {
            Vec3 hit = center.add((Math.random() - 0.5) * 12, 0, (Math.random() - 0.5) * 12);
            for (int t = 0; t < 10; t++) {
                double y = 20 - t * 2;
                later(player, 5 + i * 4 + t, () -> {
                    Combat.particles(player, ParticleTypes.FLAME, hit.add(0, y, 0), 10, 0.2);
                    Combat.particles(player, ParticleTypes.LARGE_SMOKE, hit.add(0, y + 1, 0), 5, 0.2);
                });
            }
            later(player, 15 + i * 4, () -> Ultimate.damaging(() -> boom(player, hit, 3.5, 8)));
        }
        later(player, 70, () -> {
            for (int n = 0; n < 5; n++) {
                Combat.particles(player, ParticleTypes.EXPLOSION_EMITTER, center.add(0, n * 2, 0), 3, 2);
            }
            Combat.particles(player, ParticleTypes.FLASH, center.add(0, 2, 0), 3, 1);
            soundAt(player, center, SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.5F);
            Ultimate.damaging(() -> boom(player, center, 9, 20));
        });
    }
}
