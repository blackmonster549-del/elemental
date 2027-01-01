package com.example.elemental;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Расширяемый список классов. Старые значения оставлены для совместимости сохранений. */
public enum PlayerClass {
    PYROMANCER, HYDRO, CRYO, ELECTRO, TERRA, TECHNO,
    @Deprecated WARRIOR, @Deprecated RANGER, @Deprecated MAGE, @Deprecated ROGUE;

    private static final String KEY = "elemental_class";

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public void assign(Player player) {
        CompoundTag data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        data.putString(KEY, id());
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
    }

    public static PlayerClass of(Player player) {
        String id = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getString(KEY);
        for (PlayerClass playerClass : values()) if (playerClass.id().equals(id)) return playerClass;
        return null;
    }

    public boolean isOf(Player player) { return of(player) == this; }

    public boolean isElemental() {
        return this == PYROMANCER || this == HYDRO || this == CRYO
                || this == ELECTRO || this == TERRA || this == TECHNO;
    }

    public Element element() {
        return switch (this) {
            case PYROMANCER -> Element.FIRE;
            case HYDRO -> Element.WATER;
            case CRYO -> Element.ICE;
            case ELECTRO -> Element.LIGHTNING;
            case TERRA -> Element.EARTH;
            case TECHNO -> Element.TECH;
            default -> null;
        };
    }
}
