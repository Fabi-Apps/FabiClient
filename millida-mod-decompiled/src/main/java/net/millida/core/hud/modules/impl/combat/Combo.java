/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudTracker;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="combo", name="\u041a\u043e\u043c\u0431\u043e", description="\u0423\u0434\u0430\u0440\u044b \u043f\u043e\u0434\u0440\u044f\u0434 \u0431\u0435\u0437 \u043e\u0442\u0432\u0435\u0442\u0430", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=72)
public final class Combo
extends TextModule {
    static final int COUNTER_WIDTH = 64;
    static final int COUNTER_HEIGHT = 28;
    static final float NUMBER_SIZE = 13.0f;
    static final long POP_MILLIS = 220L;
    static final long SHAKE_MILLIS = 420L;
    static final float SHAKE_PIXELS = 2.5f;
    static final int PREVIEW_COMBO = 7;
    private final ModeSetting<View> view = this.mode("view", "\u0412\u0438\u0434", View.class, View.TEXT);
    private final BoolSetting shake = this.bool("shake", "\u0422\u0440\u044f\u0441\u043a\u0430 \u043d\u0430 x5 \u0438 x10", true);
    private final BoolSetting window = this.bool("window", "\u041f\u043e\u043b\u043e\u0441\u0430 \u043e\u043a\u043d\u0430 \u043a\u043e\u043c\u0431\u043e", true);
    private int lastCombo;
    private long poppedAt = -1L;
    private long shookAt = -1L;
    private float shakeStrength;

    public Combo() {
        Callable<Boolean> counter = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Combo.this.view.get() == View.COUNTER;
            }
        };
        this.shake.visibleWhen(counter);
        this.window.visibleWhen(counter);
    }

    @Override
    protected List<String> lines(HudContext context) {
        int combo = context.hud.tracker().combo();
        return Combo.one(combo == 0 ? Lang.tr("hud.combo.none") : Lang.tr("hud.combo.count", combo));
    }

    @Override
    public int[] measure(HudContext context) {
        if (this.view.get(context) == View.TEXT) {
            return super.measure(context);
        }
        return new int[]{64, 28};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (this.view.get(context) == View.TEXT) {
            super.draw(context, width, height);
            return;
        }
        int combo = context.preview ? 7 : context.hud.tracker().combo();
        this.follow(context, combo);
        float dx = 0.0f;
        float dy = 0.0f;
        long shaking = context.now - this.shookAt;
        if (((Boolean)this.shake.get(context)).booleanValue() && this.shookAt >= 0L && shaking >= 0L && shaking < 420L) {
            float k = 1.0f - (float)shaking / 420.0f;
            float amount = 2.5f * this.shakeStrength * k * k;
            dx = (float)Math.sin((double)shaking * 0.09) * amount;
            dy = (float)Math.cos((double)shaking * 0.13) * amount * 0.6f;
        }
        context.canvas.push();
        context.canvas.translate(dx, dy);
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int tone = Combo.tone(context, combo);
        String number = combo == 0 ? "0" : "x" + combo;
        long popping = context.now - this.poppedAt;
        float pop = this.poppedAt >= 0L && popping >= 0L && popping < 220L ? 1.0f + 0.35f * (1.0f - FxEase.outCubic((float)popping / 220.0f)) : 1.0f;
        float size = 13.0f * pop;
        float numberWidth = Plates.labelWidth(context, number, size, true);
        float numberX = 6.0f;
        float numberY = ((float)height - 6.0f - size * 1.2f) / 2.0f + 1.0f;
        context.theme.label(context.canvas, number, numberX, numberY, size, true, tone);
        String caption = Lang.tr("hud.combo.caption");
        context.theme.label(context.canvas, caption, numberX + Plates.labelWidth(context, "x" + combo, 13.0f, true) + 4.0f, numberY + 5.85f, 6.5f, false, Plates.muted(context));
        if (((Boolean)this.window.get(context)).booleanValue()) {
            float left = context.preview ? 0.55f : Combo.left(context, combo);
            float barWidth = width - 10;
            float barY = (float)(height - 5) - 3.0f;
            float radius = context.theme.roundedCorners() ? 1.5f : 0.0f;
            Gfx.roundRect(context.canvas, 5.0f, barY, barWidth, 3.0f, radius, 0x55000000);
            if (left > 0.0f) {
                Gfx.roundRect(context.canvas, 5.0f, barY, barWidth * left, 3.0f, radius, tone);
            }
        }
        context.canvas.pop();
    }

    private void follow(HudContext context, int combo) {
        if (context.preview) {
            this.lastCombo = combo;
            return;
        }
        if (combo > this.lastCombo) {
            this.poppedAt = context.now;
            if (combo % 10 == 0) {
                this.shookAt = context.now;
                this.shakeStrength = 1.6f;
            } else if (combo % 5 == 0) {
                this.shookAt = context.now;
                this.shakeStrength = 1.0f;
            }
        }
        this.lastCombo = combo;
    }

    private static float left(HudContext context, int combo) {
        if (combo == 0) {
            return 0.0f;
        }
        long since = context.now - context.hud.tracker().comboHitAt();
        return FxEase.clamp(1.0f - (float)since / (float)HudTracker.comboWindowMillis());
    }

    private static int tone(HudContext context, int combo) {
        if (combo >= 10) {
            return -38050;
        }
        if (combo >= 5) {
            return -11170;
        }
        return combo == 0 ? Plates.muted(context) : context.theme.accentColor() | 0xFF000000;
    }

    static enum View implements Labeled
    {
        TEXT("\u0422\u0435\u043a\u0441\u0442"),
        COUNTER("\u0421\u0447\u0451\u0442\u0447\u0438\u043a \u0441 \u043f\u043e\u043b\u043e\u0441\u043e\u0439");

        private final String label;

        private View(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

