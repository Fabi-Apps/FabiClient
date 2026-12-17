/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.OverlayModule;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="scoreboard_look", name="\u0422\u0430\u0431\u043b\u043e: \u043c\u0435\u0441\u0442\u043e \u0438 \u0432\u0438\u0434", description="\u0422\u0430\u0431\u043b\u043e \u0441\u0435\u0440\u0432\u0435\u0440\u0430 \u0441\u043f\u0440\u0430\u0432\u0430: \u043f\u0435\u0440\u0435\u0442\u0430\u0449\u0438\u0442\u044c, \u0441\u043a\u0440\u0443\u0433\u043b\u0438\u0442\u044c, \u0431\u0435\u0437 \u043a\u0440\u0430\u0441\u043d\u044b\u0445 \u0446\u0438\u0444\u0440", category=HudCategory.INFO, group=HudGroup.HUD, capability="scoreboard_look", at={Anchor.MIDDLE_RIGHT}, x=0, y=0)
public final class ScoreboardLook
extends OverlayModule {
    static final int FALLBACK_WIDTH = 110;
    static final int FALLBACK_HEIGHT = 120;
    static final int HEADER = 10;
    static final int OUTSET = 4;
    static final float RADIUS = 4.0f;
    static final int PLATE = -1945104108;
    static final int HEADER_TINT = 0x33000000;
    private static int left;
    private static int top;
    private static int right;
    private static int bottom;
    private static boolean known;
    private static int nextLeft;
    private static int nextTop;
    private static int nextRight;
    private static int nextBottom;
    private static boolean collecting;
    private static boolean offered;
    private final ModeSetting<Style> style = this.mode("style", "\u0412\u0438\u0434", Style.class, Style.ROUNDED);
    private final ModeSetting<Numbers> numbers = this.mode("numbers", "\u041a\u0440\u0430\u0441\u043d\u044b\u0435 \u0446\u0438\u0444\u0440\u044b", Numbers.class, Numbers.PLAIN);
    private final BoolSetting accent = this.bool("accent", "\u0410\u043a\u0446\u0435\u043d\u0442\u043d\u0430\u044f \u043f\u043e\u043b\u043e\u0441\u0430", true);

    @Override
    protected int[] footprint(HudContext context) {
        int[] nArray;
        if (known) {
            int[] nArray2 = new int[2];
            nArray2[0] = right - left + 8;
            nArray = nArray2;
            nArray2[1] = bottom - top + 8;
        } else {
            int[] nArray3 = new int[2];
            nArray3[0] = 110;
            nArray = nArray3;
            nArray3[1] = 120;
        }
        return nArray;
    }

    @Override
    protected int[] origin(int screenWidth, int screenHeight) {
        int[] nArray;
        if (known) {
            int[] nArray2 = new int[2];
            nArray2[0] = left - 4;
            nArray = nArray2;
            nArray2[1] = top - 4;
        } else {
            int[] nArray3 = new int[2];
            nArray3[0] = screenWidth - 110;
            nArray = nArray3;
            nArray3[1] = screenHeight / 2 - 60;
        }
        return nArray;
    }

    @Override
    protected String sample() {
        return Lang.tr("hud.scoreboard_look.sample");
    }

    private static ScoreboardLook live() {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active("scoreboard_look")) {
            return null;
        }
        HudModule module = hud.registry().get("scoreboard_look");
        return module instanceof ScoreboardLook ? (ScoreboardLook)module : null;
    }

    public static float[] transform(int screenWidth, int screenHeight) {
        return OverlayModule.transform("scoreboard_look", screenWidth, screenHeight);
    }

    public static void begin(HudCanvas canvas) {
        if (!offered && HudHooks.started()) {
            offered = true;
            HudHooks.provide("scoreboard_look");
        }
        collecting = true;
        nextLeft = Integer.MAX_VALUE;
        nextTop = Integer.MAX_VALUE;
        nextRight = Integer.MIN_VALUE;
        nextBottom = Integer.MIN_VALUE;
        ScoreboardLook look = ScoreboardLook.live();
        if (look != null && known && canvas != null) {
            look.plate(canvas);
        }
    }

    public static int fill(int fillLeft, int fillTop, int fillRight, int fillBottom, int argb) {
        ScoreboardLook look;
        if (collecting) {
            nextLeft = Math.min(nextLeft, fillLeft);
            nextTop = Math.min(nextTop, fillTop);
            nextRight = Math.max(nextRight, fillRight);
            nextBottom = Math.max(nextBottom, fillBottom);
        }
        return (look = ScoreboardLook.live()) == null || look.style.get() == Style.GAME ? argb : 0;
    }

    public static void end() {
        if (collecting && nextRight > nextLeft && nextBottom > nextTop) {
            left = nextLeft;
            top = nextTop;
            right = nextRight;
            bottom = nextBottom;
            known = true;
        }
        collecting = false;
    }

    public static boolean shadow(boolean asked) {
        ScoreboardLook look = ScoreboardLook.live();
        return asked || look != null && look.style.get() == Style.CLEAR;
    }

    public static int numbers() {
        ScoreboardLook look = ScoreboardLook.live();
        return look == null ? 0 : ((Numbers)look.numbers.get()).ordinal();
    }

    public static String score(String text) {
        int mode = ScoreboardLook.numbers();
        if (mode == 0 || text == null) {
            return text;
        }
        return mode == 2 ? "" : text.replaceAll("\u00a7.", "");
    }

    private void plate(HudCanvas canvas) {
        Style shown = (Style)this.style.get();
        if (shown == Style.GAME || shown == Style.CLEAR) {
            return;
        }
        float x = (float)left - 2.0f;
        float y = (float)top - 2.0f;
        float width = (float)(right - left) + 4.0f;
        float height = (float)(bottom - top) + 4.0f;
        float radius = 4.0f;
        Gfx.roundRect(canvas, x, y, width, height, radius, -1945104108);
        Gfx.roundRect(canvas, x, y, width, 13.0f, radius, 0x33000000);
        if (((Boolean)this.accent.get()).booleanValue()) {
            Hud hud = HudHooks.hud();
            int tone = hud == null ? -10566067 : hud.theme().accentColor() | 0xFF000000;
            Gfx.rect(canvas, x + radius, y + 10.0f + 2.0f, width - radius * 2.0f, 1.0f, tone);
        }
    }

    public static enum Style implements Labeled
    {
        GAME("\u041a\u0430\u043a \u0432 \u0438\u0433\u0440\u0435"),
        ROUNDED("\u0421\u043a\u0440\u0443\u0433\u043b\u0451\u043d\u043d\u043e\u0435"),
        CLEAR("\u0411\u0435\u0437 \u0444\u043e\u043d\u0430");

        private final String label;

        private Style(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    public static enum Numbers implements Labeled
    {
        KEEP("\u041a\u0430\u043a \u0435\u0441\u0442\u044c"),
        PLAIN("\u0411\u0435\u043b\u044b\u0435"),
        HIDE("\u0421\u043a\u0440\u044b\u0442\u044c");

        private final String label;

        private Numbers(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

