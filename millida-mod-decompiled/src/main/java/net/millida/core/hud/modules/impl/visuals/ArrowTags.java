/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.HashMap;
import net.millida.core.social.Sight;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.i18n.Lang;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

@ModuleInfo(id="arrow_tags", name="\u041f\u043e\u0434\u043f\u0438\u0441\u0438 \u0441\u0442\u0440\u0435\u043b", description="\u041d\u0430\u0434 \u0443\u043f\u0430\u0432\u0448\u0435\u0439 \u0438\u043b\u0438 \u0432\u043e\u0442\u043a\u043d\u0443\u0432\u0448\u0435\u0439\u0441\u044f \u0441\u0442\u0440\u0435\u043b\u043e\u0439: \u0447\u044c\u044f \u043e\u043d\u0430 \u0438 \u0447\u0435\u0440\u0435\u0437 \u0441\u043a\u043e\u043b\u044c\u043a\u043e \u0438\u0441\u0447\u0435\u0437\u043d\u0435\u0442; \u0442\u043e\u043b\u044c\u043a\u043e \u043d\u0430 \u0432\u0438\u0434\u0443", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class ArrowTags
extends Visual {
    static final int MAX_ARROWS = 64;
    static final long QUERY_MILLIS = 100L;
    static final long SIGHT_MILLIS = 250L;
    static final long SETTLE_MILLIS = 150L;
    static final long DESPAWN_MILLIS = 60000L;
    static final double STILL = 0.02;
    static final double LIFT = 0.45;
    static final float TEXT = 7.0f;
    static final int PLATE = -1340861159;
    final BoolSetting owner = this.bool("owner", "\u0427\u044c\u044f \u0441\u0442\u0440\u0435\u043b\u0430", true);
    final BoolSetting timer = this.bool("timer", "\u0422\u0430\u0439\u043c\u0435\u0440 \u0438\u0441\u0447\u0435\u0437\u043d\u043e\u0432\u0435\u043d\u0438\u044f", true);
    final IntSetting distance = this.slider("distance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 4, 32, 2, 16, " \u0431\u043b");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -1);
    private final double[] found = new double[384];
    private final String[] owners = new String[64];
    private final Map<Integer, Track> tracks = new HashMap<Integer, Track>();
    private long queriedAt = -1L;

    @Override
    public void draw(HudContext context, int width, int height) {
        WaypointCamera camera;
        HudSnapshot game = context.game;
        WorldProbe probe = VisualEffects.client().probe();
        if (context.preview || game.screenOpen || !game.inWorld || probe == null) {
            this.tracks.clear();
            return;
        }
        if (this.queriedAt < 0L || context.now - this.queriedAt >= 100L || context.now < this.queriedAt) {
            this.query(probe, game, context.now, ((Integer)this.distance.get(context)).intValue());
            this.queriedAt = context.now;
        }
        double eyeX = (camera = WaypointHooks.frame()) != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        int tint = (Integer)this.color.get(context) | 0xFF000000;
        double reach = ((Integer)this.distance.get(context)).intValue();
        for (Track track : this.tracks.values()) {
            double[] at;
            String text;
            double dz;
            double dy;
            double dx;
            double far;
            if (track.restAt < 0L || context.now - track.restAt < 150L || (far = Math.sqrt((dx = track.x - eyeX) * dx + (dy = track.y + 0.45 - eyeY) * dy + (dz = track.z - eyeZ) * dz)) > reach || !ArrowTags.seen(probe, track, eyeX, eyeY, eyeZ, context.now) || (text = this.text(context, track)).isEmpty() || (at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), width, height, track.x, track.y + 0.45, track.z)) == null) continue;
            float fade = (float)Math.max(0.35, Math.min(1.0, 1.25 - far / reach));
            ArrowTags.plate(context, text, (float)at[0], (float)at[1], tint, fade);
        }
    }

    private void query(WorldProbe probe, HudSnapshot game, long now, double radius) {
        int count = probe.arrows(game.x, game.y, game.z, radius + 2.0, this.found, this.owners);
        for (int i = 0; i < count; ++i) {
            int offset = i * 6;
            Integer id = (int)this.found[offset];
            double x = this.found[offset + 1];
            double y = this.found[offset + 2];
            double z = this.found[offset + 3];
            Track track = this.tracks.get(id);
            if (track == null) {
                track = new Track();
                track.x = x;
                track.y = y;
                track.z = z;
                this.tracks.put(id, track);
            } else {
                boolean moved;
                boolean bl = moved = Math.abs(x - track.x) + Math.abs(y - track.y) + Math.abs(z - track.z) > 0.02;
                if (moved) {
                    track.flew = true;
                    track.restAt = -1L;
                    track.sightAt = -1L;
                } else if (track.restAt < 0L) {
                    track.restAt = now;
                }
                track.x = x;
                track.y = y;
                track.z = z;
            }
            track.kind = (int)this.found[offset + 4];
            track.owner = this.owners[i];
            track.own = this.found[offset + 5] != 0.0;
            track.seenAt = now;
            this.owners[i] = null;
        }
        Iterator<Track> each = this.tracks.values().iterator();
        while (each.hasNext()) {
            if (each.next().seenAt == now) continue;
            each.remove();
        }
    }

    private static boolean seen(WorldProbe probe, Track track, double eyeX, double eyeY, double eyeZ, long now) {
        if (track.sightAt >= 0L && now - track.sightAt < 250L && now >= track.sightAt) {
            return track.clear;
        }
        track.clear = Sight.clear(probe, eyeX, eyeY, eyeZ, track.x, track.y + 0.1, track.z);
        track.sightAt = now;
        return track.clear;
    }

    private String text(HudContext context, Track track) {
        StringBuilder out = new StringBuilder();
        if (((Boolean)this.owner.get(context)).booleanValue()) {
            boolean named = track.owner != null && !track.owner.isEmpty() && !PlayTweaks.streamerHides(context.hud, track.own ? "ownName" : "otherNames") && !PlayTweaks.streamerHides(context.hud, "target");
            out.append(named ? track.owner : ArrowTags.kind(track.kind));
        }
        if (((Boolean)this.timer.get(context)).booleanValue() && track.flew && track.restAt >= 0L) {
            long left = Math.max(0L, 60000L - (context.now - track.restAt));
            if (out.length() > 0) {
                out.append("  ");
            }
            out.append((left + 999L) / 1000L).append(Lang.tr("hud.arrow_tags.seconds"));
        }
        return out.toString();
    }

    private static String kind(int kind) {
        return kind == 2 ? Lang.tr("hud.arrow_tags.trident") : (kind == 1 ? Lang.tr("hud.arrow_tags.spectral") : Lang.tr("hud.arrow_tags.arrow"));
    }

    private static void plate(HudContext context, String text, float x, float y, int tint, float fade) {
        float textWidth = Plates.labelWidth(context, text, 7.0f, false);
        float plateWidth = textWidth + 8.0f;
        float plateHeight = 11.0f;
        float left = x - plateWidth / 2.0f;
        float top = y - plateHeight;
        boolean round = context.theme.roundedCorners();
        Gfx.roundRect(context.canvas, left, top, plateWidth, plateHeight, round ? plateHeight / 2.0f : 0.0f, Plates.alpha(-1340861159, fade));
        context.theme.label(context.canvas, text, left + 4.0f, top + 1.5f, 7.0f, false, Plates.alpha(tint, fade));
    }

    static final class Track {
        double x;
        double y;
        double z;
        int kind;
        String owner;
        boolean own;
        boolean flew;
        long restAt = -1L;
        long seenAt;
        long sightAt = -1L;
        boolean clear;

        Track() {
        }
    }
}

