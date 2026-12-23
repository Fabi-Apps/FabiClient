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
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class CosmeticsService {
    private static final Gson GSON = new Gson();
    private static final long BATCH_REFRESH_MS = 12_000L;
    private static final long MODEL_RETRY_MS = 60_000L;
    private static final String BUNDLED_CATALOG_PATH = "/assets/fabiclient/cosmetics/catalog.json";

    private final ApiClient api;
    private final LauncherBridge bridge;
    private final TextureCache textures;

    private final Map<String, CosmeticItem> catalogById = new ConcurrentHashMap<>();
    private final List<CosmeticItem> orderedCatalog = Collections.synchronizedList(new ArrayList<>());
    private final Set<String> ownedIds = ConcurrentHashMap.newKeySet();
    private final Map<CosmeticSlot, CosmeticItem.Equipped> localWorn = Collections.synchronizedMap(new EnumMap<>(CosmeticSlot.class));
    private final Map<UUID, List<CosmeticItem.Equipped>> playerEquipped = new ConcurrentHashMap<>();
    private final Map<String, CosmeticModel> modelCache = new ConcurrentHashMap<>();
    private final Set<String> modelLoading = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> modelFailedAt = new ConcurrentHashMap<>();
    private final Map<String, String> assetAliasByModel = new ConcurrentHashMap<>();
    private final Map<String, String> lastTextureKeyById = new ConcurrentHashMap<>();
    private final AtomicInteger catalogVersion = new AtomicInteger(0);

    private volatile boolean catalogLoaded = false;
    private volatile boolean catalogLoading = false;
    private volatile long lastBatchQueryAt = 0L;
    private volatile String boundWornKey = "";

    public CosmeticsService(ApiClient api, LauncherBridge bridge, TextureCache textures) {
        this.api = api;
        this.bridge = bridge;
        this.textures = textures;
        mergeBundledCatalog();
        mergeLocalCatalog();
        loadWornFile();
        catalogLoaded = !catalogById.isEmpty();
    }

    // ------------------------------------------------------------------
    // Catálogo
    // ------------------------------------------------------------------

    private void mergeBundledCatalog() {
        try (InputStream in = CosmeticsService.class.getResourceAsStream(BUNDLED_CATALOG_PATH)) {
            if (in == null) return;
            parseCatalogJson(new String(in.readAllBytes(), StandardCharsets.UTF_8), true);
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo cargar el catálogo integrado de cosméticos", e);
        }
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
                Collections.emptyList(),
                local.type == null ? "" : local.type,
                Collections.emptyMap(),
                ""
            );
            catalogById.put(item.id, item);
            ownedIds.add(item.id);
            registerAssetAlias(item);
        }
        rebuildOrdered();
    }

    private void rebuildOrdered() {
        List<CosmeticItem> sorted = new ArrayList<>(catalogById.values());
        sorted.sort(Comparator
            .comparingInt((CosmeticItem it) -> it.slot.ordinal())
            .thenComparing((CosmeticItem it) -> !(it.local || ownedIds.contains(it.id)))
            .thenComparing(it -> it.name == null ? "" : it.name.toLowerCase(Locale.ROOT)));
        synchronized (orderedCatalog) {
            orderedCatalog.clear();
            orderedCatalog.addAll(sorted);
        }
        catalogVersion.incrementAndGet();
    }

    private void registerAssetAlias(CosmeticItem item) {
        if (item == null || item.modelId == null || item.modelId.isBlank()) return;
        String model = item.modelId.trim().toLowerCase(Locale.ROOT);
        assetAliasByModel.putIfAbsent(model, item.id.toLowerCase(Locale.ROOT));
        if (model.startsWith("geometry.")) {
            assetAliasByModel.putIfAbsent(model.substring("geometry.".length()), item.id.toLowerCase(Locale.ROOT));
        }
    }

    public int catalogVersion() {
        return catalogVersion.get();
    }

    public boolean isCatalogLoading() {
        return catalogLoading;
    }

    public void clearFailedTextures() {
        textures.clearFailed();
        modelFailedAt.clear();
    }

    public void refreshCatalogAsync() {
        catalogLoading = true;
        api.async(() -> {
            try {
                ApiClient.Reply ownedReply = api.get("/cosmetics/owned", true);
                if (ownedReply.ok() && ownedReply.body() != null) {
                    parseOwned(ownedReply.body());
                    rebuildOrdered();
                }
                ApiClient.Reply catReply = api.get("/cosmetics/catalog?lang=es", true);
                if (!catReply.ok() || catReply.body() == null || catReply.body().isBlank()) {
                    catReply = api.get("/cosmetics/catalog", true);
                }
                if (catReply.ok() && catReply.body() != null) {
                    parseCatalog(catReply.body());
                    catalogLoaded = true;
                }
                syncLocalPlayerFromApi();
            } finally {
                catalogLoading = false;
                catalogVersion.incrementAndGet();
            }
        });
    }

    public CosmeticItem catalogItem(String id) {
        return id == null ? null : catalogById.get(id);
    }

    /** Todos los cosméticos disponibles en el catálogo (integrados, locales y servidor), en orden estable. */
    public List<CosmeticItem> allCatalogItems() {
        synchronized (orderedCatalog) {
            return new ArrayList<>(orderedCatalog);
        }
    }

    /** Todos los cosméticos que el jugador posee (de la API + locales), en orden de catálogo. */
    public java.util.List<CosmeticItem> ownedItems() {
        java.util.List<CosmeticItem> out = new ArrayList<>();
        synchronized (orderedCatalog) {
            for (CosmeticItem it : orderedCatalog) {
                if (ownedIds.contains(it.id)) out.add(it);
            }
        }
        return out;
    }

    public int ownedCount() {
        int count = 0;
        synchronized (orderedCatalog) {
            for (CosmeticItem it : orderedCatalog) {
                if (it.local || ownedIds.contains(it.id)) count++;
            }
        }
        return count;
    }

    public boolean isOwned(String id) {
        return id != null && ownedIds.contains(id);
    }

    /** Copia instantánea de todo lo que lleva equipado localmente el jugador (para la vista previa 3D). */
    public List<CosmeticItem.Equipped> localEquipped() {
        synchronized (localWorn) {
            return new ArrayList<>(localWorn.values());
        }
    }

    /** Lo que lleva equipado en ese slot (local, lo mismo que se renderiza). */
    public CosmeticItem.Equipped equippedInSlot(CosmeticSlot slot) {
        synchronized (localWorn) {
            return localWorn.get(slot);
        }
    }

    /** [width, height] reales de una textura por su Identifier, o null si aún no se conoce. */
    public int[] textureSizeOf(Identifier id) {
        return textures.sizeOfId(id);
    }

    /**
     * Preview del catálogo para las tarjetas del armario.
     * Orden: previewUrl (si está lista) -> PNG empaquetado -> textureUrl -> textura embebida (.bbmodel) -> CDN.
     * Mientras la imagen remota se descarga, cae a la textura local o embebida para evitar tarjetas vacías.
     */
    public Identifier previewTexture(CosmeticItem item) {
        if (item == null) return null;
        Identifier remotePreview = null;
        if (!item.previewUrl.isBlank()) {
            remotePreview = textures.getOrRequest("cosmetic-preview:" + item.id, TextureCache.normalizeHost(item.previewUrl));
            if (remotePreview != null) return remotePreview;
        }
        for (String base : assetNamesFor(item, item.id)) {
            Identifier bundled = textures.bundled("textures/cosmetics/" + base + ".png");
            if (bundled != null) return bundled;
        }
        if (!item.textureUrl.isBlank()) {
            Identifier tex = textures.getOrRequest("cosmetic:" + item.id, TextureCache.normalizeHost(item.textureUrl));
            if (tex != null) return tex;
        }
        String embedded = embeddedTextureFor(item, item.id);
        if (embedded != null) {
            Identifier tex = textures.getOrRequest("cosmetic:embedded:" + item.id, embedded);
            if (tex != null) return tex;
        }
        if (item.previewUrl.isBlank() && item.textureUrl.isBlank() && !item.local) {
            String fallback = ApiClient.CDN_BASE + "/cosmetics/textures/" + item.id + ".png";
            return textures.getOrRequest("cosmetic:" + item.id, fallback);
        }
        return null;
    }

    /** Equipa (o actualiza) con una variante concreta: el armario la elige con clic derecho. */
    public void equipVariant(CosmeticItem item, String variant) {
        if (item == null) return;
        synchronized (localWorn) {
            localWorn.put(item.slot, new CosmeticItem.Equipped(item.id, item.slot, item.apiSlot,
                    variant == null ? "" : variant, "", ""));
        }
        saveWornFile();
        pushWornAsync();
    }

    /** Desequipa todo lo que lleva puesto. */
    public void unequipAll() {
        synchronized (localWorn) {
            localWorn.clear();
        }
        saveWornFile();
        pushWornAsync();
    }

    // ------------------------------------------------------------------
    // Vestuario local
    // ------------------------------------------------------------------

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
                Map<CosmeticSlot, CosmeticItem.Equipped> next = new EnumMap<>(CosmeticSlot.class);
                // Conservar los cosméticos locales (no existen en el servidor).
                synchronized (localWorn) {
                    for (Map.Entry<CosmeticSlot, CosmeticItem.Equipped> prev : localWorn.entrySet()) {
                        CosmeticItem it = catalogById.get(prev.getValue().id());
                        if (it != null && it.local) next.put(prev.getKey(), prev.getValue());
                    }
                }
                for (JsonElement el : root.getAsJsonArray("items")) {
                    if (!el.isJsonObject()) continue;
                    JsonObject o = el.getAsJsonObject();
                    String id = str(o, "id", "");
                    String slotStr = str(o, "slot", "");
                    if (id.isEmpty() || slotStr.isEmpty()) continue;
                    CosmeticSlot slot = CosmeticSlot.fromString(slotStr);
                    String apiSlot = str(o, "apiSlot", slotStr);
                    String variant = str(o, "variant", "");
                    String color = str(o, "color", "");
                    String side = str(o, "side", "");
                    next.put(slot, new CosmeticItem.Equipped(id, slot, apiSlot, variant, color, side));
                }
                synchronized (localWorn) {
                    localWorn.clear();
                    localWorn.putAll(next);
                }
                UUID selfId = mc.getUser().getProfileId();
                if (selfId != null) {
                    playerEquipped.put(selfId, new ArrayList<>(localWorn.values()));
                }
                catalogVersion.incrementAndGet();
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
                localWorn.put(item.slot, new CosmeticItem.Equipped(item.id, item.slot, item.apiSlot, "", "", ""));
            }
        }
        saveWornFile();
        pushWornAsync();
    }

    public void unequipSlot(CosmeticSlot slot) {
        synchronized (localWorn) {
            localWorn.remove(slot);
        }
        saveWornFile();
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
            // Los cosméticos locales no existen en el servidor: no se envían.
            CosmeticItem item = catalogById.get(eq.id());
            if (item != null && item.local) continue;
            Map<String, String> m = new LinkedHashMap<>();
            m.put("id", eq.id());
            m.put("slot", eq.apiSlot() == null || eq.apiSlot().isBlank() ? eq.slot().name() : eq.apiSlot());
            if (eq.variant() != null && !eq.variant().isEmpty()) m.put("variant", eq.variant());
            if (eq.color() != null && !eq.color().isEmpty()) m.put("color", eq.color());
            if (eq.side() != null && !eq.side().isEmpty()) m.put("side", eq.side());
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

    private Path wornFile() {
        Path dir = FabiClientMod.gameDir();
        return dir == null ? null : dir.resolve("config").resolve("fabiclient").resolve("worn.json");
    }

    private void loadWornFile() {
        Path file = wornFile();
        if (file == null || !Files.isRegularFile(file)) return;
        try {
            JsonElement el = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            JsonArray arr = null;
            if (el.isJsonArray()) arr = el.getAsJsonArray();
            else if (el.isJsonObject()) {
                JsonObject o = el.getAsJsonObject();
                if (o.has("items") && o.get("items").isJsonArray()) arr = o.getAsJsonArray("items");
            }
            if (arr == null) return;
            synchronized (localWorn) {
                localWorn.clear();
                for (JsonElement itemEl : arr) {
                    if (!itemEl.isJsonObject()) continue;
                    JsonObject o = itemEl.getAsJsonObject();
                    String id = str(o, "id", "");
                    String slotStr = str(o, "slot", "");
                    if (id.isEmpty() || slotStr.isEmpty()) continue;
                    CosmeticSlot slot = CosmeticSlot.fromString(slotStr);
                    String apiSlot = str(o, "apiSlot", "");
                    if (apiSlot.isBlank()) apiSlot = slotStr;
                    String variant = str(o, "variant", "");
                    String color = str(o, "color", "");
                    String side = str(o, "side", "");
                    localWorn.put(slot, new CosmeticItem.Equipped(id, slot, apiSlot, variant, color, side));
                }
            }
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo leer worn.json", e);
        }
    }

    private void saveWornFile() {
        Path file = wornFile();
        if (file == null) return;
        List<Map<String, String>> items = new ArrayList<>();
        synchronized (localWorn) {
            for (CosmeticItem.Equipped eq : localWorn.values()) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("id", eq.id());
                m.put("slot", eq.slot().name());
                if (eq.apiSlot() != null && !eq.apiSlot().isBlank()) m.put("apiSlot", eq.apiSlot());
                if (eq.variant() != null && !eq.variant().isEmpty()) m.put("variant", eq.variant());
                if (eq.color() != null && !eq.color().isEmpty()) m.put("color", eq.color());
                if (eq.side() != null && !eq.side().isEmpty()) m.put("side", eq.side());
                items.add(m);
            }
        }
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("items", items);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(doc), StandardCharsets.UTF_8);
        } catch (IOException e) {
            FabiClientMod.LOGGER.debug("No se pudo guardar worn.json", e);
        }
    }

    // ------------------------------------------------------------------
    // Jugadores
    // ------------------------------------------------------------------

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
                                String cid = str(o, "id", "");
                                String cslot = str(o, "slot", "");
                                if (cid.isEmpty() || cslot.isEmpty()) continue;
                                list.add(new CosmeticItem.Equipped(
                                    cid,
                                    CosmeticSlot.fromString(cslot),
                                    str(o, "apiSlot", cslot),
                                    str(o, "variant", ""),
                                    str(o, "color", ""),
                                    str(o, "side", "")
                                ));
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

    public List<CosmeticItem.Equipped> equippedFor(UUID uuid) {
        if (uuid == null) return Collections.emptyList();
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null && uuid.equals(mc.player.getUUID())) {
            synchronized (localWorn) {
                if (!localWorn.isEmpty()) {
                    return new ArrayList<>(localWorn.values());
                }
            }
        }
        return playerEquipped.getOrDefault(uuid, Collections.emptyList());
    }

    // ------------------------------------------------------------------
    // Modelos
    // ------------------------------------------------------------------

    public CosmeticModel getOrRequestModel(String modelId) {
        if (modelId == null || modelId.isBlank()) return null;
        String key = modelId.trim();
        CosmeticModel cached = modelCache.get(key);
        if (cached != null) return cached;
        Long failedAt = modelFailedAt.get(key);
        if (failedAt != null && System.currentTimeMillis() - failedAt < MODEL_RETRY_MS) return null;

        // 1. Modelo integrado en assets/fabiclient/cosmetics/ (.json Bedrock o .bbmodel)
        CosmeticModel bundled = loadBundledModel(key);
        if (bundled != null) {
            modelCache.put(key, bundled);
            modelFailedAt.remove(key);
            return bundled;
        }

        if (!modelLoading.add(key)) return null;

        // 2. API FabiClient (/v2/cosmetics/models/<id>)
        final String encoded = java.net.URLEncoder.encode(key, StandardCharsets.UTF_8);
        api.async(() -> {
            boolean ok = false;
            try {
                ApiClient.Reply r = api.get("/cosmetics/models/" + encoded, true);
                CosmeticModel parsed = r.ok() && r.body() != null ? CosmeticModel.parse(r.body()) : null;
                if (parsed == null && !key.toLowerCase(Locale.ROOT).startsWith("geometry.")) {
                    String altId = "geometry." + key;
                    ApiClient.Reply alt = api.get("/cosmetics/models/" + java.net.URLEncoder.encode(altId, StandardCharsets.UTF_8), true);
                    if (alt.ok() && alt.body() != null) {
                        parsed = CosmeticModel.parse(alt.body());
                    }
                }
                if (parsed != null) {
                    modelCache.put(key, parsed);
                    modelFailedAt.remove(key);
                    ok = true;
                }
            } finally {
                if (!ok) modelFailedAt.put(key, System.currentTimeMillis());
                modelLoading.remove(key);
            }
        });
        return null;
    }

    private CosmeticModel loadBundledModel(String modelId) {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        addAssetNames(names, modelId);
        for (String base : names) {
            for (String ext : new String[] { ".json", ".bbmodel", ".geo.json" }) {
                String path = "/assets/fabiclient/cosmetics/" + base + ext;
                try (InputStream in = CosmeticsService.class.getResourceAsStream(path)) {
                    if (in == null) continue;
                    CosmeticModel parsed = CosmeticModel.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    if (parsed != null) return parsed;
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private void addAssetNames(Set<String> out, String raw) {
        if (raw == null || raw.isBlank()) return;
        String full = raw.trim().toLowerCase(Locale.ROOT);
        String stripped = full.startsWith("geometry.") ? full.substring("geometry.".length()) : full;
        putAssetName(out, stripped);
        String alias = assetAliasByModel.get(full);
        if (alias == null) alias = assetAliasByModel.get("geometry." + stripped);
        if (alias == null) alias = assetAliasByModel.get(stripped);
        if (alias != null) putAssetName(out, alias);
        putAssetName(out, full);
    }

    private static void putAssetName(Set<String> out, String name) {
        if (name == null || name.isBlank()) return;
        String clean = name.trim().toLowerCase(Locale.ROOT);
        if (clean.startsWith("geometry.")) clean = clean.substring("geometry.".length());
        if (clean.isEmpty() || clean.contains("..") || clean.contains("/") || clean.contains("\\")) return;
        out.add(clean);
    }

    private List<String> assetNamesFor(CosmeticItem item, String fallbackId) {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        if (item != null) {
            addAssetNames(names, item.modelId);
            addAssetNames(names, item.id);
        }
        addAssetNames(names, fallbackId);
        return new ArrayList<>(names);
    }

    // ------------------------------------------------------------------
    // Texturas
    // ------------------------------------------------------------------

    public Identifier getCosmeticTexture(CosmeticItem.Equipped eq) {
        if (eq == null || eq.id() == null || eq.id().isBlank()) return null;
        String id = eq.id();
        CosmeticItem item = catalogById.get(id);

        // 1. Textura de variante
        String variantSource = item != null ? item.variantTexture(eq.variant()) : "";
        if (!variantSource.isBlank()) {
            String key = "cosmetic:" + id + ":v:" + eq.variant();
            Identifier variantTex = textures.getOrRequest(key, TextureCache.normalizeHost(variantSource));
            if (variantTex != null) {
                lastTextureKeyById.put(id, key);
                return variantTex;
            }
        }

        // 2. Textura empaquetada en el mod (sin red)
        for (String base : assetNamesFor(item, id)) {
            String key = "textures/cosmetics/" + base + ".png";
            Identifier bundled = textures.bundled(key);
            if (bundled != null) {
                lastTextureKeyById.put(id, key);
                return bundled;
            }
        }

        // 3. textureUrl del catálogo
        if (item != null && !item.textureUrl.isBlank()) {
            String key = "cosmetic:" + id;
            Identifier tex = textures.getOrRequest(key, TextureCache.normalizeHost(item.textureUrl));
            if (tex != null) {
                lastTextureKeyById.put(id, key);
                return tex;
            }
        }

        // 4. Textura embebida en el modelo (.bbmodel con data URI)
        String embedded = embeddedTextureFor(item, id);
        if (embedded != null) {
            String key = "cosmetic:embedded:" + id;
            Identifier tex = textures.getOrRequest(key, embedded);
            if (tex != null) {
                lastTextureKeyById.put(id, key);
                return tex;
            }
        }

        // 5. Fallback en el CDN propio
        String key = "cosmetic:" + id;
        String fallback = ApiClient.CDN_BASE + "/cosmetics/textures/" + id + ".png";
        Identifier fallbackTex = textures.getOrRequest(key, fallback);
        if (fallbackTex != null) {
            lastTextureKeyById.put(id, key);
        }
        return fallbackTex;
    }

    /** [width, height] reales de la textura de ese cosmético, o null si aún no se cargó. */
    public int[] textureSize(String id) {
        if (id == null) return null;
        return textures.sizeOf(lastTextureKeyById.get(id));
    }

    private String embeddedTextureFor(CosmeticItem item, String fallbackId) {
        String modelId = item != null && item.modelId != null && !item.modelId.isBlank() ? item.modelId : fallbackId;
        CosmeticModel model = modelCache.get(modelId);
        if (model == null && !fallbackId.equals(modelId)) model = modelCache.get(fallbackId);
        if (model == null) {
            model = loadBundledModel(modelId);
            if (model == null && !fallbackId.equals(modelId)) model = loadBundledModel(fallbackId);
            if (model != null) {
                modelCache.putIfAbsent(modelId, model);
            }
        }
        return model != null ? model.embeddedTexture : null;
    }

    public Identifier getEquippedCapeTexture(UUID uuid) {
        List<CosmeticItem.Equipped> list = equippedFor(uuid);
        for (CosmeticItem.Equipped eq : list) {
            if (eq.slot() == CosmeticSlot.CAPE) {
                return getCosmeticTexture(eq);
            }
        }
        return null;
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

    // ------------------------------------------------------------------
    // Parseo de catálogo / owned
    // ------------------------------------------------------------------

    private void parseOwned(String body) {
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            if (root.has("items") && root.get("items").isJsonArray()) {
                for (JsonElement el : root.getAsJsonArray("items")) {
                    if (el.isJsonPrimitive()) ownedIds.add(el.getAsString());
                    else if (el.isJsonObject()) {
                        String id = str(el.getAsJsonObject(), "id", "");
                        if (!id.isEmpty()) ownedIds.add(id);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void parseCatalog(String body) {
        try {
            parseCatalogJson(body, false);
        } catch (Exception e) {
            FabiClientMod.LOGGER.debug("No se pudo parsear catálogo de cosméticos", e);
        }
    }

    private void parseCatalogJson(String body, boolean bundled) {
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
            String rawSlot = str(o, "slot", str(o, "type", str(o, "category", "HAT")));
            CosmeticSlot slot = CosmeticSlot.fromString(rawSlot);
            String rarity = str(o, "rarity", "common");
            String tex = str(o, "texture", str(o, "textureUrl", ""));
            String modelId = str(o, "model", str(o, "modelId", id));
            String preview = str(o, "preview", str(o, "previewUrl", ""));
            boolean local = bundled || boolOf(o, "local", false);

            Set<String> variants = new LinkedHashSet<>();
            Map<String, String> variantTextures = new HashMap<>();
            JsonElement variantsEl = o.get("variants");
            if (variantsEl != null && variantsEl.isJsonArray()) {
                for (JsonElement ve : variantsEl.getAsJsonArray()) {
                    if (ve.isJsonPrimitive()) {
                        String code = ve.getAsString();
                        if (!code.isBlank()) variants.add(code);
                    } else if (ve.isJsonObject()) {
                        JsonObject vo = ve.getAsJsonObject();
                        String vname = str(vo, "name", "");
                        String vcode = str(vo, "code", vname);
                        String vtex = str(vo, "texture", str(vo, "textureUrl", ""));
                        if (!vcode.isBlank()) variants.add(vcode);
                        if (!vname.isBlank()) variants.add(vname);
                        if (!vtex.isBlank()) {
                            if (!vname.isBlank()) variantTextures.put(vname.trim().toLowerCase(Locale.ROOT), vtex);
                            if (!vcode.isBlank()) {
                                variantTextures.put(vcode.trim().toLowerCase(Locale.ROOT), vtex);
                                int tilde = vcode.lastIndexOf('~');
                                if (tilde >= 0 && tilde + 1 < vcode.length()) {
                                    variantTextures.putIfAbsent(vcode.substring(tilde + 1).trim().toLowerCase(Locale.ROOT), vtex);
                                }
                            }
                        }
                    }
                }
            }

            CosmeticItem item = new CosmeticItem(
                id, name, slot, rarity, tex, modelId, local,
                new ArrayList<>(variants), rawSlot, variantTextures, preview);
            catalogById.put(id, item);
            registerAssetAlias(item);
            if (local) ownedIds.add(id);
        }
        rebuildOrdered();
    }

    private static String str(JsonObject o, String key, String def) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : def;
    }

    private static boolean boolOf(JsonObject o, String key, boolean def) {
        if (o == null || !o.has(key) || !o.get(key).isJsonPrimitive()) return def;
        var prim = o.get(key).getAsJsonPrimitive();
        if (prim.isBoolean()) return prim.getAsBoolean();
        return def;
    }

    public static String resolveWornKey(Minecraft mc) {
        if (mc == null || mc.getUser() == null) return "";
        String token = mc.getUser().getAccessToken();
        boolean offline = token == null || token.isBlank() || "0".equals(token);
        if (!offline && mc.getUser().getProfileId() != null) {
            return "uuid:" + mc.getUser().getProfileId().toString().replace("-", "").toLowerCase(Locale.ROOT);
        }
        String name = mc.getUser().getName();
        if (name == null || name.isBlank()) return "";
        // Misma normalizacion que el launcher (src/lib/wornKey.ts): el guardarropa
        // se guarda bajo offline:<nick en minusculas y slug>, hay que leer esa clave.
        String slug = name.trim().toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_-]+", "-")
            .replaceAll("^-+|-+$", "");
        if (slug.length() > 80) slug = slug.substring(0, 80);
        return slug.isEmpty() ? "" : "offline:" + slug;
    }
}
