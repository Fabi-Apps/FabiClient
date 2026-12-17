/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

final class HubWindow {
    static final int MIN_WIDTH = 240;
    static final int MIN_HEIGHT = 180;
    static final int MAX_SIDE = 4000;
    static final int OWN_OPACITY_NONE = -1;
    static final int OPACITY_MIN = 30;
    static final int OPACITY_MAX = 100;
    final String id;
    int x;
    int y;
    int width;
    int height;
    boolean open;
    boolean pinned;
    int z;
    boolean placed;
    int opacity = -1;

    HubWindow(String id) {
        this.id = id;
    }

    static int[] centred(int hubWidth, int hubHeight, int width, int height, int step) {
        return new int[]{Math.round((float)(hubWidth - width) / 2.0f + (float)step * 24.0f), Math.round(Math.max(120.0f, (float)(hubHeight - height) / 2.0f - 30.0f + (float)step * 24.0f)), width, height};
    }

    void place(int[] rect) {
        this.x = rect[0];
        this.y = rect[1];
        this.width = rect[2];
        this.height = rect[3];
        this.placed = true;
    }

    void clamp(int hubWidth, int hubHeight) {
        this.width = Math.max(240, Math.min(this.width, Math.max(240, hubWidth - 16)));
        this.height = Math.max(180, Math.min(this.height, Math.max(180, hubHeight - 16)));
        this.x = Math.max(0, Math.min(this.x, Math.max(0, hubWidth - this.width)));
        this.y = Math.max(0, Math.min(this.y, Math.max(0, hubHeight - this.height)));
    }

    void reset() {
        this.placed = false;
        this.pinned = false;
    }

    void write(StringBuilder out) {
        out.append("{\"x\":").append(this.x).append(",\"y\":").append(this.y).append(",\"w\":").append(this.width).append(",\"h\":").append(this.height).append(",\"open\":").append(this.open).append(",\"pin\":").append(this.pinned).append(",\"z\":").append(this.z).append(",\"placed\":").append(this.placed).append(",\"opacity\":").append(this.opacity).append('}');
    }

    static HubWindow read(String id, JsonValue value) {
        HubWindow window = new HubWindow(id);
        if (value == null || !value.isObject()) {
            return window;
        }
        window.x = HubWindow.bounded(value.get("x").asInt(0), -4000, 4000);
        window.y = HubWindow.bounded(value.get("y").asInt(0), -4000, 4000);
        window.width = HubWindow.bounded(value.get("w").asInt(240), 240, 4000);
        window.height = HubWindow.bounded(value.get("h").asInt(180), 180, 4000);
        window.open = value.get("open").asBoolean(false);
        window.pinned = value.get("pin").asBoolean(false);
        window.z = HubWindow.bounded(value.get("z").asInt(0), 0, 0x3FFFFFFF);
        window.placed = value.get("placed").asBoolean(false);
        int opacity = value.get("opacity").asInt(-1);
        window.opacity = opacity < 0 ? -1 : HubWindow.bounded(opacity, 30, 100);
        return window;
    }

    static String key(String id) {
        return Json.escape(id);
    }

    private static int bounded(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

