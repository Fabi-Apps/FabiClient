/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.overlay.ProjectileTarget;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.aim.ProjectilePath;
import net.millida.core.hud.visual.fx.FxPath;
import net.millida.core.hud.visual.fx.FxScene;

@ModuleInfo(id="trajectory", name="\u0422\u0440\u0430\u0435\u043a\u0442\u043e\u0440\u0438\u044f \u0441\u043d\u0430\u0440\u044f\u0434\u0430", description="\u041b\u0438\u043d\u0438\u044f \u043f\u043e\u043b\u0451\u0442\u0430 \u0438 \u0442\u043e\u0447\u043a\u0430 \u043f\u0430\u0434\u0435\u043d\u0438\u044f \u0441\u0432\u043e\u0435\u0439 \u0441\u0442\u0440\u0435\u043b\u044b, \u0436\u0435\u043c\u0447\u0443\u0433\u0430 \u0438\u043b\u0438 \u0437\u0435\u043b\u044c\u044f \u043f\u0440\u0438 \u043f\u0440\u0438\u0446\u0435\u043b\u0438\u0432\u0430\u043d\u0438\u0438", category=HudCategory.PVP, group=HudGroup.VISUALS, capability="visual.world")
public final class Trajectory
extends Visual
implements FxPath.Feed {
    final BoolSetting arrows = this.bool("arrows", "\u041b\u0443\u043a, \u0430\u0440\u0431\u0430\u043b\u0435\u0442 \u0438 \u0442\u0440\u0435\u0437\u0443\u0431\u0435\u0446", true);
    final BoolSetting pearls = this.bool("pearls", "\u0416\u0435\u043c\u0447\u0443\u0433", true);
    final BoolSetting thrown = this.bool("thrown", "\u0421\u043d\u0435\u0436\u043a\u0438, \u044f\u0439\u0446\u0430, \u0437\u0435\u043b\u044c\u044f \u0438 \u043f\u0443\u0437\u044b\u0440\u044c\u043a\u0438", true);
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting size = this.slider("size", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 5, 1, 2, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 50, "%");
    final BoolSetting landing = this.bool("landing", "\u0422\u043e\u0447\u043a\u0430 \u043f\u0430\u0434\u0435\u043d\u0438\u044f", true);
    final BoolSetting target = this.bool("target", "\u041f\u043e\u0434\u0441\u0432\u0435\u0442\u043a\u0430 \u0446\u0435\u043b\u0438", true);
    static final double HAND_SIDE = 0.32;
    static final double HAND_DROP = 0.22;
    static final double HAND_BLEND = 7.0;
    private final ProjectilePath.Trace trace = new ProjectilePath.Trace();

    public Trajectory() {
        FxScene.client().path().feed(this);
    }

    @Override
    public void refresh(FxPath path, double cameraX, double cameraY, double cameraZ, float cameraYaw, float cameraPitch, long wall) {
        ModuleState state;
        Hud hud = HudHooks.hud();
        HudSnapshot game = hud == null ? null : hud.game();
        ModuleState moduleState = state = HudHooks.active("trajectory") ? HudHooks.state("trajectory") : null;
        if (game == null || state == null || game.screenOpen || !game.inWorld) {
            return;
        }
        ProjectilePath.Kind kind = this.kind(game, state);
        if (kind == null) {
            return;
        }
        boolean firstPerson = !game.thirdPerson;
        double eyeX = firstPerson ? cameraX : game.x;
        double eyeY = firstPerson ? cameraY : game.y + 1.62;
        double eyeZ = firstPerson ? cameraZ : game.z;
        float yaw = firstPerson ? cameraYaw : game.yaw;
        float pitch = firstPerson ? cameraPitch : game.pitch;
        ProjectilePath.trace(kind, eyeX, eyeY, eyeZ, yaw, pitch, VisualEffects.client().probe(), this.trace);
        if (state.bool(this.target.id())) {
            boolean gradient = "gradient".equals(state.text(this.colorMode.id()));
            ProjectileTarget.aim(this.trace.points, this.trace.count, state.integer(gradient ? this.color2.id() : this.color.id()), state.integer(this.size.id()), wall);
        }
        if (firstPerson) {
            this.fromHand(yaw);
        }
        path.show(this.trace.points, this.trace.count, this.trace.hit, this.trace.hitX, this.trace.hitY, this.trace.hitZ, state.text(this.colorMode.id()), state.integer(this.color.id()), state.integer(this.color2.id()), state.integer(this.size.id()), (float)state.integer(this.glow.id()) / 100.0f, state.bool(this.landing.id()), wall);
    }

    private void fromHand(float yaw) {
        double radians = Math.toRadians(yaw);
        double rightX = -Math.cos(radians) * 0.32;
        double rightZ = -Math.sin(radians) * 0.32;
        double[] p = this.trace.points;
        double along = 0.0;
        for (int i = 0; i < this.trace.count; ++i) {
            if (i > 0) {
                double dx = p[i * 3] - p[(i - 1) * 3];
                double dy = p[i * 3 + 1] - p[(i - 1) * 3 + 1];
                double dz = p[i * 3 + 2] - p[(i - 1) * 3 + 2];
                along += Math.sqrt(dx * dx + dy * dy + dz * dz);
            }
            if (along >= 7.0) break;
            double t = 1.0 - along / 7.0;
            double weight = t * t * (3.0 - 2.0 * t);
            int n = i * 3;
            p[n] = p[n] + rightX * weight;
            int n2 = i * 3 + 1;
            p[n2] = p[n2] - 0.22 * weight;
            int n3 = i * 3 + 2;
            p[n3] = p[n3] + rightZ * weight;
        }
    }

    private ProjectilePath.Kind kind(HudSnapshot game, ModuleState state) {
        ProjectilePath.Kind main = this.allowed(ProjectilePath.kind(Trajectory.id(game.mainHand), game.useKind, game.useTicks), state);
        if (main != null) {
            return main;
        }
        return this.allowed(ProjectilePath.kind(Trajectory.id(game.offHand), game.useKind, game.useTicks), state);
    }

    private static String id(HudSnapshot.Item item) {
        return item == null ? null : item.id;
    }

    private ProjectilePath.Kind allowed(ProjectilePath.Kind kind, ModuleState state) {
        if (kind == null) {
            return null;
        }
        if ("pearl".equals(kind.id)) {
            return state.bool(this.pearls.id()) ? kind : null;
        }
        if ("arrow".equals(kind.id) || "trident".equals(kind.id)) {
            return state.bool(this.arrows.id()) ? kind : null;
        }
        return state.bool(this.thrown.id()) ? kind : null;
    }
}

