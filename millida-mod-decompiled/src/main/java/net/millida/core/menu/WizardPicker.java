/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.millida.core.menu.Ds;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.RoomModeIcons;
import net.millida.core.menu.RoomWizardLogic;
import net.millida.core.menu.RoomsNet;

final class WizardPicker {
    static final float ROW = 64.0f;
    static final float PITCH = 72.0f;
    private static final long TYPING_NANOS = 450000000L;
    private final MenuApp app;
    private String section = "maps";
    private String category = "";
    private String kind = "maps";
    private boolean randomRow;
    private volatile List<String[]> items = Collections.emptyList();
    private volatile int page;
    private volatile boolean more;
    private volatile boolean busy;
    private volatile boolean loaded;
    private volatile int generation;
    private String query = "";
    private long typedAt;
    private boolean dirty;
    private float scroll;
    String chosen = "";
    String chosenInstall = "";
    String chosenIntent = "";
    boolean picked;

    WizardPicker(MenuApp app) {
        this.app = app;
    }

    void open(String kind) {
        this.kind = kind;
        this.section = "pack".equals(kind) ? "modpacks" : "maps";
        this.category = "mini".equals(kind) ? "\u043c\u0438\u043d\u0438-\u0438\u0433\u0440\u044b" : "";
        this.randomRow = "maps".equals(kind);
        this.query = "";
        this.chosen = "";
        this.chosenInstall = "";
        this.chosenIntent = "";
        this.picked = false;
        this.scroll = 0.0f;
        this.reload();
    }

    private void reload() {
        ++this.generation;
        this.items = Collections.emptyList();
        this.page = 0;
        this.more = true;
        this.loaded = false;
        this.busy = false;
        this.dirty = false;
        this.scroll = 0.0f;
        this.next();
    }

    private void next() {
        if (this.busy || !this.more) {
            return;
        }
        this.busy = true;
        final int mine = this.generation;
        final int wanted = this.page + 1;
        this.app.roomsNet().listing(this.section, this.category, this.query, wanted, new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                RoomWizardLogic.CardPage read;
                if (mine != WizardPicker.this.generation) {
                    return;
                }
                RoomWizardLogic.CardPage cardPage = read = ok ? RoomWizardLogic.cards(body, WizardPicker.this.section) : null;
                if (read != null) {
                    ArrayList<String[]> all = new ArrayList<String[]>(WizardPicker.this.items);
                    HashSet<String> seen = new HashSet<String>();
                    for (String[] each : all) {
                        seen.add(each[0]);
                    }
                    for (String[] each : read.items) {
                        if (!seen.add(each[0])) continue;
                        all.add(each);
                    }
                    WizardPicker.this.items = all;
                    WizardPicker.this.page = wanted;
                    WizardPicker.this.more = read.raw >= 20;
                } else {
                    WizardPicker.this.more = false;
                }
                WizardPicker.this.loaded = true;
                WizardPicker.this.busy = false;
            }
        });
    }

    boolean type(char character) {
        if (character < ' ' || character == '\u007f' || this.query.length() >= 40) {
            return true;
        }
        this.query = this.query + character;
        this.typedAt = System.nanoTime();
        this.dirty = true;
        return true;
    }

    boolean backspace() {
        if (!this.query.isEmpty()) {
            this.query = this.query.substring(0, this.query.length() - 1);
            this.typedAt = System.nanoTime();
            this.dirty = true;
        }
        return true;
    }

    boolean scroll(float amount) {
        this.scroll = Math.max(0.0f, this.scroll - amount * 60.0f);
        return true;
    }

    void render(Ds d, float x, float y, float w, float h) {
        if (this.dirty && System.nanoTime() - this.typedAt > 450000000L && (this.query.isEmpty() || this.query.trim().length() >= 2)) {
            this.reload();
        }
        d.plate(x, y, w, 44.0f, 5.0f, -871626489, -14029, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon("search", x + 12.0f, y + 12.0f, 20.0f, -1711803926);
        boolean empty = this.query.isEmpty();
        String shown = empty ? MenuLang.text("menu23.wiz.search") : this.query + (System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
        d.textMid(d.fit(shown, Ds.BOLD, 16.0f, w - 60.0f), x + 42.0f, y + 22.0f, Ds.BOLD, 16.0f, empty ? -1711803926 : -527894);
        float top = y + 56.0f;
        float view = h - 56.0f;
        d.clip(0.0f, top, d.width, view);
        this.app.hits.clip(0.0f, top, d.width, view);
        float ry = top - this.scroll;
        int index = 0;
        if (this.randomRow && this.query.trim().isEmpty()) {
            this.row(d, x, ry, w, MenuLang.text("menu23.wiz.random"), "", "", "", "", true, top, view);
            ry += 72.0f;
        }
        List<String[]> list = this.items;
        for (String[] each : list) {
            if (ry + 64.0f > top && ry < top + view) {
                this.row(d, x, ry, w, each[1], each[2], each[0], each[3], each[4], false, top, view);
            }
            ry += 72.0f;
            ++index;
        }
        if (!this.loaded || this.busy) {
            for (int i = 0; i < (list.isEmpty() ? 4 : 1); ++i) {
                d.notch(x, ry + (float)i * 72.0f, w, 64.0f, 4.0f, 0x14FFFFFF);
            }
            ry += (float)(list.isEmpty() ? 4 : 1) * 72.0f;
        } else if (list.isEmpty()) {
            d.textMid(MenuLang.text("menu23.wiz.nothing"), x, ry + 24.0f, Ds.TEXT, 15.0f, -1711803926);
        }
        float content = ry + this.scroll - top;
        float max = Math.max(0.0f, content - view);
        this.scroll = Math.min(this.scroll, max);
        if (this.more && !this.busy && this.loaded && this.scroll > max - 144.0f) {
            this.next();
        }
        this.app.hits.unclip();
        d.unclip();
    }

    private void row(Ds d, float x, float y, float w, String name, String line, final String id, final String install, final String intent, boolean random, float top, float view) {
        boolean on = this.picked && this.chosen.equals(id);
        boolean hover = this.app.hits.over(x, y, w, 64.0f);
        d.plate(x, y, w, 64.0f, 5.0f, on ? -619570672 : (hover ? -870443245 : -1290531059), on ? -10566067 : 570418376, 2.0f, 0xFFFFFFF, 2.0f, 0x4D000000, 4.0f);
        if (random) {
            d.plate(x + 6.0f, y + 6.0f, 52.0f, 52.0f, 4.0f, -12755093, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("sparkle", x + 18.0f, y + 18.0f, 28.0f, -14029);
        } else {
            d.plate(x + 6.0f, y + 6.0f, 52.0f, 52.0f, 4.0f, -15065829, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            if (!d.modeIcon(RoomModeIcons.code(name, this.kind), x + 10.0f, y + 10.0f, 44.0f)) {
                d.icon("pack".equals(this.kind) ? "box" : "map", x + 18.0f, y + 18.0f, 28.0f, -1711803926);
            }
        }
        d.textMid(d.fit(name, Ds.BOLD, 18.0f, w - 90.0f), x + 72.0f, y + 24.0f, Ds.BOLD, 18.0f, -527894);
        if (!line.isEmpty()) {
            d.textMid(d.fit(line, Ds.TEXT, 14.0f, w - 90.0f), x + 72.0f, y + 46.0f, Ds.TEXT, 14.0f, -1711803926);
        }
        float visibleTop = Math.max(y, top);
        float visibleBottom = Math.min(y + 64.0f, top + view);
        if (visibleBottom > visibleTop) {
            this.app.hits.add(x, visibleTop, w, visibleBottom - visibleTop, new Runnable(){

                @Override
                public void run() {
                    WizardPicker.this.chosen = id;
                    WizardPicker.this.chosenInstall = install;
                    WizardPicker.this.chosenIntent = intent;
                    WizardPicker.this.picked = true;
                }
            });
        }
    }
}

