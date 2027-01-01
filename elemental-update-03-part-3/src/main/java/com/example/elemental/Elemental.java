package com.example.elemental;

import net.minecraft.core.registries.Registries;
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

    public Elemental(IEventBus bus) {
        ModItems.MATERIALS.register(bus);
        ModItems.BLOCKS.register(bus);
        bus.addListener(SkillAnimationPayload::register);
        ModItems.ITEMS.register(bus);
        registerItemTab("armor", "itemGroup.elemental.armor", ModItems::isArmor,
                () -> ModItems.ITEMS.getEntries().stream().map(e -> e.get())
                        .filter(ModItems::isArmor).findFirst().orElseThrow());
        registerItemTab("weapons", "itemGroup.elemental.weapons", ModItems::isWeapon,
                ModItems.CLAYMORE::get);
        registerItemTab("skills", "itemGroup.elemental.skills", item -> item instanceof SkillItem,
                ModItems.LEAP_ORB::get);
        registerItemTab("books", "itemGroup.elemental.books", item -> item instanceof ClassBookItem,
                ModItems.WARRIOR_BOOK::get);
        TABS.register("blocks", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.elemental.blocks"))
                .icon(() -> new ItemStack(ModItems.MAGIC_OBSIDIAN.get()))
                .displayItems((params, out) -> out.accept(ModItems.MAGIC_OBSIDIAN.get()))
                .build());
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

    private static void registerItemTab(String id, String title,
            java.util.function.Predicate<net.minecraft.world.item.Item> filter,
            java.util.function.Supplier<net.minecraft.world.item.Item> icon) {
        TABS.register(id, () -> CreativeModeTab.builder()
                .title(Component.translatable(title))
                .icon(() -> new ItemStack(icon.get()))
                .displayItems((params, out) -> ModItems.ITEMS.getEntries().stream()
                        .map(entry -> entry.get())
                        .filter(filter)
                        .forEach(out::accept))
                .build());
    }
}
