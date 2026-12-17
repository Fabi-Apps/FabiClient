/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubStore;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

final class HubNotesApp
extends HubApp {
    static final long SAVE_MILLIS = 1000L;
    static final int FIELD_NONE = 0;
    static final int FIELD_TITLE = 1;
    static final int FIELD_BODY = 2;
    static final int PASTE = 22;
    private String selected;
    private int field = 0;
    private boolean dirty;
    private long changedAt;
    private int bodyScroll;
    private int bodyScrollMax;
    private int listScroll;
    private float listRight;

    HubNotesApp() {
        super("notes", "hub.app.notes", "h-notes", -4158900, 700, 480);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, 700, Math.min(480, hubHeight - 240), 3);
    }

    @Override
    void tick(long now) {
        if (this.dirty && now - this.changedAt >= 1000L) {
            this.dirty = false;
            HubStore.get().save();
        }
    }

    @Override
    void hidden() {
        this.field = 0;
        this.flush();
    }

    @Override
    void closed() {
        this.hidden();
    }

    private void flush() {
        if (this.dirty) {
            this.dirty = false;
            HubStore.get().save();
        }
    }

    private void changed() {
        this.dirty = true;
        this.changedAt = System.currentTimeMillis();
    }

    private HubStore.Note current() {
        HubStore.Note note;
        HubStore store = HubStore.get();
        HubStore.Note note2 = note = this.selected == null ? null : store.note(this.selected);
        if (note == null) {
            List<HubStore.Note> all = store.notes();
            note = all.isEmpty() ? null : all.get(0);
            this.selected = note == null ? null : note.id;
        }
        return note;
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        float listW = Math.min(frame.u(220.0f), (float)width * 0.4f);
        float gap = frame.u(10.0f);
        this.list(frame, x, y, listW, height);
        this.listRight = (float)x + listW;
        float ex = (float)x + listW + gap;
        float ew = (float)width - listW - gap;
        HubStore.Note note = this.current();
        if (note == null) {
            frame.empty(ex, y, ew, height, "edit", Lang.tr("hub.notes.empty"), Lang.tr("hub.notes.empty_hint"));
            return;
        }
        this.editor(frame, note, ex, y, ew, height);
    }

    private void list(final HubFrame frame, float x, float y, float w, float h) {
        String add = Lang.tr("hub.notes.new");
        frame.button(x, y, w, frame.u(34.0f), add, MenuLook.Kind.GREEN, "hub:notes:new", new Runnable(){

            @Override
            public void run() {
                Hud hud = HudHooks.hud();
                HubStore.Note made = HubStore.get().addNote(hud == null ? "" : HubView.server(hud.game()), System.currentTimeMillis());
                if (made == null) {
                    frame.say(Lang.tr("hub.notes.full"));
                    return;
                }
                HubNotesApp.this.selected = made.id;
                HubNotesApp.this.field = 1;
                HubNotesApp.this.bodyScroll = 0;
                HubNotesApp.this.changed();
            }
        });
        float top = y + frame.u(34.0f) + frame.u(6.0f);
        float rowH = frame.u(10.0f) + frame.u(13.0f) * 1.3f + frame.u(2.0f) + frame.u(11.0f) * 1.3f + frame.u(10.0f);
        List<HubStore.Note> notes = HubStore.get().notes();
        int max = Math.max(0, Math.round((float)notes.size() * (rowH + frame.u(4.0f)) - (y + h - top)));
        this.listScroll = Math.max(0, Math.min(this.listScroll, max));
        float ry = top - (float)this.listScroll;
        for (final HubStore.Note note : notes) {
            if (ry + rowH >= top && ry <= y + h) {
                boolean on = note.id.equals(this.selected);
                boolean over = frame.over(x, Math.max(ry, top), w, rowH) && (float)frame.mouseY < y + h;
                float lit = frame.hover("hub:notes:" + note.id, over);
                int fill = on ? (frame.modern() ? -14671580 : -14013650) : MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit);
                frame.plate(x, ry, w, rowH, fill);
                if (on) {
                    frame.rect(x, ry + frame.u(6.0f), frame.u(3.0f), rowH - frame.u(12.0f), MenuLook.ACCENT);
                }
                float tx = x + frame.u(12.0f);
                String title = note.title.trim().isEmpty() ? Lang.tr("hub.notes.untitled") : note.title;
                frame.bold(frame.fit(title, frame.u(13.0f), true, w - frame.u(20.0f)), tx, ry + frame.u(10.0f), frame.u(13.0f), -1183762);
                frame.text(frame.fit(note.server + " \u00b7 " + HubNotesApp.when(note.at), frame.u(11.0f), false, w - frame.u(20.0f)), tx, ry + frame.u(10.0f) + frame.u(13.0f) * 1.3f + frame.u(2.0f), frame.u(11.0f), -2131890194);
                float hy = Math.max(ry, top);
                frame.hit(x, hy, w, Math.min(ry + rowH, y + h) - hy, new Runnable(){

                    @Override
                    public void run() {
                        HubNotesApp.this.flush();
                        HubNotesApp.this.selected = note.id;
                        HubNotesApp.this.field = 0;
                        HubNotesApp.this.bodyScroll = 0;
                    }
                });
            }
            ry += rowH + frame.u(4.0f);
        }
    }

    private void editor(HubFrame frame, final HubStore.Note note, float x, float y, float w, float h) {
        float meta = frame.u(12.0f);
        frame.icon("server", x, y + frame.u(4.0f), frame.u(14.0f), -2131890194);
        frame.text(frame.fit(Lang.tr("hub.notes.for", note.server), meta, false, w - frame.u(180.0f)), x + frame.u(20.0f), y + frame.u(5.0f), meta, -2131890194);
        String at = HubNotesApp.when(note.at);
        float del = frame.u(30.0f);
        frame.text(at, x + w - del - frame.u(8.0f) - frame.width(at, meta, false), y + frame.u(5.0f), meta, -2131890194);
        frame.iconButton(x + w - del, y, del, "trash", "hub:notes:delete", new Runnable(){

            @Override
            public void run() {
                HubStore.get().removeNote(note.id);
                HubNotesApp.this.selected = null;
                HubNotesApp.this.field = 0;
                HubNotesApp.this.changed();
            }
        });
        float ty = y + del + frame.u(8.0f);
        float titleSize = frame.u(18.0f);
        float titleH = titleSize * 1.3f + frame.u(8.0f);
        boolean titleFocus = this.field == 1;
        String title = note.title;
        boolean emptyTitle = title.isEmpty();
        float drawn = frame.bold(emptyTitle ? Lang.tr("hub.notes.untitled") : frame.fit(title, titleSize, true, w - frame.u(8.0f)), x + frame.u(2.0f), ty + frame.u(4.0f), titleSize, emptyTitle ? -2131890194 : -1183762);
        if (titleFocus && frame.live && frame.now / 500L % 2L == 0L) {
            frame.rect(x + frame.u(3.0f) + (emptyTitle ? 0.0f : drawn), ty + frame.u(4.0f), frame.u(2.0f), titleSize * 1.2f, -1183762);
        }
        frame.hit(x, ty, w, titleH, new Runnable(){

            @Override
            public void run() {
                HubNotesApp.this.field = 1;
            }
        });
        float by = ty + titleH + frame.u(4.0f);
        float bh = y + h - by;
        boolean bodyFocus = this.field == 2;
        frame.look.fieldBox(frame.canvas, x, by, w, bh, bodyFocus);
        float size = frame.u(14.0f);
        float line = size * 1.5f;
        float pad = frame.u(12.0f);
        List<String> lines = frame.wrap(note.body, size, false, w - pad * 2.0f);
        int visible = Math.max(1, (int)((bh - pad * 2.0f) / line));
        this.bodyScrollMax = Math.max(0, lines.size() - visible);
        if (bodyFocus) {
            this.bodyScroll = this.bodyScrollMax;
        }
        this.bodyScroll = Math.max(0, Math.min(this.bodyScroll, this.bodyScrollMax));
        if (note.body.isEmpty()) {
            frame.text(Lang.tr("hub.notes.placeholder"), x + pad, by + pad, size, -2131890194);
        }
        float ly = by + pad;
        float lastW = 0.0f;
        float lastY = ly;
        for (int i = this.bodyScroll; i < Math.min(lines.size(), this.bodyScroll + visible); ++i) {
            lastW = frame.text(lines.get(i), x + pad, ly, size, -1183762);
            lastY = ly;
            ly += line;
        }
        if (bodyFocus && frame.live && frame.now / 500L % 2L == 0L) {
            frame.rect(x + pad + (note.body.isEmpty() ? 0.0f : lastW) + frame.u(1.0f), lastY, frame.u(2.0f), size * 1.2f, -1183762);
        }
        frame.hit(x, by, w, bh, new Runnable(){

            @Override
            public void run() {
                HubNotesApp.this.field = 2;
            }
        });
    }

    private static String when(long at) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(at);
        Calendar now = Calendar.getInstance();
        String clock = new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date(at));
        if (then.get(1) == now.get(1) && then.get(6) == now.get(6)) {
            return Lang.tr("hub.notes.today", clock);
        }
        return new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date(at)) + ", " + clock;
    }

    @Override
    boolean click(int x, int y, int button) {
        this.field = 0;
        return true;
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if ((float)x < this.listRight) {
            this.listScroll = Math.max(0, this.listScroll + (amount > 0.0 ? -30 : 30));
        } else if (this.field != 2) {
            this.bodyScroll = Math.max(0, Math.min(this.bodyScrollMax, this.bodyScroll + (amount > 0.0 ? -1 : 1)));
        }
        return true;
    }

    @Override
    boolean typing() {
        return this.field != 0 && this.current() != null;
    }

    @Override
    boolean key(int code, boolean enter) {
        HubStore.Note note = this.current();
        if (note == null || this.field == 0) {
            return false;
        }
        if (!enter) {
            if (HubNotesApp.pasteKey(code)) {
                return this.type('\u0016');
            }
            return false;
        }
        if (this.field == 1) {
            this.field = 2;
            return true;
        }
        this.insert(note, "\n");
        return true;
    }

    @Override
    boolean type(char character) {
        HubStore.Note note = this.current();
        if (note == null || this.field == 0) {
            return false;
        }
        if (character == '\u0016') {
            String pasted = Clipboard.get();
            if (pasted != null) {
                this.insert(note, this.field == 1 ? pasted.replace('\n', ' ').replace('\r', ' ') : pasted.replace("\r", ""));
            }
            return true;
        }
        if (character < ' ' || character == '\u007f') {
            return false;
        }
        this.insert(note, String.valueOf(character));
        return true;
    }

    static boolean pasteKey(int code) {
        int[] controls;
        int[] nArray;
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return false;
        }
        boolean glfw = "glfw".equals(hud.keySpace());
        if (code != (glfw ? 86 : 47)) {
            return false;
        }
        if (glfw) {
            int[] nArray2 = new int[4];
            nArray2[0] = 341;
            nArray2[1] = 345;
            nArray2[2] = 343;
            nArray = nArray2;
            nArray2[3] = 347;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 29;
            nArray3[1] = 157;
            nArray3[2] = 219;
            nArray = nArray3;
            nArray3[3] = 220;
        }
        for (int control : controls = nArray) {
            if (!hud.keyHeld(control)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void insert(HubStore.Note note, String text) {
        HubStore hubStore = HubStore.get();
        synchronized (hubStore) {
            if (this.field == 1) {
                note.title = HubStore.clip(note.title + text, 60);
            } else {
                note.body = HubStore.clip(note.body + text, 4000);
            }
            note.at = System.currentTimeMillis();
        }
        this.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    boolean backspace() {
        HubStore.Note note = this.current();
        if (note == null || this.field == 0) {
            return false;
        }
        HubStore hubStore = HubStore.get();
        synchronized (hubStore) {
            if (this.field == 1 && !note.title.isEmpty()) {
                note.title = note.title.substring(0, note.title.length() - 1);
            } else if (this.field == 2 && !note.body.isEmpty()) {
                note.body = note.body.substring(0, note.body.length() - 1);
            }
            note.at = System.currentTimeMillis();
        }
        this.changed();
        return true;
    }
}

