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
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.cinema.Cinema;
import net.millida.core.hud.visual.cinema.CinemaTimeline;
import net.millida.core.hud.visual.cinema.Overlays;

@ModuleInfo(id="cinematic_transitions", name="\u041a\u0438\u043d\u043e\u043f\u0435\u0440\u0435\u0445\u043e\u0434\u044b", description="\u041f\u043b\u0430\u0432\u043d\u044b\u0435 \u043f\u0435\u0440\u0435\u0445\u043e\u0434\u044b \u043f\u0440\u0438 \u0441\u043c\u0435\u0440\u0442\u0438, \u0441\u043d\u0435, \u0441\u043c\u0435\u043d\u0435 \u043c\u0438\u0440\u0430 \u0438 \u0432\u0445\u043e\u0434\u0435 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.cinema")
public final class CinematicTransitions
extends Visual {
    static final long STALE_MS = 1000L;
    static final int DURATION_MIDDLE = 5;
    final BoolSetting death = this.bool("death", "\u0421\u043c\u0435\u0440\u0442\u044c \u0438 \u0432\u043e\u0437\u0440\u043e\u0436\u0434\u0435\u043d\u0438\u0435", true);
    final BoolSetting sleep = this.bool("sleep", "\u0421\u043e\u043d", true);
    final BoolSetting travel = this.bool("travel", "\u0421\u043c\u0435\u043d\u0430 \u043c\u0438\u0440\u0430 \u0438 \u0442\u0435\u043b\u0435\u043f\u043e\u0440\u0442", true);
    final ChoiceSetting travelStyle = this.choice("travelStyle", "\u041f\u0435\u0440\u0435\u0445\u043e\u0434 \u043c\u0435\u0436\u0434\u0443 \u043c\u0438\u0440\u0430\u043c\u0438", "flash", "flash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430", "fade", "\u0428\u0442\u043e\u0440\u043a\u0430");
    final BoolSetting join = this.bool("join", "\u0412\u0445\u043e\u0434 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440", true);
    final BoolSetting joinZoom = this.bool("joinZoom", "\u041d\u0430\u0435\u0437\u0434 \u043a\u0430\u043c\u0435\u0440\u044b \u043f\u0440\u0438 \u0432\u0445\u043e\u0434\u0435", true);
    final IntSetting intensity = this.slider("intensity", "\u0421\u0438\u043b\u0430", 10, 100, 10, 70, "%");
    final IntSetting duration = this.slider("duration", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    private final CinemaTimeline.Sample sample = new CinemaTimeline.Sample();
    private long lastTick = Long.MIN_VALUE;

    @Subscribe
    void tick(TickEvent event) {
        CinemaTimeline timeline = Cinema.timeline();
        if (this.lastTick != Long.MIN_VALUE && event.now - this.lastTick > 1000L) {
            timeline.reset(event.now);
        }
        this.lastTick = event.now;
        CinemaTimeline.Settings settings = Cinema.settings();
        settings.death = (Boolean)this.death.get();
        settings.sleep = (Boolean)this.sleep.get();
        settings.travel = (Boolean)this.travel.get();
        settings.travelStyle = (String)this.travelStyle.get();
        settings.join = (Boolean)this.join.get();
        settings.joinZoom = (Boolean)this.joinZoom.get();
        settings.intensity = (float)((Integer)this.intensity.get()).intValue() / 100.0f;
        settings.scale = (float)((Integer)this.duration.get()).intValue() / 5.0f;
        HudSnapshot game = event.game;
        this.sample.inWorld = game.inWorld;
        this.sample.screenOpen = game.screenOpen;
        this.sample.health = game.health;
        this.sample.sleeping = game.sleeping;
        this.sample.dimension = game.dimension;
        this.sample.server = game.server;
        this.sample.x = game.x;
        this.sample.y = game.y;
        this.sample.z = game.z;
        timeline.observe(this.sample, settings, event.now);
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview || this.lastTick == Long.MIN_VALUE || context.now - this.lastTick > 1000L) {
            return;
        }
        CinemaTimeline timeline = Cinema.timeline();
        long now = context.now;
        Overlays.vignette(context.canvas, width, height, timeline.vignette(now));
        Overlays.fill(context.canvas, width, height, 0, timeline.black(now));
        Overlays.fill(context.canvas, width, height, 0xFFFFFF, timeline.white(now));
    }
}

