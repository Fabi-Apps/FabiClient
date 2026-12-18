/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.HudLayout;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudGlue {
    public static final int MAGNET_MIN = 2;
    public static final int MAGNET_MAX = 16;
    public static final int MAGNET_STEP = 1;
    public static final int MAGNET_DEFAULT = 6;
    public static final int DETACH_PULL = 10;
    public static final int MAX_DEPTH = 32;
    public static final int MAX_OFFSET = 4096;
    public static final float OVERLAP_SHARE = 0.3f;
    public static final int TOP_LEFT = 1;
    public static final int TOP_RIGHT = 2;
    public static final int BOTTOM_LEFT = 4;
    public static final int BOTTOM_RIGHT = 8;
    public static final int ALL_CORNERS = 15;

    private HudGlue() {
    }

    public static String root(Links links, String id) {
        String at = id;
        HashSet<String> seen = new HashSet<String>();
        for (int depth = 0; depth < 32 && seen.add(at); ++depth) {
            Link link = links.link(at);
            if (link == null) {
                return at;
            }
            at = link.to;
        }
        return id;
    }

    public static boolean glued(Links links, String id) {
        if (links.link(id) != null) {
            return true;
        }
        for (String other : links.ids()) {
            Link link = links.link(other);
            if (link == null || !link.to.equals(id)) continue;
            return true;
        }
        return false;
    }

    public static List<String> members(Links links, String root) {
        ArrayList<String> out = new ArrayList<String>();
        for (String id : links.ids()) {
            if (!HudGlue.root(links, id).equals(root)) continue;
            out.add(id);
        }
        if (!out.contains(root)) {
            out.add(0, root);
        }
        return out;
    }

    static boolean reaches(Links links, String from, String target) {
        String at = from;
        HashSet<String> seen = new HashSet<String>();
        for (int depth = 0; depth < 32 && at != null && seen.add(at); ++depth) {
            if (at.equals(target)) {
                return true;
            }
            Link link = links.link(at);
            at = link == null ? null : link.to;
        }
        return false;
    }

    static String occupant(Links links, String parent, Side side, String except) {
        for (String id : links.ids()) {
            Link link;
            if (id.equals(except) || (link = links.link(id)) == null || !link.to.equals(parent) || link.side != side) continue;
            return id;
        }
        return null;
    }

    public static boolean attach(Links links, String child, String parent, Side side, Align align, int offset) {
        String next;
        if (child == null || parent == null || side == null || child.equals(parent)) {
            return false;
        }
        String end = parent;
        HashSet<String> seen = new HashSet<String>();
        for (int depth = 0; depth < 32 && seen.add(end) && (next = HudGlue.occupant(links, end, side, child)) != null; ++depth) {
            end = next;
        }
        if (end.equals(child) || HudGlue.reaches(links, end, child)) {
            return false;
        }
        links.link(child, new Link(end, side, align, offset));
        return true;
    }

    public static List<String> detach(Links links, String id) {
        Link link;
        ArrayList<String> freed = new ArrayList<String>();
        Link own = links.link(id);
        links.link(id, null);
        ArrayList<String> children = new ArrayList<String>();
        for (String other : links.ids()) {
            link = links.link(other);
            if (link == null || !link.to.equals(id)) continue;
            children.add(other);
        }
        for (String child : children) {
            link = links.link(child);
            if (own != null && HudGlue.occupant(links, own.to, link.side, child) == null && !HudGlue.reaches(links, own.to, child)) {
                links.link(child, new Link(own.to, link.side, link.align, link.offset));
                continue;
            }
            links.link(child, null);
            freed.add(child);
        }
        return freed;
    }

    public static Map<String, HudLayout.Box> arrange(Links links, Map<String, HudLayout.Box> boxes, int screenWidth, int screenHeight) {
        LinkedHashMap<String, HudLayout.Box> out = new LinkedHashMap<String, HudLayout.Box>();
        for (String id : boxes.keySet()) {
            HudGlue.place(links, boxes, out, id, new HashSet<String>());
        }
        LinkedHashMap<String, ArrayList<String>> groups = new LinkedHashMap<String, ArrayList<String>>();
        for (String id : out.keySet()) {
            String root = HudGlue.shownRoot(links, boxes, id);
            ArrayList<String> group = (ArrayList<String>)groups.get(root);
            if (group == null) {
                group = new ArrayList<String>();
                groups.put(root, group);
            }
            group.add(id);
        }
        for (List group : groups.values()) {
            if (group.size() < 2) continue;
            int left = Integer.MAX_VALUE;
            int top = Integer.MAX_VALUE;
            int right = Integer.MIN_VALUE;
            int bottom = Integer.MIN_VALUE;
            for (Object idIter : group) {
                String id = (String)idIter;
                HudLayout.Box box = (HudLayout.Box)out.get(id);
                left = Math.min(left, box.x);
                top = Math.min(top, box.y);
                right = Math.max(right, box.x + box.width);
                bottom = Math.max(bottom, box.y + box.height);
            }
            int dx = HudGlue.shift(left, right, screenWidth);
            int dy = HudGlue.shift(top, bottom, screenHeight);
            if (dx == 0 && dy == 0) continue;
            for (Object idIter : group) {
                String id = (String)idIter;
                HudLayout.Box box = (HudLayout.Box)out.get(id);
                out.put(id, new HudLayout.Box(box.x + dx, box.y + dy, box.width, box.height));
            }
        }
        return out;
    }

    static int shift(int start, int end, int span) {
        if (end - start >= span || start < 0) {
            return -start;
        }
        return end > span ? span - end : 0;
    }

    public static String shownRoot(Links links, Map<String, HudLayout.Box> boxes, String id) {
        String at = id;
        HashSet<String> seen = new HashSet<String>();
        for (int depth = 0; depth < 32 && seen.add(at); ++depth) {
            Link link = links.link(at);
            if (link == null || !boxes.containsKey(link.to)) {
                return at;
            }
            at = link.to;
        }
        return id;
    }

    private static HudLayout.Box place(Links links, Map<String, HudLayout.Box> boxes, Map<String, HudLayout.Box> out, String id, Set<String> visiting) {
        HudLayout.Box done = out.get(id);
        if (done != null) {
            return done;
        }
        HudLayout.Box own = boxes.get(id);
        Link link = links.link(id);
        HudLayout.Box result = own;
        if (link != null && boxes.containsKey(link.to) && visiting.add(id) && visiting.size() <= 32 && !visiting.contains(link.to)) {
            HudLayout.Box parent = HudGlue.place(links, boxes, out, link.to, visiting);
            result = HudGlue.beside(parent, own.width, own.height, link);
        }
        out.put(id, result);
        return result;
    }

    public static HudLayout.Box beside(HudLayout.Box parent, int width, int height, Link link) {
        int y;
        int x;
        if (link.side.vertical()) {
            x = HudGlue.along(parent.x, parent.width, width, link.align) + link.offset;
            y = link.side == Side.BELOW ? parent.y + parent.height : parent.y - height;
        } else {
            y = HudGlue.along(parent.y, parent.height, height, link.align) + link.offset;
            x = link.side == Side.RIGHT ? parent.x + parent.width : parent.x - width;
        }
        return new HudLayout.Box(x, y, width, height);
    }

    static int along(int start, int span, int size, Align align) {
        if (align == Align.CENTER) {
            return start + (span - size) / 2;
        }
        return align == Align.END ? start + span - size : start;
    }

    public static int square(String id, Map<String, HudLayout.Box> boxes, Links links, int screenWidth, int screenHeight) {
        HudLayout.Box box = boxes.get(id);
        if (box == null) {
            return 0;
        }
        int mask = HudGlue.docked(box, screenWidth, screenHeight);
        String root = HudGlue.shownRoot(links, boxes, id);
        for (Map.Entry<String, HudLayout.Box> entry : boxes.entrySet()) {
            if (entry.getKey().equals(id) || !HudGlue.shownRoot(links, boxes, entry.getKey()).equals(root)) continue;
            mask |= HudGlue.touching(box, entry.getValue());
        }
        return mask;
    }

    public static int docked(HudLayout.Box box, int screenWidth, int screenHeight) {
        int mask = 0;
        if (box.x <= 0) {
            mask |= 5;
        }
        if (box.x + box.width >= screenWidth) {
            mask |= 0xA;
        }
        if (box.y <= 0) {
            mask |= 3;
        }
        if (box.y + box.height >= screenHeight) {
            mask |= 0xC;
        }
        return mask;
    }

    static int touching(HudLayout.Box box, HudLayout.Box other) {
        boolean sharesRows;
        int mask = 0;
        int right = box.x + box.width;
        int bottom = box.y + box.height;
        boolean sharesColumns = Math.min(right, other.x + other.width) - Math.max(box.x, other.x) > 0;
        boolean bl = sharesRows = Math.min(bottom, other.y + other.height) - Math.max(box.y, other.y) > 0;
        if (sharesColumns && other.y == bottom) {
            mask |= HudGlue.within(box.x, other.x, other.width) ? 4 : 0;
            mask |= HudGlue.within(right, other.x, other.width) ? 8 : 0;
        }
        if (sharesColumns && other.y + other.height == box.y) {
            mask |= HudGlue.within(box.x, other.x, other.width) ? 1 : 0;
            mask |= HudGlue.within(right, other.x, other.width) ? 2 : 0;
        }
        if (sharesRows && other.x == right) {
            mask |= HudGlue.within(box.y, other.y, other.height) ? 2 : 0;
            mask |= HudGlue.within(bottom, other.y, other.height) ? 8 : 0;
        }
        if (sharesRows && other.x + other.width == box.x) {
            mask |= HudGlue.within(box.y, other.y, other.height) ? 1 : 0;
            mask |= HudGlue.within(bottom, other.y, other.height) ? 4 : 0;
        }
        return mask;
    }

    private static boolean within(int point, int start, int size) {
        return point >= start && point <= start + size;
    }

    public static Candidate magnet(Links links, String movingId, HudLayout.Box moving, Map<String, HudLayout.Box> targets, int distance) {
        Candidate best = null;
        for (Map.Entry<String, HudLayout.Box> entry : targets.entrySet()) {
            String to = entry.getKey();
            HudLayout.Box b = entry.getValue();
            if (to.equals(movingId)) continue;
            int columns = Math.min(moving.x + moving.width, b.x + b.width) - Math.max(moving.x, b.x);
            int rows = Math.min(moving.y + moving.height, b.y + b.height) - Math.max(moving.y, b.y);
            if ((float)columns > (float)Math.min(moving.width, b.width) * 0.3f) {
                best = HudGlue.better(best, links, movingId, to, Side.BELOW, moving, b, Math.abs(moving.y - (b.y + b.height)), distance);
                best = HudGlue.better(best, links, movingId, to, Side.ABOVE, moving, b, Math.abs(moving.y + moving.height - b.y), distance);
            }
            if (!((float)rows > (float)Math.min(moving.height, b.height) * 0.3f)) continue;
            best = HudGlue.better(best, links, movingId, to, Side.RIGHT, moving, b, Math.abs(moving.x - (b.x + b.width)), distance);
            best = HudGlue.better(best, links, movingId, to, Side.LEFT, moving, b, Math.abs(moving.x + moving.width - b.x), distance);
        }
        return best;
    }

    private static Candidate better(Candidate best, Links links, String movingId, String to, Side side, HudLayout.Box moving, HudLayout.Box b, int gap, int distance) {
        if (gap > distance || best != null && best.distance <= gap) {
            return best;
        }
        if (links != null && HudGlue.occupant(links, to, side, movingId) != null) {
            return best;
        }
        Align align = HudGlue.nearestAlign(moving, b, side.vertical());
        HudLayout.Box at = HudGlue.beside(b, moving.width, moving.height, new Link(to, side, align, 0));
        return new Candidate(to, side, align, at.x, at.y, gap);
    }

    static Align nearestAlign(HudLayout.Box moving, HudLayout.Box b, boolean vertical) {
        int start = vertical ? moving.x : moving.y;
        int size = vertical ? moving.width : moving.height;
        int otherStart = vertical ? b.x : b.y;
        int otherSize = vertical ? b.width : b.height;
        Align best = Align.START;
        int bestDistance = Integer.MAX_VALUE;
        for (Align align : Align.values()) {
            int distance = Math.abs(HudGlue.along(otherStart, otherSize, size, align) - start);
            if (distance >= bestDistance) continue;
            bestDistance = distance;
            best = align;
        }
        return best;
    }

    public static interface Links {
        public Link link(String var1);

        public void link(String var1, Link var2);

        public Iterable<String> ids();
    }

    public static final class Link {
        public final String to;
        public final Side side;
        public final Align align;
        public final int offset;

        public Link(String to, Side side, Align align, int offset) {
            this.to = to;
            this.side = side == null ? Side.BELOW : side;
            this.align = align == null ? Align.START : align;
            this.offset = Math.max(-4096, Math.min(4096, offset));
        }

        public String toJson() {
            return "{\"to\":\"" + Json.escape(this.to) + "\",\"side\":\"" + this.side.id() + "\",\"align\":\"" + this.align.id() + "\",\"offset\":" + this.offset + "}";
        }

        public static Link read(JsonValue raw) {
            if (raw == null || !raw.isObject()) {
                return null;
            }
            String to = raw.get("to").asString(null);
            Side side = Side.parse(raw.get("side").asString(null));
            if (to == null || to.isEmpty() || to.length() > 64 || side == null) {
                return null;
            }
            return new Link(to, side, Align.parse(raw.get("align").asString(null)), raw.get("offset").asInt(0));
        }

        public boolean equals(Object other) {
            if (!(other instanceof Link)) {
                return false;
            }
            Link that = (Link)other;
            return this.to.equals(that.to) && this.side == that.side && this.align == that.align && this.offset == that.offset;
        }

        public int hashCode() {
            return ((this.to.hashCode() * 31 + this.side.hashCode()) * 31 + this.align.hashCode()) * 31 + this.offset;
        }

        public String toString() {
            return this.side.id() + ":" + this.to;
        }
    }

    public static enum Side {
        BELOW,
        ABOVE,
        RIGHT,
        LEFT;


        public String id() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        public boolean vertical() {
            return this == BELOW || this == ABOVE;
        }

        static Side parse(String text) {
            for (Side side : Side.values()) {
                if (!side.id().equals(text)) continue;
                return side;
            }
            return null;
        }
    }

    public static enum Align {
        START,
        CENTER,
        END;


        public String id() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        static Align parse(String text) {
            for (Align align : Align.values()) {
                if (!align.id().equals(text)) continue;
                return align;
            }
            return START;
        }
    }

    public static final class Candidate {
        public final String to;
        public final Side side;
        public final Align align;
        public final int x;
        public final int y;
        public final int distance;

        Candidate(String to, Side side, Align align, int x, int y, int distance) {
            this.to = to;
            this.side = side;
            this.align = align;
            this.x = x;
            this.y = y;
            this.distance = distance;
        }
    }
}

