package com.example.elemental;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ClassBookItem extends Item {
    private final PlayerClass playerClass;

    public ClassBookItem(PlayerClass playerClass) {
        super(new Properties().stacksTo(1));
        this.playerClass = playerClass;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            playerClass.assign(player);
            player.displayClientMessage(Component.translatable("message.elemental.class." + playerClass.id()), true);
            if (playerClass == PlayerClass.WARRIOR) {
                give(player, ModItems.LEAP_ORB.get());
                give(player, ModItems.DASH_ORB.get());
                give(player, ModItems.WALL_ORB.get());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void give(Player player, Item item) {
        ItemStack skill = new ItemStack(item);
        if (!player.getInventory().contains(skill)) player.getInventory().add(skill);
    }
}
