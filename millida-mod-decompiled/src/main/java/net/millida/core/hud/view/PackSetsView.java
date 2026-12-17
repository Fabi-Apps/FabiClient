/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.Collections;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.QuickView;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.i18n.Lang;
import net.millida.core.quick.Quick;
import net.millida.core.sound.UiSounds;

public final class PackSetsView
extends QuickView {
    static final float ROW = 54.0f;
    private List<Quick.PackSet> sets = Collections.emptyList();
    private long deletingAt;
    private int deleting = -1;

    public PackSetsView(Hud hud, QuickView.Host host) {
        super(hud, host);
    }

    @Override
    float width() {
        return 640.0f;
    }

    @Override
    float height() {
        return 600.0f;
    }

    @Override
    String title() {
        return Lang.tr("quick.sets.title");
    }

    @Override
    void body(HudCanvas canvas, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        Quick.Control control = Quick.control();
        if (control == null) {
            return;
        }
        this.sets = Quick.sets();
        if (this.deleting >= 0 && now - this.deletingAt > 3000L) {
            this.deleting = -1;
        }
        float saveH = this.look.u(44.0f);
        float listBottom = bottom - saveH - this.look.u(40.0f);
        this.look.panel(canvas, x, top, width, listBottom - top);
        float pad = this.look.u(8.0f);
        float rowH = this.look.u(54.0f);
        float y = top + pad;
        List<String> on = control.packs();
        this.row(canvas, x + pad, y, width - pad * 2.0f, rowH, 0, Lang.tr("quick.sets.none"), Lang.tr("quick.sets.none_hint"), on.isEmpty(), mouseX, mouseY, now, null);
        y += rowH + this.look.u(4.0f);
        if (this.sets.isEmpty()) {
            String[] lines = RewindPage.wrap(canvas, Lang.tr("quick.sets.empty"), width - this.look.u(60.0f), this.look.u(13.0f), 3);
            float ly = y + this.look.u(24.0f);
            for (String line : lines) {
                float lw = Type.width(canvas, line, Type.Face.REGULAR, this.look.u(13.0f));
                Type.draw(canvas, line, x + (width - lw) / 2.0f, ly, Type.Face.REGULAR, this.look.u(13.0f), -2131890194);
                ly += this.look.u(19.0f);
            }
        }
        for (int i = 0; i < this.sets.size() && y + rowH <= listBottom; ++i) {
            Quick.PackSet set = this.sets.get(i);
            this.row(canvas, x + pad, y, width - pad * 2.0f, rowH, i + 1, set.name, this.packs(control, set.packs), on.equals(set.packs), mouseX, mouseY, now, set);
            y += rowH + this.look.u(4.0f);
        }
        float by = bottom - saveH - this.look.u(26.0f);
        boolean can = !on.isEmpty();
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(by), Math.round(width), Math.round(saveH));
        if (!can) {
            Gfx.pushAlpha(0.45f);
        }
        this.look.button(canvas, x, by, width, saveH, Lang.tr("quick.sets.save"), can ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.hover("sets:save", over && can, now), false, this.look.u(14.0f));
        if (!can) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(x), Math.round(by), Math.round(width), Math.round(saveH), new Runnable(){

                @Override
                public void run() {
                    PackSetsView.this.saveCurrent();
                }
            });
        }
        Type.draw(canvas, Lang.tr("quick.sets.key_hint"), x, bottom - this.look.u(14.0f), Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
    }

    private String packs(Quick.Control control, List<String> ids) {
        StringBuilder out = new StringBuilder();
        int shown = 0;
        for (String id : ids) {
            if (shown == 3) {
                out.append(" +").append(ids.size() - 3);
                break;
            }
            out.append(shown == 0 ? "" : ", ").append(control.packTitle(id).replaceAll("(?i)\\.zip$", ""));
            ++shown;
        }
        return out.toString();
    }

    private void row(HudCanvas canvas, float x, float y, float w, float h, final int number, String name, String sub, boolean active, int mouseX, int mouseY, long now, Quick.PackSet set) {
        int fill;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.hover("sets:row:" + number, over, now);
        int n = fill = active ? 643745357 : Math.round(18.0f * lit) << 24 | 0xFFFFFF;
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(10.0f), fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, this.look.u(3.0f), fill);
        }
        this.look.keyCap(canvas, x + this.look.u(12.0f), y + (h - this.look.u(28.0f)) / 2.0f, this.look.u(28.0f), this.look.u(28.0f), String.valueOf(number), this.look.u(12.0f));
        float tx = x + this.look.u(54.0f);
        float room = w - this.look.u(54.0f) - this.look.u(110.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, name, room, this.look.u(14.0f)), tx, y + this.look.u(9.0f), Type.Face.BOLD, this.look.u(14.0f), active ? MenuLook.ACCENT : -1183762);
        Type.draw(canvas, HudMenu.fitBold(canvas, sub, room, this.look.u(11.5f)), tx, y + this.look.u(30.0f), Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
        if (active) {
            String text = Lang.tr("quick.sets.on");
            float size = this.look.u(11.5f);
            float tw = Type.width(canvas, text, Type.Face.BOLD, size);
            Type.draw(canvas, text, x + w - this.look.u(16.0f) - tw, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, MenuLook.ACCENT);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                PackSetsView.this.apply(number);
            }
        });
        if (set != null && !active && lit > 0.01f) {
            float b = this.look.u(28.0f);
            float bx = x + w - b - this.look.u(12.0f);
            float by = y + (h - b) / 2.0f;
            boolean confirm = this.deleting == number;
            boolean bOver = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(b), Math.round(b));
            Gfx.pushAlpha(lit);
            if (confirm) {
                this.look.plate(canvas, bx, by, b, b, MenuLook.Kind.DANGER, this.hover("sets:del:" + number, bOver, now), false);
            } else {
                this.look.iconPlate(canvas, bx, by, b, b, this.hover("sets:del:" + number, bOver, now), false);
            }
            float i = b - this.look.u(12.0f);
            PxArt.icon(canvas, this.look.modern ? "mo-trash" : "trash", bx + (b - i) / 2.0f, by + (b - i) / 2.0f, i, this.look.modern, confirm ? -29553 : -1183762);
            Gfx.popAlpha();
            this.hits.add(Math.round(bx), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    if (PackSetsView.this.deleting != number) {
                        PackSetsView.this.deleting = number;
                        PackSetsView.this.deletingAt = System.currentTimeMillis();
                        PackSetsView.this.say(Lang.tr("quick.sets.delete_confirm"));
                        return;
                    }
                    PackSetsView.this.deleting = -1;
                    Quick.deleteSet(number - 1);
                    PackSetsView.this.say(Lang.tr("quick.sets.deleted"));
                }
            });
        }
    }

    private void apply(int number) {
        Quick.PackSet set;
        Quick.PackSet packSet = number == 0 ? new Quick.PackSet(Lang.tr("quick.sets.none"), Collections.emptyList()) : (set = number - 1 < this.sets.size() ? this.sets.get(number - 1) : null);
        if (set == null) {
            return;
        }
        UiSounds.toggle(true);
        this.host.close();
        Quick.applySet(set);
    }

    private void saveCurrent() {
        Quick.Control control = Quick.control();
        if (control == null) {
            return;
        }
        List<String> on = control.packs();
        if (on.isEmpty()) {
            return;
        }
        Quick.PackSet made = Quick.saveSet(on, control.packTitle(on.get(0)).replaceAll("(?i)\\.zip$", ""));
        UiSounds.equip();
        this.say(Lang.tr("quick.sets.saved", made.name));
    }

    @Override
    public synchronized boolean key(int code, boolean enter, int digit) {
        if (digit >= 0 && digit <= 9) {
            this.apply(digit);
            return true;
        }
        return false;
    }
}

