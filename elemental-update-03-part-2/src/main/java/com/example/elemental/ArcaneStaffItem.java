package com.example.elemental;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Посох мага: мгновенный магический заряд */
public class ArcaneStaffItem extends Item {
    public ArcaneStaffItem() {
        super(new Properties().durability(600));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            LivingEntity target = Combat.aimed(server, 20);
            Vec3 eye = server.getEyePosition();
            Vec3 end = target != null ? target.getBoundingBox().getCenter()
                    : server.pick(20, 1.0F, false).getLocation();
            Vec3 path = end.subtract(eye);
            for (double d = 1; d < path.length(); d += 0.5) {
                Combat.particles(server, ParticleTypes.END_ROD, eye.add(path.normalize().scale(d)), 1, 0.02);
            }
            if (target != null) Combat.magic(server, target, 7);
            Combat.sound(server, SoundEvents.EVOKER_CAST_SPELL, 1.8F);
            SkillAnimationPayload.send(server, "cast");
            server.getCooldowns().addCooldown(this, 20);
            stack.hurtAndBreak(1, server, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
