package dev.nearbyclientnametags;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NearbyClientNametags implements ClientModInitializer {

    // Show ONLY for players explicitly marked by the client.
    private static final Set<UUID> MARKED_UUIDS = ConcurrentHashMap.newKeySet();
    private static final Set<String> MARKED_NAMES_LOWER = ConcurrentHashMap.newKeySet(); // fallback if player not in world yet

    public static boolean isMarked(UUID uuid, String name) {
        if (uuid != null && MARKED_UUIDS.contains(uuid)) return true;
        if (name == null) return false;
        return MARKED_NAMES_LOWER.contains(name.toLowerCase(Locale.ROOT));
    }

    /** Mark a player by their in-game name (used as fallback). */
    public static void markByName(String name) {
        if (name == null || name.isBlank()) return;
        MARKED_NAMES_LOWER.add(name.toLowerCase(Locale.ROOT));
        // If the player is currently in the world, also store UUID for reliability
        AbstractClientPlayerEntity found = findPlayerByName(name);
        if (found != null) MARKED_UUIDS.add(found.getUuid());
    }

    /** Mark a player by UUID (most reliable while they're in-world). */
    public static void markByUuid(UUID uuid, String name) {
        if (uuid != null) MARKED_UUIDS.add(uuid);
        if (name != null && !name.isBlank()) {
            MARKED_NAMES_LOWER.add(name.toLowerCase(Locale.ROOT));
        }
    }

    private static AbstractClientPlayerEntity findPlayerByName(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return null;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p != null && p.getName() != null && name.equalsIgnoreCase(p.getName().getString())) {
                return p;
            }
        }
        return null;
    }

    public static void msg(String s) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("[NNT] " + s), false);
        }
    }

    @Override
    public void onInitializeClient() {
        // No commands in this build. Players are added via right-click only.
    }
}
