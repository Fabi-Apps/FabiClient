/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class MusicPrefs {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private volatile String station = "";
    private volatile int volume = 70;
    private volatile boolean vanilla = true;
    private volatile boolean shuffle = true;
    private File file;

    public MusicPrefs(File file) {
        this.file = file;
        this.load();
    }

    public String station() {
        return this.station;
    }

    public void station(String id) {
        this.station = id == null ? "" : id;
        this.save();
    }

    public int volume() {
        return this.volume;
    }

    public void volume(int percent) {
        this.volume = Math.max(0, Math.min(100, percent));
    }

    public boolean followsGame() {
        return this.vanilla;
    }

    public void followsGame(boolean value) {
        this.vanilla = value;
        this.save();
    }

    public boolean shuffle() {
        return this.shuffle;
    }

    public void shuffle(boolean value) {
        this.shuffle = value;
        this.save();
    }

    private void load() {
        try {
            if (this.file != null && this.file.isFile()) {
                JsonValue root = Json.parse(new String(Files.readAllBytes(this.file.toPath()), UTF8));
                this.station = root.get("station").asString("");
                this.volume(root.get("volume").asInt(70));
                this.vanilla = root.get("vanilla").asBoolean(true);
                this.shuffle = root.get("shuffle").asBoolean(true);
            }
        }
        catch (IOException | RuntimeException exception) {
            // empty catch block
        }
    }

    public synchronized void save() {
        if (this.file == null) {
            return;
        }
        try {
            this.file.getParentFile().mkdirs();
            String text = "{\"station\":\"" + Json.escape(this.station) + "\",\"volume\":" + this.volume + ",\"vanilla\":" + this.vanilla + ",\"shuffle\":" + this.shuffle + "}";
            Files.write(this.file.toPath(), text.getBytes(UTF8), new OpenOption[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }
}

