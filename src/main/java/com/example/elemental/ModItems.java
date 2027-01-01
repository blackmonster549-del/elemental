package com.example.elemental;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Elemental.ID);
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Elemental.ID);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Elemental.ID);
    public static final DeferredBlock<MagicObsidianBlock> MAGIC_OBSIDIAN = BLOCKS.register("magic_obsidian",
            () -> new MagicObsidianBlock(BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F)
                    .sound(SoundType.STONE).pushReaction(PushReaction.BLOCK).noLootTable()));

    public static final DeferredItem<SkillItem> LEAP_ORB = ITEMS.register("leap_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 160, WarriorSkills::leap));
    public static final DeferredItem<SkillItem> DASH_ORB = ITEMS.register("dash_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 100, WarriorSkills::dash));
    public static final DeferredItem<SkillItem> WALL_ORB = ITEMS.register("wall_orb",
            () -> new SkillItem(PlayerClass.WARRIOR, 300, WarriorSkills::wall));

    private static final Tier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            1800, 8.0F, 4.0F, 15, () -> Ingredient.of(Items.DIAMOND));

    static {
        for (PlayerClass playerClass : PlayerClass.values()) {
            ITEMS.register(playerClass.id() + "_book", () -> new ClassBookItem(playerClass));
        }
        for (Element element : Element.values()) {
            String name = element.name().toLowerCase(Locale.ROOT);
            Holder<ArmorMaterial> material = MATERIALS.register(name, () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8,
                            ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3),
                    15, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(Items.DIAMOND),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Elemental.ID, name))),
                    2.0F, 0.0F));
            ITEMS.register(name + "_sword", () -> new ElementSword(element, TIER));
            ITEMS.register(name + "_staff", () -> new StaffItem(element));
            for (ArmorItem.Type type : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
                    ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
                ITEMS.register(name + "_" + type.getName(), () -> new ElementArmor(element, material, type));
            }
        }
    }
}
