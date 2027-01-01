package com.example.elemental;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

public class ElementArmor extends ArmorItem {
    public final Element element;

    public ElementArmor(Element element, Holder<ArmorMaterial> material, Type type) {
        super(material, type, new Properties().durability(type.getDurability(35)));
        this.element = element;
    }
}
