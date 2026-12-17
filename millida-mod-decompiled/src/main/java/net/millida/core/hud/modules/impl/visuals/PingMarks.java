/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.List;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.view.PhraseWheel;
import net.millida.core.hud.visual.ping.PingAim;
import net.millida.core.hud.visual.ping.Pings;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

@ModuleInfo(id="ping_marks", name="\u041f\u0438\u043d\u0433-\u043c\u0435\u0442\u043a\u0438", description="\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u0441\u0442\u0430\u0432\u0438\u0442 \u043c\u0435\u0442\u043a\u0443 \u0432 \u0442\u043e\u0447\u043a\u0443 \u0432\u0437\u0433\u043b\u044f\u0434\u0430 \u0441 \u0440\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435\u043c; \u0432\u0438\u0434\u043d\u0430 \u043f\u0430\u0442\u0438", category=HudCategory.INFO, group=HudGroup.UTILITIES)
public final class PingMarks
extends Visual {
    static final String PING_KEY = "ping";
    static final long PULSE_MS = 600L;
    static final long FADE_MS = 1000L;
    static final int ICON = 4;
    static final int PLATE = -1726605544;
    static final int PAD = 3;
    public static final double RANGE = 256.0;
    final KeySetting key = this.key("ping", "\u041f\u043e\u0441\u0442\u0430\u0432\u0438\u0442\u044c \u043c\u0435\u0442\u043a\u0443", KeyBinding.of("glfw", 86));
    final IntSetting life = this.slider("life", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0436\u0438\u0432\u0451\u0442", 3, 30, 1, 8, " \u0441");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -11170);
    final BoolSetting distance = this.bool("distance", "\u0420\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435", true);
    final BoolSetting party = this.bool("party", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u043f\u0430\u0442\u0438", true);
    final BoolSetting sound = this.bool("sound", "\u0417\u0432\u0443\u043a", true);
    private long waitingSince;

    @Subscribe
    void tick(TickEvent event) {
        Pings.client().configure((long)((Integer)this.life.get()).intValue() * 1000L, (Boolean)this.party.get());
        if (!event.game.inWorld) {
            Pings.client().clear();
        }
    }

    @Override
    public void keyPressed(String optionId) {
        if (!PING_KEY.equals(optionId)) {
            return;
        }
        if (PhraseWheel.shares((String)this.key.get())) {
            this.waitingSince = System.currentTimeMillis();
            return;
        }
        this.place();
    }

    @Override
    public void keyUp(String optionId) {
        if (!PING_KEY.equals(optionId) || this.waitingSince == 0L) {
            return;
        }
        long held = System.currentTimeMillis() - this.waitingSince;
        this.waitingSince = 0L;
        if (held < 220L && !PhraseWheel.shared().isOpen()) {
            this.place();
        }
    }

    private void place() {
        String scope;
        if (HudHooks.hud() == null) {
            return;
        }
        WaypointService service = WaypointHooks.service();
        HudSnapshot game = HudHooks.hud().game();
        String string = scope = service == null ? null : service.scope();
        if (scope == null || !game.inWorld || game.screenOpen) {
            return;
        }
        double[] at = PingAim.point(game);
        if (at == null) {
            return;
        }
        Pings.client().configure((long)((Integer)this.life.get()).intValue() * 1000L, (Boolean)this.party.get());
        if (Pings.client().add(scope, at[0], at[1], at[2], (int)((Integer)this.color.get() | 0xFF000000), System.currentTimeMillis()) != null && ((Boolean)this.sound.get()).booleanValue()) {
            UiSounds.equip();
        }
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.preview) {
            PingMarks.icon(context, screenWidth / 2, screenHeight / 2, (Integer)this.color.get(context) | 0xFF000000, 0.3f, 1.0f, Lang.tr("hud.blocks", 24));
            return;
        }
        PingMarks.drawLive(context, screenWidth, screenHeight, (long)((Integer)this.life.get(context)).intValue() * 1000L, (Boolean)this.distance.get(context));
    }

    static void drawLive(HudContext context, int screenWidth, int screenHeight, long lifeMs, boolean withDistance) {
        String scope;
        WaypointService service = WaypointHooks.service();
        String string = scope = service == null ? null : service.scope();
        if (scope == null || context.game.screenOpen) {
            return;
        }
        List<Waypoint> marks = Pings.client().marks(scope, Lang.or("ping.name", "\u041c\u0435\u0442\u043a\u0430"), context.now);
        for (WaypointService.Marker marker : WaypointService.layerMarkers(marks, context.game, WaypointHooks.frame(), WaypointHooks.fov(), screenWidth, screenHeight)) {
            long age = context.now - marker.mark.createdAt;
            float fade = PingMarks.fade(age, lifeMs);
            if (fade <= 0.0f) continue;
            PingMarks.icon(context, marker.x, marker.y, marker.mark.color, PingMarks.pulse(age), fade, withDistance ? Lang.tr("hud.blocks", Math.round(marker.distance)) : null);
        }
    }

    static float fade(long age, long lifeMs) {
        if (age < 0L || age > lifeMs) {
            return 0.0f;
        }
        long left = lifeMs - age;
        return left >= 1000L ? 1.0f : (float)left / 1000.0f;
    }

    static float pulse(long age) {
        return age < 0L ? 0.0f : Math.min(1.0f, (float)age / 600.0f);
    }

    private static int alpha(int argb, float factor) {
        int a = Math.round((float)(argb >>> 24 & 0xFF) * Math.max(0.0f, Math.min(1.0f, factor)));
        return a << 24 | argb & 0xFFFFFF;
    }

    private static void icon(HudContext context, int x, int y, int argb, float pulse, float fade, String label) {
        int dy;
        int fill = PingMarks.alpha(argb, fade);
        int edge = PingMarks.alpha(-14999780, fade);
        for (dy = -5; dy <= 5; ++dy) {
            int outer = 5 - Math.abs(dy);
            if (outer < 0) continue;
            context.canvas.fill(x - outer, y + dy, x + outer + 1, y + dy + 1, edge);
        }
        for (dy = -4; dy <= 4; ++dy) {
            int inner = 4 - Math.abs(dy);
            if (inner < 0) continue;
            context.canvas.fill(x - inner, y + dy, x + inner + 1, y + dy + 1, fill);
        }
        if (pulse < 1.0f) {
            int radius = 6 + Math.round(pulse * 9.0f);
            int ring = PingMarks.alpha(argb, (1.0f - pulse) * fade);
            context.canvas.fill(x - radius, y - radius, x + radius + 1, y - radius + 1, ring);
            context.canvas.fill(x - radius, y + radius, x + radius + 1, y + radius + 1, ring);
            context.canvas.fill(x - radius, y - radius, x - radius + 1, y + radius + 1, ring);
            context.canvas.fill(x + radius, y - radius, x + radius + 1, y + radius + 1, ring);
        }
        if (label != null) {
            int width = context.width(label);
            int left = x - width / 2 - 3;
            int top = y + 4 + 4;
            context.canvas.fill(left, top, left + width + 6, top + 12, PingMarks.alpha(-1726605544, fade));
            context.text(label, left + 3, top + 2, PingMarks.alpha(-1183762, fade));
        }
    }
}

