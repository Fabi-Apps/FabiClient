package com.fabianclient.mod.cosmetics;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fabianclient.mod.FabianClient;
import com.fabianclient.mod.bridge.LauncherBridge;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Catálogo de cosméticos.
 *
 * Fuente principal: `<gamedir>/fabianclient/cosmetics.json`, escrito por el launcher FabiClient.
 * Refresco opcional por HTTP desde api_base si el bridge lo declara y settings.httpCatalog=true.
 * Formato: {"version":1,"items":[{"id":"..","name":"..","type":"CAPE|HAT|BACK","rarity":"..","texture":".."}]}
 */
public final class CosmeticCatalog {
    private static final String CATALOG_FILE = "cosmetics.json";

    private final Path catalogFile;
    private final LauncherBridge bridge;
    private final boolean development;
    private final List<CosmeticItem> items = new ArrayList<>();
    private final Map<String, CosmeticItem> byId = new LinkedHashMap<>();
    private long lastStamp;

    private CosmeticCatalog(Path dataDir, LauncherBridge bridge, boolean development) {
        this.catalogFile = dataDir.resolve(CATALOG_FILE);
        this.bridge = bridge;
        this.development = development;
    }

    public static CosmeticCatalog load(Path dataDir, LauncherBridge bridge, boolean development) {
        CosmeticCatalog catalog = new CosmeticCatalog(dataDir, bridge, development);
        catalog.reload();
        return catalog;
    }

    public synchronized List<CosmeticItem> all() {
        return Collections.unmodifiableList(items);
    }

    public synchronized CosmeticItem byId(String id) {
        return id == null ? null : byId.get(id);
    }

    public synchronized int size() {
        return items.size();
    }

    /** Recarga si el launcher reescribió el archivo desde la última lectura. */
    public synchronized void refreshIfChanged() {
        long stamp = stampOf(catalogFile);
        if (stamp != lastStamp) {
            reload();
        }
    }

    private static long stampOf(Path file) {
        try {
            return Files.getLastModifiedTime(file).toMillis();
        } catch (IOException e) {
            return 0L;
        }
    }

    public synchronized void reload() {
        lastStamp = stampOf(catalogFile);
        List<CosmeticItem> loaded = readFromFile(catalogFile);
        if (loaded.isEmpty()
                && FabianClient.settings() != null
                && FabianClient.settings().httpCatalog
                && bridge.connected()
                && bridge.apiBase() != null) {
            List<CosmeticItem> http = readFromHttp();
            if (!http.isEmpty()) {
                loaded = http;
            }
        }
        if (loaded.isEmpty() && development) {
            loaded = demoItems();
        }
        items.clear();
        byId.clear();
        for (CosmeticItem item : loaded) {
            if (item.id() == null || item.id().isBlank()) {
                continue;
            }
            items.add(item);
            byId.put(item.id(), item);
        }
    }

    private List<CosmeticItem> readFromFile(Path file) {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return parse(reader);
        } catch (IOException | RuntimeException e) {
            com.fabianclient.mod.ClientPlatform.LOGGER.warn("FabiClient: catalogo ilegible ({}): {}", file, e.toString());
            return List.of();
        }
    }

    private List<CosmeticItem> readFromHttp() {
        HttpURLConnection connection = null;
        try {
            String base = bridge.apiBase().replaceAll("/+$", "");
            connection = (HttpURLConnection) URI.create(base + "/v2/catalog/items").toURL().openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(6000);
            if (bridge.token() != null) {
                connection.setRequestProperty("Authorization", "Bearer " + bridge.token());
            }
            try (InputStream in = connection.getInputStream();
                 Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return parse(reader);
            }
        } catch (IOException | RuntimeException e) {
            return List.of();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<CosmeticItem> parse(Reader reader) {
        List<CosmeticItem> loaded = new ArrayList<>();
        JsonElement root = JsonParser.parseReader(reader);
        if (!root.isJsonObject()) {
            return loaded;
        }
        JsonArray array = root.getAsJsonObject().getAsJsonArray("items");
        if (array == null) {
            return loaded;
        }
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject object = element.getAsJsonObject();
            String id = stringOf(object, "id");
            if (id == null) {
                continue;
            }
            loaded.add(new CosmeticItem(
                    id,
                    stringOf(object, "name"),
                    CosmeticItem.Slot.of(stringOf(object, "type")),
                    stringOf(object, "rarity"),
                    stringOf(object, "texture")));
        }
        return loaded;
    }

    private static String stringOf(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    /** Ítems de demostración solo en entorno de desarrollo de Fabric. */
    private static List<CosmeticItem> demoItems() {
        List<CosmeticItem> demo = new ArrayList<>();
        demo.add(new CosmeticItem("demo_cape", "Capa de demostracion", CosmeticItem.Slot.CAPE, "epic",
                "demo/cape.png"));
        demo.add(new CosmeticItem("demo_hat", "Sombrero de demostracion", CosmeticItem.Slot.HAT, "rare",
                "demo/hat.png"));
        demo.add(new CosmeticItem("demo_back", "Mochila de demostracion", CosmeticItem.Slot.BACK, "legendary",
                "demo/back.png"));
        return demo;
    }
}
