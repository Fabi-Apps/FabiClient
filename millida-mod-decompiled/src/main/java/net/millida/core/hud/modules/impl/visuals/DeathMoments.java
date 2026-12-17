/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.moments.MomentReel;
import net.millida.core.hud.visual.moments.Moments;

@ModuleInfo(id="death_moments", name="\u0412\u043e\u0441\u043f\u043e\u043c\u0438\u043d\u0430\u043d\u0438\u044f \u043f\u0440\u0438 \u0441\u043c\u0435\u0440\u0442\u0438", description="\u041f\u043e\u0441\u043b\u0435 \u0441\u043c\u0435\u0440\u0442\u0438 \u0437\u0430 \u043f\u0430\u0440\u0443 \u0441\u0435\u043a\u0443\u043d\u0434 \u043f\u0440\u043e\u043b\u0438\u0441\u0442\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u043a\u0430\u0434\u0440\u044b \u044d\u0442\u043e\u0439 \u0438\u0433\u0440\u044b", category=HudCategory.CAMERA, group=HudGroup.VISUALS, premium=true, capability="visual.moments")
public final class DeathMoments
extends Visual {
    static final long OVER_SCREEN_FRESH_MS = 250L;
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "card", "card", "\u041a\u0430\u0440\u0442\u043e\u0447\u043a\u0430", "strip", "\u041f\u043b\u0451\u043d\u043a\u0430", "full", "\u0412\u043e \u0432\u0435\u0441\u044c \u044d\u043a\u0440\u0430\u043d");
    final IntSetting frames = this.slider("frames", "\u041a\u0430\u0434\u0440\u043e\u0432", 3, 12, 1, 8, "");
    final IntSetting seconds = this.slider("seconds", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 2, 5, 1, 3, " \u0441");
    final IntSetting every = this.slider("every", "\u0421\u043d\u0438\u043c\u0430\u0442\u044c \u043a\u0430\u0434\u0440 \u0440\u0430\u0437 \u0432", 10, 60, 5, 20, " \u0441");
    private final MomentReel reel = new MomentReel();
    private boolean alive = true;
    private volatile long overScreenAt = Long.MIN_VALUE;

    @Subscribe
    void tick(TickEvent event) {
        boolean dead;
        HudSnapshot game = event.game;
        Moments.observe(game, event.now);
        if (!game.inWorld) {
            this.reel.stop();
            this.alive = true;
            return;
        }
        if (game.health <= -0.5f) {
            return;
        }
        boolean bl = dead = game.health <= 0.0f;
        if (this.alive && dead) {
            this.reel.start(Moments.recent((Integer)this.frames.get()), System.currentTimeMillis(), (long)((Integer)this.seconds.get()).intValue() * 1000L);
        }
        this.alive = !dead;
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview) {
            return;
        }
        long now = System.currentTimeMillis();
        if (context.game.screenOpen && now - this.overScreenAt <= 250L) {
            return;
        }
        this.reel.draw(context.canvas, width, height, (String)this.style.get(), now);
    }

    public static void drawOverScreen(HudCanvas canvas, int width, int height) {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.settings().enabled() || !hud.game().inWorld) {
            return;
        }
        HudModule module = hud.registry().get("death_moments");
        if (module instanceof DeathMoments && hud.active(module)) {
            ((DeathMoments)module).overScreen(canvas, width, height);
        }
    }

    private void overScreen(HudCanvas canvas, int width, int height) {
        long now;
        this.overScreenAt = now = System.currentTimeMillis();
        this.reel.draw(canvas, width, height, (String)this.style.get(), now);
    }
}

