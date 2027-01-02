package com.example.elemental;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public enum PlayerClass {
    WARRIOR(Element.WARRIOR), RANGER(Element.RANGER), MAGE(Element.MAGE), ROGUE(Element.ROGUE),
    PYRO(Element.FIRE), HYDRO(Element.WATER), CRYO(Element.ICE), ELECTRO(Element.LIGHTNING),
    TERRA(Element.EARTH), TECHNO(Element.TECH), BOMBER(Element.BLAST);

    public final Element element;

    PlayerClass(Element element) {
        this.element = element;
    }

    private static final String KEY = "elemental_class";

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Класс хранится в PlayerPersisted, поэтому не пропадает после смерти */
    public void assign(Player player) {
        CompoundTag data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        data.putString(KEY, id());
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
    }

    public static PlayerClass of(Player player) {
        for (PlayerClass playerClass : values()) if (playerClass.isOf(player)) return playerClass;
        return null;
    }

    public boolean isOf(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getString(KEY).equals(id());
    }
}
