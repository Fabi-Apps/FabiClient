package com.fabiclient.mod.cosmetics;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.ApiClient;
import com.fabiclient.mod.core.LauncherBridge;
import com.fabiclient.mod.core.TextureCache;
import com.fabiclient.mod.ui.ToastOverlay;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class CosmeticsService {
    private static final Gson GSON = new Gson();
    private static final long BATCH_REFRESH_MS = 12_000L;

    private final ApiClient api;
    private final LauncherBridge bridge;
    private final TextureCache textures;

    private final Map<String, CosmeticItem> catalogById = new ConcurrentHashMap<>();
    private final List<CosmeticItem> orderedCatalog = Collections.synchronizedList(new ArrayList<>());
    private final Set<String> ownedIds = ConcurrentHashMap.newKeySet();
    private final Map<CosmeticSlot, CosmeticItem.Equipped> localWorn = Collections.synchronizedMap(new EnumMap<>(CosmeticSlot.class));
    private final Map<UUID, List<CosmeticItem.Equipped>> playerEquipped = new ConcurrentHashMap<>();
    private final Map<String, BedrockCosmeticModel> modelCache = new ConcurrentHashMap<>();
    private final Set<String> modelLoading = ConcurrentHashMap.newKeySet();

    private volatile boolean catalogLoaded = false;
    private volatile long lastBatchQueryAt = 0L;
    private volatile String boundWornKey = "";

    public CosmeticsService(ApiClient api, LauncherBridge bridge, TextureCache textures) {
        this.api = api;
        this.bridge = bridge;
        this.textures = textures;
        mergeLocalCatalog();
    }

    private void mergeLocalCatalog() {
        for (LauncherBridge.LocalCosmeticItem local : bridge.localCosmetics()) {
            if (local == null || local.id == null || local.id.isBlank()) continue;
            CosmeticItem item = new CosmeticItem(
                local.id,
                local.name == null || local.name.isBlank() ? local.id : local.name,
                CosmeticSlot.fromString(local.type),
                local.rarity,
                local.texture,
                local.id,
                true,
                Collections.emptyList()
            );
            catalogById.put(item.id, item);
            ownedIds.add(item.id);
        }
        rebuildOrdered();
    }

    private void rebuildOrdered() {
        synchronized (orderedCatalog) {
            orderedCatalog.clear();
            orderedCatalog.addAll(catalogById.values());
        }
    }

    public void refreshCatalogAsync() {
        api.async(() -> {
            ApiClient.Reply ownedReply = api.get("/cosmetics/owned", true);
            if (ownedReply.ok() && ownedReply.body() != null) {
                parseOwned(ownedReply.body());
            }
            ApiClient.Reply catReply = api.get("/cosmetics/catalog", true);
            if (catReply.ok() && catReply.body() != null) {
                parseCatalog(catReply.body());
                catalogLoaded = true;
            }
            syncLocalPlayerFromApi();
        });
    }

    public void syncLocalPlayerFromApi() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getUser() == null) return;
        String key = resolveWornKey(mc);
        if (key.isEmpty()) return;
        boundWornKey = key;

        ApiClient.Reply r = api.get("/cosmetics/worn?key=" + java.net.URLEncoder.encode(key, StandardCharsets.UTF_8), false);
        if (!r.ok() || r.body() == null) return;
        try {
            JsonObject root = JsonParser.parseString(r.body()).getAsJsonObject();
            if (root.has("items") && root.get("items").isJsonArray()) {
                synchronized (localWorn) {
                    localWorn.clear();
                    for (JsonElement el : root.getAsJsonArray("items")) {
                        if (!el.isJsonObject()) continue;
                        JsonObject o = el.getAsJsonObject();
                        String id = o.has("id") ? o.get("id").getAsString() : "";
                        String slotStr = o.has("slot") ? o.get("slot").getAsString() : "";
                        if (id.isEmpty() || slotStr.isEmpty()) continue;
                        CosmeticSlot slot = CosmeticSlot.fromString(slotStr);
                        String variant = o.has("variant") ? o.get("variant").getAsString() : "";
                        String color = o.has("color") ? o.get("color").getAsString() : "";
                        String side = o.has("side") ? o.get("side").getAsString() : "";
                        localWorn.put(slot, new CosmeticItem.Equipped(id, slot, variant, color, side));
                    }
                }
                UUID selfId = mc.getUser().getProfileId();
                if (selfId != null) {
                    playerEquipped.put(selfId, new ArrayList<>(localWorn.values()));
                }
            }
            FabiClientMod.skinResolver().applyWornSkinResponse(mc, root);
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo parsear /cosmetics/worn", e);
        }
    }

    public void equip(CosmeticItem item) {
        if (item == null) return;
        synchronized (localWorn) {
            CosmeticItem.Equipped current = localWorn.get(item.slot);
            if (current != null && current.id().equals(item.id)) {
                localWorn.remove(item.slot);
            } else {
                localWorn.put(item.slot, new CosmeticItem.Equipped(item.id, item.slot, "", "", ""));
            }
        }
        pushWornAsync();
    }

    public void unequipSlot(CosmeticSlot slot) {
        synchronized (localWorn) {
            localWorn.remove(slot);
        }
        pushWornAsync();
    }

    private void pushWornAsync() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getUser() == null) return;
        String key = resolveWornKey(mc);
        if (key.isEmpty()) return;
        UUID selfId = mc.getUser().getProfileId();
        List<CosmeticItem.Equipped> snapshot;
        synchronized (localWorn) {
            snapshot = new ArrayList<>(localWorn.values());
        }
        if (selfId != null) {
            playerEquipped.put(selfId, snapshot);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("key", key);
        body.put("nick", mc.getUser().getName());
        List<Map<String, String>> itemsPayload = new ArrayList<>();
        for (CosmeticItem.Equipped eq : snapshot) {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("id", eq.id());
            m.put("slot", eq.slot().name());
            if (!eq.variant().isEmpty()) m.put("variant", eq.variant());
            if (!eq.color().isEmpty()) m.put("color", eq.color());
            if (!eq.side().isEmpty()) m.put("side", eq.side());
            itemsPayload.add(m);
        }
        body.put("items", itemsPayload);
        String json = GSON.toJson(body);

        api.async(() -> {
            ApiClient.Reply reply = api.postJson("/cosmetics/worn", json, false);
            if (!reply.ok()) {
                ToastOverlay.push("Cosméticos", "Guardado solo local (sin conexión)", 0xFFFF7A45);
            }
        });
    }

    public void tickPlayers(Minecraft mc) {
        if (!FabiClientMod.config().cosmeticsEnabled()) return;
        if (mc.level == null) return;
        long now = System.currentTimeMillis();
        if (now - lastBatchQueryAt < BATCH_REFRESH_MS) return;
        lastBatchQueryAt = now;

        List<String> uuids = new ArrayList<>();
        for (var p : mc.level.players()) {
            if (uuids.size() >= 64) break;
            uuids.add(p.getUUID().toString());
        }
        if (uuids.isEmpty()) return;

        Map<String, Object> payload = Map.of("players", uuids);
        String json = GSON.toJson(payload);
        api.async(() -> {
            ApiClient.Reply reply = api.postJson("/cosmetics/equipped", json, true);
            if (!reply.ok() || reply.body() == null) return;
            try {
                JsonObject root = JsonParser.parseString(reply.body()).getAsJsonObject();
                if (!root.has("players") || !root.get("players").isJsonObject()) return;
                JsonObject playersObj = root.getAsJsonObject("players");
                for (Map.Entry<String, JsonElement> e : playersObj.entrySet()) {
                    try {
                        UUID id = UUID.fromString(e.getKey());
                        List<CosmeticItem.Equipped> list = new ArrayList<>();
                        if (e.getValue().isJsonArray()) {
                            for (JsonElement ie : e.getValue().getAsJsonArray()) {
                                if (!ie.isJsonObject()) continue;
                                JsonObject o = ie.getAsJsonObject();
                                String cid = o.has("id") ? o.get("id").getAsString() : "";
                                String cslot = o.has("slot") ? o.get("slot").getAsString() : "";
                                if (cid.isEmpty() || cslot.isEmpty()) continue;
                                list.add(new CosmeticItem.Equipped(cid, CosmeticSlot.fromString(cslot),
                                    o.has("variant") ? o.get("variant").getAsString() : "",
                                    o.has("color") ? o.get("color").getAsString() : "",
                                    o.has("side") ? o.get("side").getAsString() : ""));
                            }
                        }
                        playerEquipped.put(id, list);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
        });
    }

    public BedrockCosmeticModel getOrRequestModel(String modelId) {
        if (modelId == null || modelId.isBlank()) return null;
        BedrockCosmeticModel cached = modelCache.get(modelId);
        if (cached != null) return cached;
        if (!modelLoading.add(modelId)) return null;

        // 1. Intentar recurso integrado en assets/fabiclient/cosmetics/
        String clean = modelId.toLowerCase(Locale.ROOT);
        for (String path : new String[] {
            "/assets/fabiclient/cosmetics/" + clean + ".json",
            "/assets/fabiclient/cosmetics/" + modelId + ".json",
            "/assets/fabiclient/cosmetics/" + clean + ".geo.json"
        }) {
            try (InputStream in = CosmeticsService.class.getResourceAsStream(path)) {
                if (in != null) {
                    BedrockCosmeticModel parsed = BedrockCosmeticModel.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    if (parsed != null) {
                        modelCache.put(modelId, parsed);
                        modelLoading.remove(modelId);
                        return parsed;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // 2. Consultar API FabiClient (/v2/cosmetics/models/<id>)
        api.async(() -> {
            try {
                ApiClient.Reply r = api.get("/cosmetics/models/" + modelId, true);
                if (r.ok() && r.body() != null) {
                    BedrockCosmeticModel parsed = BedrockCosmeticModel.parse(r.body());
                    if (parsed != null) {
                        modelCache.put(modelId, parsed);
                    }
                }
            } finally {
                modelLoading.remove(modelId);
            }
        });
        return null;
    }

    public Identifier getCosmeticTexture(CosmeticItem.Equipped eq) {
        CosmeticItem item = catalogById.get(eq.id());
        String source = item != null && !item.textureUrl.isBlank()
            ? item.textureUrl
            : ApiClient.CDN_BASE + "/cosmetics/textures/" + eq.id() + ".png";
        return textures.getOrRequest("cosmetic:" + eq.id(), source);
    }

    public Identifier getEquippedCapeTexture(UUID uuid) {
        List<CosmeticItem.Equipped> list = playerEquipped.get(uuid);
        if (list == null) return null;
        for (CosmeticItem.Equipped eq : list) {
            if (eq.slot() == CosmeticSlot.CAPE) {
                return getCosmeticTexture(eq);
            }
        }
        return null;
    }

    public List<CosmeticItem.Equipped> equippedFor(UUID uuid) {
        return playerEquipped.getOrDefault(uuid, Collections.emptyList());
    }

    public boolean isWorn(String itemId) {
        synchronized (localWorn) {
            for (CosmeticItem.Equipped eq : localWorn.values()) {
                if (eq.id().equals(itemId)) return true;
            }
            return false;
        }
    }

    public List<CosmeticItem> catalogBySlot(CosmeticSlot slot) {
        List<CosmeticItem> out = new ArrayList<>();
        synchronized (orderedCatalog) {
            for (CosmeticItem item : orderedCatalog) {
                if (item.slot == slot) out.add(item);
            }
        }
        return out;
    }

    public boolean isCatalogLoaded() { return catalogLoaded; }

    private void parseOwned(String body) {
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            if (root.has("items") && root.get("items").isJsonArray()) {
                for (JsonElement el : root.getAsJsonArray("items")) {
                    if (el.isJsonPrimitive()) ownedIds.add(el.getAsString());
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void parseCatalog(String body) {
        try {
            JsonElement el = JsonParser.parseString(body);
            JsonArray arr = null;
            if (el.isJsonArray()) arr = el.getAsJsonArray();
            else if (el.isJsonObject()) {
                JsonObject obj = el.getAsJsonObject();
                if (obj.has("items") && obj.get("items").isJsonArray()) arr = obj.getAsJsonArray("items");
                else if (obj.has("cosmetics") && obj.get("cosmetics").isJsonArray()) arr = obj.getAsJsonArray("cosmetics");
            }
            if (arr == null) return;

            for (JsonElement itemEl : arr) {
                if (!itemEl.isJsonObject()) continue;
                JsonObject o = itemEl.getAsJsonObject();
                String id = str(o, "id", "");
                if (id.isEmpty()) continue;
                String name = str(o, "name", id);
                CosmeticSlot slot = CosmeticSlot.fromString(str(o, "slot", str(o, "type", str(o, "category", "HAT"))));
                String rarity = str(o, "rarity", "common");
                String tex = str(o, "texture", str(o, "textureUrl", ""));
                String modelId = str(o, "model", str(o, "modelId", id));
                CosmeticItem item = new CosmeticItem(id, name, slot, rarity, tex, modelId, false, Collections.emptyList());
                catalogById.put(id, item);
            }
            rebuildOrdered();
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo parsear catálogo de cosméticos", e);
        }
    }

    private static String str(JsonObject o, String key, String def) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : def;
    }

    public static String resolveWornKey(Minecraft mc) {
        if (mc == null || mc.getUser() == null) return "";
        String token = mc.getUser().getAccessToken();
        boolean offline = token == null || token.isBlank() || "0".equals(token);
        if (!offline && mc.getUser().getProfileId() != null) {
            return "uuid:" + mc.getUser().getProfileId().toString().replace("-", "").toLowerCase(Locale.ROOT);
        }
        String name = mc.getUser().getName();
        return name == null || name.isBlank() ? "" : "offline:" + name.trim();
    }
}
