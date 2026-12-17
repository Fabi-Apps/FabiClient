/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.RecIndicator;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.view.Hits;
import net.millida.core.i18n.Lang;

public final class RecPanel {
    private static final int RED = -1750963;
    private static final int GREEN = -10566067;
    private static final float H = 18.0f;
    private static final float FONT = 6.5f;
    private final Hits hits = new Hits();
    private final Map<String, Float> eased = new HashMap<String, Float>();
    private long last;
    private String lastTip;
    private float lastTipX;

    public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now, int occupiedCornerBottom) {
        boolean over;
        this.hits.clear();
        if (!RecIndicator.panel()) {
            return;
        }
        float step = this.last == 0L ? 0.0f : Math.max(0.0f, Math.min(100.0f, (float)(now - this.last)));
        this.last = now;
        boolean recording = Rewind.recordingNow();
        boolean paused = recording && Rewind.recordingPaused();
        int moment = Rewind.momentSeconds();
        boolean can = Rewind.canRecord();
        if (!can && moment <= 0) {
            return;
        }
        RecIndicator.cover(now);
        float shown = this.ease("in", 1.0f, step, 90.0f);
        float rec = this.ease("rec", recording ? 1.0f : 0.0f, step, 70.0f);
        float smooth = shown * shown * (3.0f - 2.0f * shown);
        String time = Rewind.clock(Rewind.recordingMillis());
        String start = Lang.tr("rewind.panel.record");
        float startW = 14.0f + Type.width(canvas, start, Type.Face.BOLD, 6.5f) + 7.0f;
        float timeW = 14.0f + Type.width(canvas, time, Type.Face.BOLD, 6.5f) + 7.0f;
        float mainW = startW + (timeW - startW) * rec;
        float iconW = 18.0f;
        float extraW = iconW * 3.0f * rec;
        String momentLabel = RecPanel.seconds(moment);
        float momentW = moment > 0 ? 18.0f + Type.width(canvas, momentLabel, Type.Face.BOLD, 6.5f) + 7.0f : 0.0f;
        float gap = moment > 0 ? 1.0f : 0.0f;
        float w = (can ? mainW + extraW : 0.0f) + gap + momentW;
        float margin = 6.0f;
        float x = (float)width - margin - w + (1.0f - smooth) * (w + margin + 6.0f);
        float y = occupiedCornerBottom > 0 ? (float)occupiedCornerBottom + margin : margin;
        Gfx.pushAlpha(smooth);
        Gfx.dropShadow(canvas, x, y, w, 18.0f, 9.0f, 6.0f, 0x66000000);
        Gfx.roundRect(canvas, x, y, w, 18.0f, 9.0f, -434891496);
        String tip = null;
        float tipX = 0.0f;
        float cx = x;
        if (can) {
            over = RecPanel.over(mouseX, mouseY, cx, y, mainW, 18.0f);
            this.lit(canvas, "main", over, step, cx, y, mainW);
            float dotX = cx + 8.0f;
            float dotY = y + 9.0f;
            if (paused) {
                Gfx.rect(canvas, dotX - 2.2f, dotY - 2.8f, 1.6f, 5.6f, -1);
                Gfx.rect(canvas, dotX + 0.6f, dotY - 2.8f, 1.6f, 5.6f, -1);
            } else {
                float pulse = recording ? 0.65f + 0.35f * (float)Math.sin((double)now / 260.0) : 1.0f;
                Gfx.circle(canvas, dotX, dotY, 3.0f, (Math.round(255.0f * pulse) & 0xFF) << 24 | 0xE5484D);
            }
            canvas.clip(Math.round(cx), Math.round(y), Math.round(cx + mainW), Math.round(y + 18.0f));
            Gfx.pushAlpha(1.0f - rec);
            this.text(canvas, start, cx + 14.0f, y, -1);
            Gfx.popAlpha();
            Gfx.pushAlpha(rec);
            this.text(canvas, time, cx + 14.0f, y, -1);
            Gfx.popAlpha();
            canvas.unclip();
            if (over) {
                tip = recording ? Lang.tr("rewind.panel.stop", "F9") : Lang.tr("rewind.panel.start", "F9");
                tipX = cx + mainW / 2.0f;
            }
            this.hits.add(Math.round(cx), Math.round(y), Math.round(mainW), Math.round(18.0f), new Runnable(){

                @Override
                public void run() {
                    Rewind.recordToggle();
                }
            });
            cx += mainW;
            if (rec > 0.01f) {
                canvas.clip(Math.round(cx), Math.round(y), Math.round(cx + extraW), Math.round(y + 18.0f));
                Gfx.pushAlpha(rec);
                String[] icons = new String[]{paused ? "play" : "pause", "flag", null};
                String[] tips = new String[]{Lang.tr(paused ? "rewind.panel.resume" : "rewind.panel.pause", "F7"), Lang.tr("rewind.panel.mark", "F8"), Lang.tr("rewind.panel.stop", "F9")};
                for (int i = 0; i < 3; ++i) {
                    float bx = cx + (float)i * iconW * rec;
                    boolean on = recording && RecPanel.over(mouseX, mouseY, bx, y, iconW, 18.0f);
                    this.lit(canvas, "b" + i, on, step, bx, y, iconW);
                    if (icons[i] != null) {
                        PxArt.icon(canvas, icons[i], bx + (iconW - 8.0f) / 2.0f, y + 5.0f, 8.0f, true, i == 1 ? -678620 : -1);
                    } else {
                        Gfx.roundRect(canvas, bx + (iconW - 6.5f) / 2.0f, y + 5.75f, 6.5f, 6.5f, 1.5f, -1750963);
                    }
                    if (on) {
                        tip = tips[i];
                        tipX = bx + iconW / 2.0f;
                    }
                    if (!recording) continue;
                    final int which = i;
                    this.hits.add(Math.round(bx), Math.round(y), Math.round(iconW), Math.round(18.0f), new Runnable(){

                        @Override
                        public void run() {
                            if (which == 0) {
                                Rewind.recordPause();
                            } else if (which == 1) {
                                Rewind.recordMark();
                            } else {
                                Rewind.recordToggle();
                            }
                        }
                    });
                }
                Gfx.popAlpha();
                canvas.unclip();
                cx += extraW;
            }
        }
        if (moment > 0) {
            if (can) {
                Gfx.rect(canvas, cx, y + 4.0f, gap, 10.0f, 0x22FFFFFF);
            }
            over = RecPanel.over(mouseX, mouseY, cx += gap, y, momentW, 18.0f);
            this.lit(canvas, "moment", over, step, cx, y, momentW);
            PxArt.icon(canvas, "download", cx + 6.0f, y + 4.5f, 9.0f, true, -10566067);
            this.text(canvas, momentLabel, cx + 18.0f, y, -1);
            if (over) {
                tip = Lang.tr("rewind.panel.moment", momentLabel, "F10");
                tipX = cx + momentW / 2.0f;
            }
            this.hits.add(Math.round(cx), Math.round(y), Math.round(momentW), Math.round(18.0f), new Runnable(){

                @Override
                public void run() {
                    Rewind.saveMoment();
                }
            });
        }
        Gfx.popAlpha();
        this.tip(canvas, tip, tipX, y + 18.0f + 4.0f, width, step);
    }

    public boolean click(int x, int y) {
        return this.hits.click(x, y, 0);
    }

    private void tip(HudCanvas canvas, String tip, float centre, float y, int width, float step) {
        float alpha = this.ease("tip", tip == null ? 0.0f : 1.0f, step, 50.0f);
        if (tip != null) {
            this.lastTip = tip;
            this.lastTipX = centre;
        }
        if (alpha < 0.02f || this.lastTip == null) {
            return;
        }
        float size = 6.0f;
        float tw = Type.width(canvas, this.lastTip, Type.Face.REGULAR, size) + 12.0f;
        float th = 13.0f;
        float tx = Math.max(4.0f, Math.min((float)width - 4.0f - tw, this.lastTipX - tw / 2.0f));
        Gfx.pushAlpha(alpha);
        Gfx.roundRect(canvas, tx, y + (1.0f - alpha) * 3.0f, tw, th, 4.0f, -267119336);
        Type.draw(canvas, this.lastTip, tx + 6.0f, y + (1.0f - alpha) * 3.0f + th / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, size), Type.Face.REGULAR, size, -1513238);
        Gfx.popAlpha();
    }

    private void text(HudCanvas canvas, String text, float x, float y, int colour) {
        Type.draw(canvas, text, x, y + 9.0f - Type.figureMiddle(canvas, Type.Face.BOLD, 6.5f), Type.Face.BOLD, 6.5f, colour);
    }

    private void lit(HudCanvas canvas, String key, boolean over, float step, float x, float y, float w) {
        float alpha = this.ease("lit:" + key, over ? 1.0f : 0.0f, step, 45.0f);
        if (alpha < 0.02f) {
            return;
        }
        float inset = 2.0f;
        Gfx.roundRect(canvas, x + inset, y + inset, w - inset * 2.0f, 18.0f - inset * 2.0f, (18.0f - inset * 2.0f) / 2.0f, Math.round(38.0f * alpha) << 24 | 0xFFFFFF);
    }

    private float ease(String key, float target, float step, float millis) {
        Float known = this.eased.get(key);
        float value = known == null ? (key.equals("in") ? 0.0f : target) : known.floatValue();
        value += (target - value) * (1.0f - (float)Math.exp(-step / millis));
        if (Math.abs(target - value) < 0.002f) {
            value = target;
        }
        this.eased.put(key, Float.valueOf(value));
        return value;
    }

    private static boolean over(int mouseX, int mouseY, float x, float y, float w, float h) {
        return Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    private static String seconds(int value) {
        return value < 60 ? Lang.tr("rewind.seconds", value) : Lang.tr("rewind.minutes", value / 60);
    }
}

