package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class TextureCache {
    private final ApiClient api;
    private final LauncherBridge bridge;
    private final Map<String, Identifier> ready = new ConcurrentHashMap<>();
    private final Set<String> loading = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> failedUntil = new ConcurrentHashMap<>();
    private final Map<String, Identifier> bundledReady = new ConcurrentHashMap<>();
    private final Set<String> bundledMissing = ConcurrentHashMap.newKeySet();

    private static final long FAIL_RETRY_MS = 60_000L;

    public TextureCache(ApiClient api, LauncherBridge bridge) {
        this.api = api;
        this.bridge = bridge;
    }

    /**
     * Normaliza hosts antiguos del CDN de Millida hacia el mirror propio de Fabi.
     */
    public static String normalizeHost(String url) {
        if (url == null || url.isBlank()) return url;
        String trimmed = url.trim();
        if (trimmed.regionMatches(true, 0, "http://", 0, 7) || trimmed.regionMatches(true, 0, "https://", 0, 8)) {
            return trimmed.replaceFirst("(?i)^(https?://)cdn\\.millida\\.(?:net|trade)(?=[/:]|$)", "$1cdn.fabiapps.us.ci");
        }
        return trimmed;
    }

    /**
     * Devuelve el {@link Identifier} de un recurso empaquetado en el mod (p. ej.
     * {@code "textures/cosmetics/crown.png"}) sin pasar por HTTP ni crear texturas dinámicas.
     * Devuelve {@code null} si el recurso no existe en el classpath.
     */
    public Identifier bundled(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) return null;
        String clean = resourcePath.replace('\\', '/').replaceAll("^/+", "");
        if (clean.contains("..")) return null;
        Identifier known = bundledReady.get(clean);
        if (known != null) return known;
        if (bundledMissing.contains(clean)) return null;
        String full = "assets/" + FabiClientMod.MOD_ID + "/" + clean;
        ClassLoader loader = TextureCache.class.getClassLoader();
        if (loader == null || loader.getResource(full) == null) {
            bundledMissing.add(clean);
            return null;
        }
        Identifier id = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, clean);
        bundledReady.put(clean, id);
        return id;
    }

    public Identifier getOrRequest(String key, String source) {
        if (key == null || source == null || source.isBlank()) return null;
        Identifier existing = ready.get(key);
        if (existing != null) return existing;
        Long failedAt = failedUntil.get(key);
        if (failedAt != null && System.currentTimeMillis() - failedAt < FAIL_RETRY_MS) return null;
        if (!loading.add(key)) return null;

        final String resolvedSource = normalizeHost(source);
        api.async(() -> {
            byte[] png = loadBytes(resolvedSource);
            if (png == null || png.length < 8) {
                failedUntil.put(key, System.currentTimeMillis());
                loading.remove(key);
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                failedUntil.put(key, System.currentTimeMillis());
                loading.remove(key);
                return;
            }
            mc.execute(() -> {
                try (NativeImage img = NativeImage.read(new ByteArrayInputStream(png))) {
                    String safePath = "dynamic/" + Integer.toHexString(key.hashCode()) + "_" + Math.abs(resolvedSource.hashCode());
                    Identifier id = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, safePath);
                    DynamicTexture tex = new DynamicTexture(() -> "fabiclient:" + key, img);
                    mc.getTextureManager().register(id, tex);
                    ready.put(key, id);
                    failedUntil.remove(key);
                } catch (Exception e) {
                    failedUntil.put(key, System.currentTimeMillis());
                    FabiClientMod.LOGGER.debug("Textura inválida para {}", key, e);
                } finally {
                    loading.remove(key);
                }
            });
        });
        return null;
    }

    private byte[] loadBytes(String source) {
        if (source.startsWith("data:image/png;base64,")) {
            try {
                return Base64.getDecoder().decode(source.substring("data:image/png;base64,".length()));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        if (source.startsWith("http://") || source.startsWith("https://")) {
            return api.fetchBytesCached(source, 30 * 60_000L);
        }
        String clean = source.replace('\\', '/').replaceAll("^/+", "");
        if (!clean.contains("..")) {
            Path local = bridge.localCosmeticsDir().resolve(clean);
            if (Files.isRegularFile(local)) {
                try {
                    return Files.readAllBytes(local);
                } catch (Exception ignored) {
                }
            }
        }
        if (source.startsWith("/")) {
            return api.fetchBytesCached(ApiClient.CDN_BASE + source, 30 * 60_000L);
        }
        // URLs relativas tipo "cosmetics/textures/ID/x.png" → CDN propio.
        if (clean.toLowerCase(Locale.ROOT).startsWith("cosmetics/")) {
            return api.fetchBytesCached(ApiClient.CDN_BASE + "/" + clean, 30 * 60_000L);
        }
        return null;
    }
}
