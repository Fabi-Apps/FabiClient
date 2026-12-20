package com.fabiclient.mod.cosmetics;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.ApiClient;
import com.fabiclient.mod.core.TextureCache;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

public final class SkinCapeResolver {
    private record CustomEntry(String skinUrl, String capeUrl, boolean slim) {}

    private final ApiClient api;
    private final TextureCache textures;
    private final Map<UUID, CustomEntry> overrides = new ConcurrentHashMap<>();
    private final Set<UUID> queried = ConcurrentHashMap.newKeySet();

    public SkinCapeResolver(ApiClient api, TextureCache textures) {
        this.api = api;
        this.textures = textures;
    }

    public void applyWornSkinResponse(Minecraft mc, JsonObject root) {
        if (mc == null || mc.getUser() == null || root == null) return;
        UUID selfId = mc.getUser().getProfileId();
        if (selfId == null) return;
        if (!root.has("skin") || !root.get("skin").isJsonObject()) return;

        JsonObject s = root.getAsJsonObject("skin");
        String skinUrl = s.has("skinUrl") && !s.get("skinUrl").isJsonNull() ? s.get("skinUrl").getAsString() : null;
        String capeUrl = s.has("capeUrl") && !s.get("capeUrl").isJsonNull() ? s.get("capeUrl").getAsString() : null;
        boolean slim = s.has("model") && "slim".equalsIgnoreCase(s.get("model").getAsString());
        if (skinUrl != null || capeUrl != null) {
            overrides.put(selfId, new CustomEntry(skinUrl, capeUrl, slim));
        }
    }

    public PlayerSkin resolvePlayerSkin(UUID uuid, String playerName, PlayerSkin vanillaSkin) {
        if (uuid == null) return vanillaSkin;
        var cfg = FabiClientMod.config();
        if (!cfg.skinsEnabled() && !cfg.capesEnabled()) return vanillaSkin;

        if (queried.add(uuid)) {
            requestProfileAsync(uuid, playerName);
        }

        CustomEntry entry = overrides.get(uuid);
        Identifier customSkinId = null;
        Identifier customCapeId = null;
        PlayerModelType model = vanillaSkin != null ? vanillaSkin.model() : PlayerModelType.WIDE;

        if (entry != null) {
            if (cfg.skinsEnabled() && entry.skinUrl != null && !entry.skinUrl.isBlank()) {
                customSkinId = textures.getOrRequest("skin:" + uuid, entry.skinUrl);
                model = entry.slim ? PlayerModelType.SLIM : PlayerModelType.WIDE;
            }
            if (cfg.capesEnabled() && entry.capeUrl != null && !entry.capeUrl.isBlank()) {
                customCapeId = textures.getOrRequest("cape:" + uuid, entry.capeUrl);
            }
        }

        if (cfg.capesEnabled() && customCapeId == null) {
            customCapeId = FabiClientMod.cosmetics().getEquippedCapeTexture(uuid);
        }

        if (customSkinId == null && customCapeId == null) {
            return vanillaSkin;
        }

        ClientAsset.Texture body = customSkinId != null
            ? new ClientAsset.ResourceTexture(customSkinId, customSkinId)
            : (vanillaSkin != null ? vanillaSkin.body() : null);
        ClientAsset.Texture cape = customCapeId != null
            ? new ClientAsset.ResourceTexture(customCapeId, customCapeId)
            : (vanillaSkin != null ? vanillaSkin.cape() : null);
        ClientAsset.Texture elytra = cape != null ? cape : (vanillaSkin != null ? vanillaSkin.elytra() : null);

        if (body == null) return vanillaSkin;
        return new PlayerSkin(body, cape, elytra, model, false);
    }

    public Identifier resolveLocalPreviewSkin(Minecraft mc) {
        if (mc == null || mc.getUser() == null) return null;
        UUID self = mc.getUser().getProfileId();
        CustomEntry e = self == null ? null : overrides.get(self);
        if (e != null && e.skinUrl != null) {
            Identifier id = textures.getOrRequest("skin:" + self, e.skinUrl);
            if (id != null) return id;
        }
        return null;
    }

    private void requestProfileAsync(UUID uuid, String playerName) {
        api.async(() -> {
            String key = "uuid:" + uuid.toString().replace("-", "");
            ApiClient.Reply r = api.get("/cosmetics/worn?key=" + key, false);
            if ((!r.ok() || r.body() == null) && playerName != null && !playerName.isBlank()) {
                r = api.get("/cosmetics/worn?key=offline:" + playerName.trim(), false);
            }
            if (r.ok() && r.body() != null) {
                try {
                    JsonObject root = JsonParser.parseString(r.body()).getAsJsonObject();
                    if (root.has("skin") && root.get("skin").isJsonObject()) {
                        JsonObject s = root.getAsJsonObject("skin");
                        String skinUrl = s.has("skinUrl") && !s.get("skinUrl").isJsonNull() ? s.get("skinUrl").getAsString() : null;
                        String capeUrl = s.has("capeUrl") && !s.get("capeUrl").isJsonNull() ? s.get("capeUrl").getAsString() : null;
                        boolean slim = s.has("model") && "slim".equalsIgnoreCase(s.get("model").getAsString());
                        if (skinUrl != null || capeUrl != null) {
                            overrides.put(uuid, new CustomEntry(skinUrl, capeUrl, slim));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        });
    }
}
