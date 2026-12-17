/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.Effects;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.play.EffectSpans;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="potion_effects", name="\u042d\u0444\u0444\u0435\u043a\u0442\u044b", description="\u0414\u0435\u0439\u0441\u0442\u0432\u0443\u044e\u0449\u0438\u0435 \u044d\u0444\u0444\u0435\u043a\u0442\u044b \u0438 \u0441\u043a\u043e\u043b\u044c\u043a\u043e \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=72)
public final class Potions
extends HudModule {
    private static final String TITLE = "hud.potions.title";
    private static final int BLINK_MILLIS = 10000;
    private static final int BAR = 2;
    private static final int TICKS_PER_MINUTE = 1200;
    final BoolSetting header = this.bool("header", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a", true);
    private final BoolSetting amplifier = this.bool("amplifier", "\u0423\u0440\u043e\u0432\u0435\u043d\u044c", true);
    private final BoolSetting colored = this.bool("colored", "\u0412\u0440\u0435\u0434\u043d\u044b\u0435 \u043a\u0440\u0430\u0441\u043d\u044b\u043c", true);
    private final BoolSetting blink = this.bool("blink", "\u041c\u0438\u0433\u0430\u0442\u044c \u0432 \u043a\u043e\u043d\u0446\u0435", true);
    private final BoolSetting bars = this.bool("bars", "\u041f\u043e\u043b\u043e\u0441\u043a\u0430 \u0432\u0440\u0435\u043c\u0435\u043d\u0438", false);
    private final BoolSetting hideLong = this.bool("hideLong", "\u0421\u043a\u0440\u044b\u0442\u044c \u0434\u043e\u043b\u0433\u0438\u0435", false);
    private final IntSetting longMinutes = this.slider("longMinutes", "\u0414\u043e\u043b\u0433\u0438\u0435 \u043e\u0442", 1, 30, 1, 5, " \u043c\u0438\u043d");
    private final ModeSetting<Mark> mark = this.mode("mark", "\u0417\u043d\u0430\u0447\u043e\u043a", Mark.class, Mark.DOT);
    private final EffectSpans spans = new EffectSpans();

    public Potions() {
        this.longMinutes.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)Potions.this.hideLong.get();
            }
        });
    }

    private List<HudSnapshot.Effect> shown(HudContext context) {
        List<HudSnapshot.Effect> effects = context.game.effects;
        return (Boolean)this.hideLong.get(context) != false ? EffectSpans.within(effects, (Integer)this.longMinutes.get(context) * 1200) : effects;
    }

    private int rowHeight(HudContext context) {
        return 12 + ((Boolean)this.bars.get(context) != false ? 2 : 0);
    }

    private String name(HudContext context, HudSnapshot.Effect effect) {
        return (Boolean)this.amplifier.get(context) != false && effect.amplifier > 0 ? effect.name + " " + HudFeed.roman(effect.amplifier + 1) : effect.name;
    }

    private static String time(HudSnapshot.Effect effect) {
        return effect.duration < 0 ? "\u221e" : HudFeed.clock((long)effect.duration * 50L);
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.shown(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        this.spans.observe(context.game.effects);
        List<HudSnapshot.Effect> effects = this.shown(context);
        int names = 0;
        int times = 0;
        for (HudSnapshot.Effect effect : effects) {
            names = Math.max(names, context.width(this.name(context, effect)));
            times = Math.max(times, context.width(Potions.time(effect)));
        }
        return new int[]{Plates.width(context, Lang.tr(TITLE), (this.mark.get(context) == Mark.NONE ? 0 : 9) + names + 8 + times), Plates.height(context, effects.size()) + Math.max(1, effects.size()) * (this.rowHeight(context) - 12)};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Plates.plate(context, width, height, 57562, Lang.tr(TITLE));
        List<HudSnapshot.Effect> effects = this.shown(context);
        int rowHeight = this.rowHeight(context);
        for (int i = 0; i < effects.size(); ++i) {
            HudSnapshot.Effect effect = effects.get(i);
            int y = Plates.top(context) + i * rowHeight;
            boolean ending = (Boolean)this.blink.get(context) != false && effect.duration >= 0 && (long)effect.duration * 50L < 10000L;
            float fade = ending ? 0.35f + 0.65f * (float)Math.abs(Math.cos((double)context.now / 260.0)) : 1.0f;
            Mark shownMark = (Mark)this.mark.get(context);
            if (shownMark == Mark.GAME && !context.preview && context.canvas.effectIcon(effect.id, 4, y + 1, 9)) {
                if (fade < 1.0f) {
                    context.canvas.fill(4, y + 1, 13, y + 10, Plates.alpha(-16777216, (1.0f - fade) * 0.6f));
                }
            } else if (shownMark == Mark.DOT || shownMark == Mark.GAME) {
                context.theme.meter(context.canvas, 5, y + 3, 6, 6, 1.0f, Plates.alpha(Effects.color(effect.id), fade));
            } else if (shownMark == Mark.FLASK) {
                context.theme.icon(context.canvas, 57562, 4.0f, y + 1, 8.0f, Plates.alpha(Effects.color(effect.id) | 0xFF000000, fade));
            }
            int textX = shownMark == Mark.NONE ? 5 : 14;
            int color = (Boolean)this.colored.get(context) != false && effect.harmful ? -38050 : context.style.textColor;
            context.text(this.name(context, effect), textX, Plates.textY(y), Plates.alpha(color, fade));
            Plates.right(context, Potions.time(effect), width, y, Plates.alpha(ending ? -38050 : Plates.muted(context), fade));
            if (!((Boolean)this.bars.get(context)).booleanValue()) continue;
            context.theme.meter(context.canvas, 5, y + 12 - 1, width - 10, 2, this.spans.fraction(effect), Plates.alpha(Effects.color(effect.id), fade));
        }
    }

    static enum Mark implements Labeled
    {
        DOT("\u0422\u043e\u0447\u043a\u0430"),
        FLASK("\u0424\u043b\u0430\u043a\u043e\u043d"),
        NONE("\u0411\u0435\u0437 \u0437\u043d\u0430\u0447\u043a\u0430"),
        GAME("\u0418\u043a\u043e\u043d\u043a\u0430 \u0438\u0433\u0440\u044b");

        private final String label;

        private Mark(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

