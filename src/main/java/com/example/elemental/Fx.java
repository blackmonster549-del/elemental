package com.example.elemental;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Цвета, частицы и звуки каждого класса */
public class Fx {
    public static ParticleOptions main(PlayerClass c) {
        return switch (c) {
            case WARRIOR -> ParticleTypes.CRIT;
            case RANGER -> ParticleTypes.HAPPY_VILLAGER;
            case MAGE -> ParticleTypes.WITCH;
            case ROGUE -> ParticleTypes.LARGE_SMOKE;
            case PYRO -> ParticleTypes.FLAME;
            case HYDRO -> ParticleTypes.SPLASH;
            case CRYO -> ParticleTypes.SNOWFLAKE;
            case ELECTRO -> ParticleTypes.ELECTRIC_SPARK;
            case TERRA -> ParticleTypes.COMPOSTER;
            case TECHNO -> ParticleTypes.SOUL_FIRE_FLAME;
            case BOMBER -> ParticleTypes.LAVA;
        };
    }

    public static ParticleOptions dust(PlayerClass c) {
        int color = switch (c) {
            case WARRIOR -> 0xD03028;
            case RANGER -> 0x40A840;
            case MAGE -> 0x9050F0;
            case ROGUE -> 0x403050;
            case PYRO -> 0xFF7010;
            case HYDRO -> 0x2070FF;
            case CRYO -> 0xB0F0FF;
            case ELECTRO -> 0xFFE830;
            case TERRA -> 0x80602A;
            case TECHNO -> 0x20F0D0;
            case BOMBER -> 0xE02818;
        };
        return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F,
                (color & 255) / 255F), 1.4F);
    }

    public static SoundEvent voice(PlayerClass c) {
        return switch (c) {
            case WARRIOR -> SoundEvents.IRON_GOLEM_ATTACK;
            case RANGER -> SoundEvents.ARROW_SHOOT;
            case MAGE -> SoundEvents.EVOKER_CAST_SPELL;
            case ROGUE -> SoundEvents.PLAYER_ATTACK_SWEEP;
            case PYRO -> SoundEvents.BLAZE_SHOOT;
            case HYDRO -> SoundEvents.PLAYER_SPLASH;
            case CRYO -> SoundEvents.GLASS_BREAK;
            case ELECTRO -> SoundEvents.LIGHTNING_BOLT_IMPACT;
            case TERRA -> SoundEvents.STONE_BREAK;
            case TECHNO -> SoundEvents.FIREWORK_ROCKET_LAUNCH;
            case BOMBER -> SoundEvents.FIREWORK_ROCKET_BLAST;
        };
    }

    /** Спираль вокруг игрока при любом скилле */
    public static void cast(ServerPlayer player, PlayerClass c) {
        Vec3 base = player.position();
        for (int i = 0; i < 36; i++) {
            double a = i * 0.5;
            Vec3 at = base.add(Math.cos(a), i * 0.06, Math.sin(a));
            Combat.particles(player, dust(c), at, 2, 0.05);
            if (i % 3 == 0) Combat.particles(player, main(c), at, 2, 0.15);
        }
        Combat.sound(player, voice(c), 1.0F);
        Combat.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F);
    }

    public static void ultimate(ServerPlayer player, PlayerClass c) {
        Combat.particles(player, ParticleTypes.FLASH, player.position().add(0, 1, 0), 1, 0);
        for (int i = 0; i < 12; i++) {
            double y = i * 0.35;
            Tasks.later(i, () -> {
                Combat.ring(player, dust(c), player.position().add(0, y, 0), 1.5);
                Combat.particles(player, ParticleTypes.END_ROD, player.position().add(0, y, 0), 6, 0.8);
            });
        }
        Combat.sound(player, SoundEvents.BEACON_ACTIVATE, 1.4F);
        Combat.sound(player, voice(c), 0.6F);
    }

    public static void hit(ServerPlayer player, LivingEntity target) {
        PlayerClass c = PlayerClass.of(player);
        if (c == null) return;
        Vec3 at = target.getBoundingBox().getCenter();
        Combat.particles(player, dust(c), at, 12, 0.35);
        Combat.particles(player, main(c), at, 8, 0.3);
    }
}
