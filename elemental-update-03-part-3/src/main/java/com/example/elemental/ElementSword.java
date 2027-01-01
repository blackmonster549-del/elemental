package com.example.elemental;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class ElementSword extends SwordItem {
    private final Element element;

    public ElementSword(Element element, Tier tier) {
        super(tier, new Properties().attributes(SwordItem.createAttributes(tier, 3, -2.4F)));
        this.element = element;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        element.onHit(target);
        return super.hurtEnemy(stack, target, attacker);
    }
}
