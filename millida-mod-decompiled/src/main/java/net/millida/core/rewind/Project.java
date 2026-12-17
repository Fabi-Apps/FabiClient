/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.Mov;

public final class Project {
    public String name;
    public File file;
    public final List<Piece> pieces = new ArrayList<Piece>();
    public final List<Caption> captions = new ArrayList<Caption>();
    public final List<Music> music = new ArrayList<Music>();
    public int height;
    public boolean tall;
    public int fps = 30;
    public int sound;
    public boolean muteGame;
    public boolean muteVoice;
    public boolean muteMusic;
    private static final Map<String, Mov.Info> INFOS = new HashMap<String, Mov.Info>();

    public Project(String name) {
        this.name = name;
    }

    public static synchronized Mov.Info info(File clip) {
        String key = clip.getPath() + "@" + clip.length();
        Mov.Info known = INFOS.get(key);
        if (known == null && (known = Mov.read(clip)) != null) {
            INFOS.put(key, known);
        }
        return known;
    }

    public static long millis(Piece piece) {
        Mov.Info info = Project.info(piece.file);
        if (info == null) {
            return 0L;
        }
        long sum = 0L;
        for (int i = piece.from; i <= piece.to && i < info.frames(); ++i) {
            sum += (long)info.frameMillis(i);
        }
        return Math.round((double)sum / (double)Math.max(0.1f, piece.speed));
    }

    public long duration() {
        long sum = 0L;
        for (Piece piece : this.pieces) {
            sum += Project.millis(piece);
        }
        return sum;
    }

    public long start(int index) {
        long sum = 0L;
        for (int i = 0; i < index && i < this.pieces.size(); ++i) {
            sum += Project.millis(this.pieces.get(i));
        }
        return sum;
    }

    public Spot at(long at) {
        long start = 0L;
        for (int i = 0; i < this.pieces.size(); ++i) {
            Piece piece = this.pieces.get(i);
            long length = Project.millis(piece);
            if (at < start + length || i == this.pieces.size() - 1) {
                Mov.Info info = Project.info(piece.file);
                if (info == null) {
                    return null;
                }
                double local = (float)Math.max(0L, at - start) * piece.speed;
                long sum = 0L;
                int frame = piece.from;
                int f = piece.from;
                while (f <= piece.to && f < info.frames()) {
                    frame = f++;
                    if ((double)(sum += (long)info.frameMillis(f)) > local) break;
                }
                return new Spot(i, frame, start);
            }
            start += length;
        }
        return null;
    }

    public boolean split(long at) {
        Spot spot = this.at(at);
        if (spot == null) {
            return false;
        }
        Piece piece = this.pieces.get(spot.piece);
        if (spot.frame - piece.from < 3 || piece.to - spot.frame < 3) {
            return false;
        }
        Piece tail = piece.copy();
        tail.from = spot.frame;
        piece.to = spot.frame - 1;
        piece.fadeOut = false;
        tail.fadeIn = false;
        this.pieces.add(spot.piece + 1, tail);
        return true;
    }

    public List<Caption> captionsAt(long at) {
        ArrayList<Caption> out = new ArrayList<Caption>();
        for (Caption caption : this.captions) {
            if (at < caption.start || at >= caption.end) continue;
            out.add(caption);
        }
        return out;
    }

    public Project copy() {
        Project out = new Project(this.name);
        out.file = this.file;
        for (Piece piece : this.pieces) {
            out.pieces.add(piece.copy());
        }
        for (Caption caption : this.captions) {
            out.captions.add(caption.copy());
        }
        for (Music each : this.music) {
            out.music.add(each.copy());
        }
        out.height = this.height;
        out.tall = this.tall;
        out.fps = this.fps;
        out.sound = this.sound;
        out.muteGame = this.muteGame;
        out.muteVoice = this.muteVoice;
        out.muteMusic = this.muteMusic;
        return out;
    }

    static String where(File file) {
        String root = ClipFolder.folder().getAbsolutePath() + File.separator;
        String path = file.getAbsolutePath();
        return path.startsWith(root) ? path.substring(root.length()) : path;
    }

    static File found(String path) {
        File direct = new File(path);
        return direct.isAbsolute() ? direct : new File(ClipFolder.folder(), path);
    }

    public static File folder() {
        return new File(ClipFolder.folder(), ".projects");
    }

    public static List<Project> list() {
        File[] files = Project.folder().listFiles();
        ArrayList<Project> out = new ArrayList<Project>();
        if (files == null) {
            return out;
        }
        ArrayList<File> sorted = new ArrayList<File>();
        for (File file : files) {
            if (!file.getName().endsWith(".json")) continue;
            sorted.add(file);
        }
        Collections.sort(sorted, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        for (File file : sorted) {
            Project project = Project.load(file);
            if (project == null) continue;
            out.add(project);
        }
        return out;
    }

    public static Project load(File file) {
        try {
            JsonValue root = Json.parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            Project project = new Project(root.get("name").asString(file.getName().replace(".json", "")));
            project.file = file;
            for (JsonValue raw : root.get("pieces").items()) {
                File clip = new File(ClipFolder.folder(), raw.get("clip").asString(""));
                if (!clip.isFile()) continue;
                Piece piece = new Piece(clip, raw.get("from").asInt(0), raw.get("to").asInt(0));
                piece.speed = raw.get("speed").asFloat(1.0f);
                piece.fadeIn = raw.get("fadeIn").asBoolean(false);
                piece.fadeOut = raw.get("fadeOut").asBoolean(false);
                piece.volume = raw.get("volume").asFloat(1.0f);
                piece.voice = raw.get("voice").asFloat(1.0f);
                piece.zoom = raw.get("zoom").asFloat(1.0f);
                piece.bright = raw.get("bright").asFloat(0.0f);
                piece.contrast = raw.get("contrast").asFloat(0.0f);
                piece.saturation = raw.get("saturation").asFloat(0.0f);
                piece.shake = raw.get("shake").asFloat(0.0f);
                project.pieces.add(piece);
            }
            for (JsonValue raw : root.get("captions").items()) {
                Caption caption = new Caption(raw.get("text").asString(""), (long)raw.get("start").asDouble(0.0), (long)raw.get("end").asDouble(0.0));
                caption.place = raw.get("place").asInt(2);
                caption.size = raw.get("size").asInt(1);
                caption.colour = (int)raw.get("colour").asDouble(4.294967295E9);
                project.captions.add(caption);
            }
            for (JsonValue raw : root.get("music").items()) {
                File song = Project.found(raw.get("file").asString(""));
                if (!song.isFile()) continue;
                Music each = new Music(song, (long)raw.get("start").asDouble(0.0), (long)raw.get("from").asDouble(0.0), (long)raw.get("length").asDouble(0.0));
                each.volume = raw.get("volume").asFloat(0.8f);
                each.fadeIn = raw.get("fadeIn").asBoolean(true);
                each.fadeOut = raw.get("fadeOut").asBoolean(true);
                project.music.add(each);
            }
            project.height = Project.raw(root, "height", 0);
            project.tall = root.get("tall").asBoolean(false);
            project.fps = Project.raw(root, "fps", 30);
            project.sound = Project.raw(root, "sound", 0);
            project.muteGame = root.get("muteGame").asBoolean(false);
            project.muteVoice = root.get("muteVoice").asBoolean(false);
            project.muteMusic = root.get("muteMusic").asBoolean(false);
            return project;
        }
        catch (Exception unreadable) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean save() {
        try {
            int i;
            File dir = Project.folder();
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return false;
            }
            if (this.file == null) {
                String base = ClipFolder.clean(this.name);
                this.file = new File(dir, base + ".json");
                i = 2;
                while (this.file.exists()) {
                    this.file = new File(dir, base + " " + i + ".json");
                    ++i;
                }
            }
            StringBuilder out = new StringBuilder("{\"name\":").append(Project.quote(this.name)).append(",\"pieces\":[");
            for (i = 0; i < this.pieces.size(); ++i) {
                Piece piece = this.pieces.get(i);
                out.append(i == 0 ? "" : ",").append("{\"clip\":").append(Project.quote(piece.file.getName())).append(",\"from\":").append(piece.from).append(",\"to\":").append(piece.to).append(",\"speed\":").append(piece.speed).append(",\"fadeIn\":").append(piece.fadeIn).append(",\"fadeOut\":").append(piece.fadeOut).append(",\"volume\":").append(piece.volume).append(",\"voice\":").append(piece.voice).append(",\"zoom\":").append(piece.zoom).append(",\"bright\":").append(piece.bright).append(",\"contrast\":").append(piece.contrast).append(",\"saturation\":").append(piece.saturation).append(",\"shake\":").append(piece.shake).append('}');
            }
            out.append("],\"captions\":[");
            for (i = 0; i < this.captions.size(); ++i) {
                Caption caption = this.captions.get(i);
                out.append(i == 0 ? "" : ",").append("{\"text\":").append(Project.quote(caption.text)).append(",\"start\":").append(caption.start).append(",\"end\":").append(caption.end).append(",\"place\":").append(caption.place).append(",\"size\":").append(caption.size).append(",\"colour\":").append((long)caption.colour & 0xFFFFFFFFL).append('}');
            }
            out.append("],\"music\":[");
            for (i = 0; i < this.music.size(); ++i) {
                Music each = this.music.get(i);
                out.append(i == 0 ? "" : ",").append("{\"file\":").append(Project.quote(Project.where(each.file))).append(",\"start\":").append(each.start).append(",\"from\":").append(each.from).append(",\"length\":").append(each.length).append(",\"volume\":").append(each.volume).append(",\"fadeIn\":").append(each.fadeIn).append(",\"fadeOut\":").append(each.fadeOut).append('}');
            }
            out.append("],\"height\":").append(this.height).append(",\"tall\":").append(this.tall).append(",\"fps\":").append(this.fps).append(",\"sound\":").append(this.sound).append(",\"muteGame\":").append(this.muteGame).append(",\"muteVoice\":").append(this.muteVoice).append(",\"muteMusic\":").append(this.muteMusic).append('}');
            File part = new File(dir, this.file.getName() + ".part");
            try {
                Files.write(part.toPath(), out.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                try {
                    Files.move(part.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                }
                catch (AtomicMoveNotSupportedException plainFolder) {
                    Files.move(part.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            finally {
                part.delete();
            }
            return true;
        }
        catch (Exception unwritable) {
            return false;
        }
    }

    private static int raw(JsonValue root, String key, int fallback) {
        return root.get(key).asInt(fallback);
    }

    public void delete() {
        if (this.file != null) {
            this.file.delete();
        }
    }

    static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        String value = text == null ? "" : text;
        for (int i = 0; i < value.length(); ++i) {
            char c = value.charAt(i);
            if (c == '\"' || c == '\\') {
                out.append('\\').append(c);
                continue;
            }
            if (c < ' ') {
                out.append(String.format("\\u%04x", c));
                continue;
            }
            out.append(c);
        }
        return out.append('\"').toString();
    }

    public static final class Piece {
        public File file;
        public int from;
        public int to;
        public float speed = 1.0f;
        public boolean fadeIn;
        public boolean fadeOut;
        public float volume = 1.0f;
        public float voice = 1.0f;
        public float zoom = 1.0f;
        public float bright;
        public float contrast;
        public float saturation;
        public float shake;

        public Piece(File file, int from, int to) {
            this.file = file;
            this.from = from;
            this.to = to;
        }

        public Piece copy() {
            Piece out = new Piece(this.file, this.from, this.to);
            out.speed = this.speed;
            out.fadeIn = this.fadeIn;
            out.fadeOut = this.fadeOut;
            out.volume = this.volume;
            out.voice = this.voice;
            out.zoom = this.zoom;
            out.bright = this.bright;
            out.contrast = this.contrast;
            out.saturation = this.saturation;
            out.shake = this.shake;
            return out;
        }

        public boolean styled() {
            return this.zoom > 1.001f || this.shake > 0.001f || Math.abs(this.bright) > 0.001f || Math.abs(this.contrast) > 0.001f || Math.abs(this.saturation) > 0.001f;
        }
    }

    public static final class Spot {
        public final int piece;
        public final int frame;
        public final long pieceStart;

        Spot(int piece, int frame, long pieceStart) {
            this.piece = piece;
            this.frame = frame;
            this.pieceStart = pieceStart;
        }
    }

    public static final class Caption {
        public String text;
        public long start;
        public long end;
        public int place = 2;
        public int size = 1;
        public int colour = -1;

        public Caption(String text, long start, long end) {
            this.text = text;
            this.start = start;
            this.end = end;
        }

        public Caption copy() {
            Caption out = new Caption(this.text, this.start, this.end);
            out.place = this.place;
            out.size = this.size;
            out.colour = this.colour;
            return out;
        }
    }

    public static final class Music {
        public File file;
        public long start;
        public long from;
        public long length;
        public float volume = 0.8f;
        public boolean fadeIn = true;
        public boolean fadeOut = true;

        public Music(File file, long start, long from, long length) {
            this.file = file;
            this.start = start;
            this.from = from;
            this.length = length;
        }

        public Music copy() {
            Music out = new Music(this.file, this.start, this.from, this.length);
            out.volume = this.volume;
            out.fadeIn = this.fadeIn;
            out.fadeOut = this.fadeOut;
            return out;
        }
    }
}

