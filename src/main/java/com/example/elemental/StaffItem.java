package com.example.elemental;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** ПКМ: быстрая атака. Shift + ПКМ: мощная атака с долгой перезарядкой */
public class StaffItem extends Item {
    private final Element element;

    public StaffItem(Element element) {
        super(new Properties().durability(600));
        this.element = element;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            boolean heavy = player.isShiftKeyDown();
            ElementSkills.staff(server, element, heavy);
            SkillAnimationPayload.send(server, heavy ? "barrier" : "cast");
            server.getCooldowns().addCooldown(this, heavy ? 100 : 18);
            stack.hurtAndBreak(1, server, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
