/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ItemLayers {
    public static final int MAX_LAYERS = 5;
    static final int MAX_PARENTS = 8;
    static final String PLAIN_MODEL = "minecraft:model";
    public final List<String> textures;
    public final List<Boolean> tinted;

    ItemLayers(List<String> textures, List<Boolean> tinted) {
        this.textures = textures;
        this.tinted = tinted;
    }

    public static ItemLayers resolve(String itemId, Reader reader) {
        String[] id = ItemLayers.split(itemId);
        if (id == null || reader == null) {
            return null;
        }
        String model = "item/" + id[1];
        String modelNamespace = id[0];
        int tints = 0;
        JsonValue definition = ItemLayers.json(reader.read(id[0], "items/" + id[1] + ".json"));
        if (definition != null) {
            JsonValue root = definition.get("model");
            if (!PLAIN_MODEL.equals(ItemLayers.namespaced(root.get("type").asString("")))) {
                return null;
            }
            String[] ref = ItemLayers.split(root.get("model").asString(""));
            if (ref == null) {
                return null;
            }
            modelNamespace = ref[0];
            model = ref[1];
            tints = root.get("tints").isArray() ? root.get("tints").size() : 0;
        }
        String[] layers = new String[5];
        String[] at = new String[]{modelNamespace, model};
        for (int depth = 0; depth < 8 && at != null; ++depth) {
            JsonValue body = ItemLayers.json(reader.read(at[0], "models/" + at[1] + ".json"));
            if (body == null) {
                if (depth != 0) break;
                return null;
            }
            JsonValue textures = body.get("textures");
            for (int i = 0; i < 5; ++i) {
                if (layers[i] != null || !textures.get("layer" + i).isString()) continue;
                layers[i] = textures.get("layer" + i).asString(null);
            }
            at = body.get("parent").isString() ? ItemLayers.split(body.get("parent").asString("")) : null;
        }
        ArrayList<String> found = new ArrayList<String>();
        ArrayList<Boolean> tinted = new ArrayList<Boolean>();
        for (int i = 0; i < 5 && layers[i] != null; ++i) {
            if (layers[i].startsWith("#")) {
                return null;
            }
            found.add(ItemLayers.namespaced(layers[i]));
            tinted.add(i < tints);
        }
        return found.isEmpty() ? null : new ItemLayers(found, tinted);
    }

    public static String texturePath(String texture) {
        String[] id = ItemLayers.split(texture);
        return id == null ? null : "textures/" + id[1] + ".png";
    }

    public static String textureNamespace(String texture) {
        String[] id = ItemLayers.split(texture);
        return id == null ? null : id[0];
    }

    static String namespaced(String id) {
        return id.indexOf(58) < 0 ? "minecraft:" + id : id;
    }

    static String[] split(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String full = ItemLayers.namespaced(id);
        int colon = full.indexOf(58);
        String namespace = full.substring(0, colon);
        String path = full.substring(colon + 1);
        if (!namespace.matches("[a-z0-9_.-]+") || !path.matches("[a-z0-9_./-]+") || path.contains("..")) {
            return null;
        }
        return new String[]{namespace, path};
    }

    private static JsonValue json(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            JsonValue value = Json.parse(new String(bytes, StandardCharsets.UTF_8));
            return value != null && value.isObject() ? value : null;
        }
        catch (RuntimeException unreadable) {
            return null;
        }
    }

    public static interface Reader {
        public byte[] read(String var1, String var2);
    }
}

