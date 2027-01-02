package com.example.elemental;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Выстрелы дальнего оружия стихийных классов */
public class RangedWeapons {
    private static void sparks(ServerPlayer player, ParticleOptions type, Vec3 at, int count) {
        Combat.particles(player, type, at, count, 0.3);
    }

    private static void area(ServerPlayer player, Vec3 at, double radius, float damage, PlayerClass c) {
        sparks(player, ParticleTypes.EXPLOSION, at, 3);
        Combat.particles(player, Fx.main(c), at, 50, radius / 2);
        Combat.particles(player, Fx.dust(c), at, 40, radius / 2);
        ElementSkills.soundAt(player, at, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8F);
        Combat.enemies(player, at, radius).forEach(e -> Combat.magic(player, e, damage));
    }

    private static void slow(LivingEntity e, int ticks, int level) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, level));
    }

    // Пиромант
    public static void flamePistol(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 2.2, 0, ParticleTypes.FLAME, ParticleTypes.SMOKE, (at, e) -> {
            sparks(player, ParticleTypes.LAVA, at, 5);
            if (e != null) {
                e.igniteForSeconds(3);
                Combat.magic(player, e, 5);
            }
        });
        Combat.sound(player, SoundEvents.FIRECHARGE_USE, 1.6F);
    }

    public static void emberBow(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 1.0 + power * 1.6, 0.02, ParticleTypes.FLAME,
                ParticleTypes.LAVA, (at, e) -> {
                    area(player, at, 3, 5 + 9 * power, PlayerClass.PYRO);
                    Combat.enemies(player, at, 3).forEach(t -> t.igniteForSeconds(5));
                });
        Combat.sound(player, SoundEvents.BLAZE_SHOOT, 1.2F);
    }

    // Гидро
    public static void waterBlaster(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 2.0, 0.01, Fx.dust(PlayerClass.HYDRO), ParticleTypes.SPLASH,
                (at, e) -> {
                    sparks(player, ParticleTypes.SPLASH, at, 25);
                    if (e != null) Combat.magic(player, e, 3);
                });
        Combat.sound(player, SoundEvents.PLAYER_SPLASH, 1.9F);
    }

    public static void tideCrossbow(ServerPlayer player, float power) {
        for (int n = -1; n <= 1; n++) {
            Bolts.shoot(player, player.getLookAngle().yRot(n * 0.09F), 2.4, 0.01, ParticleTypes.BUBBLE_POP,
                    Fx.dust(PlayerClass.HYDRO), (at, e) -> {
                        sparks(player, ParticleTypes.SPLASH, at, 30);
                        if (e != null) {
                            Combat.magic(player, e, 5);
                            Vec3 look = player.getLookAngle();
                            e.knockback(0.9, -look.x, -look.z);
                            e.hurtMarked = true;
                        }
                    });
        }
        Combat.sound(player, SoundEvents.BUCKET_EMPTY, 1.4F);
    }

    // Крио
    public static void frostBow(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 1.2 + power * 2, 0.005, ParticleTypes.SNOWFLAKE,
                Fx.dust(PlayerClass.CRYO), (at, e) -> {
                    sparks(player, ParticleTypes.SNOWFLAKE, at, 30);
                    ElementSkills.soundAt(player, at, SoundEvents.GLASS_BREAK, 1.2F);
                    if (e != null) {
                        Combat.magic(player, e, 4 + 10 * power);
                        slow(e, (int) (100 * power), 3);
                        e.setTicksFrozen(300);
                    }
                });
        Combat.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F);
    }

    public static void shardCrossbow(ServerPlayer player, float power) {
        for (int n = 0; n < 5; n++) {
            Vec3 spread = new Vec3(Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5).scale(0.14);
            Bolts.shoot(player, player.getLookAngle().add(spread), 1.8, 0.02, Fx.dust(PlayerClass.CRYO),
                    ParticleTypes.SNOWFLAKE, (at, e) -> {
                        if (e != null) {
                            Combat.magic(player, e, 2.5F);
                            slow(e, 40, 1);
                        }
                    });
        }
        Combat.sound(player, SoundEvents.GLASS_BREAK, 1.7F);
    }

    // Электро
    public static void teslaGun(ServerPlayer player, float power) {
        LivingEntity target = Combat.aimed(player, 20);
        if (target != null) {
            ElementSkills.chain(player, target, 4, 3);
        } else {
            ElementSkills.arc(player, player.getEyePosition().add(0, -0.3, 0),
                    player.pick(14, 1.0F, false).getLocation());
            Combat.sound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 2.0F);
        }
    }

    public static void stormBow(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 1.4 + power * 1.8, 0.01, ParticleTypes.ELECTRIC_SPARK,
                Fx.dust(PlayerClass.ELECTRO), (at, e) -> {
                    if (power >= 1.0F) ElementSkills.visualBolt(player, at);
                    area(player, at, 2.5, 4 + 9 * power, PlayerClass.ELECTRO);
                });
        Combat.sound(player, SoundEvents.ARROW_SHOOT, 1.4F);
    }

    // Терра
    public static void thornBow(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 1.0 + power * 1.8, 0.025, ParticleTypes.COMPOSTER,
                Fx.dust(PlayerClass.TERRA), (at, e) -> {
                    sparks(player, ParticleTypes.HAPPY_VILLAGER, at, 20);
                    if (e != null) {
                        Combat.magic(player, e, 4 + 8 * power);
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (120 * power), 1));
                    }
                });
        Combat.sound(player, SoundEvents.ARROW_SHOOT, 0.7F);
    }

    public static void stoneSling(ServerPlayer player, float power) {
        ParticleOptions stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
        Bolts.shoot(player, player.getLookAngle().add(0, 0.12, 0), 1.3, 0.06, stone, stone, (at, e) -> {
            sparks(player, stone, at, 60);
            area(player, at, 2, 9, PlayerClass.TERRA);
        });
        Combat.sound(player, SoundEvents.STONE_BREAK, 0.8F);
    }

    // Техно
    public static void blaster(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 2.8, 0, Fx.dust(PlayerClass.TECHNO),
                ParticleTypes.SOUL_FIRE_FLAME, (at, e) -> {
                    sparks(player, ParticleTypes.ELECTRIC_SPARK, at, 8);
                    if (e != null) Combat.magic(player, e, 3);
                });
        Combat.sound(player, SoundEvents.FIREWORK_ROCKET_BLAST, 2.0F);
    }

    /** Рельсотрон: мгновенный луч, пробивающий всех на пути */
    public static void railRifle(ServerPlayer player, float power) {
        Vec3 from = player.getEyePosition().add(0, -0.2, 0);
        Vec3 to = player.pick(48, 1.0F, false).getLocation();
        Vec3 path = to.subtract(from);
        for (double d = 1; d < path.length(); d += 0.4) {
            Vec3 at = from.add(path.normalize().scale(d));
            Combat.particles(player, ParticleTypes.END_ROD, at, 1, 0.02);
            Combat.particles(player, Fx.dust(PlayerClass.TECHNO), at, 2, 0.1);
        }
        for (LivingEntity e : Combat.enemies(player, from.add(path.scale(0.5)), path.length() / 2 + 2)) {
            if (e.getBoundingBox().inflate(0.4).clip(from, to).isPresent()) {
                Combat.magic(player, e, 6 + 16 * power);
            }
        }
        Combat.sound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.6F);
        Combat.sound(player, SoundEvents.BEACON_ACTIVATE, 2.0F);
    }

    // Подрывник
    public static void grenadeLauncher(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle().add(0, 0.15, 0), 1.2, 0.06, ParticleTypes.LARGE_SMOKE,
                ParticleTypes.FLAME, (at, e) -> area(player, at, 3.5, 9, PlayerClass.BOMBER));
        Combat.sound(player, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6F);
    }

    public static void bazooka(ServerPlayer player, float power) {
        Bolts.shoot(player, player.getLookAngle(), 1.5, 0, ParticleTypes.FLAME, ParticleTypes.LARGE_SMOKE,
                (at, e) -> {
                    sparks(player, ParticleTypes.EXPLOSION_EMITTER, at, 1);
                    area(player, at, 5, 8 + 14 * power, PlayerClass.BOMBER);
                });
        Combat.sound(player, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.6F);
    }
}
