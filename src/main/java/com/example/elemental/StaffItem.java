package com.example.elemental;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StaffItem extends Item {
    private final Element element;

    public StaffItem(Element element) {
        super(new Properties().durability(250));
        this.element = element;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            switch (element) {
                case FIRE -> {
                    SmallFireball ball = new SmallFireball(level, player, look);
                    ball.setPos(player.getX() + look.x, player.getEyeY() + look.y, player.getZ() + look.z);
                    level.addFreshEntity(ball);
                }
                case ICE -> {
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                            player.getBoundingBox().inflate(8))) {
                        Vec3 to = e.position().subtract(player.position()).normalize();
                        if (e != player && to.dot(look) > 0.7 && player.hasLineOfSight(e)) {
                            e.hurt(level.damageSources().indirectMagic(player, player), 5.0F);
                            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                        }
                    }
                }
                case LIGHTNING -> {
                    Vec3 point = player.pick(32, 0, false).getLocation();
                    Vec3 eye = player.getEyePosition();
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                            player.getBoundingBox().inflate(32))) {
                        boolean aimed = e.getBoundingBox().inflate(0.5).clip(eye, point).isPresent()
                                || e.distanceToSqr(point) < 9;
                        if (e != player && aimed) {
                            Element.strike(level, e);
                            if (player instanceof net.minecraft.server.level.ServerPlayer caster) {
                                Ultimate.addCharge(caster, 6);
                            }
                        }
                    }
                }
            }
            player.getCooldowns().addCooldown(this, 40);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
