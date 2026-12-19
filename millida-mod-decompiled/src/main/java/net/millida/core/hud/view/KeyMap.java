/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.GameKeys;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.SettingsPage;
import net.millida.core.i18n.Lang;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class KeyMap {
    static final int NONE = Integer.MIN_VALUE;
    private static final float COLUMNS = 26.6f;
    private static final float ROWS = 6.4f;
    private static final float MOUSE_AT = 23.4f;
    private static final float ROW_LIST = 38.0f;
    private static final int FREE = -13947340;
    private static final int GAME = -13021077;
    private static final int MOD = -9810033;
    private static final int OWN = -12939474;
    private static final int CLASH = -6540236;
    private static final float[][] KEYS = KeyMap.keys();
    private int chosen = Integer.MIN_VALUE;

    KeyMap() {
    }

    void choose(int code) {
        this.chosen = code;
    }

    private static float[][] keys() {
        ArrayList<float[]> out = new ArrayList<float[]>();
        out.add(new float[]{256.0f, 0.0f, 0.0f, 1.0f});
        for (int i = 0; i < 12; ++i) {
            out.add(new float[]{290 + i, (float)(2 + i) + (float)(i / 4) * 0.5f, 0.0f, 1.0f});
        }
        KeyMap.row(out, 1, 0.0f, new int[]{96, 49, 50, 51, 52, 53, 54, 55, 56, 57, 48, 45, 61}, 1.0f, 259, 2.0f);
        out.add(new float[]{258.0f, 0.0f, 2.0f, 1.5f});
        KeyMap.row(out, 2, 1.5f, new int[]{81, 87, 69, 82, 84, 89, 85, 73, 79, 80, 91, 93}, 1.0f, 92, 1.5f);
        out.add(new float[]{280.0f, 0.0f, 3.0f, 1.75f});
        KeyMap.row(out, 3, 1.75f, new int[]{65, 83, 68, 70, 71, 72, 74, 75, 76, 59, 39}, 1.0f, 257, 2.25f);
        out.add(new float[]{340.0f, 0.0f, 4.0f, 2.25f});
        KeyMap.row(out, 4, 2.25f, new int[]{90, 88, 67, 86, 66, 78, 77, 44, 46, 47}, 1.0f, 344, 2.75f);
        KeyMap.row(out, 5, 0.0f, new int[]{341, 343, 342}, 1.25f, 32, 6.25f);
        KeyMap.row(out, 5, 10.0f, new int[]{346, 347, 348}, 1.25f, 345, 1.25f);
        int[] nav = new int[]{260, 268, 266, 261, 269, 267};
        for (int i = 0; i < nav.length; ++i) {
            out.add(new float[]{nav[i], 15.4f + (float)(i % 3), 1 + i / 3, 1.0f});
        }
        out.add(new float[]{265.0f, 16.4f, 4.0f, 1.0f});
        out.add(new float[]{263.0f, 15.4f, 5.0f, 1.0f});
        out.add(new float[]{264.0f, 16.4f, 5.0f, 1.0f});
        out.add(new float[]{262.0f, 17.4f, 5.0f, 1.0f});
        int[] pad = new int[]{282, 331, 332, 333, 327, 328, 329, 334, 324, 325, 326, Integer.MIN_VALUE, 321, 322, 323, 335};
        for (int i = 0; i < pad.length; ++i) {
            if (pad[i] == Integer.MIN_VALUE) continue;
            out.add(new float[]{pad[i], 18.8f + (float)(i % 4), 1 + i / 4, 1.0f});
        }
        out.add(new float[]{320.0f, 18.8f, 5.0f, 2.0f});
        out.add(new float[]{330.0f, 20.8f, 5.0f, 1.0f});
        return (float[][])out.toArray(new float[0][]);
    }

    private static void row(List<float[]> out, int row, float from, int[] codes, float width, int last, float lastW) {
        float x = from;
        for (int code : codes) {
            out.add(new float[]{code, x, row, width});
            x += width;
        }
        out.add(new float[]{last, x, row, lastW});
    }

    static Map<Integer, List<Use>> uses(Hud hud, HudInterface host, long now) {
        HashMap<Integer, List<Use>> out = new HashMap<Integer, List<Use>>();
        for (float[] key : KEYS) {
            int code = (int)key[0];
            if (host == null || !host.isMenuKey(code)) continue;
            KeyMap.add(out, code, new Use(Lang.tr("menu.settings.menu_key"), "FabiClient", null, null));
        }
        java.util.Iterator object = hud.registry().modules().iterator();
        while (object.hasNext()) {
            HudModule module = (HudModule)object.next();
            ModuleState state = hud.state(module.id());
            if (state == null || !hud.listed(module)) continue;
            if (module.bindable()) {
                KeyMap.bound(out, state.toggleKey(), new Use(ModuleText.name(module), "FabiClient", module.id(), null));
            }
            for (HudOption option : module.allOptions()) {
                if (!(option instanceof HudOption.Key) || !option.visible()) continue;
                KeyMap.bound(out, state.text(option.id), new Use(ModuleText.name(module) + " \u00b7 " + ModuleText.option(module, option), "FabiClient", module.id(), option.id));
            }
        }
        for (GameKeys.Key key : GameKeys.current(now)) {
            if (key.chord) continue;
            KeyMap.add(out, key.code < 0 ? key.code : SdlKeys.fromGame(key.code), new Use(key.action, key.owner, null, null));
        }
        return out;
    }

    private static void bound(Map<Integer, List<Use>> out, String binding, Use use) {
        if (KeyBinding.valid(binding) && "glfw".equals(KeyBinding.space(binding))) {
            KeyMap.add(out, KeyBinding.code(binding), use);
        }
    }

    private static void add(Map<Integer, List<Use>> out, int code, Use use) {
        List<Use> known = out.get(code);
        if (known == null) {
            known = new ArrayList<Use>();
            out.put(code, known);
        }
        for (Use each : known) {
            if (!each.label.equals(use.label) || !each.owner.equals(use.owner)) continue;
            return;
        }
        known.add(use);
    }

    private static int tone(List<Use> uses) {
        if (uses == null || uses.isEmpty()) {
            return -13947340;
        }
        if (uses.size() > 1) {
            return -6540236;
        }
        String owner = uses.get((int)0).owner;
        return "FabiClient".equals(owner) ? -12939474 : ("Minecraft".equals(owner) ? -13021077 : -9810033);
    }

    static String cap(int code) {
        switch (code) {
            case 256: {
                return "Esc";
            }
            case 257: {
                return "Enter";
            }
            case 259: {
                return "\u2190";
            }
            case 280: {
                return "Caps";
            }
            case 340: {
                return "Shift";
            }
            case 344: {
                return "Shift";
            }
            case 341: {
                return "Ctrl";
            }
            case 345: {
                return "Ctrl";
            }
            case 342: {
                return "Alt";
            }
            case 346: {
                return "Alt";
            }
            case 343: {
                return "Win";
            }
            case 347: {
                return "Win";
            }
            case 348: {
                return "\u2261";
            }
            case 260: {
                return "Ins";
            }
            case 261: {
                return "Del";
            }
            case 266: {
                return "PgU";
            }
            case 267: {
                return "PgD";
            }
            case 282: {
                return "Num";
            }
            case 265: {
                return "\u2191";
            }
            case 264: {
                return "\u2193";
            }
            case 263: {
                return "\u2190";
            }
            case 262: {
                return "\u2192";
            }
            case 330: {
                return ".";
            }
            case 331: {
                return "/";
            }
            case 332: {
                return "*";
            }
            case 333: {
                return "-";
            }
            case 334: {
                return "+";
            }
            case 335: {
                return "Ent";
            }
        }
        if (code >= 320 && code <= 329) {
            return String.valueOf(code - 320);
        }
        return KeyBinding.glfwName(code);
    }

    private static String name(int code) {
        if (code <= GameKeys.mouse(0)) {
            return Lang.tr("menu.keymap.mouse", GameKeys.mouse(0) - code + 1);
        }
        String cap = KeyMap.cap(code);
        return code >= 320 && code <= 335 ? "Num " + cap : (code == 344 || code == 345 || code == 346 ? KeyBinding.glfwName(code) : cap);
    }

    private List<Use> listed(Map<Integer, List<Use>> uses) {
        List<Use> found = uses.get(this.chosen);
        return found == null ? Collections.emptyList() : found;
    }

    float draw(final HudMenu menu, HudCanvas canvas, MenuLook look, float x, float y, float width, Map<Integer, List<Use>> uses, SettingsPage page, int mouseX, int mouseY, long now) {
        float unit = width / 26.6f;
        for (float[] key : KEYS) {
            float row = key[2] == 0.0f ? 0.0f : key[2] + 0.35f;
            this.key(menu, canvas, look, (int)key[0], KeyMap.cap((int)key[0]), x + key[1] * unit, y + row * unit, key[3] * unit, unit, uses, page, mouseX, mouseY, now);
        }
        this.mouse(menu, canvas, look, x + 23.4f * unit, y + 1.35f * unit, unit, uses, page, mouseX, mouseY, now);
        float ly = y + unit * 6.4f + look.u(8.0f);
        float lx = x;
        lx = KeyMap.legend(canvas, look, lx, ly, -12939474, "FabiClient");
        lx = KeyMap.legend(canvas, look, lx, ly, -13021077, "Minecraft");
        lx = KeyMap.legend(canvas, look, lx, ly, -9810033, Lang.tr("menu.keymap.mods"));
        KeyMap.legend(canvas, look, lx, ly, -6540236, Lang.tr("menu.keymap.clash"));
        ly += look.u(30.0f);
        List<Use> found = this.listed(uses);
        if (found.isEmpty()) {
            String hint = this.chosen == Integer.MIN_VALUE ? Lang.tr("menu.keymap.hint") : Lang.tr("menu.keymap.free", KeyMap.name(this.chosen));
            Type.draw(canvas, hint, x, ly, Type.Face.REGULAR, look.u(13.0f), -1460801554);
            return ly + look.u(38.0f);
        }
        Type.draw(canvas, KeyMap.name(this.chosen), x, ly, Type.Face.BOLD, look.u(15.0f), -1183762);
        ly += look.u(26.0f);
        for (int i = 0; i < found.size(); ++i) {
            final Use use = found.get(i);
            boolean waiting = use.module != null && menu.capturingKey(use.module, use.option);
            page.useLine(canvas, look, x, ly, width, use.label, use.module == null ? use.owner : (waiting ? Lang.tr("menu.module.press_key") : Lang.tr("menu.keymap.change")), use.module != null, waiting, "keymap:" + i, mouseX, mouseY, now, use.module == null ? null : new Runnable(){

                @Override
                public void run() {
                    menu.captureKey(use.module, use.option);
                }
            });
            ly += look.u(38.0f);
        }
        return ly;
    }

    private static float legend(HudCanvas canvas, MenuLook look, float x, float y, int tone, String text) {
        float box = look.u(12.0f);
        Gfx.roundRect(canvas, x, y + look.u(2.0f), box, box, look.u(2.0f), tone);
        float tx = x + box + look.u(6.0f);
        Type.draw(canvas, text, tx, y, Type.Face.REGULAR, look.u(12.0f), -1460801554);
        return tx + Type.width(canvas, text, Type.Face.REGULAR, look.u(12.0f)) + look.u(16.0f);
    }

    private void key(HudMenu menu, HudCanvas canvas, MenuLook look, final int code, String label, float x, float y, float w, float h, Map<Integer, List<Use>> uses, SettingsPage page, int mouseX, int mouseY, long now) {
        float gap = Math.max(1.0f, h * 0.06f);
        float kx = x + gap;
        float ky = y + gap;
        float kw = w - gap * 2.0f;
        float kh = h - gap * 2.0f;
        boolean over = Hits.over(mouseX, mouseY, Math.round(kx), Math.round(ky), Math.round(kw), Math.round(kh));
        float lit = menu.hover("km:" + code, over, now);
        int tone = KeyMap.tone(uses.get(code));
        if (this.chosen == code) {
            Gfx.roundRect(canvas, kx - gap, ky - gap, kw + gap * 2.0f, kh + gap * 2.0f, look.u(4.0f), -1183762);
        }
        Gfx.roundRect(canvas, kx, ky, kw, kh, look.u(3.0f), HudMenu.mix(tone, -1, lit * 0.18f));
        float size = Math.min(look.u(12.0f), kh * 0.42f);
        float tw = Type.width(canvas, label, Type.Face.BOLD, size);
        if (tw > kw - 2.0f) {
            size *= (kw - 2.0f) / tw;
            tw = kw - 2.0f;
        }
        Type.draw(canvas, label, kx + (kw - tw) / 2.0f, ky + (kh - size * 1.2f) / 2.0f, Type.Face.BOLD, size, tone == -13947340 ? -1460801554 : -1183762);
        page.keyHit(kx, ky, kw, kh, new Runnable(){

            @Override
            public void run() {
                KeyMap.this.chosen = KeyMap.this.chosen == code ? Integer.MIN_VALUE : code;
            }
        });
    }

    private void mouse(HudMenu menu, HudCanvas canvas, MenuLook look, float x, float y, float unit, Map<Integer, List<Use>> uses, SettingsPage page, int mouseX, int mouseY, long now) {
        float w = unit * 3.0f;
        Gfx.roundRect(canvas, x, y, w, unit * 5.0f, unit * 0.7f, -15000029);
        this.key(menu, canvas, look, GameKeys.mouse(0), "1", x, y, unit * 1.15f, unit * 1.8f, uses, page, mouseX, mouseY, now);
        this.key(menu, canvas, look, GameKeys.mouse(2), "3", x + unit * 1.15f, y + unit * 0.2f, unit * 0.7f, unit * 1.4f, uses, page, mouseX, mouseY, now);
        this.key(menu, canvas, look, GameKeys.mouse(1), "2", x + unit * 1.85f, y, unit * 1.15f, unit * 1.8f, uses, page, mouseX, mouseY, now);
        this.key(menu, canvas, look, GameKeys.mouse(4), "5", x, y + unit * 2.0f, unit * 0.9f, unit * 0.9f, uses, page, mouseX, mouseY, now);
        this.key(menu, canvas, look, GameKeys.mouse(3), "4", x, y + unit * 2.95f, unit * 0.9f, unit * 0.9f, uses, page, mouseX, mouseY, now);
    }

    static final class Use {
        final String label;
        final String owner;
        final String module;
        final String option;

        Use(String label, String owner, String module, String option) {
            this.label = label;
            this.owner = owner;
            this.module = module;
            this.option = option;
        }
    }
}

