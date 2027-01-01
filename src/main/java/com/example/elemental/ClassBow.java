package com.example.elemental;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** Лук стрелка: стрелы бьют сильнее */
public class ClassBow extends BowItem {
    public ClassBow() {
        super(new Properties().durability(600));
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
        arrow.setBaseDamage(arrow.getBaseDamage() + 1.0);
        return arrow;
    }
}
