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
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.elemental"))
                .icon(() -> new ItemStack(ModItems.ITEMS.getEntries().iterator().next().get()))
                .displayItems((params, out) -> ModItems.ITEMS.getEntries().forEach(e -> out.accept(e.get())))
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
}
