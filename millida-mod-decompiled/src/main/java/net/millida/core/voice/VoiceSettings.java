/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class VoiceSettings {
    public static final String MODE_PTT = "ptt";
    public static final String MODE_VAD = "vad";
    public static final double DEFAULT_VAD_THRESHOLD = -50.0;
    public static final float MAX_VOLUME = 2.0f;
    public static final float MAX_MIC_GAIN = 4.0f;
    public static final int MAX_NAME_CHARS = 32;
    private volatile boolean enabled = true;
    private volatile String mode = "ptt";
    private volatile double vadThreshold = -50.0;
    private volatile String inputDevice = "";
    private volatile String outputDevice = "";
    private volatile float masterVolume = 1.0f;
    private volatile float micGain = 1.0f;
    private volatile boolean denoise = true;
    private volatile boolean agc = true;
    private volatile boolean onboarded;
    private volatile boolean partyChannel = true;
    private volatile boolean micMuted;
    private final Set<UUID> mutedPlayers = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Map<UUID, Float> playerVolumes = new ConcurrentHashMap<UUID, Float>();
    private final Map<UUID, String> mutedNames = new ConcurrentHashMap<UUID, String>();

    public boolean enabled() {
        return this.enabled;
    }

    public VoiceSettings enabled(boolean value) {
        this.enabled = value;
        return this;
    }

    public String mode() {
        return this.mode;
    }

    public boolean pushToTalk() {
        return !MODE_VAD.equals(this.mode);
    }

    public VoiceSettings mode(String value) {
        this.mode = MODE_VAD.equals(value) ? MODE_VAD : MODE_PTT;
        return this;
    }

    public double vadThreshold() {
        return this.vadThreshold;
    }

    public VoiceSettings vadThreshold(double value) {
        this.vadThreshold = Double.isNaN(value) ? -50.0 : Math.max(-127.0, Math.min(0.0, value));
        return this;
    }

    public String inputDevice() {
        return this.inputDevice;
    }

    public VoiceSettings inputDevice(String value) {
        this.inputDevice = value == null ? "" : value;
        return this;
    }

    public String outputDevice() {
        return this.outputDevice;
    }

    public VoiceSettings outputDevice(String value) {
        this.outputDevice = value == null ? "" : value;
        return this;
    }

    public float masterVolume() {
        return this.masterVolume;
    }

    public VoiceSettings masterVolume(float value) {
        this.masterVolume = VoiceSettings.clamp(value, 2.0f, 1.0f);
        return this;
    }

    public float micGain() {
        return this.micGain;
    }

    public VoiceSettings micGain(float value) {
        this.micGain = VoiceSettings.clamp(value, 4.0f, 1.0f);
        return this;
    }

    public boolean denoise() {
        return this.denoise;
    }

    public VoiceSettings denoise(boolean value) {
        this.denoise = value;
        return this;
    }

    public boolean agc() {
        return this.agc;
    }

    public VoiceSettings agc(boolean value) {
        this.agc = value;
        return this;
    }

    public boolean onboarded() {
        return this.onboarded;
    }

    public VoiceSettings onboarded(boolean value) {
        this.onboarded = value;
        return this;
    }

    public boolean partyChannel() {
        return this.partyChannel;
    }

    public VoiceSettings partyChannel(boolean value) {
        this.partyChannel = value;
        return this;
    }

    public boolean micMuted() {
        return this.micMuted;
    }

    public VoiceSettings micMuted(boolean value) {
        this.micMuted = value;
        return this;
    }

    public boolean muted(UUID player) {
        return player != null && this.mutedPlayers.contains(player);
    }

    public VoiceSettings muted(UUID player, boolean value) {
        if (player != null) {
            if (value) {
                this.mutedPlayers.add(player);
            } else {
                this.mutedPlayers.remove(player);
                this.mutedNames.remove(player);
            }
        }
        return this;
    }

    public VoiceSettings muted(UUID player, boolean value, String name) {
        this.muted(player, value);
        if (value) {
            this.mutedName(player, name);
        }
        return this;
    }

    public String mutedName(UUID player) {
        return player == null ? null : this.mutedNames.get(player);
    }

    public boolean mutedName(UUID player, String name) {
        String clean = VoiceSettings.cleanName(name);
        if (player == null || clean == null || !this.mutedPlayers.contains(player)) {
            return false;
        }
        return !clean.equals(this.mutedNames.put(player, clean));
    }

    private static String cleanName(String name) {
        if (name == null) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < name.length() && out.length() < 32; ++i) {
            char c = name.charAt(i);
            if (c < ' ' || c == '\u007f') continue;
            out.append(c);
        }
        String trimmed = out.toString().trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public Set<UUID> mutedPlayers() {
        return Collections.unmodifiableSet(new LinkedHashSet<UUID>(this.mutedPlayers));
    }

    public float playerVolume(UUID player) {
        Float value = player == null ? null : this.playerVolumes.get(player);
        return value == null ? 1.0f : value.floatValue();
    }

    public VoiceSettings playerVolume(UUID player, float value) {
        if (player != null) {
            float clamped = VoiceSettings.clamp(value, 2.0f, 1.0f);
            if (clamped == 1.0f) {
                this.playerVolumes.remove(player);
            } else {
                this.playerVolumes.put(player, Float.valueOf(clamped));
            }
        }
        return this;
    }

    public Map<UUID, Float> playerVolumes() {
        return Collections.unmodifiableMap(new LinkedHashMap<UUID, Float>(this.playerVolumes));
    }

    private static float clamp(float value, float max, float fallback) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return fallback;
        }
        return Math.max(0.0f, Math.min(max, value));
    }

    public String toJson() {
        StringBuilder out = new StringBuilder("{");
        out.append("\"enabled\":").append(this.enabled).append(',');
        out.append("\"mode\":\"").append(this.mode).append("\",");
        out.append("\"vadThreshold\":").append(this.vadThreshold).append(',');
        out.append("\"inputDevice\":\"").append(Json.escape(this.inputDevice)).append("\",");
        out.append("\"outputDevice\":\"").append(Json.escape(this.outputDevice)).append("\",");
        out.append("\"masterVolume\":").append(this.masterVolume).append(',');
        out.append("\"micGain\":").append(this.micGain).append(',');
        out.append("\"denoise\":").append(this.denoise).append(',');
        out.append("\"agc\":").append(this.agc).append(',');
        out.append("\"onboarded\":").append(this.onboarded).append(',');
        out.append("\"partyChannel\":").append(this.partyChannel).append(',');
        out.append("\"micMuted\":").append(this.micMuted).append(',');
        out.append("\"mutedPlayers\":[");
        boolean first = true;
        for (UUID uUID : this.mutedPlayers()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(uUID).append('\"');
        }
        out.append("],\"mutedNames\":{");
        first = true;
        for (UUID uUID : this.mutedPlayers()) {
            String name = this.mutedNames.get(uUID);
            if (name == null) continue;
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(uUID).append("\":\"").append(Json.escape(name)).append('\"');
        }
        out.append("},\"playerVolumes\":{");
        first = true;
        for (Map.Entry entry : this.playerVolumes().entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(entry.getKey()).append("\":").append(entry.getValue());
        }
        return out.append("}}").toString();
    }

    public static VoiceSettings fromJson(JsonValue root) {
        JsonValue jsonValue;
        JsonValue names;
        VoiceSettings settings = new VoiceSettings();
        if (root == null || !root.isObject()) {
            return settings;
        }
        settings.enabled(root.get("enabled").asBoolean(true));
        settings.mode(root.get("mode").asString(MODE_PTT));
        settings.vadThreshold(root.get("vadThreshold").asDouble(-50.0));
        settings.inputDevice(root.get("inputDevice").asString(""));
        settings.outputDevice(root.get("outputDevice").asString(""));
        settings.masterVolume(root.get("masterVolume").asFloat(1.0f));
        settings.micGain(root.get("micGain").asFloat(1.0f));
        settings.denoise(root.get("denoise").asBoolean(true));
        settings.agc(root.get("agc").asBoolean(true));
        settings.onboarded(root.get("onboarded").asBoolean(false));
        settings.partyChannel(root.get("partyChannel").asBoolean(true));
        settings.micMuted(root.get("micMuted").asBoolean(false));
        JsonValue muted = root.get("mutedPlayers");
        if (muted.isArray()) {
            for (JsonValue jsonValue2 : muted.items()) {
                settings.muted(VoiceSettings.uuid(jsonValue2.asString(null)), true);
            }
        }
        if ((names = root.get("mutedNames")).isObject()) {
            for (String key : names.keys()) {
                settings.mutedName(VoiceSettings.uuid(key), names.get(key).asString(null));
            }
        }
        if ((jsonValue = root.get("playerVolumes")).isObject()) {
            for (String key : jsonValue.keys()) {
                settings.playerVolume(VoiceSettings.uuid(key), jsonValue.get(key).asFloat(1.0f));
            }
        }
        return settings;
    }

    private static UUID uuid(String value) {
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }
}

