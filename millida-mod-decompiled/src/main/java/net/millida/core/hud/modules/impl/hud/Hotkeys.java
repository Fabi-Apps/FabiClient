/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.hud.RowMotion;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.Palette;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="hotkeys", name="\u0413\u043e\u0440\u044f\u0447\u0438\u0435 \u043a\u043b\u0430\u0432\u0438\u0448\u0438", description="\u041c\u043e\u0434\u0443\u043b\u0438 \u0441\u043e \u0441\u0432\u043e\u0435\u0439 \u043a\u043b\u0430\u0432\u0438\u0448\u0435\u0439 \u0438 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u044b \u043b\u0438 \u043e\u043d\u0438", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.MIDDLE_LEFT}, x=2, y=40)
public final class Hotkeys
extends HudModule {
    private static final String TITLE = "hud.hotkeys.title";
    private static final float CHIP_TEXT = 6.5f;
    private static final long MOTION_MILLIS = 200L;
    private static final float SLIDE = 8.0f;
    final BoolSetting header = this.bool("header", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a", true);
    private final BoolSetting onlyOn = this.bool("onlyOn", "\u0422\u043e\u043b\u044c\u043a\u043e \u0432\u043a\u043b\u044e\u0447\u0451\u043d\u043d\u044b\u0435", false);
    private final BoolSetting mode = this.bool("mode", "\u0423\u0434\u0435\u0440\u0436\u0430\u043d\u0438\u0435 \u0438\u043b\u0438 \u043d\u0430\u0436\u0430\u0442\u0438\u0435", true);
    private final ModeSetting<View> view = this.mode("view", "\u0412\u0438\u0434", View.class, View.LIST);
    private final BoolSetting animate = this.bool("animate", "\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438", false);
    private final RowMotion motion = new RowMotion(200L);

    private List<Bound> bound(HudContext context) {
        ArrayList<Bound> out = new ArrayList<Bound>();
        for (HudModule module : context.hud.registry().modules()) {
            boolean on;
            String key;
            ModuleState state = context.hud.state(module.id());
            if (state == null || state.toggleKey().isEmpty() || !context.hud.available(module) || context.hud.hidden(module) || (key = context.hud.keyName(state.toggleKey())) == null || !(on = context.hud.active(module)) && ((Boolean)this.onlyOn.get(context)).booleanValue()) continue;
            out.add(new Bound(module.id(), ModuleText.name(module), key, on, state.holdKey()));
        }
        if (out.isEmpty() && context.preview) {
            out.add(new Bound("sample_zoom", Lang.tr("hud.hotkeys.sample_zoom"), "C", true, true));
            out.add(new Bound("sample_fullbright", Lang.tr("hud.hotkeys.sample_fullbright"), "G", true, false));
            out.add(new Bound("sample_freelook", Lang.tr("hud.hotkeys.sample_freelook"), "Alt", false, true));
        }
        return out;
    }

    private static int chipWidth(HudContext context, String key) {
        int text = Math.max(Math.round(Plates.labelWidth(context, key, 6.5f, true)), Math.round((float)context.canvas.textWidth(key) * 6.5f / 8.0f));
        return Math.max(11, text + 7);
    }

    private String mode(HudContext context, Bound bound) {
        return ((Boolean)this.mode.get(context)).booleanValue() ? (bound.hold ? Lang.tr("hud.hotkeys.hold") : Lang.tr("hud.hotkeys.toggle")) : "";
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.bound(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        List<Bound> rows = this.bound(context);
        int widest = 0;
        for (Bound bound : rows) {
            String shownMode = this.mode(context, bound);
            int right = Hotkeys.chipWidth(context, bound.key) + (shownMode.isEmpty() ? 0 : Math.round(Plates.labelWidth(context, shownMode, 6.5f, false)) + 4);
            widest = Math.max(widest, 9 + context.width(bound.name) + 8 + right);
        }
        return new int[]{Plates.width(context, Lang.tr(TITLE), widest), Plates.height(context, rows.size())};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Plates.plate(context, width, height, 57988, Lang.tr(TITLE));
        List<Bound> rows = this.bound(context);
        int accent = context.theme.accentColor() | 0xFF000000;
        boolean instant = context.preview || (Boolean)this.animate.get(context) == false;
        boolean keyFirst = this.view.get(context) == View.KEY_FIRST;
        for (int i = 0; i < rows.size(); ++i) {
            int nameX;
            Bound bound = rows.get(i);
            int y = Plates.rowY(context, i);
            float appear = this.motion.appear(bound.id, bound.on, context.now, instant);
            float lit = this.motion.lit(bound.id, bound.on, context.now, instant);
            context.canvas.push();
            context.canvas.translate(-8.0f * (1.0f - appear), 0.0f);
            int dot = Palette.lerp(Plates.alpha(Plates.muted(context), 0.45f), accent, lit);
            int text = Palette.lerp(Plates.muted(context), context.style.textColor, lit);
            int chip = Hotkeys.chipWidth(context, bound.key);
            int chipX = keyFirst ? 5 : width - 5 - chip;
            int n = nameX = keyFirst ? 5 + chip + 4 : 14;
            if (!keyFirst) {
                context.theme.meter(context.canvas, 5, y + 4, 5, 5, 1.0f, Plates.alpha(dot, appear));
            }
            context.text(bound.name, nameX, Plates.textY(y), Plates.alpha(text, appear));
            context.theme.chip(context.canvas, chipX, y + 1, chip, 10, bound.key, lit >= 0.5f);
            String shownMode = this.mode(context, bound);
            if (!shownMode.isEmpty()) {
                float modeWidth = Plates.labelWidth(context, shownMode, 6.5f, false);
                float modeX = keyFirst ? (float)(width - 5) - modeWidth : (float)(chipX - 4) - modeWidth;
                context.theme.label(context.canvas, shownMode, modeX, (float)y + 2.5f, 6.5f, false, Plates.alpha(Plates.muted(context), 0.8f * appear));
            }
            context.canvas.pop();
        }
        this.motion.prune(context.now);
    }

    static enum View implements Labeled
    {
        LIST("\u0421\u043f\u0438\u0441\u043e\u043a"),
        KEY_FIRST("\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u0441\u043b\u0435\u0432\u0430");

        private final String label;

        private View(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    private static final class Bound {
        final String id;
        final String name;
        final String key;
        final boolean on;
        final boolean hold;

        Bound(String id, String name, String key, boolean on, boolean hold) {
            this.id = id;
            this.name = name;
            this.key = key;
            this.on = on;
            this.hold = hold;
        }
    }
}

