package com.example.elemental;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Дальнее оружие без боеприпасов: стреляет по клику или после зарядки */
public class RangedWeaponItem extends Item {
    @FunctionalInterface
    public interface Shot {
        /** power от 0 до 1: насколько заряжено */
        void fire(ServerPlayer player, float power);
    }

    private final int cooldown;
    /** 0 - выстрел сразу по клику, иначе тиков до полной зарядки */
    private final int charge;
    private final boolean bow;
    private final Shot shot;

    public RangedWeaponItem(int cooldown, int charge, boolean bow, Shot shot) {
        super(new Properties().durability(700));
        this.cooldown = cooldown;
        this.charge = charge;
        this.bow = bow;
        this.shot = shot;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (charge > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (player instanceof ServerPlayer server) {
            fire(server, stack, hand, 1.0F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (charge > 0 && entity instanceof ServerPlayer player) {
            float power = Math.min(1.0F, (getUseDuration(stack, entity) - timeLeft) / (float) charge);
            if (power >= 0.25F) fire(player, stack, player.getUsedItemHand(), power);
        }
    }

    private void fire(ServerPlayer player, ItemStack stack, InteractionHand hand, float power) {
        shot.fire(player, power);
        player.getCooldowns().addCooldown(this, cooldown);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        SkillAnimationPayload.send(player, "recoil");
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return charge > 0 ? 72000 : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return charge > 0 && bow ? UseAnim.BOW : UseAnim.NONE;
    }
}
