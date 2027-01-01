package com.example.elemental;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.phys.Vec3;

/** Кинжал: дополнительный урон в спину */
public class DaggerItem extends SwordItem {
    public DaggerItem(Tier tier) {
        super(tier, new Properties().attributes(SwordItem.createAttributes(tier, 1, -1.4F)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Vec3 facing = Vec3.directionFromRotation(0, target.getYRot());
        Vec3 toAttacker = attacker.position().subtract(target.position()).normalize();
        if (!target.level().isClientSide && facing.dot(toAttacker) < -0.5) {
            target.invulnerableTime = 0;
            target.hurt(target.damageSources().mobAttack(attacker), 5.0F);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
