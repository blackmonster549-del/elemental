package com.example.elemental;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Общая часть всех скиллов: проверка класса и перезарядка */
public class SkillItem extends Item {
    @FunctionalInterface
    public interface Skill {
        /** false, если применить не получилось (перезарядка не тратится) */
        boolean cast(ServerPlayer player);
    }

    private final PlayerClass playerClass;
    private final int cooldown;
    private final Skill skill;

    public SkillItem(PlayerClass playerClass, int cooldown, Skill skill) {
        super(new Properties().stacksTo(1));
        this.playerClass = playerClass;
        this.cooldown = cooldown;
        this.skill = skill;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            if (!playerClass.isOf(player)) {
                player.displayClientMessage(Component.translatable("message.elemental.wrong_class"), true);
            } else if (skill.cast(server)) {
                server.swing(hand, true);
                Fx.cast(server, playerClass);
                server.getCooldowns().addCooldown(this, cooldown);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
