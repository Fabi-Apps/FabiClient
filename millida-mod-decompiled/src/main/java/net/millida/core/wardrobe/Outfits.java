/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class Outfits {
    public static final int LIMIT = 12;
    public static final int NAME_MAX = 24;
    public static final String NO_CAPE = "none";
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private Outfits() {
    }

    public static String nextName(List<Outfit> list) {
        HashSet<String> taken = new HashSet<String>();
        for (Outfit outfit : list) {
            taken.add(outfit.name);
        }
        for (int i = 1; i <= list.size() + 1; ++i) {
            if (taken.contains("\u041e\u0431\u0440\u0430\u0437 " + i)) continue;
            return "\u041e\u0431\u0440\u0430\u0437 " + i;
        }
        return "\u041e\u0431\u0440\u0430\u0437 " + (list.size() + 1);
    }

    public static List<Outfit> add(List<Outfit> list, String cape, List<Piece> pieces, String id) {
        if (list.size() >= 12) {
            return list;
        }
        ArrayList<Outfit> out = new ArrayList<Outfit>(list);
        out.add(new Outfit(id, Outfits.nextName(list), cape, pieces));
        return out;
    }

    public static List<Outfit> rename(List<Outfit> list, String id, String name) {
        String clean;
        String string = clean = name == null ? "" : name.replaceAll("\\s+", " ").trim();
        if (clean.length() > 24) {
            clean = clean.substring(0, 24);
        }
        if (clean.isEmpty()) {
            return list;
        }
        ArrayList<Outfit> out = new ArrayList<Outfit>(list.size());
        for (Outfit outfit : list) {
            out.add(outfit.id.equals(id) ? outfit.named(clean) : outfit);
        }
        return out;
    }

    public static List<Outfit> remove(List<Outfit> list, String id) {
        ArrayList<Outfit> out = new ArrayList<Outfit>(list.size());
        for (Outfit outfit : list) {
            if (outfit.id.equals(id)) continue;
            out.add(outfit);
        }
        return out;
    }

    public static boolean same(Outfit outfit, String cape, List<Piece> worn) {
        if (!outfit.cape.equals(cape == null ? NO_CAPE : cape) || outfit.pieces.size() != worn.size()) {
            return false;
        }
        HashSet<String> mine = new HashSet<String>();
        for (Piece piece : outfit.pieces) {
            mine.add(piece.mark());
        }
        for (Piece piece : worn) {
            if (mine.contains(piece.mark())) continue;
            return false;
        }
        return true;
    }

    public static List<Piece> wearable(Outfit outfit, Wearable rule) {
        ArrayList<Piece> out = new ArrayList<Piece>();
        for (Piece piece : outfit.pieces) {
            if (!rule.canWear(piece.id)) continue;
            out.add(piece);
        }
        return out;
    }

    public static List<Outfit> parse(String json) {
        ArrayList<Outfit> out = new ArrayList<Outfit>();
        JsonValue array = Json.parse(json == null ? "[]" : json);
        if (!array.isArray()) {
            return out;
        }
        for (JsonValue entry : array.items()) {
            String id = entry.get("id").asString(null);
            String name = entry.get("name").asString(null);
            if (id == null || name == null) continue;
            ArrayList<Piece> pieces = new ArrayList<Piece>();
            JsonValue list = entry.get("cosmetics");
            if (list.isArray()) {
                for (JsonValue raw : list.items()) {
                    String itemId = raw.get("id").asString(null);
                    CosmeticSlot slot = CosmeticSlot.parse(raw.get("slot").asString(null));
                    if (itemId == null || slot == null) continue;
                    pieces.add(new Piece(itemId, slot, raw.get("variant").asString(null)));
                }
            }
            out.add(new Outfit(id, name.length() > 24 ? name.substring(0, 24) : name, entry.get("cape").asString(NO_CAPE), pieces));
            if (out.size() < 12) continue;
            break;
        }
        return out;
    }

    public static String write(List<Outfit> list) {
        StringBuilder body = new StringBuilder("[");
        for (int i = 0; i < list.size(); ++i) {
            Outfit outfit = list.get(i);
            if (i > 0) {
                body.append(',');
            }
            body.append("{\"id\":\"").append(Json.escape(outfit.id)).append("\",\"name\":\"").append(Json.escape(outfit.name)).append("\",\"cape\":\"").append(Json.escape(outfit.cape)).append("\",\"cosmetics\":[");
            for (int j = 0; j < outfit.pieces.size(); ++j) {
                Piece piece = outfit.pieces.get(j);
                if (j > 0) {
                    body.append(',');
                }
                body.append("{\"id\":\"").append(Json.escape(piece.id)).append("\",\"slot\":\"").append(piece.slot.name()).append('\"');
                if (piece.variant != null) {
                    body.append(",\"variant\":\"").append(Json.escape(piece.variant)).append('\"');
                }
                body.append('}');
            }
            body.append("]}");
        }
        return body.append(']').toString();
    }

    public static final class Outfit {
        public final String id;
        public final String name;
        public final String cape;
        public final List<Piece> pieces;

        public Outfit(String id, String name, String cape, List<Piece> pieces) {
            this.id = id;
            this.name = name;
            this.cape = cape == null ? Outfits.NO_CAPE : cape;
            this.pieces = Collections.unmodifiableList(new ArrayList<Piece>(pieces));
        }

        Outfit named(String newName) {
            return new Outfit(this.id, newName, this.cape, this.pieces);
        }
    }

    public static final class Piece {
        public final String id;
        public final CosmeticSlot slot;
        public final String variant;

        public Piece(String id, CosmeticSlot slot, String variant) {
            this.id = id;
            this.slot = slot;
            this.variant = variant;
        }

        String mark() {
            return (Object)((Object)this.slot) + "|" + this.id + "|" + (this.variant == null ? "" : this.variant);
        }
    }

    public static interface Wearable {
        public boolean canWear(String var1);
    }

    public static final class Store {
        private final Path file;
        private final Map<String, List<Outfit>> byOwner = new LinkedHashMap<String, List<Outfit>>();
        private boolean read;

        public Store(Path file) {
            this.file = file;
        }

        public synchronized List<Outfit> of(UUID owner) {
            this.load();
            List<Outfit> known = this.byOwner.get(Store.key(owner));
            return known == null ? Collections.emptyList() : known;
        }

        public synchronized boolean put(UUID owner, List<Outfit> list) {
            this.load();
            this.byOwner.put(Store.key(owner), new ArrayList<Outfit>(list));
            StringBuilder body = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, List<Outfit>> entry : this.byOwner.entrySet()) {
                if (!first) {
                    body.append(',');
                }
                first = false;
                body.append('\"').append(Json.escape(entry.getKey())).append("\":").append(Outfits.write(entry.getValue()));
            }
            body.append('}');
            try {
                Path parent = this.file.getParent();
                if (parent != null) {
                    Files.createDirectories(parent, new FileAttribute[0]);
                }
                Path temp = this.file.resolveSibling(this.file.getFileName() + ".tmp");
                Files.write(temp, body.toString().getBytes(UTF8), new OpenOption[0]);
                Files.move(temp, this.file, StandardCopyOption.REPLACE_EXISTING);
                return true;
            }
            catch (IOException failed) {
                return false;
            }
        }

        private void load() {
            if (this.read) {
                return;
            }
            this.read = true;
            try {
                if (!Files.isRegularFile(this.file, new LinkOption[0])) {
                    return;
                }
                JsonValue root = Json.parse(new String(Files.readAllBytes(this.file), UTF8));
                if (!root.isObject()) {
                    return;
                }
                for (String owner : root.keys()) {
                    this.byOwner.put(owner, Outfits.parse(root.get(owner).toJson()));
                }
            }
            catch (IOException | RuntimeException broken) {
                this.byOwner.clear();
            }
        }

        private static String key(UUID owner) {
            return owner == null ? "guest" : owner.toString();
        }
    }
}

