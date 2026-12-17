/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxShots;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="hit_particles", name="\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u0443\u0434\u0430\u0440\u0430", description="\u0417\u0432\u0451\u0437\u0434\u044b, \u0441\u0435\u0440\u0434\u0446\u0430, \u0438\u0441\u043a\u0440\u044b \u0438\u043b\u0438 \u043f\u0443\u0437\u044b\u0440\u0438 \u043e\u0442 \u0432\u0430\u0448\u0438\u0445 \u0443\u0434\u0430\u0440\u043e\u0432", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.combat")
public final class HitParticles
extends Visual {
    static final float LABEL_RISE = 12.0f;
    static final float LABEL_APPEAR = 0.08f;
    static final double LABEL_LIFT = 0.35;
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "star", "star", "\u0417\u0432\u0451\u0437\u0434\u044b", "heart", "\u0421\u0435\u0440\u0434\u0446\u0430", "spark", "\u0418\u0441\u043a\u0440\u044b", "bubble", "\u041f\u0443\u0437\u044b\u0440\u0438", "flash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430", "cube", "\u041a\u0443\u0431", "shockwave", "\u0412\u043e\u043b\u043d\u0430", "torus", "\u0422\u043e\u0440", "impact", "\u041a\u043e\u043b\u044c\u0446\u043e \u0443\u0434\u0430\u0440\u0430", "glass", "\u0421\u0442\u0435\u043a\u043b\u044f\u043d\u043d\u044b\u0439 \u043f\u0443\u0437\u044b\u0440\u044c", "neon", "\u041d\u0435\u043e\u043d\u043e\u0432\u043e\u0435 \u043a\u043e\u043b\u044c\u0446\u043e", "starRing", "\u0417\u0432\u0451\u0437\u0434\u043d\u043e\u0435 \u043a\u043e\u043b\u044c\u0446\u043e").plus("glass", "neon", "starRing");
    final IntSetting count = this.slider("count", "\u041a\u043e\u043b\u0438\u0447\u0435\u0441\u0442\u0432\u043e", 2, 30, 1, 10, "");
    final ChoiceSetting colorMode = this.colorMode("solid");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -11170);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -38050);
    final IntSetting speed = this.slider("speed", "\u0420\u0430\u0437\u043b\u0451\u0442", 1, 10, 1, 4, "");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 4, "");
    final BoolSetting fall = this.bool("fall", "\u041f\u0430\u0434\u0430\u044e\u0442 \u0432\u043d\u0438\u0437", false);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final ChoiceSetting mace = this.choice("mace", "\u0423\u0434\u0430\u0440 \u0431\u0443\u043b\u0430\u0432\u043e\u0439", "off", "off", "\u0412\u044b\u043a\u043b", "wave", "\u0412\u043e\u043b\u043d\u0430 \u0438 \u0432\u0441\u043f\u044b\u0448\u043a\u0430", "full", "\u0412\u043e\u043b\u043d\u0430, \u0432\u0441\u043f\u044b\u0448\u043a\u0430 \u0438 \u0442\u0440\u0435\u0449\u0438\u043d\u044b").plus("wave", "full");
    final BoolSetting projectiles = this.bool("projectiles", "\u041f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u0435 \u0441\u0432\u043e\u0438\u0445 \u0441\u043d\u0430\u0440\u044f\u0434\u043e\u0432", false);
    final BoolSetting arrowLabel = this.bool("arrowLabel", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c \u043d\u0430\u0434 \u0441\u0442\u0440\u0435\u043b\u043e\u0439", false);

    @Override
    public void draw(HudContext context, int width, int height) {
        HudSnapshot game = context.game;
        if (context.preview || game.screenOpen || !((Boolean)this.arrowLabel.get(context)).booleanValue()) {
            return;
        }
        FxShots shots = FxShots.client();
        if (shots.labels() == 0) {
            return;
        }
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        int tint = (Integer)this.color.get(context) & 0xFFFFFF;
        for (int n = 0; n < shots.labels(); ++n) {
            float t;
            float alpha;
            int a;
            double[] at;
            long age = context.now - shots.labelAt(n);
            if (age < 0L || age >= 4000L || (at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), width, height, shots.labelX(n), shots.labelY(n) + 0.35, shots.labelZ(n))) == null || (a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha = (t = (float)age / 4000.0f) < 0.08f ? t / 0.08f : 1.0f - (t - 0.08f) / 0.92f)) * 255.0f)) == 0) continue;
            String label = Math.round(shots.labelDistance(n)) + " \u043c";
            context.canvas.push();
            context.canvas.translate((float)at[0], (float)at[1] - 12.0f * FxEase.outQuad(t));
            context.text(label, -context.width(label) / 2, -9, a << 24 | tint);
            context.canvas.pop();
        }
    }
}

