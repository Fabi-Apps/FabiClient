/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import net.millida.core.hud.HudRegistry;
import net.millida.core.hud.HudSettings;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.voice.VoiceSettings;

public final class MillidaSettings {
    public static final String DEFAULT_API_ROOT = "https://api.fabiapps.us.ci/v2";
    public static final int EMOTE_WHEEL_SIZE = 8;
    public static final List<String> DEFAULT_SOURCE_ORDER = Collections.unmodifiableList(Arrays.asList("millida", "local", "ely", "mojang"));
    public static final List<String> DEFAULT_TEXTURE_HOSTS = Collections.unmodifiableList(Arrays.asList("fabiapps.us.ci", "ely.by", "textures.minecraft.net", "sessionserver.mojang.com", "api.mojang.com"));
    private String apiRoot = DEFAULT_API_ROOT;
    private List<String> sourceOrder = new ArrayList<String>(DEFAULT_SOURCE_ORDER);
    private Set<String> textureHosts = new LinkedHashSet<String>(DEFAULT_TEXTURE_HOSTS);
    private boolean skinsEnabled = true;
    private boolean capesEnabled = true;
    private boolean cosmeticsEnabled = true;
    private boolean ownCosmeticsVisible = true;
    private boolean animationsEnabled = true;
    private boolean hideCosmeticsInCombat = true;
    private boolean combatArmorInfo = true;
    private boolean armorInfoAlways;
    private boolean allowNameLookup;
    private boolean demoCosmetics;
    private boolean telemetryEnabled = true;
    private int skinCacheMinutes = 30;
    private int cosmeticCacheMinutes = 5;
    private String token = "";
    private List<String> emoteWheel = new ArrayList<String>();
    private String adoptedEmote = "";
    private VoiceSettings voice = new VoiceSettings();
    private HudSettings hud;

    public synchronized HudSettings hud() {
        if (this.hud == null) {
            this.hud = new HudSettings(HudRegistry.builtIn());
        }
        return this.hud;
    }

    public VoiceSettings voice() {
        return this.voice;
    }

    public String apiRoot() {
        return this.apiRoot;
    }

    public MillidaSettings apiRoot(String value) {
        if (value != null && !value.trim().isEmpty()) {
            this.apiRoot = value.trim();
        }
        return this;
    }

    public List<String> emoteWheel() {
        return Collections.unmodifiableList(this.emoteWheel);
    }

    public MillidaSettings emoteWheel(List<String> value) {
        List<String> list = this.emoteWheel = value == null ? new ArrayList<String>() : new ArrayList<String>(value);
        while (this.emoteWheel.size() > 8) {
            this.emoteWheel.remove(this.emoteWheel.size() - 1);
        }
        return this;
    }

    public String adoptedEmote() {
        return this.adoptedEmote;
    }

    public MillidaSettings adoptedEmote(String value) {
        this.adoptedEmote = value == null ? "" : value;
        return this;
    }

    public List<String> sourceOrder() {
        return Collections.unmodifiableList(new ArrayList<String>(this.sourceOrder));
    }

    public MillidaSettings sourceOrder(List<String> value) {
        if (value != null && !value.isEmpty()) {
            this.sourceOrder = new ArrayList<String>(value);
        }
        return this;
    }

    public Set<String> textureHosts() {
        return Collections.unmodifiableSet(new LinkedHashSet<String>(this.textureHosts));
    }

    public MillidaSettings addTextureHost(String host) {
        if (host != null && !host.trim().isEmpty()) {
            this.textureHosts.add(host.trim().toLowerCase(Locale.ROOT));
        }
        return this;
    }

    public boolean skinsEnabled() {
        return this.skinsEnabled;
    }

    public MillidaSettings skinsEnabled(boolean value) {
        this.skinsEnabled = value;
        return this;
    }

    public boolean capesEnabled() {
        return this.capesEnabled;
    }

    public MillidaSettings capesEnabled(boolean value) {
        this.capesEnabled = value;
        return this;
    }

    public boolean cosmeticsEnabled() {
        return this.cosmeticsEnabled;
    }

    public MillidaSettings cosmeticsEnabled(boolean value) {
        this.cosmeticsEnabled = value;
        return this;
    }

    public boolean ownCosmeticsVisible() {
        return this.ownCosmeticsVisible;
    }

    public MillidaSettings ownCosmeticsVisible(boolean value) {
        this.ownCosmeticsVisible = value;
        return this;
    }

    public boolean animationsEnabled() {
        return this.animationsEnabled;
    }

    public MillidaSettings animationsEnabled(boolean value) {
        this.animationsEnabled = value;
        return this;
    }

    public boolean hideCosmeticsInCombat() {
        return this.hideCosmeticsInCombat;
    }

    public MillidaSettings hideCosmeticsInCombat(boolean value) {
        this.hideCosmeticsInCombat = value;
        return this;
    }

    public boolean combatArmorInfo() {
        return this.combatArmorInfo;
    }

    public MillidaSettings combatArmorInfo(boolean value) {
        this.combatArmorInfo = value;
        return this;
    }

    public boolean armorInfoAlways() {
        return this.armorInfoAlways;
    }

    public MillidaSettings armorInfoAlways(boolean value) {
        this.armorInfoAlways = value;
        return this;
    }

    public boolean allowNameLookup() {
        return this.allowNameLookup;
    }

    public MillidaSettings allowNameLookup(boolean value) {
        this.allowNameLookup = value;
        return this;
    }

    public boolean demoCosmetics() {
        return this.demoCosmetics;
    }

    public MillidaSettings demoCosmetics(boolean value) {
        this.demoCosmetics = value;
        return this;
    }

    public boolean telemetryEnabled() {
        return this.telemetryEnabled;
    }

    public MillidaSettings telemetryEnabled(boolean value) {
        this.telemetryEnabled = value;
        return this;
    }

    public int skinCacheMinutes() {
        return this.skinCacheMinutes;
    }

    public MillidaSettings skinCacheMinutes(int value) {
        this.skinCacheMinutes = Math.max(1, Math.min(720, value));
        return this;
    }

    public int cosmeticCacheMinutes() {
        return this.cosmeticCacheMinutes;
    }

    public MillidaSettings cosmeticCacheMinutes(int value) {
        this.cosmeticCacheMinutes = Math.max(1, Math.min(180, value));
        return this;
    }

    public String token() {
        return this.token;
    }

    public boolean hasToken() {
        return this.token != null && !this.token.isEmpty();
    }

    public MillidaSettings token(String value) {
        this.token = value == null ? "" : value.trim();
        return this;
    }

    public MillidaSettings tokenFromEnvironment() {
        String[] props = new String[]{"fabiclient.token", "fabianclient.token", "millida.token"};
        for (String name : props) {
            String value = System.getProperty(name);
            if (value != null && !value.trim().isEmpty()) {
                return this.token(value);
            }
        }
        String[] envs = new String[]{"FABICLIENT_TOKEN", "FABIANCLIENT_TOKEN", "MILLIDA_TOKEN"};
        for (String name : envs) {
            String value = System.getenv(name);
            if (value != null && !value.trim().isEmpty()) {
                return this.token(value);
            }
        }
        return this;
    }

    public MillidaSettings applyBridgeProperties(Path gameDir) {
        if (gameDir == null) {
            return this;
        }
        Path[] candidates = new Path[]{
            gameDir.resolve("fabianclient").resolve("fabianclient-bridge.properties"),
            gameDir.resolve("fabiclient").resolve("fabiclient-bridge.properties")
        };
        for (Path file : candidates) {
            if (!Files.isRegularFile(file, new LinkOption[0])) {
                continue;
            }
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            }
            catch (IOException ignored) {
                continue;
            }
            String candidate = props.getProperty("api_base");
            if (candidate == null) {
                continue;
            }
            String trimmed = candidate.trim();
            if (trimmed.isEmpty() || trimmed.toLowerCase(Locale.ROOT).contains("millida")) {
                continue;
            }
            try {
                URI uri = URI.create(trimmed);
                String scheme = uri.getScheme();
                String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
                if ("https".equalsIgnoreCase(scheme) && (host.equals("fabiapps.us.ci") || host.endsWith(".fabiapps.us.ci"))) {
                    this.apiRoot(trimmed);
                    return this;
                }
            }
            catch (IllegalArgumentException ignored) {
            }
        }
        return this;
    }

    public String toJson() {
        StringBuilder out = new StringBuilder("{");
        out.append("\"apiRoot\":\"").append(Json.escape(this.apiRoot)).append("\",");
        out.append("\"sourceOrder\":[");
        for (int i = 0; i < this.sourceOrder.size(); ++i) {
            if (i > 0) {
                out.append(',');
            }
            out.append('\"').append(Json.escape(this.sourceOrder.get(i))).append('\"');
        }
        out.append("],\"textureHosts\":[");
        boolean first = true;
        for (String host : this.textureHosts) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape(host)).append('\"');
        }
        out.append("],");
        out.append("\"emoteWheel\":[");
        for (int i = 0; i < this.emoteWheel.size(); ++i) {
            if (i > 0) {
                out.append(',');
            }
            out.append('\"').append(Json.escape(this.emoteWheel.get(i))).append('\"');
        }
        out.append("],");
        out.append("\"adoptedEmote\":\"").append(Json.escape(this.adoptedEmote)).append("\",");
        out.append("\"skinsEnabled\":").append(this.skinsEnabled).append(',');
        out.append("\"capesEnabled\":").append(this.capesEnabled).append(',');
        out.append("\"cosmeticsEnabled\":").append(this.cosmeticsEnabled).append(',');
        out.append("\"ownCosmeticsVisible\":").append(this.ownCosmeticsVisible).append(',');
        out.append("\"animationsEnabled\":").append(this.animationsEnabled).append(',');
        out.append("\"hideCosmeticsInCombat\":").append(this.hideCosmeticsInCombat).append(',');
        out.append("\"combatArmorInfo\":").append(this.combatArmorInfo).append(',');
        out.append("\"armorInfoAlways\":").append(this.armorInfoAlways).append(',');
        out.append("\"allowNameLookup\":").append(this.allowNameLookup).append(',');
        out.append("\"demoCosmetics\":").append(this.demoCosmetics).append(',');
        out.append("\"telemetry\":").append(this.telemetryEnabled).append(',');
        out.append("\"skinCacheMinutes\":").append(this.skinCacheMinutes).append(',');
        out.append("\"cosmeticCacheMinutes\":").append(this.cosmeticCacheMinutes).append(',');
        out.append("\"voice\":").append(this.voice.toJson()).append(',');
        out.append("\"hud\":").append(this.hud().toJson());
        return out.append('}').toString();
    }

    public static MillidaSettings fromJson(String json) {
        MillidaSettings settings = new MillidaSettings();
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return settings;
        }
        String savedRoot = root.get("apiRoot").asString(null);
        if (savedRoot == null || savedRoot.trim().isEmpty() || savedRoot.toLowerCase(Locale.ROOT).contains("millida")) {
            settings.apiRoot(DEFAULT_API_ROOT);
        } else {
            settings.apiRoot(savedRoot);
        }
        List<String> order = MillidaSettings.strings(root.get("sourceOrder"));
        if (!order.isEmpty()) {
            settings.sourceOrder(order);
        }
        for (String host : MillidaSettings.strings(root.get("textureHosts"))) {
            String normalised = host.trim().toLowerCase(Locale.ROOT);
            if (normalised.endsWith("millida.net") || normalised.endsWith("millida.trade")) continue;
            settings.addTextureHost(host);
        }
        settings.addTextureHost("fabiapps.us.ci");
        settings.skinsEnabled(root.get("skinsEnabled").asBoolean(true));
        settings.capesEnabled(root.get("capesEnabled").asBoolean(true));
        settings.cosmeticsEnabled(root.get("cosmeticsEnabled").asBoolean(true));
        settings.ownCosmeticsVisible(root.get("ownCosmeticsVisible").asBoolean(true));
        settings.animationsEnabled(root.get("animationsEnabled").asBoolean(true));
        settings.hideCosmeticsInCombat(root.get("hideCosmeticsInCombat").asBoolean(true));
        settings.combatArmorInfo(root.get("combatArmorInfo").asBoolean(true));
        settings.armorInfoAlways(root.get("armorInfoAlways").asBoolean(false));
        settings.allowNameLookup(root.get("allowNameLookup").asBoolean(false));
        settings.demoCosmetics(root.get("demoCosmetics").asBoolean(false));
        settings.telemetryEnabled(root.get("telemetry").asBoolean(true));
        settings.skinCacheMinutes(root.get("skinCacheMinutes").asInt(30));
        settings.cosmeticCacheMinutes(root.get("cosmeticCacheMinutes").asInt(5));
        settings.emoteWheel(MillidaSettings.strings(root.get("emoteWheel")));
        settings.adoptedEmote(root.get("adoptedEmote").asString(""));
        settings.voice = VoiceSettings.fromJson(root.get("voice"));
        settings.hud = HudSettings.fromJson(root.get("hud"), HudRegistry.builtIn());
        return settings;
    }

    static List<String> strings(JsonValue array) {
        if (!array.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<String> out = new ArrayList<String>();
        for (JsonValue item : array.items()) {
            String text = item.asString(null);
            if (text == null) continue;
            out.add(text);
        }
        return out;
    }
}

