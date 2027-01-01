package com.example.elemental;

import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Elemental.ID)
public class Elemental {
    public static final String ID = "elemental";
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static void tab(String name, String icon, Predicate<Item> filter) {
        TABS.register(name, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.elemental." + name))
                .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ID, icon))))
                .displayItems((params, out) -> ModItems.ITEMS.getEntries().forEach(e -> {
                    if (filter.test(e.get())) out.accept(e.get());
                }))
                .build());
    }

    public Elemental(IEventBus bus) {
        ModItems.MATERIALS.register(bus);
        ModItems.BLOCKS.register(bus);
        bus.addListener(SkillAnimationPayload::register);
        ModItems.ITEMS.register(bus);
        tab("weapons", "claymore", item -> !(item instanceof ArmorItem || item instanceof SkillItem
                || item instanceof ClassBookItem));
        tab("armor", "fire_chestplate", item -> item instanceof ArmorItem);
        tab("skills", "warrior_book", item -> item instanceof SkillItem || item instanceof ClassBookItem);
        TABS.register(bus);
        NeoForge.EVENT_BUS.addListener(SetBonus::onTick);
        NeoForge.EVENT_BUS.addListener(SetBonus::onDamage);
        NeoForge.EVENT_BUS.addListener(Ultimate::onDamage);
        NeoForge.EVENT_BUS.addListener(Ultimate::onTick);
        NeoForge.EVENT_BUS.addListener(Tasks::onTick);
        NeoForge.EVENT_BUS.addListener(Tasks::onStop);
        NeoForge.EVENT_BUS.addListener(WarriorSkills::onTick);
        NeoForge.EVENT_BUS.addListener(WarriorSkills::onFall);
        NeoForge.EVENT_BUS.addListener(WarriorSkills::onLogout);
    }
}
