/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.inventory.InventoryKit;
import net.millida.core.hud.inventory.ItemFilter;
import net.millida.core.i18n.Lang;

public final class InventorySearch {
    public static final int KEY_A = 65;
    public static final int KEY_C = 67;
    public static final int KEY_F = 70;
    public static final int KEY_V = 86;
    public static final int KEY_X = 88;
    public static final int KEY_ESCAPE = 256;
    public static final int KEY_ENTER = 257;
    public static final int KEY_BACKSPACE = 259;
    public static final int KEY_DELETE = 261;
    public static final int KEY_RIGHT = 262;
    public static final int KEY_LEFT = 263;
    public static final int KEY_HOME = 268;
    public static final int KEY_END = 269;
    public static final int KEY_KP_ENTER = 335;
    public static final int MOD_CONTROL = 2;
    public static final int BUTTON_LEFT = 0;
    public static final int BUTTON_RIGHT = 1;
    public static final String KEY_OPTION = "key";
    public static final String CTRL_OPTION = "ctrl";
    public static final String LORE_OPTION = "lore";
    public static final String DIM_OPTION = "dim";
    public static final int FIELD_HEIGHT = 14;
    static final int FIELD_GAP = 4;
    static final int FIELD_PAD = 4;
    static final int MAX_LENGTH = 48;
    static final int CACHE_LIMIT = 512;
    static final long BLINK_MILLIS = 530L;
    static final int FIELD_FILL = -16777216;
    static final int FIELD_EDGE = -6250336;
    static final int FIELD_EDGE_FOCUSED = -1;
    static final int FIELD_TEXT = -2039584;
    static final int FIELD_HINT = -8355712;
    static final int FIELD_SELECTION = -16776961;
    static final int DIM_RGB = 0x101010;
    static final int SLOT_SIZE = 16;
    private static final InventorySearch SHARED = new InventorySearch();
    private WeakReference<Object> screen = new WeakReference<Object>(null);
    private final StringBuilder text = new StringBuilder();
    private final Map<Object, String> cache = new IdentityHashMap<Object, String>();
    private ItemFilter filter = ItemFilter.NONE;
    private boolean cachedLore;
    private boolean focused;
    private boolean selected;
    private boolean swallowChar;
    private boolean placed;
    private int fieldLeft;
    private int fieldTop;
    private int fieldRight;
    private int fieldBottom;

    public static InventorySearch shared() {
        return SHARED;
    }

    public void screen(Object current) {
        if (this.screen.get() != current) {
            this.reset();
            this.screen = new WeakReference<Object>(current);
        }
    }

    public void reset() {
        this.focused = false;
        this.selected = false;
        this.swallowChar = false;
        this.placed = false;
        this.text.setLength(0);
        this.filter = ItemFilter.NONE;
        this.cache.clear();
    }

    public boolean key(int key, int mods, int trigger, boolean needCtrl, boolean editingElsewhere) {
        boolean triggered;
        boolean ctrl = (mods & 2) != 0;
        boolean bl = triggered = key == trigger && (ctrl || !needCtrl);
        if (!this.focused) {
            if (triggered && !editingElsewhere) {
                this.focused = true;
                this.selected = this.text.length() > 0;
                this.swallowChar = !ctrl;
                return true;
            }
            if (key == 256 && this.text.length() > 0) {
                this.clear();
                return true;
            }
            return false;
        }
        if (key == 256) {
            if (this.text.length() > 0) {
                this.clear();
            } else {
                this.focused = false;
            }
        } else if (key == 257 || key == 335) {
            this.focused = false;
            this.selected = false;
        } else if (key == 259 || key == 261) {
            if (this.selected) {
                this.clear();
            } else if (key == 259) {
                this.erase(ctrl);
            }
        } else if (ctrl && key == 65) {
            this.selected = this.text.length() > 0;
        } else if (ctrl && key == 67) {
            this.copy();
        } else if (ctrl && key == 88) {
            this.copy();
            this.clear();
        } else if (ctrl && key == 86) {
            if (this.selected) {
                this.clear();
            }
            this.insert(Clipboard.get());
        } else if (key == 263 || key == 262 || key == 268 || key == 269) {
            this.selected = false;
        } else if (triggered) {
            this.selected = this.text.length() > 0;
        }
        return true;
    }

    public boolean typed(int codepoint) {
        if (!this.focused) {
            return false;
        }
        if (this.swallowChar) {
            this.swallowChar = false;
            return true;
        }
        if (!Character.isISOControl(codepoint) && Character.isValidCodePoint(codepoint)) {
            if (this.selected) {
                this.clear();
            }
            this.insert(new String(Character.toChars(codepoint)));
        }
        return true;
    }

    public boolean click(double x, double y, int button) {
        boolean inside;
        boolean bl = inside = this.placed && x >= (double)this.fieldLeft && x < (double)this.fieldRight && y >= (double)this.fieldTop && y < (double)this.fieldBottom;
        if (!inside) {
            this.focused = false;
            this.selected = false;
            return false;
        }
        if (button == 1) {
            this.clear();
        } else {
            this.selected = false;
        }
        this.focused = true;
        return true;
    }

    public void place(int left, int top, int right, int bottom) {
        this.fieldLeft = left;
        this.fieldTop = top;
        this.fieldRight = right;
        this.fieldBottom = bottom;
        this.placed = true;
    }

    public void frame() {
        this.swallowChar = false;
    }

    private void copy() {
        if (this.text.length() > 0) {
            Clipboard.set(this.text.toString());
        }
    }

    private void clear() {
        this.selected = false;
        this.text.setLength(0);
        this.filter = ItemFilter.NONE;
    }

    private void erase(boolean word) {
        int end = this.text.length();
        if (end == 0) {
            return;
        }
        if (!word) {
            this.text.setLength(this.text.offsetByCodePoints(end, -1));
        } else {
            int at;
            for (at = end; at > 0 && this.text.charAt(at - 1) == ' '; --at) {
            }
            while (at > 0 && this.text.charAt(at - 1) != ' ') {
                --at;
            }
            this.text.setLength(at);
        }
        this.filter = ItemFilter.of(this.text.toString());
    }

    private void insert(String raw) {
        int codepoint;
        if (raw == null) {
            return;
        }
        for (int i = 0; i < raw.length(); i += Character.charCount(codepoint)) {
            codepoint = raw.codePointAt(i);
            if (this.text.codePointCount(0, this.text.length()) >= 48) break;
            if (Character.isISOControl(codepoint)) continue;
            this.text.appendCodePoint(codepoint);
        }
        this.filter = ItemFilter.of(this.text.toString());
    }

    public boolean filtering() {
        return !this.filter.empty();
    }

    public boolean focused() {
        return this.focused;
    }

    public boolean selected() {
        return this.selected;
    }

    public String text() {
        return this.text.toString();
    }

    public Verdict verdict(Object stack, Source source, boolean lore) {
        String haystack;
        if (this.filter.empty()) {
            return Verdict.NONE;
        }
        if (stack == null || source == null) {
            return Verdict.MISS;
        }
        if (lore != this.cachedLore || this.cache.size() > 512) {
            this.cache.clear();
            this.cachedLore = lore;
        }
        if ((haystack = this.cache.get(stack)) == null) {
            haystack = source.describe(lore);
            this.cache.put(stack, haystack == null ? "" : haystack);
        }
        return this.filter.matches(haystack) ? Verdict.HIT : Verdict.MISS;
    }

    static int trigger(ModuleState state) {
        String binding = state.text(KEY_OPTION);
        if (KeyBinding.valid(binding) && "glfw".equals(KeyBinding.space(binding))) {
            return KeyBinding.code(binding);
        }
        return 70;
    }

    static String shortcut(ModuleState state) {
        String key = KeyBinding.glfwName(InventorySearch.trigger(state));
        return state.bool(CTRL_OPTION) ? "Ctrl+" + key : key;
    }

    private static ModuleState on() {
        return HudHooks.active("inventory_search") ? HudHooks.state("inventory_search") : null;
    }

    public static boolean onKey(Object screen, int key, int mods, boolean editingElsewhere) {
        ModuleState state = InventorySearch.on();
        if (state == null) {
            SHARED.reset();
            return false;
        }
        SHARED.screen(screen);
        return SHARED.key(SdlKeys.fromGame(key), mods, InventorySearch.trigger(state), state.bool(CTRL_OPTION), editingElsewhere);
    }

    public static boolean onChar(Object screen, int codepoint) {
        if (InventorySearch.on() == null) {
            return false;
        }
        SHARED.screen(screen);
        return SHARED.typed(codepoint);
    }

    public static boolean onClick(Object screen, double x, double y, int button) {
        if (InventorySearch.on() == null) {
            return false;
        }
        SHARED.screen(screen);
        if (button == 0 && InventoryKit.click(x, y)) {
            return true;
        }
        return SHARED.click(x, y, button);
    }

    public static Verdict check(Object stack, Source source) {
        ModuleState state = InventorySearch.on();
        if (state == null) {
            return Verdict.NONE;
        }
        Verdict found = SHARED.verdict(stack, source, state.bool(LORE_OPTION));
        return found == Verdict.NONE && stack != null && InventoryKit.wanted(source) ? Verdict.HIT : found;
    }

    public static boolean filtering(Object screen) {
        if (InventorySearch.on() == null) {
            return false;
        }
        SHARED.screen(screen);
        return SHARED.filtering() || InventoryKit.marking();
    }

    public static void paintSlot(HudCanvas canvas, int x, int y, Verdict verdict) {
        if (verdict == Verdict.MISS) {
            ModuleState state = InventorySearch.on();
            int dim = state == null ? 0 : Math.max(0, Math.min(100, state.integer(DIM_OPTION)));
            int alpha = Math.round((float)dim * 255.0f / 100.0f);
            canvas.fill(x, y, x + 16, y + 16, alpha << 24 | 0x101010);
        } else if (verdict == Verdict.HIT) {
            int edge = -10566067;
            canvas.fill(x, y, x + 16, y + 1, edge);
            canvas.fill(x, y + 16 - 1, x + 16, y + 16, edge);
            canvas.fill(x, y + 1, x + 1, y + 16 - 1, edge);
            canvas.fill(x + 16 - 1, y + 1, x + 16, y + 16 - 1, edge);
        }
    }

    public static int fieldTop(int containerTop) {
        int above = containerTop - 14 - 4;
        return Math.max(4, above);
    }

    public static void paintField(HudCanvas canvas, Object screen, int left, int containerTop, int width, long now) {
        ModuleState state = InventorySearch.on();
        if (state == null) {
            return;
        }
        SHARED.screen(screen);
        SHARED.frame();
        SHARED.paint(canvas, left, InventorySearch.fieldTop(containerTop), width, InventorySearch.shortcut(state), now);
        InventoryKit.paint(canvas, left, containerTop, now);
    }

    void paint(HudCanvas canvas, int left, int top, int width, String shortcut, long now) {
        int right = left + width;
        int bottom = top + 14;
        this.place(left, top, right, bottom);
        canvas.fill(left, top, right, bottom, this.focused ? -1 : -6250336);
        canvas.fill(left + 1, top + 1, right - 1, bottom - 1, -16777216);
        int textX = left + 4;
        int textY = top + 3;
        int room = width - 8;
        String shown = InventorySearch.fit(canvas, this.text.toString(), room, true);
        if (shown.isEmpty()) {
            String hint = this.focused ? Lang.tr("hud.inventory_search.placeholder") : Lang.tr("hud.inventory_search.hint", shortcut);
            canvas.text(InventorySearch.fit(canvas, hint, room, false), textX, textY, -8355712);
        } else {
            if (this.selected) {
                canvas.fill(textX - 1, textY - 1, textX + canvas.textWidth(shown) + 1, textY + 9, -16776961);
            }
            canvas.text(shown, textX, textY, -2039584);
        }
        if (this.focused && !this.selected && now / 530L % 2L == 0L) {
            int caretX = textX + (shown.isEmpty() ? 0 : canvas.textWidth(shown) + 1);
            canvas.fill(caretX, textY - 1, caretX + 1, textY + 9, -2039584);
        }
    }

    static String fit(HudCanvas canvas, String text, int room, boolean keepTail) {
        String out = text;
        while (!out.isEmpty() && canvas.textWidth(out) > room) {
            out = keepTail ? out.substring(out.offsetByCodePoints(0, 1)) : out.substring(0, out.offsetByCodePoints(out.length(), -1));
        }
        return out;
    }

    public static enum Verdict {
        NONE,
        HIT,
        MISS;

    }

    public static interface Source {
        public String describe(boolean var1);
    }
}

