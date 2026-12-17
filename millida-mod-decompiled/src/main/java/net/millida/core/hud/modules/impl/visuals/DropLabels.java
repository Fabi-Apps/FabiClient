/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxRarity;
import net.millida.core.hud.visual.world.DropLabelBoard;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="drop_labels", name="\u041f\u043e\u0434\u043f\u0438\u0441\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", description="\u041d\u0430\u0437\u0432\u0430\u043d\u0438\u0435 \u043d\u0430\u0434 \u0432\u044b\u043f\u0430\u0432\u0448\u0438\u043c \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u043c, \u0446\u0432\u0435\u0442\u043e\u043c \u0435\u0433\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438; \u043c\u043e\u0436\u043d\u043e \u0441\u043a\u0440\u044b\u0442\u044c \u0432\u0441\u0451 \u043e\u0431\u044b\u0447\u043d\u043e\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.item_physics")
public final class DropLabels
extends Visual {
    public static final String ALL = "common";
    public static final String UNCOMMON = "uncommon";
    public static final String RARE = "rare";
    public static final String EPIC = "epic";
    static final long REFRESH_MS = 200L;
    static final double LIFT = 0.55;
    static final float FADE_SHARE = 0.25f;
    final ChoiceSetting from = this.choice("from", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0441", "common", "common", "\u0412\u0441\u0435", "uncommon", "\u041d\u0435\u043e\u0431\u044b\u0447\u043d\u044b\u0445", "rare", "\u0420\u0435\u0434\u043a\u0438\u0445", "epic", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0438\u0445");
    final IntSetting distance = this.slider("distance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 4, 48, 2, 16, " \u0431\u043b.");
    final IntSetting limit = this.slider("limit", "\u041d\u0435 \u0431\u043e\u043b\u044c\u0448\u0435", 4, 32, 2, 16, "");
    final BoolSetting tinted = this.bool("tinted", "\u0426\u0432\u0435\u0442 \u043f\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438", true);
    private final DropLabelBoard board = new DropLabelBoard();
    private long refreshedAt = Long.MIN_VALUE;

    @Subscribe
    void tick(TickEvent event) {
        HudSnapshot game = event.game;
        if (!game.inWorld || event.now - this.refreshedAt < 200L) {
            return;
        }
        this.refreshedAt = event.now;
        this.board.refresh(VisualEffects.client().probe(), game.x, game.y, game.z, ((Integer)this.distance.get()).intValue(), DropLabels.minTier((String)this.from.get()), (Integer)this.limit.get());
    }

    static int minTier(String stored) {
        if (UNCOMMON.equals(stored)) {
            return 1;
        }
        if (RARE.equals(stored)) {
            return 2;
        }
        return EPIC.equals(stored) ? 3 : 0;
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        HudSnapshot game = context.game;
        if (context.preview || game.screenOpen || this.board.size() == 0) {
            return;
        }
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        HudCanvas canvas = context.canvas;
        double reach = ((Integer)this.distance.get()).intValue();
        for (int i = 0; i < this.board.size(); ++i) {
            float alpha;
            int a;
            double[] at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), width, height, this.board.x(i), this.board.y(i) + 0.55, this.board.z(i));
            if (at == null || (a = Math.round((alpha = DropLabels.alpha(this.board.distance(i), reach)) * 255.0f)) <= 0) continue;
            String label = this.board.label(i);
            int rgb = (Boolean)this.tinted.get(context) != false ? FxRarity.color(this.board.tier(i)) & 0xFFFFFF : 0xFFFFFF;
            int x = (int)at[0] - context.width(label) / 2;
            int y = (int)at[1] - 9;
            context.text(label, x, y, a << 24 | rgb);
        }
    }

    static float alpha(double distance, double reach) {
        if (reach <= 0.0 || distance >= reach) {
            return 0.0f;
        }
        double fadeFrom = reach * 0.75;
        return distance <= fadeFrom ? 1.0f : (float)((reach - distance) / (reach - fadeFrom));
    }
}

