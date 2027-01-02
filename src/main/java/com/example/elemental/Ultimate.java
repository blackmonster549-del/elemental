package com.example.elemental;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Шкала супер атаки и сами супер атаки */
public class Ultimate {
    /** Сколько урона нужно нанести для полной шкалы */
    public static final float NEEDED = 100;
    private static final String KEY = "elemental_charge";
    /** true, пока урон наносит сама ульта: он шкалу не заполняет */
    private static boolean casting;

    private static CompoundTag data(Player player) {
        CompoundTag data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
        return data;
    }

    public static void addCharge(ServerPlayer player, float amount) {
        if (PlayerClass.of(player) == null) return;
        data(player).putFloat(KEY, Math.min(NEEDED, data(player).getFloat(KEY) + amount));
        sync(player);
    }

    private static void sync(ServerPlayer player) {
        float charge = PlayerClass.of(player) == null ? -1 : data(player).getFloat(KEY) / NEEDED;
        PacketDistributor.sendToPlayer(player, new ChargePayload(charge));
    }

    public static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!casting && event.getSource().getEntity() instanceof ServerPlayer player
                && target != player && !(target instanceof ArmorStand)) {
            addCharge(player, Math.min(event.getNewDamage(), 20));
        }
    }

    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 10 == 0) sync(player);
    }

    static void damaging(Runnable action) {
        casting = true;
        action.run();
        casting = false;
    }

    static void damage(ServerPlayer player, Vec3 center, double radius, float amount) {
        casting = true;
        Combat.enemies(player, center, radius).forEach(e -> Combat.magic(player, e, amount));
        casting = false;
    }

    public static void use(ServerPlayer player) {
        PlayerClass playerClass = PlayerClass.of(player);
        if (playerClass == null || !player.isAlive() || player.isSpectator()
                || data(player).getFloat(KEY) < NEEDED) return;
        data(player).putFloat(KEY, 0);
        sync(player);
        SkillAnimationPayload.send(player, "ult_" + switch (playerClass) {
            case WARRIOR, TERRA -> "warrior";
            case RANGER, TECHNO, BOMBER -> "ranger";
            case ROGUE -> "rogue";
            case MAGE, PYRO, HYDRO, CRYO, ELECTRO -> "mage";
        });
        Fx.ultimate(player, playerClass);
        switch (playerClass) {
            case WARRIOR -> earthshatter(player);
            case RANGER -> arrowRain(player);
            case MAGE -> meteor(player);
            case ROGUE -> bladeDance(player);
            case PYRO -> ElementSkills.inferno(player);
            case HYDRO -> ElementSkills.tsunami(player);
            case CRYO -> ElementSkills.absoluteZero(player);
            case ELECTRO -> ElementSkills.thunderstorm(player);
            case TERRA -> ElementSkills.natureWrath(player);
            case TECHNO -> ElementSkills.orbitalStrike(player);
            case BOMBER -> BomberSkills.bigBang(player);
        }
    }

    private static void earthshatter(ServerPlayer player) {
        Combat.sound(player, SoundEvents.ANVIL_LAND, 0.5F);
        for (int i = 1; i <= 3; i++) {
            double radius = i * 2.5;
            Tasks.later(8 + i * 4, () -> {
                Combat.ring(player, ParticleTypes.EXPLOSION, player.position(), radius);
                Combat.sound(player, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F);
            });
        }
        Tasks.later(16, () -> {
            Combat.enemies(player, player.position(), 8).forEach(e -> {
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                e.hurtMarked = true;
            });
            damage(player, player.position(), 8, 18);
        });
    }

    private static void arrowRain(ServerPlayer player) {
        Vec3 center = player.pick(28, 1.0F, false).getLocation();
        Combat.ring(player, ParticleTypes.FLAME, center, 5);
        for (int i = 0; i < 8; i++) {
            Tasks.later(10 + i * 6, () -> {
                for (int n = 0; n < 30; n++) {
                    Vec3 at = center.add((Math.random() - 0.5) * 10, 0.5 + Math.random() * 6,
                            (Math.random() - 0.5) * 10);
                    Combat.particles(player, ParticleTypes.CRIT, at, 3, 0.05);
                }
                player.level().playSound(null, center.x, center.y, center.z, SoundEvents.ARROW_SHOOT,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.5F, 0.7F);
                damage(player, center, 5.5, 4);
            });
        }
    }

    private static void meteor(ServerPlayer player) {
        Vec3 center = player.pick(32, 1.0F, false).getLocation();
        Combat.ring(player, ParticleTypes.FLAME, center, 6);
        Combat.sound(player, SoundEvents.EVOKER_CAST_SPELL, 0.6F);
        for (int i = 0; i < 20; i++) {
            double height = 20 - i;
            Tasks.later(i + 5, () -> {
                Combat.particles(player, ParticleTypes.FLAME, center.add(height * 0.4, height, 0), 40, 0.7);
                Combat.particles(player, ParticleTypes.LAVA, center.add(height * 0.4, height, 0), 8, 0.5);
            });
        }
        Tasks.later(26, () -> {
            Combat.particles(player, ParticleTypes.EXPLOSION_EMITTER, center.add(0, 1, 0), 3, 1.5);
            player.level().playSound(null, center.x, center.y, center.z, SoundEvents.LIGHTNING_BOLT_THUNDER,
                    net.minecraft.sounds.SoundSource.PLAYERS, 3.0F, 0.6F);
            Combat.enemies(player, center, 6).forEach(e -> e.igniteForSeconds(5));
            damage(player, center, 6, 28);
        });
    }

    private static void bladeDance(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 3));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2));
        for (int i = 0; i < 7; i++) {
            Tasks.later(3 + i * 4, () -> {
                if (!player.isAlive()) return;
                Combat.ring(player, ParticleTypes.SWEEP_ATTACK, player.position().add(0, 0.8, 0), 3);
                Combat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F);
                damage(player, player.position(), 5, 5);
            });
        }
    }
}
