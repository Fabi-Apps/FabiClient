/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.HurtArcs;
import net.millida.core.hud.modules.impl.combat.HitMarkers;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="damage_direction", name="\u041d\u0430\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u0443\u0440\u043e\u043d\u0430", description="\u041a\u0440\u0430\u0441\u043d\u0430\u044f \u0434\u0443\u0433\u0430 \u0443 \u0446\u0435\u043d\u0442\u0440\u0430 \u044d\u043a\u0440\u0430\u043d\u0430 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442, \u043e\u0442\u043a\u0443\u0434\u0430 \u043f\u0440\u0438\u0448\u0451\u043b \u0443\u0434\u0430\u0440", category=HudCategory.PVP, group=HudGroup.HUD, capability="damage_direction")
public final class DamageDirection
extends HudModule {
    static final int RED = -419481030;
    static final float HALF_SPAN = 24.0f;
    private final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 20, 120, 5, 60, "px");
    private final IntSetting thickness = this.slider("thickness", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 6, 1, 3, "px");
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -419481030, -419481030, -38050, -11170, -4748033, -1);
    private final IntSetting duration = this.slider("duration", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 500, 4000, 250, 1500, " \u043c\u0441");
    private final BoolSetting playersOnly = this.bool("playersOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u043e\u0442 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", false);

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.game.screenOpen) {
            return;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        int r = (Integer)this.radius.get(context);
        int thick = (Integer)this.thickness.get(context);
        int argb = (Integer)this.color.get(context);
        long life = ((Integer)this.duration.get(context)).intValue();
        boolean players = (Boolean)this.playersOnly.get(context);
        for (HurtArcs.Arc arc : context.hud.hurts().arcs()) {
            float alpha;
            if (players && !arc.fromPlayer || (alpha = HurtArcs.fade(context.now - arc.at, life)) <= 0.0f) continue;
            DamageDirection.arc(context, cx, cy, r, thick, HurtArcs.screenAngle(arc.bearing, context.game.yaw), argb, alpha);
        }
    }

    private static void arc(HudContext context, int cx, int cy, int r, int thick, float centre, int argb, float alpha) {
        int steps = Math.max(8, Math.round((float)Math.toRadians(48.0) * (float)r));
        int half = thick / 2;
        for (int i = 0; i <= steps; ++i) {
            float share = (float)i / (float)steps * 2.0f - 1.0f;
            double angle = Math.toRadians(centre + share * 24.0f);
            float edge = 1.0f - share * share * 0.6f;
            int x = cx + (int)Math.round(Math.sin(angle) * (double)r);
            int y = cy - (int)Math.round(Math.cos(angle) * (double)r);
            int shown = HitMarkers.faded(argb, alpha * edge);
            context.canvas.fill(x - half, y - half, x - half + thick, y - half + thick, shown);
        }
    }
}

