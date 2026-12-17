/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.HitFeed;
import net.millida.core.hud.modules.impl.combat.HitMarkers;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="damage_numbers", name="\u0426\u0438\u0444\u0440\u044b \u0443\u0440\u043e\u043d\u0430", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f \u0441\u043d\u044f\u043b \u0443\u0434\u0430\u0440, \u0432\u0441\u043f\u043b\u044b\u0432\u0430\u0435\u0442 \u043d\u0430\u0434 \u0446\u0435\u043b\u044c\u044e", category=HudCategory.PVP, group=HudGroup.HUD, capability="damage_numbers")
public final class DamageNumbers
extends HudModule {
    static final float RISE = 20.0f;
    static final float APPEAR = 0.15f;
    static final int SPREAD = 10;
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -1, -1, -1183762, -11170, -10566401, -4748033);
    private final ColorSetting killColor = this.color("killColor", "\u0426\u0432\u0435\u0442 \u0434\u043e\u0431\u0438\u0432\u0430\u043d\u0438\u044f", -38050, -38050, -11170, -4748033, -1);
    private final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 50, 200, 10, 100, "%");
    private final IntSetting duration = this.slider("duration", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 400, 2000, 100, 900, " \u043c\u0441");
    private final BoolSetting mobs = this.bool("mobs", "\u0418 \u043f\u043e \u043c\u043e\u0431\u0430\u043c", true);

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        HudSnapshot game = context.game;
        if (game.screenOpen) {
            return;
        }
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        long life = ((Integer)this.duration.get(context)).intValue();
        float scale = (float)((Integer)this.size.get(context)).intValue() / 100.0f;
        boolean withMobs = (Boolean)this.mobs.get(context);
        for (HitFeed.Damage hit : context.hud.hits().damage()) {
            double[] at;
            long age;
            if (!withMobs && !hit.player || (age = context.now - hit.at) < 0L || age >= life || (at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), screenWidth, screenHeight, hit.x, hit.y, hit.z)) == null) continue;
            float t = (float)age / (float)life;
            float alpha = t < 0.15f ? t / 0.15f : 1.0f - (t - 0.15f) / 0.85f;
            int argb = HitMarkers.faded(hit.kill ? (Integer)this.killColor.get(context) : (Integer)this.color.get(context), alpha);
            if (argb >>> 24 == 0) continue;
            String label = HitFeed.amount(hit.amount);
            float shown = hit.kill ? scale * 1.25f : scale;
            float x = (float)at[0] + (float)(hit.seed * 7 % 21) - 10.0f;
            float y = (float)at[1] - 20.0f * t;
            context.canvas.push();
            context.canvas.translate(x, y);
            context.canvas.scale(shown);
            context.text(label, -context.width(label) / 2, -9, argb);
            context.canvas.pop();
        }
    }
}

