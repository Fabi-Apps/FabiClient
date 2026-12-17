/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.hud.Readouts;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.Palette;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="speed", name="\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", description="\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u044f, \u0431\u043b\u043e\u043a\u043e\u0432 \u0432 \u0441\u0435\u043a\u0443\u043d\u0434\u0443", category=HudCategory.MOVEMENT, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=58)
public final class Speed
extends TextModule {
    static final int GRAPH_WIDTH = 112;
    static final int GRAPH_HEIGHT = 42;
    static final int SAMPLES = 200;
    static final long SAMPLE_MILLIS = 50L;
    static final double FLOOR_SCALE = 8.0;
    private final BoolSetting ground = this.bool("ground", "\u0411\u0435\u0437 \u0432\u0435\u0440\u0442\u0438\u043a\u0430\u043b\u0438", true);
    private final BoolSetting label = this.bool("label", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", true);
    private final ModeSetting<View> view = this.mode("view", "\u0412\u0438\u0434", View.class, View.TEXT);
    private final IntSetting span = this.slider("span", "\u0414\u043b\u0438\u043d\u0430 \u0433\u0440\u0430\u0444\u0438\u043a\u0430", 2, 10, 1, 5, " \u0441");
    private final ChoiceSetting colorMode = this.choice("colorMode", "\u041e\u043a\u0440\u0430\u0441\u043a\u0430", "gradient", Palette.modes());
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -10566401, -10566401, -10566067, -4748033, -11170, -1);
    private final ColorSetting color2 = this.color("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033, -4748033, -10566401, -10566067, -11170, -38050);
    private final float[] samples = new float[200];
    private int filled;
    private int head;
    private long sampledAt = Long.MIN_VALUE;
    private double scale = 8.0;

    public Speed() {
        Callable<Boolean> graph = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Speed.this.view.get() == View.GRAPH;
            }
        };
        this.span.visibleWhen(graph);
        this.colorMode.visibleWhen(graph);
        this.color.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Speed.this.view.get() == View.GRAPH && !"chroma".equals(Speed.this.colorMode.get());
            }
        });
        this.color2.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Speed.this.view.get() == View.GRAPH && "gradient".equals(Speed.this.colorMode.get());
            }
        });
    }

    private String value(HudContext context) {
        return Lang.tr("hud.speed.value", String.format(Locale.ROOT, "%.2f", context.hud.tracker().speed((Boolean)this.ground.get(context))));
    }

    @Override
    protected List<String> lines(HudContext context) {
        return Speed.one(Readouts.labelled((Boolean)this.label.get(context), Lang.tr("hud.speed.label"), this.value(context)));
    }

    @Override
    public int[] measure(HudContext context) {
        if (this.view.get(context) == View.TEXT) {
            return super.measure(context);
        }
        return new int[]{112, 42};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (this.view.get(context) == View.TEXT) {
            super.draw(context, width, height);
            return;
        }
        this.sample(context);
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        String text = this.lines(context).get(0);
        context.theme.label(context.canvas, text, 5.0f, 3.0f, 7.0f, true, context.style.textColor);
        float left = 5.0f;
        float top = 14.0f;
        float graphWidth = width - 10;
        float graphHeight = (float)height - top - 4.0f;
        int count = context.preview ? 200 : this.filled;
        int shown = Math.min(count, Math.max(2, (int)((long)((Integer)this.span.get(context)).intValue() * 1000L / 50L)));
        if (shown < 2) {
            return;
        }
        double peak = 8.0;
        for (int i = 0; i < shown; ++i) {
            peak = Math.max(peak, this.at(context, i));
        }
        this.scale = context.preview ? peak : this.scale + (peak - this.scale) * 0.08;
        double ceiling = Math.max(this.scale, peak) * 1.1;
        float step = graphWidth / (float)(shown - 1);
        for (int i = 0; i < shown - 1; ++i) {
            float x = left + graphWidth - (float)i * step;
            float value = (float)Math.min(1.0, this.at(context, i) / ceiling);
            float t = 1.0f - (float)i / (float)(shown - 1);
            int tone = Palette.pick((String)this.colorMode.get(context), (Integer)this.color.get(context) | 0xFF000000, (Integer)this.color2.get(context) | 0xFF000000, t, context.now) | 0xFF000000;
            float barTop = top + graphHeight * (1.0f - value);
            Gfx.rect(context.canvas, x - step, barTop, step + 0.01f, top + graphHeight - barTop, Plates.alpha(tone, 0.22f + 0.2f * t));
            Gfx.rect(context.canvas, x - step, barTop - 0.5f, step + 0.01f, 1.0f, tone);
        }
    }

    private double at(HudContext context, int age) {
        if (context.preview) {
            return 5.6 + 1.6 * Math.sin((double)age * 0.18) + 0.8 * Math.sin((double)age * 0.53);
        }
        int index = (this.head - 1 - age + 400) % 200;
        return this.samples[index];
    }

    private void sample(HudContext context) {
        if (context.preview) {
            return;
        }
        if (this.sampledAt != Long.MIN_VALUE && context.now - this.sampledAt > 10000L) {
            this.filled = 0;
        }
        if (this.sampledAt != Long.MIN_VALUE && context.now - this.sampledAt < 50L) {
            return;
        }
        this.sampledAt = context.now;
        this.samples[this.head] = (float)context.hud.tracker().speed((Boolean)this.ground.get(context));
        this.head = (this.head + 1) % 200;
        this.filled = Math.min(200, this.filled + 1);
    }

    static enum View implements Labeled
    {
        TEXT("\u0422\u0435\u043a\u0441\u0442"),
        GRAPH("\u0413\u0440\u0430\u0444\u0438\u043a");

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

