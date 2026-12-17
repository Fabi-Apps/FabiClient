/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.cinema.Overlays;
import net.millida.core.hud.visual.flight.GlideFlight;
import net.millida.core.hud.visual.fx.FxContrails;
import net.millida.core.hud.visual.fx.FxScene;

@ModuleInfo(id="elytra_effects", name="\u042d\u043b\u0438\u0442\u0440\u0430", description="\u0421\u043b\u0435\u0434 \u0441 \u043a\u0440\u044b\u043b\u044c\u0435\u0432, \u043a\u0440\u0435\u043d \u043a\u0430\u043c\u0435\u0440\u044b \u0432 \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u0435 \u0438 \u043b\u0438\u043d\u0438\u0438 \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u0438 \u0432 \u043f\u043e\u043b\u0451\u0442\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.glide")
public final class ElytraEffects
extends Visual {
    static final long STALE_MS = 1000L;
    static final String TRAILS = "elytra.trails";
    static final String LINES = "elytra.lines";
    static final float LINES_ALPHA = 0.55f;
    final BoolSetting trails = this.bool("trails", "\u0421\u043b\u0435\u0434 \u0441 \u043a\u0440\u044b\u043b\u044c\u0435\u0432", true);
    final ColorSetting trailColor = this.tint("trailColor", "\u0426\u0432\u0435\u0442 \u0441\u043b\u0435\u0434\u0430", -1);
    final IntSetting trailLength = this.slider("trailLength", "\u0414\u043b\u0438\u043d\u0430 \u0441\u043b\u0435\u0434\u0430", 1, 10, 1, 5, "");
    final BoolSetting roll = this.bool("roll", "\u041a\u0440\u0435\u043d \u043a\u0430\u043c\u0435\u0440\u044b", false);
    final IntSetting rollStrength = this.slider("rollStrength", "\u0421\u0438\u043b\u0430 \u043a\u0440\u0435\u043d\u0430", 10, 150, 10, 50, "%");
    final IntSetting rollSmoothing = this.slider("rollSmoothing", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c \u043a\u0440\u0435\u043d\u0430", 1, 10, 1, 5, "");
    final BoolSetting speedLines = this.bool("speedLines", "\u041b\u0438\u043d\u0438\u0438 \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u0438", true);
    final IntSetting speedFrom = this.slider("speedFrom", "\u041b\u0438\u043d\u0438\u0438 \u0441", 10, 60, 5, 25, " \u043c/\u0441");
    final BoolSetting island = this.bool("island", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u043d\u0430 \u043e\u0441\u0442\u0440\u043e\u0432\u0435", true);
    private long lastTick = Long.MIN_VALUE;

    @Subscribe
    void tick(TickEvent event) {
        GlideFlight flight = GlideFlight.client();
        FxScene fx = FxScene.client();
        FxContrails contrails = fx.contrails();
        if (this.lastTick != Long.MIN_VALUE && event.now - this.lastTick > 1000L) {
            flight.reset();
            contrails.reset();
        }
        this.lastTick = event.now;
        HudSnapshot game = event.game;
        if (!game.inWorld) {
            flight.reset();
            contrails.landed();
            return;
        }
        flight.observe(game.gliding, game.x, game.y, game.z, game.yaw, event.now);
        EffectBudget budget = EffectBudget.client();
        EffectBudget.Slot slot = budget.slot(TRAILS);
        float share = budget.share(slot, event.now);
        fx.contrailShare(share);
        if (!game.gliding || !((Boolean)this.trails.get()).booleanValue() || share <= 0.0f) {
            contrails.landed();
            return;
        }
        long started = System.nanoTime();
        contrails.color = (Integer)this.trailColor.get();
        contrails.length = (Integer)this.trailLength.get();
        contrails.firstPerson = !game.thirdPerson;
        contrails.add(flight.wingTips(), flight.vx(), flight.vy(), flight.vz(), fx.now());
        slot.spent(System.nanoTime() - started, event.now);
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        EffectBudget.Slot slot;
        if (context.preview || !((Boolean)this.speedLines.get(context)).booleanValue() || this.lastTick == Long.MIN_VALUE || context.now - this.lastTick > 1000L) {
            return;
        }
        GlideFlight flight = GlideFlight.client();
        if (!flight.gliding()) {
            return;
        }
        EffectBudget budget = EffectBudget.client();
        if (budget.quality(slot = budget.slot(LINES), context.now) == 0) {
            return;
        }
        float from = ((Integer)this.speedFrom.get(context)).intValue();
        float alpha = ElytraEffects.lineAlpha(flight.speed(), from);
        if (alpha <= 0.0f) {
            return;
        }
        long started = System.nanoTime();
        Overlays.speedLines(context.canvas, width, height, alpha, context.now);
        slot.spent(System.nanoTime() - started, context.now);
    }

    static float lineAlpha(float speed, float from) {
        if (from <= 0.0f || speed <= from) {
            return 0.0f;
        }
        return Math.min(1.0f, (speed - from) / from) * 0.55f;
    }
}

