package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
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

    public TextureCache(ApiClient api, LauncherBridge bridge) {
        this.api = api;
        this.bridge = bridge;
    }

    public Identifier getOrRequest(String key, String source) {
        if (key == null || source == null || source.isBlank()) return null;
        Identifier existing = ready.get(key);
        if (existing != null) return existing;
        if (!loading.add(key)) return null;

        api.async(() -> {
            byte[] png = loadBytes(source);
            if (png == null || png.length < 8) {
                loading.remove(key);
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                loading.remove(key);
                return;
            }
            mc.execute(() -> {
                try (NativeImage img = NativeImage.read(new ByteArrayInputStream(png))) {
                    String safePath = "dynamic/" + Integer.toHexString(key.hashCode()) + "_" + Math.abs(source.hashCode());
                    Identifier id = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, safePath);
                    DynamicTexture tex = new DynamicTexture(() -> "fabiclient:" + key, img);
                    mc.getTextureManager().register(id, tex);
                    ready.put(key, id);
                } catch (Exception e) {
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
        return null;
    }
}
