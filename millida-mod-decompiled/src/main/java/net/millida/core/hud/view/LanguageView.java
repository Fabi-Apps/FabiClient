/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.FlagAtlas;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.QuickView;
import net.millida.core.i18n.Lang;
import net.millida.core.quick.Quick;
import net.millida.core.sound.UiSounds;

public final class LanguageView
extends QuickView {
    static final float ROW = 46.0f;
    static final int COLUMNS = 3;
    private final StringBuilder search = new StringBuilder();
    private final List<String> codes = new ArrayList<String>();
    private boolean typing = true;
    private int scroll;
    private int scrollMax;
    private float listX;
    private float listY;
    private float listW;
    private float listH;

    public LanguageView(Hud hud, QuickView.Host host) {
        super(hud, host);
    }

    @Override
    float width() {
        return 900.0f;
    }

    @Override
    float height() {
        return 660.0f;
    }

    @Override
    String title() {
        return Lang.tr("quick.language.title");
    }

    @Override
    void body(HudCanvas canvas, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        Quick.Control control = Quick.control();
        if (control == null) {
            return;
        }
        String current = control.language();
        List<String[]> all = control.languages();
        this.codes.clear();
        for (String[] each : all) {
            this.codes.add(each[0]);
        }
        this.look.field(canvas, x, top, width, this.look.u(38.0f), this.search.toString(), Lang.tr("quick.language.search"), this.typing, now);
        PxArt.icon(canvas, "search", x + width - this.look.u(28.0f), top + this.look.u(11.0f), this.look.u(16.0f), true, -2131890194);
        this.hits.add(Math.round(x), Math.round(top), Math.round(width), this.look.ui(38.0f), new Runnable(){

            @Override
            public void run() {
                LanguageView.this.typing = true;
            }
        });
        float y = top + this.look.u(52.0f);
        List<String> recent = Quick.recentLanguages();
        if (this.search.length() == 0 && recent.size() > 1) {
            this.look.caption(canvas, Lang.tr("quick.language.recent"), x, y);
            y += this.look.u(24.0f);
            float cx = x;
            for (final String code : recent) {
                String label = "        " + Quick.name(code);
                float size = this.look.u(13.0f);
                float w = this.look.u(36.0f) + Type.width(canvas, label, Type.Face.BOLD, size);
                if (cx + w > x + width) break;
                boolean on = code.equals(current);
                boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(w), this.look.ui(34.0f));
                this.look.chip(canvas, cx, y, label, null, on, this.hover("lang:r:" + code, over, now));
                float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
                this.flag(canvas, code, cx + this.look.u(14.0f), y + (this.look.u(34.0f) - this.look.u(15.0f)) / 2.0f - lift, this.look.u(22.0f), this.look.u(15.0f));
                this.hits.add(Math.round(cx), Math.round(y), Math.round(w), this.look.ui(34.0f), new Runnable(){

                    @Override
                    public void run() {
                        LanguageView.this.pick(code);
                    }
                });
                cx += w + this.look.u(8.0f);
            }
            y += this.look.u(48.0f);
        }
        String hint = Lang.tr("quick.language.key_hint");
        float footer = this.look.u(30.0f);
        this.list(canvas, x, y, width, bottom - footer - y, all, current, mouseX, mouseY, now);
        Type.draw(canvas, hint, x, bottom - this.look.u(16.0f), Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
    }

    private void list(HudCanvas canvas, float x, float y, float width, float height, List<String[]> all, String current, int mouseX, int mouseY, long now) {
        this.look.panel(canvas, x, y, width, height);
        this.listX = x;
        this.listY = y;
        this.listW = width;
        this.listH = height;
        String needle = this.search.toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<String[]> shown = new ArrayList<String[]>();
        for (String[] each : all) {
            if (!needle.isEmpty() && !(each[0] + " " + each[1] + " " + each[2]).toLowerCase(Locale.ROOT).contains(needle)) continue;
            shown.add(each);
        }
        if (shown.isEmpty()) {
            String text = Lang.tr("quick.language.none");
            float tw = Type.width(canvas, text, Type.Face.REGULAR, this.look.u(13.0f));
            Type.draw(canvas, text, x + (width - tw) / 2.0f, y + height / 2.0f - this.look.u(8.0f), Type.Face.REGULAR, this.look.u(13.0f), -2131890194);
            return;
        }
        float pad = this.look.u(8.0f);
        float gap = this.look.u(6.0f);
        float cellW = (width - pad * 2.0f - gap * 2.0f) / 3.0f;
        float rowH = this.look.u(46.0f);
        int rows = (shown.size() + 3 - 1) / 3;
        int content = Math.round((float)rows * (rowH + gap) + pad * 2.0f);
        this.scrollMax = Math.max(0, content - Math.round(height));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x + this.look.u(2.0f)), Math.round(y + this.look.u(2.0f)), Math.round(x + width - this.look.u(2.0f)), Math.round(y + height - this.look.u(2.0f)));
        int first = this.hits.size();
        boolean inside = (float)mouseY >= y && (float)mouseY < y + height;
        for (int i = 0; i < shown.size(); ++i) {
            int fill;
            final String[] each = (String[])shown.get(i);
            float cx = x + pad + (float)(i % 3) * (cellW + gap);
            float cy = y + pad - (float)this.scroll + (float)(i / 3) * (rowH + gap);
            if (cy + rowH < y || cy > y + height) continue;
            boolean on = each[0].equals(current);
            boolean over = inside && Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(cellW), Math.round(rowH));
            float lit = this.hover("lang:" + each[0], over, now);
            int n = fill = on ? 643745357 : Math.round(18.0f * lit) << 24 | 0xFFFFFF;
            if (this.look.modern) {
                Gfx.roundRect(canvas, cx, cy, cellW, rowH, this.look.u(10.0f), fill);
            } else {
                Gfx.notch(canvas, cx, cy, cellW, rowH, this.look.u(3.0f), fill);
            }
            float fw = this.look.u(30.0f);
            float fh = this.look.u(20.0f);
            this.flag(canvas, each[0], cx + this.look.u(10.0f), cy + (rowH - fh) / 2.0f, fw, fh);
            float tx = cx + this.look.u(10.0f) + fw + this.look.u(12.0f);
            float room = cx + cellW - tx - (on ? this.look.u(30.0f) : this.look.u(8.0f));
            Type.draw(canvas, HudMenu.fitBold(canvas, each[1], room, this.look.u(13.5f)), tx, cy + this.look.u(7.0f), Type.Face.BOLD, this.look.u(13.5f), on ? MenuLook.ACCENT : -1183762);
            Type.draw(canvas, HudMenu.fitBold(canvas, each[2], room, this.look.u(11.0f)), tx, cy + this.look.u(26.0f), Type.Face.REGULAR, this.look.u(11.0f), -2131890194);
            if (on) {
                PxArt.icon(canvas, "check", cx + cellW - this.look.u(28.0f), cy + (rowH - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), true, MenuLook.ACCENT);
            }
            this.hits.add(Math.round(cx), Math.round(cy), Math.round(cellW), Math.round(rowH), new Runnable(){

                @Override
                public void run() {
                    LanguageView.this.pick(each[0]);
                }
            });
        }
        this.hits.clip(first, Math.round(y), Math.round(y + height));
        canvas.unclip();
        if (this.scrollMax > 0) {
            float thumb = Math.max(this.look.u(30.0f), height * height / (float)content);
            this.look.scrollbar(canvas, x + width - this.look.u(9.0f), y + this.look.u(4.0f), height - this.look.u(8.0f), y + this.look.u(4.0f) + (height - this.look.u(8.0f) - thumb) * (float)this.scroll / (float)this.scrollMax, thumb);
        }
    }

    private void flag(HudCanvas canvas, String code, float x, float y, float w, float h) {
        float e = Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale()));
        Gfx.rect(canvas, x - e, y - e, w + e * 2.0f, h + e * 2.0f, 0x59000000);
        FlagAtlas.draw(canvas, this.codes, code, x, y, w, h);
    }

    private void pick(String code) {
        Quick.Control control = Quick.control();
        if (control == null || code.equals(control.language())) {
            return;
        }
        if (Quick.switchLanguage(code)) {
            UiSounds.toggle(true);
            this.say(Lang.tr("quick.language.switched") + ": " + Quick.name(code));
        }
    }

    @Override
    void clicked() {
        this.typing = false;
    }

    @Override
    public synchronized boolean scroll(int x, int y, double amount) {
        if (Hits.over(x, y, Math.round(this.listX), Math.round(this.listY), Math.round(this.listW), Math.round(this.listH))) {
            this.scroll = Math.max(0, Math.min(this.scrollMax, this.scroll + (amount > 0.0 ? -1 : 1) * this.look.ui(52.0f)));
        }
        return true;
    }

    @Override
    public synchronized boolean type(char character) {
        if (character < ' ' || this.search.length() >= 32) {
            return false;
        }
        this.typing = true;
        this.search.append(character);
        this.scroll = 0;
        return true;
    }

    @Override
    public synchronized boolean backspace() {
        if (this.search.length() == 0) {
            return false;
        }
        this.search.setLength(this.search.length() - 1);
        this.scroll = 0;
        return true;
    }

    @Override
    public synchronized boolean key(int code, boolean enter, int digit) {
        if (enter && this.search.length() > 0) {
            Quick.Control control = Quick.control();
            if (control != null) {
                String needle = this.search.toString().trim().toLowerCase(Locale.ROOT);
                for (String[] each : control.languages()) {
                    if (!(each[0] + " " + each[1] + " " + each[2]).toLowerCase(Locale.ROOT).contains(needle)) continue;
                    this.pick(each[0]);
                    return true;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    boolean stepBack() {
        if (this.search.length() > 0) {
            this.search.setLength(0);
            this.scroll = 0;
            return true;
        }
        return false;
    }
}

