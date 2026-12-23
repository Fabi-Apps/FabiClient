package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.mixin.MinecraftAccessor;
import com.fabiclient.mod.ui.fabi.PlayerHeads;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

/**
 * Cambio dinámico de sesión en memoria para cambiar de cuenta dentro del juego sin reiniciarlo.
 */
public final class LiveSessionSwitcher {

    private LiveSessionSwitcher() {
    }

    public static UUID resolveUuid(String rawUuid, String nick, String kind) {
        if (rawUuid != null && !rawUuid.isBlank()) {
            String clean = rawUuid.trim().replace("-", "");
            if (clean.length() == 32) {
                try {
                    String dashed = clean.substring(0, 8) + "-" + clean.substring(8, 12) + "-"
                        + clean.substring(12, 16) + "-" + clean.substring(16, 20) + "-" + clean.substring(20);
                    return UUID.fromString(dashed);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        String safeNick = (nick == null || nick.isBlank()) ? "Player" : nick.trim();
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + safeNick).getBytes(StandardCharsets.UTF_8));
    }

    public static boolean apply(Minecraft mc, String nick, String rawUuid, String kind, String accessToken, String xuid) {
        if (mc == null || nick == null || nick.isBlank()) {
            return false;
        }
        UUID uuid = resolveUuid(rawUuid, nick, kind);
        String safeToken = (accessToken == null || accessToken.isBlank()) ? "0" : accessToken.trim();
        Optional<String> optXuid = (xuid == null || xuid.isBlank()) ? Optional.empty() : Optional.of(xuid.trim());

        try {
            User nextUser = new User(nick.trim(), uuid, safeToken, optXuid, Optional.empty());
            ((MinecraftAccessor) mc).fabiclient$setUser(nextUser);
            updateCachedProfileFields(mc, uuid, nick.trim());
            AccountBridgeClient.noteCurrentKind(kind);
            PlayerHeads.invalidate(uuid.toString(), nick.trim(), kind);
            FabiClientMod.LOGGER.info("Sesión cambiada dinámicamente a {} ({}).", nick.trim(), kind == null ? "offline" : kind);
            return true;
        } catch (Throwable t) {
            FabiClientMod.LOGGER.warn("No se pudo cambiar la sesión en caliente para {}: {}", nick, t.getMessage());
            return false;
        }
    }

    private static void updateCachedProfileFields(Minecraft mc, UUID uuid, String nick) {
        GameProfile profile = new GameProfile(uuid, nick);
        for (Field field : Minecraft.class.getDeclaredFields()) {
            try {
                Class<?> type = field.getType();
                if (type == GameProfile.class) {
                    field.setAccessible(true);
                    field.set(mc, profile);
                } else if (type == CompletableFuture.class && field.getName().toLowerCase().contains("profile")) {
                    field.setAccessible(true);
                    field.set(mc, CompletableFuture.completedFuture(null));
                }
            } catch (Throwable ignored) {
                // Algunos campos pueden diferir entre versiones; User ya fue actualizado.
            }
        }
    }
}
