/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.hud.Effects;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.play.EffectSpans;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.EffectBarLayout;
import net.millida.core.hud.visual.Palette;

@ModuleInfo(id="effect_bars", name="\u041f\u043e\u043b\u043e\u0441\u043a\u0438 \u044d\u0444\u0444\u0435\u043a\u0442\u043e\u0432", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c, \u043f\u043e\u0434 \u0437\u043d\u0430\u0447\u043a\u0430\u043c\u0438 \u044d\u0444\u0444\u0435\u043a\u0442\u043e\u0432", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="effect_bars")
public final class EffectBars
extends HudModule {
    static final int TRACK = -1342177280;
    static final int FLASH = -1;
    private final BoolSetting blink = this.bool("blink", "\u041c\u0438\u0433\u0430\u0442\u044c \u0432 \u043a\u043e\u043d\u0446\u0435", true);
    private final IntSetting blinkSeconds = this.slider("blinkSeconds", "\u041c\u0438\u0433\u0430\u0442\u044c \u0437\u0430", 1, 10, 1, 5, " \u0441");
    private final IntSetting height = this.slider("height", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 3, 1, 2, "px");
    private final BoolSetting colored = this.bool("colored", "\u0426\u0432\u0435\u0442 \u044d\u0444\u0444\u0435\u043a\u0442\u0430", true);
    private final EffectSpans spans = new EffectSpans();

    public EffectBars() {
        this.blinkSeconds.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)EffectBars.this.blink.get();
            }
        });
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (!context.preview && context.game.screenOpen) {
            return;
        }
        List<HudSnapshot.Effect> icons = context.preview ? EffectBars.sample(context) : context.game.iconEffects;
        this.spans.observe(icons);
        int good = 0;
        int bad = 0;
        for (HudSnapshot.Effect effect : icons) {
            int index = effect.harmful ? bad++ : good++;
            int x = EffectBarLayout.tileX(screenWidth, index) + 3;
            int y = EffectBarLayout.tileY(effect.harmful) + 24 - 1 - (Integer)this.height.get(context);
            this.bar(context, effect, x, y);
        }
    }

    private void bar(HudContext context, HudSnapshot.Effect effect, int x, int y) {
        int tone;
        int thick = (Integer)this.height.get(context);
        context.canvas.fill(x, y, x + 18, y + thick, -1342177280);
        int n = tone = (Boolean)this.colored.get(context) != false ? Effects.color(effect.id) | 0xFF000000 : -1;
        if (((Boolean)this.blink.get(context)).booleanValue() && EffectBarLayout.ending(effect.duration, (Integer)this.blinkSeconds.get(context))) {
            tone = Palette.lerp(tone, -1, EffectBarLayout.flash(context.now));
        }
        int filled = Math.max(1, Math.round(18.0f * this.spans.fraction(effect)));
        context.canvas.fill(x, y, x + filled, y + thick, tone);
    }

    private static List<HudSnapshot.Effect> sample(HudContext context) {
        ArrayList<HudSnapshot.Effect> list = new ArrayList<HudSnapshot.Effect>(context.game.effects);
        if (list.isEmpty()) {
            list.add(new HudSnapshot.Effect("Speed", "effect.minecraft.speed", 0, 80, false));
        }
        return list;
    }
}

