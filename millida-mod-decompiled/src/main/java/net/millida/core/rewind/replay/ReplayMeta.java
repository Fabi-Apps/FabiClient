/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ReplayMeta {
    public static final int FORMAT = 1;
    public int format = 1;
    public String game = "";
    public int protocol;
    public String server = "";
    public String player = "";
    public String uuid = "";
    public int entity;
    public long created;
    public long start;
    public long end;
    public boolean full;
    public final List<Long> markers = new ArrayList<Long>();

    public long duration() {
        return Math.max(0L, this.end - this.start);
    }

    public String toJson() {
        StringBuilder out = new StringBuilder();
        out.append("{\"format\":").append(this.format);
        out.append(",\"game\":\"").append(Json.escape(this.game)).append('\"');
        out.append(",\"protocol\":").append(this.protocol);
        out.append(",\"server\":\"").append(Json.escape(this.server)).append('\"');
        out.append(",\"player\":\"").append(Json.escape(this.player)).append('\"');
        out.append(",\"uuid\":\"").append(Json.escape(this.uuid)).append('\"');
        out.append(",\"entity\":").append(this.entity);
        out.append(",\"created\":").append(this.created);
        out.append(",\"start\":").append(this.start);
        out.append(",\"end\":").append(this.end);
        out.append(",\"full\":").append(this.full);
        out.append(",\"markers\":[");
        for (int i = 0; i < this.markers.size(); ++i) {
            out.append(i == 0 ? "" : ",").append(this.markers.get(i));
        }
        out.append("]}");
        return out.toString();
    }

    public static ReplayMeta parse(String text) {
        JsonValue json = Json.parse(text);
        ReplayMeta meta = new ReplayMeta();
        meta.format = json.get("format").asInt(1);
        meta.game = json.get("game").asString("");
        meta.protocol = json.get("protocol").asInt(0);
        meta.server = json.get("server").asString("");
        meta.player = json.get("player").asString("");
        meta.uuid = json.get("uuid").asString("");
        meta.entity = json.get("entity").asInt(0);
        meta.created = (long)json.get("created").asDouble(0.0);
        meta.start = (long)json.get("start").asDouble(0.0);
        meta.end = (long)json.get("end").asDouble(0.0);
        meta.full = json.get("full").asBoolean(false);
        JsonValue list = json.get("markers");
        if (list.isArray()) {
            for (JsonValue item : list.items()) {
                meta.markers.add((long)item.asDouble(0.0));
            }
        }
        return meta;
    }
}

