/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.io.UnsupportedEncodingException;
import java.util.Base64;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.skin.SkinModel;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinTexture;

public final class TexturesPayload {
    private TexturesPayload() {
    }

    public static SkinProfile fromYggdrasilProfile(String json, String source, UrlFilter filter) {
        JsonValue root = Json.parse(json);
        String decoded = TexturesPayload.texturesProperty(root);
        return decoded == null ? null : TexturesPayload.fromTexturesJson(decoded, source, filter);
    }

    public static SkinProfile fromTexturesJson(String json, String source, UrlFilter filter) {
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return null;
        }
        JsonValue textures = root.has("textures") && root.get("textures").isObject() ? root.get("textures") : root;
        SkinTexture skin = TexturesPayload.texture(textures, filter, "SKIN", "skin");
        SkinTexture cape = TexturesPayload.texture(textures, filter, "CAPE", "cape");
        SkinTexture elytra = TexturesPayload.texture(textures, filter, "ELYTRA", "elytra");
        SkinModel model = TexturesPayload.model(textures);
        if (model == null && skin != null) {
            model = SkinModel.CLASSIC;
        }
        if (skin == null && cape == null && elytra == null) {
            return null;
        }
        return new SkinProfile(skin, cape, elytra, model, source);
    }

    static String texturesProperty(JsonValue profile) {
        JsonValue properties = profile.get("properties");
        if (!properties.isArray()) {
            return null;
        }
        for (JsonValue property : properties.items()) {
            String value;
            if (!"textures".equals(property.get("name").asString(null)) || (value = property.get("value").asString(null)) == null) continue;
            try {
                return new String(Base64.getDecoder().decode(value), "UTF-8");
            }
            catch (UnsupportedEncodingException e) {
                return null;
            }
            catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }

    static SkinTexture texture(JsonValue textures, UrlFilter filter, String upper, String lower) {
        String[] keys;
        for (String key : keys = new String[]{upper, lower}) {
            String url;
            JsonValue entry = textures.get(key);
            String string = url = entry.isString() ? entry.asString(null) : entry.get("url").asString(null);
            if (url == null || url.trim().isEmpty() || !filter.accepts(url)) continue;
            return SkinTexture.remote(url);
        }
        return null;
    }

    static SkinModel model(JsonValue textures) {
        String[] keys;
        for (String key : keys = new String[]{"SKIN", "skin"}) {
            JsonValue skin = textures.get(key);
            if (!skin.isObject()) continue;
            String direct = skin.get("model").asString(null);
            if (direct != null) {
                return SkinModel.parse(direct, null);
            }
            String nested = skin.get("metadata").get("model").asString(null);
            if (nested == null) continue;
            return SkinModel.parse(nested, null);
        }
        String flat = textures.get("model").asString(null);
        return flat == null ? null : SkinModel.parse(flat, null);
    }

    public static interface UrlFilter {
        public boolean accepts(String var1);
    }
}

