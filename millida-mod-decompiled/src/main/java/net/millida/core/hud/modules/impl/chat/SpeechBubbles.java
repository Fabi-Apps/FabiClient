/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.chat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.social.ChatBubbles;
import net.millida.core.social.SightCache;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="speech_bubbles", name="\u041f\u0443\u0437\u044b\u0440\u0438 \u0440\u0435\u043f\u043b\u0438\u043a", description="\u0421\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0435 \u0438\u0437 \u0447\u0430\u0442\u0430 \u0432\u0441\u043f\u043b\u044b\u0432\u0430\u0435\u0442 \u043f\u0443\u0437\u044b\u0440\u0451\u043c \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u043e\u0439 \u0442\u043e\u0433\u043e, \u043a\u0442\u043e \u0435\u0433\u043e \u043d\u0430\u043f\u0438\u0441\u0430\u043b", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="visual.world")
public final class SpeechBubbles
extends HudModule {
    public static final String GLASS = "glass";
    public static final String PAPER = "paper";
    public static final String NEON = "neon";
    public static final String COMIC = "comic";
    static final double HEAD_ABOVE_FEET = 2.45;
    static final int LINE_CHARS = 26;
    static final int MAX_LINES = 3;
    static final int PAD = 4;
    static final int LINE = 10;
    static final int TAIL = 3;
    static final long FADE_IN = 150L;
    static final long FADE_OUT = 600L;
    static final float FOLLOW = 0.35f;
    private final ChoiceSetting style = this.choice("style", "\u0421\u0442\u0438\u043b\u044c", "glass", "glass", "\u0421\u0442\u0435\u043a\u043b\u043e", "paper", "\u0411\u0443\u043c\u0430\u0433\u0430", "neon", "\u041d\u0435\u043e\u043d", "comic", "\u041a\u043e\u043c\u0438\u043a\u0441").plus("neon", "comic");
    private final BoolSetting own = this.bool("own", "\u0421\u0432\u043e\u0438 \u0440\u0435\u043f\u043b\u0438\u043a\u0438 \u043e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", true);
    private final IntSetting duration = this.slider("duration", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0432\u0438\u0441\u0438\u0442", 3, 15, 1, 6, " \u0441");
    private final IntSetting range = this.slider("range", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 8, 32, 2, 16, " \u0431\u043b.");
    private final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 50, 150, 10, 100, "%");
    private final Map<UUID, double[]> smoothed = new HashMap<UUID, double[]>();
    private final SightCache sight = new SightCache();

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        this.render(context, screenWidth, screenHeight, (String)this.style.get(context), (long)((Integer)this.duration.get(context)).intValue() * 1000L, (Integer)this.range.get(context), (float)((Integer)this.size.get(context)).intValue() / 100.0f, (Boolean)this.own.get(context));
    }

    public void render(HudContext context, int screenWidth, int screenHeight, String look, long show, int blocks, float shown, boolean ownToo) {
        DuoService.World world;
        HudSnapshot game = context.game;
        if (game.hideGui || context.preview || !ChatBubbles.any(context.now, show)) {
            this.smoothed.clear();
            this.sight.clear();
            return;
        }
        DuoService service = DuoHooks.service();
        DuoService.World world2 = world = service == null ? null : service.world();
        if (world == null) {
            return;
        }
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        UUID self = world.self();
        HashMap<UUID, double[]> kept = new HashMap<UUID, double[]>();
        for (UUID player : world.around(blocks)) {
            ChatBubbles.Bubble bubble;
            double[] at;
            if (player == null || player.equals(self) && (!ownToo || !game.thirdPerson) || (at = (bubble = ChatBubbles.of(world.name(player), context.now, show)) == null ? null : world.locate(player)) == null || at.length < 3) continue;
            double[] place = this.follow(player, at);
            kept.put(player, place);
            if (!player.equals(self) && !this.sight.seen(player, eyeX, eyeY, eyeZ, at, context.now)) continue;
            double headY = place[1] + 2.45;
            double[] screen = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), screenWidth, screenHeight, place[0], headY, place[2]);
            if (screen == null) continue;
            double dx = place[0] - eyeX;
            double dy = headY - eyeY;
            double dz = place[2] - eyeZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            float near = (float)Math.max(0.55, Math.min(1.1, 1.25 - distance / 24.0));
            float alpha = SpeechBubbles.alpha(context.now - bubble.at, show);
            if (alpha <= 0.0f) continue;
            this.drawBubble(context, (float)screen[0], (float)screen[1], ChatBubbles.wrap(bubble.text, 26, 3), look, alpha, shown * near);
        }
        this.smoothed.keySet().retainAll(kept.keySet());
        this.sight.keep(kept.keySet());
    }

    private double[] follow(UUID player, double[] at) {
        double[] place = this.smoothed.get(player);
        if (place == null) {
            place = new double[]{at[0], at[1], at[2]};
            this.smoothed.put(player, place);
            return place;
        }
        for (int i = 0; i < 3; ++i) {
            double gap = at[i] - place[i];
            place[i] = Math.abs(gap) > 8.0 ? at[i] : place[i] + gap * (double)0.35f;
        }
        return place;
    }

    static float alpha(long age, long show) {
        if (age < 0L || age > show) {
            return 0.0f;
        }
        if (age < 150L) {
            return (float)age / 150.0f;
        }
        long left = show - age;
        return left < 600L ? (float)left / 600.0f : 1.0f;
    }

    private void drawBubble(HudContext context, float x, float y, List<String> lines, String look, float alpha, float scale) {
        if (lines.isEmpty()) {
            return;
        }
        int widest = 0;
        for (String line : lines) {
            widest = Math.max(widest, context.canvas.textWidth(line));
        }
        int width = widest + 8;
        int height = lines.size() * 10 + 4 + 1;
        int left = -width / 2;
        int right = left + width;
        int bottom = -3;
        int top = bottom - height;
        int fill = SpeechBubbles.fillOf(look);
        int edge = SpeechBubbles.edgeOf(look, context.now);
        int ink = SpeechBubbles.inkOf(look);
        context.canvas.push();
        context.canvas.translate(x, y);
        context.canvas.scale(scale);
        int border = COMIC.equals(look) ? 2 : 1;
        SpeechBubbles.rounded(context, left - border, top - border, right + border, bottom + border, SpeechBubbles.faded(edge, alpha));
        SpeechBubbles.rounded(context, left, top, right, bottom, SpeechBubbles.faded(fill, alpha));
        int tailColor = SpeechBubbles.faded(fill, alpha);
        for (int row = 0; row < 3; ++row) {
            int half = 3 - row;
            context.canvas.fill(-half, bottom + row, half, bottom + row + 1, tailColor);
        }
        int textColor = SpeechBubbles.faded(ink, alpha);
        for (int i = 0; i < lines.size(); ++i) {
            String line = lines.get(i);
            int lineWidth = context.canvas.textWidth(line);
            context.canvas.text(line, -lineWidth / 2, top + 2 + 1 + i * 10, textColor);
        }
        context.canvas.pop();
    }

    private static void rounded(HudContext context, int left, int top, int right, int bottom, int argb) {
        context.canvas.fill(left + 1, top, right - 1, bottom, argb);
        context.canvas.fill(left, top + 1, left + 1, bottom - 1, argb);
        context.canvas.fill(right - 1, top + 1, right, bottom - 1, argb);
    }

    static int fillOf(String look) {
        if (PAPER.equals(look) || COMIC.equals(look)) {
            return -218630674;
        }
        return -1273949676;
    }

    static int edgeOf(String look, long now) {
        if (NEON.equals(look)) {
            float pulse = 0.65f + 0.35f * (float)Math.sin((double)now / 260.0);
            return SpeechBubbles.faded(-10566067, pulse);
        }
        if (COMIC.equals(look)) {
            return -15658735;
        }
        if (PAPER.equals(look)) {
            return 0x40000000;
        }
        return 0x24FFFFFF;
    }

    static int inkOf(String look) {
        return PAPER.equals(look) || COMIC.equals(look) ? -15066340 : -1183762;
    }

    static int faded(int argb, float alpha) {
        int a = Math.round((float)(argb >>> 24 & 0xFF) * Math.max(0.0f, Math.min(1.0f, alpha)));
        return a << 24 | argb & 0xFFFFFF;
    }
}

