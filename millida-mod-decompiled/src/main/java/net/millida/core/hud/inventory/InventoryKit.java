/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.inventory.InventorySearch;
import net.millida.core.hud.inventory.ItemFilter;
import net.millida.core.i18n.Lang;

public final class InventoryKit {
    public static final String ON = "kit";
    public static final String SAVE = "kitSave";
    public static final String ITEMS = "kitItems";
    public static final int TEXT_LENGTH = 2000;
    static final int ROWS = 9;
    static final int ROW = 18;
    static final int PAD = 5;
    static final int GAP = 6;
    static final int MIN_WIDTH = 34;
    static final int MAX_WIDTH = 124;
    static final int BUTTON = 14;
    static final long CONFIRM_MILLIS = 2500L;
    private static final String[] NAMED = new String[]{"potion", "splash_potion", "lingering_potion", "tipped_arrow"};
    private static final int FILL = -535817706;
    private static final int EDGE = -12959929;
    private static final int MUTED = -6643544;
    private static int[] button;
    private static long askedAt;
    private static String parsedFrom;
    private static List<Line> parsed;
    private static HudSnapshot missingFrom;
    private static String missingOf;
    private static long missingAt;
    private static List<Line> missing;

    private InventoryKit() {
    }

    static boolean named(String id) {
        for (String each : NAMED) {
            if (!id.equals(each)) continue;
            return true;
        }
        return false;
    }

    static List<Line> of(HudSnapshot game) {
        LinkedHashMap<String, Line> lines = new LinkedHashMap<String, Line>();
        InventoryKit.add(lines, game.hotbar);
        InventoryKit.add(lines, game.storage);
        InventoryKit.add(lines, game.armor);
        InventoryKit.add(lines, new HudSnapshot.Item[]{game.offHand});
        return new ArrayList<Line>(lines.values());
    }

    private static void add(Map<String, Line> lines, HudSnapshot.Item[] items) {
        for (HudSnapshot.Item item : items) {
            if (item == null || item.id == null || item.id.isEmpty() || item.count <= 0) continue;
            Line line = new Line(item.id, item.name, item.count);
            Line known = lines.get(line.key());
            lines.put(line.key(), known == null ? line : new Line(known.id, known.name, known.count + item.count));
        }
    }

    static String write(List<Line> lines) {
        StringBuilder out = new StringBuilder();
        for (Line line : lines) {
            String each = line.id + "*" + line.count + "*" + InventoryKit.clean(line.name);
            if (out.length() + each.length() + 1 > 2000) break;
            if (out.length() > 0) {
                out.append(';');
            }
            out.append(each);
        }
        return out.toString();
    }

    private static String clean(String name) {
        return name.replace(';', ' ').replace('*', ' ').trim();
    }

    static List<Line> read(String text) {
        ArrayList<Line> out = new ArrayList<Line>();
        if (text == null || text.isEmpty()) {
            return out;
        }
        for (String each : text.split(";")) {
            String[] parts = each.split("\\*", 3);
            if (parts.length < 3 || parts[0].isEmpty()) continue;
            try {
                int count = Integer.parseInt(parts[1]);
                if (count <= 0) continue;
                out.add(new Line(parts[0], parts[2], count));
            }
            catch (NumberFormatException unreadable) {
                // empty catch block
            }
        }
        return out;
    }

    static List<Line> missing(List<Line> kit, List<Line> carried) {
        LinkedHashMap<String, Integer> have = new LinkedHashMap<String, Integer>();
        for (Line line : carried) {
            have.put(line.key(), line.count);
        }
        ArrayList<Line> out = new ArrayList<Line>();
        for (Line line : kit) {
            Integer known = (Integer)have.get(line.key());
            int lack = line.count - (known == null ? 0 : known);
            if (lack <= 0) continue;
            out.add(new Line(line.id, line.name, lack));
        }
        return out;
    }

    static boolean among(List<Line> lines, String haystack) {
        if (haystack == null || haystack.isEmpty()) {
            return false;
        }
        for (Line line : lines) {
            if (!haystack.endsWith(ItemFilter.haystack(InventoryKit.full(line.id))) || InventoryKit.named(line.id) && !haystack.contains(ItemFilter.haystack(line.name))) continue;
            return true;
        }
        return false;
    }

    private static ModuleState on() {
        ModuleState state = HudHooks.active("inventory_search") ? HudHooks.state("inventory_search") : null;
        return state != null && state.bool(ON) ? state : null;
    }

    public static void save() {
        Hud hud = HudHooks.hud();
        ModuleState state = HudHooks.state("inventory_search");
        if (hud == null || state == null || !hud.game().inWorld) {
            return;
        }
        state.set(ITEMS, InventoryKit.write(InventoryKit.of(hud.game())));
        hud.save();
    }

    private static List<Line> kit(ModuleState state) {
        String text = state.text(ITEMS);
        if (!text.equals(parsedFrom)) {
            parsedFrom = text;
            parsed = InventoryKit.read(text);
            missingOf = null;
        }
        return parsed;
    }

    private static List<Line> lacking(ModuleState state, long now) {
        Hud hud = HudHooks.hud();
        List<Line> kit = InventoryKit.kit(state);
        if (hud == null || kit.isEmpty()) {
            return Collections.emptyList();
        }
        HudSnapshot game = hud.game();
        if (game != missingFrom || !parsedFrom.equals(missingOf) || now - missingAt > 50L || now < missingAt) {
            missingFrom = game;
            missingOf = parsedFrom;
            missingAt = now;
            missing = InventoryKit.missing(kit, InventoryKit.of(game));
        }
        return missing;
    }

    public static boolean marking() {
        ModuleState state = InventoryKit.on();
        return state != null && !InventoryKit.lacking(state, System.currentTimeMillis()).isEmpty();
    }

    static boolean wanted(InventorySearch.Source source) {
        ModuleState state = InventoryKit.on();
        return state != null && source != null && InventoryKit.among(InventoryKit.lacking(state, System.currentTimeMillis()), source.describe(false));
    }

    static boolean click(double x, double y) {
        ModuleState state = InventoryKit.on();
        if (state == null || button == null || x < (double)button[0] || x >= (double)button[2] || y < (double)button[1] || y >= (double)button[3]) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (InventoryKit.kit(state).isEmpty() || now - askedAt < 2500L) {
            InventoryKit.save();
            askedAt = -4611686018427387904L;
        } else {
            askedAt = now;
        }
        return true;
    }

    static void paint(HudCanvas canvas, int containerLeft, int containerTop, long now) {
        button = null;
        ModuleState state = InventoryKit.on();
        if (state == null) {
            return;
        }
        int width = Math.min(124, containerLeft - 12);
        if (width < 34) {
            return;
        }
        boolean wide = width >= 72;
        List<Line> kit = InventoryKit.kit(state);
        List<Line> lacking = InventoryKit.lacking(state, now);
        int rows = Math.min(9, lacking.size());
        int rest = lacking.size() - rows;
        int height = 17 + rows * 18 + (rest > 0 ? 11 : 0) + (wide ? 17 : 0) + 5;
        int left = containerLeft - 6 - width;
        int top = Math.max(4, containerTop);
        canvas.fill(left, top, left + width, top + height, -12959929);
        canvas.fill(left + 1, top + 1, left + width - 1, top + height - 1, -535817706);
        String title = kit.isEmpty() ? Lang.tr("hud.kit.empty") : (lacking.isEmpty() ? Lang.tr("hud.kit.complete") : Lang.tr("hud.kit.missing"));
        canvas.text(InventorySearch.fit(canvas, title, width - 10, false), left + 5, top + 5, lacking.isEmpty() && !kit.isEmpty() ? -10566067 : -1);
        int y = top + 5 + 12;
        for (int i = 0; i < rows; ++i) {
            Line line = lacking.get(i);
            Object stack = canvas.itemStack(InventoryKit.resource(line.id));
            if (stack != null) {
                canvas.item(stack, left + 5, y);
            }
            String count = "\u00d7" + line.count;
            int countX = left + width - 5 - canvas.textWidth(count);
            canvas.text(count, countX, y + 4, -11170);
            int nameX = left + 5 + 19;
            if (wide && countX - nameX > 12) {
                canvas.text(InventorySearch.fit(canvas, line.name, countX - nameX - 3, false), nameX, y + 4, -1);
            }
            y += 18;
        }
        if (rest > 0) {
            canvas.text(Lang.tr("hud.kit.more", rest), left + 5, y + 1, -6643544);
            y += 11;
        }
        if (wide) {
            boolean asking = now - askedAt < 2500L;
            button = new int[]{left + 5, y += 3, left + width - 5, y + 14};
            canvas.fill(button[0], button[1], button[2], button[3], asking ? -9753813 : -14012875);
            String label = InventorySearch.fit(canvas, Lang.tr(asking ? "hud.kit.confirm" : "hud.kit.remember"), button[2] - button[0] - 4, false);
            canvas.text(label, (button[0] + button[2] - canvas.textWidth(label)) / 2, y + 3, -1);
        }
    }

    static String resource(String id) {
        return InventoryKit.full(id).replaceFirst("[.]", ":");
    }

    private static String full(String id) {
        return id.indexOf(46) >= 0 ? id : "minecraft." + id;
    }

    static {
        askedAt = -4611686018427387904L;
        parsed = Collections.emptyList();
        missing = Collections.emptyList();
    }

    static final class Line {
        final String id;
        final String name;
        final int count;

        Line(String id, String name, int count) {
            this.id = id;
            this.name = name;
            this.count = count;
        }

        String key() {
            return InventoryKit.named(this.id) ? this.id + "|" + this.name.toLowerCase(Locale.ROOT) : this.id;
        }
    }
}

