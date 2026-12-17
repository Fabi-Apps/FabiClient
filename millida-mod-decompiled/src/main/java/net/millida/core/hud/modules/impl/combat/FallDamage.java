/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.Locale;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fall.FallForecast;
import net.millida.core.hud.visual.fall.FallWatch;
import net.millida.core.i18n.Lang;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="fall_damage", name="\u0423\u0440\u043e\u043d \u043e\u0442 \u043f\u0430\u0434\u0435\u043d\u0438\u044f", description="\u041f\u043e\u043a\u0430 \u0432\u044b \u043f\u0430\u0434\u0430\u0435\u0442\u0435: \u043a\u0440\u0443\u0433 \u043d\u0430 \u043c\u0435\u0441\u0442\u0435 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u044f \u0438 \u0441\u043a\u043e\u043b\u044c\u043a\u043e \u0441\u0435\u0440\u0434\u0435\u0446 \u0441\u043d\u0438\u043c\u0435\u0442 \u0443\u0434\u0430\u0440 \u043e \u0437\u0435\u043c\u043b\u044e", category=HudCategory.PVP, group=HudGroup.HUD, capability="visual.world")
public final class FallDamage
extends HudModule {
    static final double MIN_SPEED = 0.25;
    static final double RADIUS = 0.45;
    static final double INNER = 0.28;
    static final double LIFT = 0.03;
    static final int STEPS = 56;
    static final float DOT = 1.6f;
    static final long PULSE_MILLIS = 600L;
    static final float TEXT = 8.0f;
    static final float HEART = 8.0f;
    static final int SAFE = -10566067;
    static final int MILD = -11170;
    static final int HARD = -30147;
    static final int DEADLY = -45747;
    private final BoolSetting ring = this.bool("ring", "\u041a\u0440\u0443\u0433 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u044f", true);
    private final BoolSetting number = this.bool("number", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0441\u0435\u0440\u0434\u0435\u0446 \u0441\u043d\u0438\u043c\u0435\u0442", true);
    private final BoolSetting safe = this.bool("safe", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0438 \u0431\u0435\u0437\u043e\u043f\u0430\u0441\u043d\u043e\u0435 \u043f\u0430\u0434\u0435\u043d\u0438\u0435", false);
    private final FallForecast forecast = new FallForecast();

    @Override
    public void draw(HudContext context, int width, int height) {
        boolean deadly;
        HudSnapshot game = context.game;
        FallWatch watch = FallWatch.client();
        if (context.preview || game.screenOpen || !game.inWorld || game.gliding || !watch.falling(0.25)) {
            return;
        }
        if (!this.forecast.read(VisualEffects.client().probe(), game.x, game.y, game.z, watch.fallDistance(), game.sneaking, game.effects)) {
            return;
        }
        FallForecast.Ground ground = this.forecast.ground();
        float damage = this.forecast.damage();
        boolean bl = deadly = ground == FallForecast.Ground.LAVA || game.health > 0.0f && damage >= game.health;
        if (!deadly && damage <= 0.0f && !((Boolean)this.safe.get(context)).booleanValue()) {
            return;
        }
        int tone = deadly ? -45747 : (damage <= 0.0f ? -10566067 : (game.health > 0.0f && damage >= game.health / 2.0f ? -30147 : -11170));
        float pulse = deadly ? 0.55f + 0.45f * (float)Math.abs(Math.sin(Math.PI * (double)context.now / 600.0)) : 1.0f;
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        double fov = WaypointHooks.fov();
        double groundY = this.forecast.landY() + 0.03;
        if (((Boolean)this.ring.get(context)).booleanValue()) {
            FallDamage.circle(context, eyeX, eyeY, eyeZ, yaw, pitch, fov, width, height, game.x, groundY, game.z, 0.45, Plates.alpha(tone, pulse));
            FallDamage.circle(context, eyeX, eyeY, eyeZ, yaw, pitch, fov, width, height, game.x, groundY, game.z, 0.28, Plates.alpha(tone, 0.35f * pulse));
        }
        if (!((Boolean)this.number.get(context)).booleanValue()) {
            return;
        }
        double[] at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, fov, width, height, game.x, groundY, game.z);
        if (at == null) {
            return;
        }
        FallDamage.label(context, (float)at[0], (float)at[1], damage, deadly, ground, tone);
    }

    private static void circle(HudContext context, double eyeX, double eyeY, double eyeZ, float yaw, float pitch, double fov, int width, int height, double cx, double cy, double cz, double radius, int argb) {
        for (int i = 0; i < 56; ++i) {
            double angle = Math.PI * 2 * (double)i / 56.0;
            double[] at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, fov, width, height, cx + Math.cos(angle) * radius, cy, cz + Math.sin(angle) * radius);
            if (at == null) continue;
            Gfx.roundRect(context.canvas, (float)at[0] - 0.8f, (float)at[1] - 0.8f, 1.6f, 1.6f, 0.8f, argb);
        }
    }

    private static void label(HudContext context, float x, float y, float damage, boolean deadly, FallForecast.Ground ground, int tone) {
        String text = ground == FallForecast.Ground.LAVA ? Lang.tr("hud.fall_damage.lava") : (deadly ? FallDamage.hearts(damage) + "  " + Lang.tr("hud.fall_damage.deadly") : FallDamage.hearts(damage));
        float textWidth = Plates.labelWidth(context, text, 8.0f, true);
        float plateWidth = 11.0f + textWidth + 8.0f;
        float plateHeight = 13.0f;
        float left = x - plateWidth / 2.0f;
        float top = y - plateHeight - 6.0f;
        boolean round = context.theme.roundedCorners();
        Gfx.roundRect(context.canvas, left, top, plateWidth, plateHeight, round ? plateHeight / 2.0f : 0.0f, -1072425703);
        context.theme.icon(context.canvas, 57589, left + 4.0f, top + (plateHeight - 8.0f) / 2.0f, 8.0f, tone);
        context.theme.label(context.canvas, text, left + 4.0f + 8.0f + 3.0f, top + 2.0f, 8.0f, true, tone);
    }

    static String hearts(float damage) {
        if (damage <= 0.0f) {
            return "0";
        }
        float hearts = damage / 2.0f;
        String shown = hearts == (float)Math.round(hearts) ? String.valueOf(Math.round(hearts)) : String.format(Locale.ROOT, "%.1f", Float.valueOf(hearts)).replace('.', ',');
        return "-" + shown;
    }
}

