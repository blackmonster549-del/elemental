package com.example.elemental;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public enum PlayerClass {
    WARRIOR, RANGER, MAGE, ROGUE;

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
