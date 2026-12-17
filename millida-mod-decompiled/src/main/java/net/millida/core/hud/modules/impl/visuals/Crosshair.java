/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.setting.TextSetting;
import net.millida.core.hud.visual.AimReach;
import net.millida.core.hud.visual.CrosshairPixels;
import net.millida.core.hud.visual.FreeLook;
import net.millida.core.hud.visual.Palette;

@ModuleInfo(id="crosshair", name="\u041f\u0440\u0438\u0446\u0435\u043b", description="\u0421\u0432\u043e\u044f \u0444\u043e\u0440\u043c\u0430, \u0440\u0430\u0437\u043c\u0435\u0440, \u0437\u0430\u0437\u043e\u0440 \u0438 \u0446\u0432\u0435\u0442 \u043f\u0440\u0438\u0446\u0435\u043b\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="crosshair")
public final class Crosshair
extends HudModule {
    private final ModeSetting<Shape> shape = this.mode("shape", "\u0424\u043e\u0440\u043c\u0430", Shape.class, Shape.CROSS);
    private final IntSetting size = this.slider("size", "\u0414\u043b\u0438\u043d\u0430", 1, 10, 1, 4, "px");
    private final IntSetting gap = this.slider("gap", "\u0417\u0430\u0437\u043e\u0440", 0, 8, 1, 2, "px");
    private final IntSetting thickness = this.slider("thickness", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 4, 1, 1, "px");
    private final BoolSetting dot = this.bool("dot", "\u0422\u043e\u0447\u043a\u0430 \u0432 \u0446\u0435\u043d\u0442\u0440\u0435", false);
    private final BoolSetting outline = this.bool("outline", "\u041e\u0431\u0432\u043e\u0434\u043a\u0430", true);
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -1, -10566067, -11170, -10566401, -38050, -4748033, -16777216);
    private final BoolSetting aimPlayers = this.bool("aimPlayers", "\u0426\u0432\u0435\u0442 \u043f\u0440\u0438 \u043d\u0430\u0432\u0435\u0434\u0435\u043d\u0438\u0438 \u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u0430", false);
    private final BoolSetting aimMobs = this.bool("aimMobs", "...\u0438 \u043d\u0430 \u043c\u043e\u0431\u043e\u0432", false);
    private final ColorSetting aimColor = this.color("aimColor", "\u0426\u0432\u0435\u0442 \u043f\u0440\u0438 \u043d\u0430\u0432\u0435\u0434\u0435\u043d\u0438\u0438", -38050, -38050, -11170, -10566067, -10566401, -4748033, -1);
    private final BoolSetting reach = this.bool("reach", "\u0426\u0432\u0435\u0442 \u0432 \u0437\u043e\u043d\u0435 \u0443\u0434\u0430\u0440\u0430", false);
    private final IntSetting reachLimit = this.slider("reachLimit", "\u0417\u043e\u043d\u0430 \u0443\u0434\u0430\u0440\u0430", 2, 6, 1, 3, "\u0431\u043b.");
    private final ColorSetting reachColor = this.color("reachColor", "\u0426\u0432\u0435\u0442 \u0443\u0434\u0430\u0440\u0430", -10566067, -10566067, -11170, -10566401, -38050, -1);
    private final TextSetting pixels = this.text("pixels", "\u0420\u0438\u0441\u0443\u043d\u043e\u043a", 57);
    private final IntSetting cell = this.slider("cell", "\u0420\u0430\u0437\u043c\u0435\u0440 \u043a\u043b\u0435\u0442\u043a\u0438", 1, 3, 1, 1, "px");
    private final TextSetting pixelSets = this.text("pixelSets", "\u041d\u0430\u0431\u043e\u0440\u044b", 232);
    private String decodedFrom;
    private boolean[] decoded;
    private float aimShare;
    private float reachShare;
    private long aimAt = -1L;
    static final long AIM_FADE_MILLIS = 100L;
    public static final String PIXELS = "pixels";
    public static final String SETS = "pixelSets";

    public Crosshair() {
        Callable<Boolean> drawn = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Crosshair.this.shape.is(Shape.DRAWN);
            }
        };
        Callable<Boolean> built = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return !Crosshair.this.shape.is(Shape.DRAWN);
            }
        };
        this.pixels.visibleWhen(drawn);
        this.cell.visibleWhen(drawn);
        this.pixelSets.visibleWhen(() -> Boolean.FALSE);
        this.size.visibleWhen(built);
        this.gap.visibleWhen(built);
        this.thickness.visibleWhen(built);
        this.dot.visibleWhen(built);
        Callable<Boolean> aiming = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)Crosshair.this.aimPlayers.get();
            }
        };
        this.aimMobs.visibleWhen(aiming);
        this.aimColor.visibleWhen(aiming);
        Callable<Boolean> reaching = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)Crosshair.this.reach.get();
            }
        };
        this.reachLimit.visibleWhen(reaching);
        this.reachColor.visibleWhen(reaching);
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.game.thirdPerson || context.game.screenOpen || context.game.debugScreen || FreeLook.on()) {
            return;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        int length = (Integer)this.size.get(context);
        int space = (Integer)this.gap.get(context);
        int thick = (Integer)this.thickness.get(context);
        int argb = this.aimed(context, (Integer)this.color.get(context));
        boolean outlined = (Boolean)this.outline.get(context);
        Shape form = (Shape)this.shape.get(context);
        if (form == Shape.DRAWN) {
            this.drawn(context, cx, cy, argb, outlined);
            return;
        }
        int half = thick / 2;
        int lo = -half;
        int hi = thick - half;
        if (form == Shape.DOT) {
            Crosshair.bar(context, cx + lo, cy + lo, cx + hi, cy + hi, argb, outlined);
            return;
        }
        if (form == Shape.SQUARE) {
            int r = space + length;
            Crosshair.bar(context, cx - r, cy - r, cx + r + 1, cy - r + thick, argb, outlined);
            Crosshair.bar(context, cx - r, cy + r + 1 - thick, cx + r + 1, cy + r + 1, argb, outlined);
            Crosshair.bar(context, cx - r, cy - r + thick, cx - r + thick, cy + r + 1 - thick, argb, outlined);
            Crosshair.bar(context, cx + r + 1 - thick, cy - r + thick, cx + r + 1, cy + r + 1 - thick, argb, outlined);
        } else {
            if (form != Shape.T) {
                Crosshair.bar(context, cx + lo, cy - space - length, cx + hi, cy - space, argb, outlined);
            }
            Crosshair.bar(context, cx + lo, cy + space + 1, cx + hi, cy + space + 1 + length, argb, outlined);
            Crosshair.bar(context, cx - space - length, cy + lo, cx - space, cy + hi, argb, outlined);
            Crosshair.bar(context, cx + space + 1, cy + lo, cx + space + 1 + length, cy + hi, argb, outlined);
        }
        if (((Boolean)this.dot.get(context)).booleanValue()) {
            Crosshair.bar(context, cx + lo, cy + lo, cx + hi, cy + hi, argb, outlined);
        }
    }

    private int aimed(HudContext context, int argb) {
        boolean on = (Boolean)this.aimPlayers.get(context) != false && (context.game.aimPlayer || (Boolean)this.aimMobs.get(context) != false && context.game.aimEntity != null);
        boolean near = (Boolean)this.reach.get(context) != false && context.game.aimEntity != null && AimReach.within(context.game.aimDistance, (Integer)this.reachLimit.get(context));
        long elapsed = this.aimAt < 0L ? 0L : Math.max(0L, context.now - this.aimAt);
        this.aimAt = context.now;
        float step = (float)elapsed / 100.0f;
        this.aimShare = on ? Math.min(1.0f, this.aimShare + step) : Math.max(0.0f, this.aimShare - step);
        this.reachShare = near ? Math.min(1.0f, this.reachShare + step) : Math.max(0.0f, this.reachShare - step);
        int out = this.aimShare <= 0.0f ? argb : Palette.lerp(argb, (Integer)this.aimColor.get(context), this.aimShare);
        return this.reachShare <= 0.0f ? out : Palette.lerp(out, (Integer)this.reachColor.get(context), this.reachShare);
    }

    private void drawn(HudContext context, int cx, int cy, int argb, boolean outlined) {
        int col;
        int row;
        String text = (String)this.pixels.get(context);
        if (this.decoded == null || !text.equals(this.decodedFrom)) {
            this.decoded = CrosshairPixels.decode(text);
            this.decodedFrom = text;
        }
        boolean[] cells = this.decoded;
        int s = (Integer)this.cell.get(context);
        int size = 15;
        int left = cx - 7 * s;
        int top = cy - 7 * s;
        if (outlined) {
            for (row = -1; row <= size; ++row) {
                for (col = -1; col <= size; ++col) {
                    if (Crosshair.lit(cells, col, row) || !Crosshair.nearLit(cells, col, row)) continue;
                    context.canvas.fill(left + col * s, top + row * s, left + (col + 1) * s, top + (row + 1) * s, -2013265920);
                }
            }
        }
        for (row = 0; row < size; ++row) {
            for (col = 0; col < size; ++col) {
                if (!cells[CrosshairPixels.index(col, row)]) continue;
                context.canvas.fill(left + col * s, top + row * s, left + (col + 1) * s, top + (row + 1) * s, argb);
            }
        }
    }

    private static boolean lit(boolean[] cells, int col, int row) {
        return col >= 0 && row >= 0 && col < 15 && row < 15 && cells[CrosshairPixels.index(col, row)];
    }

    private static boolean nearLit(boolean[] cells, int col, int row) {
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                if (dx == 0 && dy == 0 || !Crosshair.lit(cells, col + dx, row + dy)) continue;
                return true;
            }
        }
        return false;
    }

    private static void bar(HudContext context, int left, int top, int right, int bottom, int color, boolean outline) {
        if (outline) {
            context.canvas.fill(left - 1, top - 1, right + 1, bottom + 1, -2013265920);
        }
        context.canvas.fill(left, top, right, bottom, color);
    }

    static enum Shape implements Labeled
    {
        CROSS("\u041a\u0440\u0435\u0441\u0442"),
        DOT("\u0422\u043e\u0447\u043a\u0430"),
        T("\u0411\u0443\u043a\u0432\u0430 \u0422"),
        SQUARE("\u041a\u0432\u0430\u0434\u0440\u0430\u0442"),
        DRAWN("\u041d\u0430\u0440\u0438\u0441\u043e\u0432\u0430\u0442\u044c \u0441\u0432\u043e\u0439");

        private final String label;

        private Shape(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

