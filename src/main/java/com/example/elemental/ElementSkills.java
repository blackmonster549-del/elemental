package com.example.elemental;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Скиллы, посохи и ульты стихийных классов */
public class ElementSkills {
    private static final ParticleOptions DIRT =
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
    private static final ParticleOptions ICE =
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());

    // помощники
    private static void repeat(ServerPlayer player, int times, int period, IntConsumer action) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < times; i++) {
            int n = i;
            Tasks.later(1 + i * period, () -> {
                if (Bolts.valid(player, level)) action.accept(n);
            });
        }
    }

    private static void soundAt(ServerPlayer player, Vec3 at, SoundEvent sound, float pitch) {
        player.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 1.5F, pitch);
    }

    private static Vec3 aimPoint(ServerPlayer player, double range) {
        LivingEntity target = Combat.aimed(player, range);
        return target != null ? target.position() : player.pick(range, 1.0F, false).getLocation();
    }

    private static Vec3 flat(ServerPlayer player) {
        return Vec3.directionFromRotation(0, player.getYRot());
    }

    private static void blast(ServerPlayer player, Vec3 at, double radius, float damage, PlayerClass c,
            SoundEvent sound) {
        Combat.particles(player, ParticleTypes.EXPLOSION, at, 4, radius / 3);
        Combat.particles(player, Fx.main(c), at, 60, radius / 2);
        Combat.particles(player, Fx.dust(c), at, 60, radius / 2);
        soundAt(player, at, sound, 0.9F);
        Combat.enemies(player, at, radius).forEach(e -> Combat.magic(player, e, damage));
    }

    private static void slow(LivingEntity e, int ticks, int level) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, level));
    }

    private static void push(LivingEntity e, Vec3 direction, double force, double up) {
        e.setDeltaMovement(direction.x * force, up, direction.z * force);
        e.hurtMarked = true;
    }

    private static void visualBolt(ServerPlayer player, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(player.serverLevel());
        if (bolt != null) {
            bolt.moveTo(at);
            bolt.setVisualOnly(true);
            player.serverLevel().addFreshEntity(bolt);
        }
    }

    private static void arc(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 path = to.subtract(from);
        int steps = (int) (path.length() * 4) + 1;
        for (int i = 0; i <= steps; i++) {
            Combat.particles(player, ParticleTypes.ELECTRIC_SPARK, from.add(path.scale((double) i / steps)), 2, 0.12);
            Combat.particles(player, Fx.dust(PlayerClass.ELECTRO), from.add(path.scale((double) i / steps)), 1, 0.06);
        }
    }

    /** Цепная молния: перескакивает на ближайших врагов */
    private static void chain(ServerPlayer player, LivingEntity first, float damage, int jumps) {
        Set<LivingEntity> done = new HashSet<>();
        Vec3 from = player.getEyePosition().add(0, -0.3, 0);
        LivingEntity target = first;
        for (int i = 0; i < jumps && target != null; i++) {
            done.add(target);
            Vec3 to = target.getBoundingBox().getCenter();
            arc(player, from, to);
            Combat.magic(player, target, damage);
            from = to;
            LivingEntity next = null;
            for (LivingEntity e : Combat.enemies(player, to, 6)) {
                if (!done.contains(e) && (next == null || e.distanceToSqr(to) < next.distanceToSqr(to))) next = e;
            }
            target = next;
        }
        Combat.sound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.4F);
    }

    /** Урон всем, кого игрок задевает во время рывка */
    private static void ram(ServerPlayer player, PlayerClass c, float damage, int ticks) {
        Set<LivingEntity> done = new HashSet<>();
        repeat(player, ticks, 1, i -> {
            Combat.particles(player, Fx.main(c), player.position().add(0, 0.6, 0), 12, 0.4);
            Combat.particles(player, Fx.dust(c), player.position().add(0, 0.6, 0), 8, 0.4);
            for (LivingEntity e : Combat.enemies(player, player.position(), 2.2)) {
                if (done.add(e)) Combat.magic(player, e, damage);
            }
        });
    }

    // Посохи
    public static void staff(ServerPlayer player, Element element, boolean heavy) {
        Vec3 look = player.getLookAngle();
        switch (element) {
            case FIRE -> {
                if (heavy) {
                    repeat(player, 10, 2, i -> {
                        for (int n = -3; n <= 3; n++) {
                            Vec3 at = player.getEyePosition().add(player.getLookAngle().yRot(n * 0.12F)
                                    .scale(1.5 + i * 0.5)).add(0, -0.4, 0);
                            Combat.particles(player, ParticleTypes.FLAME, at, 3, 0.15);
                        }
                        Vec3 front = player.position().add(flat(player).scale(3.5));
                        if (i % 3 == 0) Combat.enemies(player, front, 3.5).forEach(e -> {
                            e.igniteForSeconds(4);
                            Combat.magic(player, e, 3);
                        });
                        Combat.sound(player, SoundEvents.FIRECHARGE_USE, 0.8F);
                    });
                } else {
                    Bolts.shoot(player, look, 1.4, 0, ParticleTypes.FLAME, ParticleTypes.LARGE_SMOKE, (at, e) -> {
                        blast(player, at, 3, 8, PlayerClass.PYRO, SoundEvents.FIREWORK_ROCKET_BLAST);
                        Combat.enemies(player, at, 3).forEach(t -> t.igniteForSeconds(4));
                    });
                    Combat.sound(player, SoundEvents.BLAZE_SHOOT, 1.0F);
                }
            }
            case WATER -> {
                if (heavy) {
                    Combat.ring(player, ParticleTypes.SPLASH, player.position(), 3);
                    Combat.ring(player, Fx.dust(PlayerClass.HYDRO), player.position(), 5);
                    Combat.sound(player, SoundEvents.BUCKET_EMPTY, 0.6F);
                    for (LivingEntity e : Combat.enemies(player, player.position(), 5)) {
                        Combat.magic(player, e, 6);
                        push(e, e.position().subtract(player.position()).normalize(), 1.4, 0.5);
                    }
                } else {
                    repeat(player, 3, 3, i -> {
                        Bolts.shoot(player, player.getLookAngle(), 1.8, 0.01, Fx.dust(PlayerClass.HYDRO),
                                ParticleTypes.SPLASH, (at, e) -> {
                                    Combat.particles(player, ParticleTypes.SPLASH, at, 50, 0.5);
                                    if (e != null) {
                                        Combat.magic(player, e, 3);
                                        push(e, flat(player), 0.5, 0.2);
                                    }
                                });
                        Combat.sound(player, SoundEvents.PLAYER_SPLASH, 1.5F);
                    });
                }
            }
            case ICE -> {
                if (heavy) {
                    for (int r = 2; r <= 6; r += 2) Combat.ring(player, ParticleTypes.SNOWFLAKE, player.position(), r);
                    Combat.particles(player, ICE, player.position().add(0, 0.5, 0), 120, 2.5);
                    Combat.sound(player, SoundEvents.PLAYER_HURT_FREEZE, 0.7F);
                    for (LivingEntity e : Combat.enemies(player, player.position(), 6)) {
                        Combat.magic(player, e, 5);
                        slow(e, 100, 4);
                        e.setTicksFrozen(300);
                    }
                } else {
                    for (int n = -1; n <= 1; n++) {
                        Bolts.shoot(player, look.yRot(n * 0.1F), 1.7, 0, ParticleTypes.SNOWFLAKE,
                                Fx.dust(PlayerClass.CRYO), (at, e) -> {
                                    Combat.particles(player, ICE, at, 25, 0.3);
                                    soundAt(player, at, SoundEvents.GLASS_BREAK, 1.4F);
                                    if (e != null) {
                                        Combat.magic(player, e, 4);
                                        slow(e, 60, 2);
                                    }
                                });
                    }
                }
            }
            case LIGHTNING -> {
                if (heavy) {
                    Vec3 point = aimPoint(player, 28);
                    Combat.ring(player, Fx.dust(PlayerClass.ELECTRO), point, 4);
                    repeat(player, 3, 6, i -> {
                        visualBolt(player, point.add(Math.random() * 3 - 1.5, 0, Math.random() * 3 - 1.5));
                        blast(player, point, 4, 5, PlayerClass.ELECTRO, SoundEvents.LIGHTNING_BOLT_IMPACT);
                    });
                } else {
                    LivingEntity target = Combat.aimed(player, 24);
                    if (target != null) {
                        chain(player, target, 6, 4);
                    } else {
                        arc(player, player.getEyePosition().add(0, -0.3, 0),
                                player.pick(24, 1.0F, false).getLocation());
                        Combat.sound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.8F);
                    }
                }
            }
            case EARTH -> {
                if (heavy) {
                    for (LivingEntity e : Combat.enemies(player, player.position(), 6)) {
                        Combat.magic(player, e, 6);
                        slow(e, 80, 5);
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                        Combat.particles(player, ParticleTypes.COMPOSTER, e.position().add(0, 0.5, 0), 40, 0.5);
                    }
                    Combat.ring(player, DIRT, player.position(), 5);
                    Combat.ring(player, ParticleTypes.HAPPY_VILLAGER, player.position(), 6);
                    Combat.sound(player, SoundEvents.ROOTS_BREAK, 0.6F);
                } else {
                    Bolts.shoot(player, look.add(0, 0.15, 0), 1.1, 0.05, DIRT, Fx.dust(PlayerClass.TERRA),
                            (at, e) -> blast(player, at, 2.5, 10, PlayerClass.TERRA, SoundEvents.STONE_BREAK));
                    Combat.sound(player, SoundEvents.PISTON_EXTEND, 0.7F);
                }
            }
            case TECH -> {
                if (heavy) {
                    rocket(player);
                } else {
                    repeat(player, 5, 2, i -> {
                        Bolts.shoot(player, player.getLookAngle(), 2.4, 0, Fx.dust(PlayerClass.TECHNO),
                                ParticleTypes.SOUL_FIRE_FLAME, (at, e) -> {
                                    Combat.particles(player, ParticleTypes.ELECTRIC_SPARK, at, 12, 0.2);
                                    if (e != null) Combat.magic(player, e, 2.5F);
                                });
                        Combat.sound(player, SoundEvents.FIREWORK_ROCKET_BLAST, 1.8F);
                    });
                }
            }
            case BLAST -> {
                if (heavy) {
                    repeat(player, 5, 4, i -> rocket(player));
                } else {
                    rocket(player);
                }
            }
            default -> {}
        }
    }

    // Пиромант
    public static boolean fireball(ServerPlayer player) {
        Bolts.shoot(player, player.getLookAngle(), 1.0, 0, ParticleTypes.LAVA, ParticleTypes.FLAME, (at, e) -> {
            blast(player, at, 4.5, 14, PlayerClass.PYRO, SoundEvents.FIREWORK_ROCKET_BLAST);
            Combat.particles(player, ParticleTypes.FLAME, at, 150, 2);
            Combat.enemies(player, at, 4.5).forEach(t -> t.igniteForSeconds(6));
        });
        SkillAnimationPayload.send(player, "cast");
        return true;
    }

    public static boolean fireDash(ServerPlayer player) {
        WarriorSkills.move(player, flat(player).scale(9), 8, 0.4, null);
        ram(player, PlayerClass.PYRO, 6, 10);
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean fireRing(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 140, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
        repeat(player, 24, 5, i -> {
            Combat.ring(player, ParticleTypes.FLAME, player.position(), 3);
            Combat.ring(player, ParticleTypes.SMOKE, player.position().add(0, 1, 0), 3);
            if (i % 2 == 0) {
                Combat.sound(player, SoundEvents.FIRECHARGE_USE, 1.2F);
                Combat.enemies(player, player.position(), 3.5).forEach(e -> {
                    e.igniteForSeconds(3);
                    Combat.magic(player, e, 2);
                });
            }
        });
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Гидро
    public static boolean geyser(ServerPlayer player) {
        Vec3 at = aimPoint(player, 20);
        Combat.ring(player, ParticleTypes.BUBBLE_POP, at, 2.5);
        repeat(player, 12, 1, i -> {
            if (i < 4) return;
            Combat.particles(player, ParticleTypes.SPLASH, at.add(0, (i - 4) * 0.7, 0), 80, 0.6);
            Combat.particles(player, Fx.dust(PlayerClass.HYDRO), at.add(0, (i - 4) * 0.7, 0), 20, 0.5);
            if (i == 4) {
                soundAt(player, at, SoundEvents.BUCKET_EMPTY, 0.5F);
                for (LivingEntity e : Combat.enemies(player, at, 3)) {
                    Combat.magic(player, e, 10);
                    push(e, Vec3.ZERO, 0, 1.2);
                }
            }
        });
        SkillAnimationPayload.send(player, "cast");
        return true;
    }

    public static boolean waveDash(ServerPlayer player) {
        Vec3 forward = flat(player);
        WarriorSkills.move(player, forward.scale(10), 10, 1.0, null);
        repeat(player, 12, 1, i -> {
            Combat.particles(player, ParticleTypes.SPLASH, player.position(), 60, 0.8);
            Combat.particles(player, Fx.dust(PlayerClass.HYDRO), player.position(), 20, 0.7);
            Combat.enemies(player, player.position(), 2.5).forEach(e -> push(e, forward, 1.0, 0.4));
        });
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean waterShield(ServerPlayer player) {
        player.clearFire();
        player.heal(8);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        repeat(player, 30, 4, i -> {
            for (int n = 0; n < 3; n++) {
                double a = i * 0.6 + n * 2.1;
                Vec3 at = player.position().add(Math.cos(a) * 1.3, 0.5 + n * 0.5, Math.sin(a) * 1.3);
                Combat.particles(player, Fx.dust(PlayerClass.HYDRO), at, 5, 0.1);
                Combat.particles(player, ParticleTypes.FALLING_WATER, at, 4, 0.15);
            }
        });
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Крио
    public static boolean iceLances(ServerPlayer player) {
        repeat(player, 5, 3, i -> {
            Bolts.shoot(player, player.getLookAngle(), 2.0, 0, ParticleTypes.SNOWFLAKE, Fx.dust(PlayerClass.CRYO),
                    (at, e) -> {
                        Combat.particles(player, ICE, at, 40, 0.4);
                        soundAt(player, at, SoundEvents.GLASS_BREAK, 1.1F);
                        if (e != null) {
                            Combat.magic(player, e, 4);
                            slow(e, 80, 2);
                        }
                    });
            Combat.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F);
        });
        SkillAnimationPayload.send(player, "volley");
        return true;
    }

    public static boolean iceSlide(ServerPlayer player) {
        WarriorSkills.move(player, flat(player).scale(11), 12, 0.1, null);
        ram(player, PlayerClass.CRYO, 4, 14);
        repeat(player, 14, 1, i -> Combat.particles(player, ICE, player.position(), 20, 0.5));
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean iceShell(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        repeat(player, 20, 5, i -> {
            for (double y = 0; y <= 2; y += 0.5) Combat.ring(player, Fx.dust(PlayerClass.CRYO),
                    player.position().add(0, y, 0), 1.0);
            Combat.particles(player, ParticleTypes.SNOWFLAKE, player.position().add(0, 1, 0), 30, 1.2);
            Combat.enemies(player, player.position(), 3).forEach(e -> slow(e, 30, 3));
        });
        Combat.sound(player, SoundEvents.PLAYER_HURT_FREEZE, 1.0F);
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Электро
    public static boolean chainLightning(ServerPlayer player) {
        LivingEntity target = Combat.aimed(player, 24);
        if (target == null) return false;
        chain(player, target, 10, 6);
        visualBolt(player, target.position());
        SkillAnimationPayload.send(player, "cast");
        return true;
    }

    public static boolean lightningStep(ServerPlayer player) {
        Vec3 from = player.position();
        Vec3 look = player.getLookAngle();
        for (double d = 14; d >= 2; d -= 0.5) {
            Vec3 to = from.add(look.scale(d));
            if (!player.level().noCollision(player, player.getBoundingBox().move(to.subtract(from)))) continue;
            visualBolt(player, from);
            arc(player, from.add(0, 1, 0), to.add(0, 1, 0));
            player.teleportTo(to.x, to.y, to.z);
            player.resetFallDistance();
            blast(player, to, 3, 6, PlayerClass.ELECTRO, SoundEvents.LIGHTNING_BOLT_IMPACT);
            SkillAnimationPayload.send(player, "blink");
            return true;
        }
        return false;
    }

    public static boolean staticField(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
        repeat(player, 12, 10, i -> {
            Combat.ring(player, ParticleTypes.ELECTRIC_SPARK, player.position(), 4);
            Combat.particles(player, Fx.dust(PlayerClass.ELECTRO), player.position().add(0, 1, 0), 30, 1.5);
            Combat.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F);
            for (LivingEntity e : Combat.enemies(player, player.position(), 4)) {
                arc(player, player.position().add(0, 1.2, 0), e.getBoundingBox().getCenter());
                Combat.magic(player, e, 2.5F);
                slow(e, 20, 2);
            }
        });
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Терра
    public static boolean spikes(ServerPlayer player) {
        Vec3 forward = flat(player);
        Vec3 start = player.position();
        Set<LivingEntity> done = new HashSet<>();
        repeat(player, 10, 2, i -> {
            Vec3 at = start.add(forward.scale(1.5 + i));
            for (double y = 0; y < 1.8; y += 0.3) Combat.particles(player, DIRT, at.add(0, y, 0), 10, 0.15);
            Combat.particles(player, ParticleTypes.COMPOSTER, at.add(0, 1, 0), 10, 0.4);
            soundAt(player, at, SoundEvents.STONE_BREAK, 0.7F);
            for (LivingEntity e : Combat.enemies(player, at, 2)) {
                if (done.add(e)) {
                    Combat.magic(player, e, 11);
                    push(e, forward, 0.2, 0.8);
                }
            }
        });
        SkillAnimationPayload.send(player, "trap");
        return true;
    }

    public static boolean vineLeap(ServerPlayer player) {
        WarriorSkills.move(player, flat(player).scale(9), 18, 5, null);
        Combat.particles(player, DIRT, player.position(), 80, 0.8);
        repeat(player, 18, 1, i -> Combat.particles(player, ParticleTypes.HAPPY_VILLAGER, player.position(), 10, 0.4));
        Combat.sound(player, SoundEvents.ROOTS_BREAK, 1.2F);
        SkillAnimationPayload.send(player, "flip");
        return true;
    }

    public static boolean natureShield(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 2));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
        for (LivingEntity e : Combat.enemies(player, player.position(), 5)) slow(e, 80, 6);
        repeat(player, 25, 4, i -> {
            Combat.ring(player, ParticleTypes.HAPPY_VILLAGER, player.position().add(0, (i % 8) * 0.25, 0), 1.4);
            Combat.particles(player, Fx.dust(PlayerClass.TERRA), player.position().add(0, 1, 0), 10, 0.9);
        });
        Combat.sound(player, SoundEvents.GRASS_BREAK, 0.6F);
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Техно
    public static boolean rocket(ServerPlayer player) {
        Bolts.shoot(player, player.getLookAngle(), 1.2, 0, ParticleTypes.FIREWORK, ParticleTypes.LARGE_SMOKE,
                (at, e) -> {
                    blast(player, at, 4, 13, PlayerClass.TECHNO, SoundEvents.FIREWORK_ROCKET_BLAST);
                    Combat.particles(player, ParticleTypes.EXPLOSION_EMITTER, at, 1, 0);
                    Combat.particles(player, ParticleTypes.FIREWORK, at, 80, 1);
                });
        Combat.sound(player, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7F);
        SkillAnimationPayload.send(player, "volley");
        return true;
    }

    public static boolean jetpack(ServerPlayer player) {
        WarriorSkills.move(player, flat(player).scale(10).add(0, 5, 0), 16, 1, null);
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        repeat(player, 16, 1, i -> {
            Combat.particles(player, ParticleTypes.SOUL_FIRE_FLAME, player.position(), 15, 0.2);
            Combat.particles(player, ParticleTypes.LARGE_SMOKE, player.position(), 8, 0.2);
            if (i % 4 == 0) Combat.sound(player, SoundEvents.FIRECHARGE_USE, 1.6F);
        });
        SkillAnimationPayload.send(player, "dash");
        return true;
    }

    public static boolean dome(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        repeat(player, 50, 2, i -> {
            Vec3 center = player.position();
            if (i % 3 == 0) {
                for (int y = 0; y < 4; y++) Combat.ring(player, Fx.dust(PlayerClass.TECHNO),
                        center.add(0, y, 0), Math.sqrt(16 - y * y));
            }
            for (LivingEntity e : Combat.enemies(player, center, 4)) {
                push(e, e.position().subtract(center).normalize(), 0.8, 0.2);
            }
            player.serverLevel().getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(3.5),
                    shot -> shot.getOwner() != player).forEach(Projectile::discard);
        });
        Combat.sound(player, SoundEvents.BEACON_ACTIVATE, 1.8F);
        SkillAnimationPayload.send(player, "barrier");
        return true;
    }

    // Супер атаки
    static void inferno(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
        repeat(player, 6, 6, i -> {
            double r = 2 + i * 1.6;
            Combat.ring(player, ParticleTypes.FLAME, player.position(), r);
            Combat.ring(player, ParticleTypes.LAVA, player.position(), r);
            Combat.ring(player, ParticleTypes.FLAME, player.position().add(0, 1.2, 0), r);
            Combat.sound(player, SoundEvents.BLAZE_SHOOT, 0.5F);
            Ultimate.damage(player, player.position(), r + 1, 7);
            Combat.enemies(player, player.position(), r + 1).forEach(e -> e.igniteForSeconds(6));
        });
    }

    static void tsunami(ServerPlayer player) {
        Vec3 forward = flat(player);
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        Vec3 start = player.position();
        Set<LivingEntity> done = new HashSet<>();
        repeat(player, 16, 2, i -> {
            List<LivingEntity> caught = new ArrayList<>();
            for (int n = -5; n <= 5; n++) {
                Vec3 at = start.add(forward.scale(2 + i)).add(side.scale(n));
                Combat.particles(player, ParticleTypes.SPLASH, at.add(0, 1, 0), 30, 0.6);
                Combat.particles(player, Fx.dust(PlayerClass.HYDRO), at.add(0, 2, 0), 4, 0.4);
                caught.addAll(Combat.enemies(player, at, 1.8));
            }
            soundAt(player, start.add(forward.scale(2 + i)), SoundEvents.PLAYER_SPLASH, 0.5F);
            for (LivingEntity e : caught) {
                push(e, forward, 1.1, 0.5);
                if (done.add(e)) {
                    Ultimate.damaging(() -> Combat.magic(player, e, 22));
                }
            }
        });
    }

    static void absoluteZero(ServerPlayer player) {
        repeat(player, 10, 2, i -> {
            Combat.ring(player, ParticleTypes.SNOWFLAKE, player.position(), 1 + i);
            Combat.ring(player, ICE, player.position(), 1 + i);
        });
        Tasks.later(20, () -> {
            Combat.sound(player, SoundEvents.GLASS_BREAK, 0.5F);
            Combat.sound(player, SoundEvents.PLAYER_HURT_FREEZE, 0.5F);
            for (LivingEntity e : Combat.enemies(player, player.position(), 10)) {
                slow(e, 140, 9);
                e.setTicksFrozen(500);
                Combat.particles(player, ICE, e.position().add(0, 1, 0), 60, 0.6);
            }
            Ultimate.damage(player, player.position(), 10, 20);
        });
    }

    static void thunderstorm(ServerPlayer player) {
        repeat(player, 14, 5, i -> {
            List<LivingEntity> enemies = Combat.enemies(player, player.position(), 14);
            Combat.particles(player, ParticleTypes.LARGE_SMOKE, player.position().add(0, 7, 0), 100, 4);
            if (enemies.isEmpty()) return;
            LivingEntity e = enemies.get(player.getRandom().nextInt(enemies.size()));
            visualBolt(player, e.position());
            arc(player, e.position().add(0, 7, 0), e.getBoundingBox().getCenter());
            Ultimate.damage(player, e.position(), 2.5, 7);
        });
    }

    static void natureWrath(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
        Vec3 center = player.position();
        repeat(player, 8, 8, i -> {
            Combat.ring(player, DIRT, center, 2 + i);
            Combat.ring(player, ParticleTypes.HAPPY_VILLAGER, center, 8);
            Combat.particles(player, DIRT, center.add(0, 0.5, 0), 150, 4);
            soundAt(player, center, SoundEvents.STONE_BREAK, 0.5F);
            Combat.enemies(player, center, 9).forEach(e -> slow(e, 20, 4));
            Ultimate.damage(player, center, 9, 4);
        });
    }

    static void orbitalStrike(ServerPlayer player) {
        Vec3 center = aimPoint(player, 40);
        repeat(player, 15, 2, i -> {
            Combat.ring(player, Fx.dust(PlayerClass.TECHNO), center, 7 - i * 0.4);
            soundAt(player, center, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F + i * 0.08F);
        });
        Tasks.later(32, () -> {
            for (double y = 0; y < 24; y += 0.5) {
                Combat.particles(player, ParticleTypes.END_ROD, center.add(0, y, 0), 8, 0.5);
                Combat.particles(player, ParticleTypes.SOUL_FIRE_FLAME, center.add(0, y, 0), 5, 0.9);
            }
            Combat.particles(player, ParticleTypes.EXPLOSION_EMITTER, center.add(0, 1, 0), 4, 2);
            Combat.particles(player, ParticleTypes.FLASH, center.add(0, 1, 0), 2, 0.5);
            soundAt(player, center, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.6F);
            Ultimate.damage(player, center, 6.5, 30);
        });
    }
}
