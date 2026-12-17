/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.HitFeed;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="hit_markers", name="\u0425\u0438\u0442-\u043c\u0430\u0440\u043a\u0435\u0440\u044b", description="\u041c\u0435\u0442\u043a\u0430 \u0443 \u043f\u0440\u0438\u0446\u0435\u043b\u0430, \u043a\u043e\u0433\u0434\u0430 \u0443\u0434\u0430\u0440 \u043f\u043e\u043f\u0430\u043b, \u043a\u0440\u0443\u043f\u043d\u0435\u0435 \u0438 \u043a\u0440\u0430\u0441\u043d\u0430\u044f \u043f\u0440\u0438 \u0434\u043e\u0431\u0438\u0432\u0430\u043d\u0438\u0438", category=HudCategory.PVP, group=HudGroup.HUD)
public final class HitMarkers
extends HudModule {
    static final float SOUND_VOLUME = 0.6f;
    static final float DIAGONAL = 0.7071f;
    static final float FADE_FROM = 0.6f;
    private final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 2, 10, 1, 5, "px");
    private final ColorSetting hitColor = this.color("hitColor", "\u0426\u0432\u0435\u0442 \u043f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u044f", -1, -1, -10566067, -11170, -10566401, -4748033);
    private final ColorSetting killColor = this.color("killColor", "\u0426\u0432\u0435\u0442 \u0434\u043e\u0431\u0438\u0432\u0430\u043d\u0438\u044f", -38050, -38050, -11170, -4748033, -1, -10566067);
    private final BoolSetting crits = this.bool("crits", "\u041e\u0442\u043c\u0435\u0447\u0430\u0442\u044c \u043a\u0440\u0438\u0442\u044b", true);
    private final ColorSetting critColor = this.color("critColor", "\u0426\u0432\u0435\u0442 \u043a\u0440\u0438\u0442\u0430", -11170, -11170, -10566067, -10566401, -4748033, -1);
    private final IntSetting duration = this.slider("duration", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 150, 1000, 50, 350, " \u043c\u0441");
    private final BoolSetting mobs = this.bool("mobs", "\u0418 \u043f\u043e \u043c\u043e\u0431\u0430\u043c", true);
    private final BoolSetting sound = this.bool("sound", "\u0417\u0432\u0443\u043a \u043f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u044f", false);
    private long soundedAt = -1L;

    public HitMarkers() {
        this.critColor.visibleWhen(() -> (Boolean)this.crits.get());
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.game.screenOpen) {
            return;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        long base = ((Integer)this.duration.get(context)).intValue();
        boolean withMobs = (Boolean)this.mobs.get(context);
        boolean withCrits = (Boolean)this.crits.get(context);
        long newest = this.soundedAt;
        for (HitFeed.Mark mark : context.hud.hits().marks()) {
            long life;
            if (!withMobs && !mark.player) continue;
            long age = context.now - mark.at;
            long l = life = mark.kill() ? base * 2L : base;
            if (age < 0L || age > life) continue;
            newest = Math.max(newest, mark.at);
            this.draw(context, cx, cy, mark.kill(), withCrits && mark.crit, (float)age / (float)life);
        }
        if (newest > this.soundedAt) {
            if (this.soundedAt >= 0L && ((Boolean)this.sound.get(context)).booleanValue()) {
                EffectSounds.hit("click", 0.6f);
            }
            this.soundedAt = newest;
        } else if (this.soundedAt < 0L) {
            this.soundedAt = 0L;
        }
    }

    private void draw(HudContext context, int cx, int cy, boolean kill, boolean crit, float t) {
        int inner = (Integer)this.size.get(context);
        int length = kill ? Math.round((float)(inner + 1) * 1.5f) : inner + 1;
        float scale = 1.5f - 0.5f * t;
        float alpha = t < 0.6f ? 1.0f : 1.0f - (t - 0.6f) / 0.39999998f;
        int argb = HitMarkers.faded(this.color(context, kill, crit), alpha);
        if (argb >>> 24 == 0) {
            return;
        }
        for (int step = 0; step < length; ++step) {
            int offset = Math.round((float)(inner + step) * 0.7071f * scale);
            HitMarkers.dot(context, cx + offset, cy - offset, argb, kill);
            HitMarkers.dot(context, cx + offset, cy + offset, argb, kill);
            HitMarkers.dot(context, cx - offset, cy + offset, argb, kill);
            HitMarkers.dot(context, cx - offset, cy - offset, argb, kill);
        }
        if (crit && !kill) {
            int reach = Math.round((float)(inner + length) * scale);
            for (int step = Math.round((float)inner * scale); step < reach; ++step) {
                HitMarkers.dot(context, cx + step, cy, argb, false);
                HitMarkers.dot(context, cx - step, cy, argb, false);
                HitMarkers.dot(context, cx, cy + step, argb, false);
                HitMarkers.dot(context, cx, cy - step, argb, false);
            }
        }
    }

    private int color(HudContext context, boolean kill, boolean crit) {
        if (kill) {
            return (Integer)this.killColor.get(context);
        }
        return crit ? (Integer)this.critColor.get(context) : (Integer)this.hitColor.get(context);
    }

    private static void dot(HudContext context, int x, int y, int argb, boolean thick) {
        int side = thick ? 2 : 1;
        context.canvas.fill(x, y, x + side, y + side, argb);
    }

    static int faded(int argb, float alpha) {
        int a = Math.round((float)(argb >>> 24) * Math.max(0.0f, Math.min(1.0f, alpha)));
        return a << 24 | argb & 0xFFFFFF;
    }
}

