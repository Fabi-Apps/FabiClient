/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.ApiClient;
import com.fabiclient.mod.core.FabiPaths;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Caras 8x8 (con capa de sombrero/exterior mezclada con transparencia real) para cuentas
 * Microsoft y offline. Sigue el mismo orden que el launcher:
 * 1) Caché en disco ({@code config/fabiclient/cache/heads/}).
 * 2) API de FabiClient / Supabase ({@code /cosmetics/worn?key=...}).
 * 3) Servidor de sesiones de Mojang por UUID (solo UUID válidos no-offline).
 * 4) Perfil de Mojang por nick (para cuentas offline que coincidan con una skin con licencia).
 */
public final class PlayerHeads {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private static final ExecutorService FETCHER = Executors.newFixedThreadPool(2, r -> {
        Thread thread = new Thread(r, "fabiclient-heads");
        thread.setDaemon(true);
        return thread;
    });
    private static final long DISK_TTL_MILLIS = 6 * 60 * 60 * 1000L;
    private static final long FAIL_RETRY_MILLIS = 60 * 1000L;
    private static final Map<String, Identifier> LOADED = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILED_AT = new ConcurrentHashMap<>();

    private PlayerHeads() {
    }

    public static void draw(GuiGraphics context, String uuid, String name, int x, int y, int size) {
        draw(context, uuid, name, null, x, y, size);
    }

    public static void draw(GuiGraphics context, String uuid, String name, String kind, int x, int y, int size) {
        Identifier texture = textureFor(uuid, name, kind);
        if (texture != null) {
            context.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, size, size, 8, 8, 8, 8);
            return;
        }
        int hue = name == null ? 0 : Math.abs(name.hashCode());
        int color = 0xFF000000 | java.awt.Color.HSBtoRGB((hue % 360) / 360f, 0.45f, 0.55f);
        FabiDraw.fillRounded(context, x, y, size, size, Math.max(1, size / 6), color);
        if (name != null && !name.isEmpty() && size >= 10) {
            var font = Minecraft.getInstance().font;
            String initial = name.substring(0, 1).toUpperCase(Locale.ROOT);
            context.drawString(font, initial, x + (size - font.width(initial)) / 2, y + (size - 8) / 2, 0xFFFFFFFF);
        }
    }

    public static Identifier textureFor(String uuid) {
        return textureFor(uuid, null, null);
    }

    public static Identifier textureFor(String uuid, String name, String kind) {
        String key = cacheKey(uuid, name, kind);
        if (key == null) {
            return null;
        }
        Identifier loaded = LOADED.get(key);
        if (loaded != null) {
            return loaded;
        }
        Long failed = FAILED_AT.get(key);
        if (failed != null && System.currentTimeMillis() - failed < FAIL_RETRY_MILLIS) {
            return null;
        }
        if (IN_FLIGHT.putIfAbsent(key, Boolean.TRUE) == null) {
            String cleanUuid = cleanUuid(uuid);
            String cleanNick = name == null ? "" : name.trim();
            String cleanKind = kind == null ? "" : kind.trim().toLowerCase(Locale.ROOT);
            FETCHER.submit(() -> fetch(key, cleanUuid, cleanNick, cleanKind));
        }
        return null;
    }

    public static void invalidate(String uuid, String name, String kind) {
        String key = cacheKey(uuid, name, kind);
        if (key != null) {
            FAILED_AT.remove(key);
            LOADED.remove(key);
            IN_FLIGHT.remove(key);
        }
    }

    public static void clearFailed() {
        FAILED_AT.clear();
    }

    /** Reemplaza inmediatamente la cara cacheada cuando el jugador cambia su skin. */
    public static void update(String uuid, byte[] skinPng) {
        String cleanUuid = cleanUuid(uuid);
        if (cleanUuid.isEmpty() || skinPng == null || skinPng.length == 0) {
            return;
        }
        String key = "uuid_" + cleanUuid;
        FETCHER.submit(() -> {
            try {
                Path file = headCacheFile(key);
                Files.createDirectories(file.getParent());
                Files.write(file, skinPng);
            } catch (Exception ignored) {
            }
            LOADED.remove(key);
            FAILED_AT.remove(key);
            fetch(key, cleanUuid, "", "microsoft");
        });
    }

    private static String cacheKey(String uuid, String name, String kind) {
        String cleanUuid = cleanUuid(uuid);
        String cleanNick = sanitizePiece(name);
        String cleanKind = kind == null ? "" : kind.trim().toLowerCase(Locale.ROOT);
        if ("offline".equals(cleanKind) && !cleanNick.isEmpty()) {
            return "offline_" + cleanNick;
        }
        if (cleanUuid.length() == 32 && !isOfflineUuid(cleanUuid)) {
            return "uuid_" + cleanUuid;
        }
        if (!cleanNick.isEmpty()) {
            return "offline_" + cleanNick;
        }
        if (!cleanUuid.isEmpty()) {
            return "uuid_" + cleanUuid;
        }
        return null;
    }

    private static String wornKey(String cleanUuid, String cleanNick, String cleanKind) {
        if ("offline".equals(cleanKind) && !cleanNick.isEmpty()) {
            return "offline:" + sanitizePiece(cleanNick);
        }
        if (cleanUuid.length() == 32 && !isOfflineUuid(cleanUuid)) {
            return "uuid:" + cleanUuid;
        }
        if (!cleanNick.isEmpty()) {
            return "offline:" + sanitizePiece(cleanNick);
        }
        return "";
    }

    private static String cleanUuid(String uuid) {
        if (uuid == null) {
            return "";
        }
        return uuid.trim().replace("-", "").toLowerCase(Locale.ROOT);
    }

    private static boolean isOfflineUuid(String cleanUuid) {
        // Los UUID offline generados con UUID.nameUUIDFromBytes son versión 3 (carácter 12 == '3').
        return cleanUuid.length() == 32 && cleanUuid.charAt(12) == '3';
    }

    private static String sanitizePiece(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9_-]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    private static Path headCacheFile(String key) {
        return FabiPaths.root().resolve("cache").resolve("heads").resolve(key + ".png");
    }

    private static void fetch(String key, String cleanUuid, String nick, String kind) {
        try {
            byte[] skin = cachedOrDownloaded(key, cleanUuid, nick, kind);
            if (skin == null || skin.length == 0) {
                FAILED_AT.put(key, System.currentTimeMillis());
                return;
            }
            NativeImage head = cropFace(skin);
            if (head == null) {
                FAILED_AT.put(key, System.currentTimeMillis());
                return;
            }
            Identifier id = Identifier.fromNamespaceAndPath("fabiclient", "head/" + key);
            Minecraft.getInstance().execute(() -> {
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "fabiclient-head-" + key, head));
                LOADED.put(key, id);
                FAILED_AT.remove(key);
            });
        } catch (Exception e) {
            FAILED_AT.put(key, System.currentTimeMillis());
        } finally {
            IN_FLIGHT.remove(key);
        }
    }

    private static NativeImage cropFace(byte[] skinPng) throws Exception {
        NativeImage full = NativeImage.read(new ByteArrayInputStream(skinPng));
        try {
            if (full.getWidth() < 16 || full.getHeight() < 16) {
                return null;
            }
            int k = Math.max(1, full.getWidth() / 64);
            boolean hasHatRegion = full.getWidth() >= 48 * k && full.getHeight() >= 16 * k;
            boolean useHat = hasHatRegion;
            if (hasHatRegion && full.getHeight() * 2 == full.getWidth()) {
                boolean anyTransparent = false;
                for (int py = 0; py < 8 && !anyTransparent; py++) {
                    for (int px = 0; px < 8; px++) {
                        if ((full.getPixel((40 + px) * k, (8 + py) * k) >>> 24) < 0x80) {
                            anyTransparent = true;
                            break;
                        }
                    }
                }
                useHat = anyTransparent;
            }

            NativeImage head = new NativeImage(8, 8, false);
            for (int py = 0; py < 8; py++) {
                for (int px = 0; px < 8; px++) {
                    int base = full.getPixel((8 + px) * k + k / 2, (8 + py) * k + k / 2) | 0xFF000000;
                    int out = base;
                    if (useHat) {
                        int hat = full.getPixel((40 + px) * k + k / 2, (8 + py) * k + k / 2);
                        int a = (hat >>> 24) & 0xFF;
                        if (a >= 250) {
                            out = hat | 0xFF000000;
                        } else if (a > 0) {
                            out = blendOver(base, hat, a);
                        }
                    }
                    head.setPixel(px, py, out);
                }
            }
            return head;
        } finally {
            full.close();
        }
    }

    private static int blendOver(int baseArgb, int topArgb, int alpha) {
        int inv = 255 - alpha;
        // NativeImage utiliza formato ABGR/ARGB coherente por canal: preservamos orden de bytes.
        int c0 = (((topArgb & 0xFF) * alpha) + ((baseArgb & 0xFF) * inv)) / 255;
        int c1 = ((((topArgb >>> 8) & 0xFF) * alpha) + (((baseArgb >>> 8) & 0xFF) * inv)) / 255;
        int c2 = ((((topArgb >>> 16) & 0xFF) * alpha) + (((baseArgb >>> 16) & 0xFF) * inv)) / 255;
        return 0xFF000000 | (c2 << 16) | (c1 << 8) | c0;
    }

    private static byte[] cachedOrDownloaded(String key, String cleanUuid, String nick, String kind) {
        Path file = headCacheFile(key);
        try {
            if (Files.exists(file) && System.currentTimeMillis() - Files.getLastModifiedTime(file).toMillis() < DISK_TTL_MILLIS) {
                return Files.readAllBytes(file);
            }
        } catch (Exception ignored) {
        }

        byte[] downloaded = null;

        // 1. Consultar API / Supabase de FabiClient (/cosmetics/worn) primero (igual que el launcher).
        downloaded = fetchFromFabiApi(cleanUuid, nick, kind);

        // 2. Si no hubo skin en Supabase y es UUID real (no offline), consultar Mojang sessionserver.
        if (downloaded == null && cleanUuid.length() == 32 && !isOfflineUuid(cleanUuid)) {
            downloaded = fetchFromMojangUuid(cleanUuid);
        }

        // 3. Si es cuenta offline (o no respondió por UUID) y hay nick, consultar perfil por nick en Mojang.
        if (downloaded == null && !nick.isEmpty()) {
            downloaded = fetchFromMojangNick(nick);
        }

        if (downloaded != null && downloaded.length > 0) {
            try {
                Files.createDirectories(file.getParent());
                Files.write(file, downloaded);
            } catch (Exception ignored) {
            }
            return downloaded;
        }

        try {
            return Files.exists(file) ? Files.readAllBytes(file) : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static byte[] fetchFromFabiApi(String cleanUuid, String nick, String kind) {
        ApiClient api = FabiClientMod.api();
        if (api == null) {
            return null;
        }
        String primaryKey = wornKey(cleanUuid, nick, kind);
        byte[] bytes = queryWornSkin(api, primaryKey);
        if (bytes != null) {
            return bytes;
        }
        if (!nick.isEmpty()) {
            String altKey = "offline:" + sanitizePiece(nick);
            if (!altKey.equals(primaryKey)) {
                return queryWornSkin(api, altKey);
            }
        }
        return null;
    }

    private static byte[] queryWornSkin(ApiClient api, String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        try {
            ApiClient.Reply reply = api.get("/cosmetics/worn?key=" + URLEncoder.encode(key, StandardCharsets.UTF_8), false);
            if (!reply.ok() || reply.body() == null || reply.body().isBlank()) {
                return null;
            }
            JsonObject root = JsonParser.parseString(reply.body()).getAsJsonObject();
            if (!root.has("skin") || !root.get("skin").isJsonObject()) {
                return null;
            }
            JsonObject skin = root.getAsJsonObject("skin");
            if (!skin.has("skinUrl") || skin.get("skinUrl").isJsonNull()) {
                return null;
            }
            String skinUrl = skin.get("skinUrl").getAsString().trim();
            if (skinUrl.startsWith("http://") || skinUrl.startsWith("https://")) {
                return downloadBytes(skinUrl.replace("http://", "https://"));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static byte[] fetchFromMojangNick(String nick) {
        try {
            String encoded = URLEncoder.encode(nick.trim(), StandardCharsets.UTF_8);
            HttpResponse<String> resp = HTTP.send(
                    HttpRequest.newBuilder(URI.create("https://api.mojang.com/users/profiles/minecraft/" + encoded))
                            .timeout(Duration.ofSeconds(8)).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200 || resp.body() == null || resp.body().isBlank()) {
                return null;
            }
            JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
            if (!json.has("id") || json.get("id").isJsonNull()) {
                return null;
            }
            String mojangUuid = cleanUuid(json.get("id").getAsString());
            if (mojangUuid.length() == 32) {
                return fetchFromMojangUuid(mojangUuid);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static byte[] fetchFromMojangUuid(String cleanUuid) {
        try {
            HttpResponse<String> profile = HTTP.send(
                    HttpRequest.newBuilder(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + cleanUuid))
                            .timeout(Duration.ofSeconds(8)).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (profile.statusCode() != 200 || profile.body() == null || profile.body().isBlank()) {
                return null;
            }
            JsonObject json = JsonParser.parseString(profile.body()).getAsJsonObject();
            if (!json.has("properties") || !json.get("properties").isJsonArray() || json.getAsJsonArray("properties").isEmpty()) {
                return null;
            }
            String encoded = json.getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
            JsonObject textures = JsonParser.parseString(new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("textures");
            if (textures == null || !textures.has("SKIN")) {
                return null;
            }
            String url = textures.getAsJsonObject("SKIN").get("url").getAsString().replace("http://", "https://");
            return downloadBytes(url);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static byte[] downloadBytes(String url) {
        try {
            HttpResponse<byte[]> resp = HTTP.send(
                    HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            if (resp.statusCode() == 200 && resp.body() != null && resp.body().length > 0) {
                return resp.body();
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
