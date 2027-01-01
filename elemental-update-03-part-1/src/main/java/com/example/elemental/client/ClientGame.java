package com.example.elemental.client;

import com.example.elemental.DaggerItem;
import com.example.elemental.Elemental;
import com.example.elemental.UltimatePayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Клавиша ульты и анимации обычных атак */
@EventBusSubscriber(modid = Elemental.ID, value = Dist.CLIENT)
public class ClientGame {
    private static class Swing {
        boolean swinging;
        int time;
        int combo;
        long last;
    }

    private static final Map<UUID, Swing> SWINGS = new HashMap<>();

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            SWINGS.clear();
            return;
        }
        while (ClientSetup.ULTIMATE_KEY.consumeClick()) {
            PacketDistributor.sendToServer(new UltimatePayload());
        }
        for (AbstractClientPlayer player : mc.level.players()) {
            Swing swing = SWINGS.computeIfAbsent(player.getUUID(), k -> new Swing());
            boolean started = player.swinging && (!swing.swinging || player.swingTime < swing.time);
            swing.swinging = player.swinging;
            swing.time = player.swingTime;
            if (!started) continue;
            // при копании блоков боевую анимацию не включаем
            if (player == mc.player && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
                continue;
            }
            Item item = player.getMainHandItem().getItem();
            String prefix;
            int count;
            if (item instanceof DaggerItem) {
                prefix = "stab";
                count = 2;
            } else if (item instanceof SwordItem) {
                prefix = "slash";
                count = 3;
            } else if (item instanceof AxeItem) {
                prefix = "chop";
                count = 2;
            } else {
                continue;
            }
            long now = mc.level.getGameTime();
            if (now - swing.last > 25) swing.combo = 0;
            swing.last = now;
            ClientAnimations.attack(player, prefix + (swing.combo++ % count + 1));
        }
    }
}
