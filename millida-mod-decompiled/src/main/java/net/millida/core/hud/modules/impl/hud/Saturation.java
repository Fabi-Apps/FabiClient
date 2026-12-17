/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.play.FoodPreview;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="saturation", name="\u041d\u0430\u0441\u044b\u0449\u0435\u043d\u0438\u0435", description="\u0413\u043e\u043b\u043e\u0434 \u0438 \u0441\u043a\u0440\u044b\u0442\u043e\u0435 \u043d\u0430\u0441\u044b\u0449\u0435\u043d\u0438\u0435", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.BOTTOM_RIGHT}, x=-2, y=-16)
public final class Saturation
extends TextModule {
    private static final HudSnapshot.Food SAMPLE_FOOD = new HudSnapshot.Food(5, 6.0f);
    private final BoolSetting preview = this.bool("preview", "\u041f\u0440\u0435\u0434\u043f\u0440\u043e\u0441\u043c\u043e\u0442\u0440 \u0435\u0434\u044b", true);
    private final BoolSetting result = this.bool("result", "\u0418\u0442\u043e\u0433 \u043f\u043e\u0441\u043b\u0435 \u0435\u0434\u044b", true);

    public Saturation() {
        this.preview.visibleWhen(HudHooks.whenProvided("saturation.food"));
        this.result.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return Saturation.this.preview.option().visible() && (Boolean)Saturation.this.preview.get() != false;
            }
        });
    }

    @Override
    protected List<String> lines(HudContext context) {
        FoodPreview eaten;
        boolean sample;
        HudSnapshot game = context.game;
        boolean bl = sample = game.food == Integer.MIN_VALUE;
        if (sample && !context.preview) {
            return new ArrayList<String>();
        }
        int food = sample ? 18 : game.food;
        float saturation = sample ? 4.5f : game.saturation;
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(Lang.tr("hud.saturation.line", food, Saturation.decimal(saturation)));
        HudSnapshot.Food held = sample && this.preview.option().visible() ? SAMPLE_FOOD : game.heldFood;
        FoodPreview foodPreview = eaten = (Boolean)this.preview.get(context) != false ? FoodPreview.after(food, saturation, held) : null;
        if (eaten != null) {
            lines.add((Boolean)this.result.get(context) != false ? Lang.tr("hud.saturation.after", Saturation.gain(String.valueOf(eaten.foodGain)), eaten.food, Saturation.gain(Saturation.decimal(eaten.saturationGain)), Saturation.decimal(eaten.saturation)) : Lang.tr("hud.saturation.gain", Saturation.gain(String.valueOf(eaten.foodGain)), Saturation.gain(Saturation.decimal(eaten.saturationGain))));
        }
        return lines;
    }

    private static String decimal(float value) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(value));
    }

    private static String gain(String amount) {
        return "+" + amount;
    }
}

