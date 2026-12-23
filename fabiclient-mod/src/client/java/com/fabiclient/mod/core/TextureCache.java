package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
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
    /** Tamaño real en píxeles de cada textura cargada (clave = la misma de getOrRequest). */
    private final java.util.Map<String, int[]> sizes = new ConcurrentHashMap<>();
    private final java.util.Map<Identifier, int[]> sizesById = new ConcurrentHashMap<>();

    /** [width, height] de la textura registrada con esa clave, o null si aún no llegó. */
    public int[] sizeOf(String key) {
        return key == null ? null : sizes.get(key);
    }

    /** [width, height] de la textura registrada con ese Identifier, o null si aún no se conoce. */
    public int[] sizeOfId(Identifier id) {
        return id == null ? null : sizesById.get(id);
    }

    /** Limpia los fallos en memoria para permitir reintentar descargas al recargar el armario. */
    public void clearFailed() {
        failedUntil.clear();
        bundledMissing.clear();
    }

    /** Dimensiones de un PNG leyendo solo la cabecera IHDR. */
    public static int[] pngSize(byte[] png) {
        if (png == null || png.length < 24 || png[0] != (byte) 0x89 || png[1] != 'P') return null;
        return new int[] {
            (png[16] & 0xFF) << 24 | (png[17] & 0xFF) << 16 | (png[18] & 0xFF) << 8 | (png[19] & 0xFF),
            (png[20] & 0xFF) << 24 | (png[21] & 0xFF) << 16 | (png[22] & 0xFF) << 8 | (png[23] & 0xFF),
        };
    }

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
        try (InputStream in = loader.getResourceAsStream(full)) {
            if (in != null) {
                int[] dims = pngSize(in.readAllBytes());
                if (dims != null) {
                    sizes.put(clean, dims);
                    sizesById.put(id, dims);
                }
            }
        } catch (Exception ignored) {
        }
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
                NativeImage img = null;
                boolean transferred = false;
                try {
                    img = NativeImage.read(new ByteArrayInputStream(png));
                    if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
                        failedUntil.put(key, System.currentTimeMillis());
                        return;
                    }
                    int[] dims = new int[] { img.getWidth(), img.getHeight() };
                    String safePath = "dynamic/" + Integer.toHexString(key.hashCode()) + "_" + Math.abs(resolvedSource.hashCode());
                    Identifier id = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, safePath);
                    DynamicTexture tex = new DynamicTexture(() -> "fabiclient:" + key, img);
                    transferred = true; // DynamicTexture asume la propiedad del NativeImage
                    mc.getTextureManager().register(id, tex);
                    sizes.put(key, dims);
                    sizesById.put(id, dims);
                    ready.put(key, id);
                    failedUntil.remove(key);
                } catch (Exception e) {
                    if (img != null && !transferred) {
                        try {
                            img.close();
                        } catch (Exception ignored) {
                        }
                    }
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
                return Base64.getDecoder().decode(source.substring("data:image/png;base64,".length()).trim());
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
