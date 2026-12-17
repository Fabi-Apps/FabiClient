/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.view.PartyView;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.party.PartyMates;
import net.millida.core.social.SightCache;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointProjection;

public final class PartyPlates {
    static final double HEAD = 1.55;
    static final double HEARTS = 2.8;
    static final int ICON = 12;
    static final int ROW = 14;
    static final int HEART = 8;
    static final int MAX_COOLDOWNS = 4;
    static final int SHADE = -1508896493;
    private static volatile boolean selfToo;
    private final SightCache sight = new SightCache();

    public static void selfToo(boolean value) {
        selfToo = value;
    }

    public void clear() {
        this.sight.clear();
    }

    public void draw(HudContext context, int width, int height, boolean hearts, boolean armor, boolean cooldowns, float size, int range) {
        DuoService.World world;
        HudSnapshot game = context.game;
        PartyFeed party = PartyView.feed();
        DuoService service = DuoHooks.service();
        DuoService.World world2 = world = service == null ? null : service.world();
        if (world == null || party == null || game.hideGui || party.party() == null || party.others().isEmpty()) {
            this.sight.clear();
            return;
        }
        HudHooks.Sources sources = HudHooks.sources();
        FriendsFeed friends = sources == null ? null : sources.friends();
        WaypointCamera camera = WaypointHooks.frame();
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        UUID self = world.self();
        HashSet<UUID> kept = new HashSet<UUID>();
        for (UUID player : world.around(range)) {
            PartyCodec.Member member;
            if (player == null || (!player.equals(self) ? !world.shown(player) : !selfToo)) continue;
            double[] at = world.locate(player);
            PartyCodec.Member member2 = at == null || at.length < 3 ? null : (member = PartyMates.of(party, friends, world.name(player), at[0], at[1], at[2], selfToo ? "demo.millida.test" : game.server, game.dimension));
            if (member == null) continue;
            kept.add(player);
            if (!this.sight.seen(player, eyeX, eyeY, eyeZ, at, context.now)) continue;
            double[] head = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), width, height, at[0], at[1] + 1.55, at[2]);
            double[] top = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, WaypointHooks.fov(), width, height, at[0], at[1] + 2.8, at[2]);
            if (head == null || top == null) continue;
            double dx = at[0] - eyeX;
            double dy = at[1] + 1.55 - eyeY;
            double dz = at[2] - eyeZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            float scale = size * (float)Math.max(0.5, Math.min(1.1, 1.25 - distance / 24.0));
            double block = Math.abs(head[1] - top[1]) / 1.2499999999999998;
            PartyCodec.Share share = party.share(member.userId);
            if (hearts && share.health >= 0.0f) {
                PartyPlates.hearts(context.canvas, share, (float)top[0], (float)top[1], scale);
            }
            float side = (float)(block * 0.6) + 6.0f;
            if (armor && party.seesInventory()) {
                PartyPlates.armor(context, share, (float)head[0] - side, (float)head[1], scale);
            }
            if (!cooldowns) continue;
            PartyPlates.cooldowns(context, party, member.userId, share, (float)head[0] + side, (float)head[1], scale);
        }
        this.sight.keep(kept);
    }

    private static void hearts(HudCanvas canvas, PartyCodec.Share share, float x, float y, float scale) {
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(scale);
        int left = -40;
        canvas.fill(left - 2, -10, -left + 2, 2, -1508896493);
        PartyPlates.heartRow(canvas, share.health, share.maxHealth, left, -8.0f, 8.0f);
        canvas.pop();
    }

    static void heartRow(HudCanvas canvas, float health, float max, float x, float y, float size) {
        int points = PartyMates.hearts(health, max);
        for (int i = 0; i < 10; ++i) {
            boolean full;
            int value = points - i * 2;
            boolean bl = full = value >= 2 && PxArt.icon(canvas, "pf-heart", x + (float)i * size, y, size, false, -1);
            if (full) continue;
            PxArt.icon(canvas, "heart", x + (float)i * size, y, size - 0.5f, true, value >= 1 ? -4175795 : 1089335278);
        }
    }

    private static void armor(HudContext context, PartyCodec.Share share, float x, float y, float scale) {
        int rows = 0;
        for (int i = 0; i < 4; ++i) {
            rows += PartyMates.armor(share, i) >= 0 ? 1 : 0;
        }
        if (rows == 0) {
            return;
        }
        HudCanvas canvas = context.canvas;
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(scale);
        int row = -rows * 14 / 2;
        for (int i = 0; i < 4; ++i) {
            int percent = PartyMates.armor(share, i);
            if (percent < 0) continue;
            String text = percent + "%";
            int tw = context.width(text);
            canvas.fill(-12 - tw - 5, row, 1, row + 14 - 1, -1508896493);
            PartyPlates.item(canvas, PartyMates.armorItem((PartyCodec.Share)share, (int)i).id, -12.0f, row + 1, 12.0f);
            context.text(text, -12 - tw - 3, row + 3, PartyMates.armorInk(percent));
            row += 14;
        }
        canvas.pop();
    }

    private static void cooldowns(HudContext context, PartyFeed party, String userId, PartyCodec.Share share, float x, float y, float scale) {
        if (share.cooldowns == null || share.cooldowns.isEmpty()) {
            return;
        }
        int rows = 0;
        for (String item : share.cooldowns.keySet()) {
            rows += party.cooldownLeft(userId, item) > 0L ? 1 : 0;
        }
        if ((rows = Math.min(rows, 4)) == 0) {
            return;
        }
        HudCanvas canvas = context.canvas;
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(scale);
        int row = -rows * 14 / 2;
        int drawn = 0;
        for (Map.Entry<String, Long> each : share.cooldowns.entrySet()) {
            long left = party.cooldownLeft(userId, each.getKey());
            if (left <= 0L || drawn >= rows) continue;
            String text = PartyPlates.seconds(left);
            canvas.fill(-1, row, 12 + context.width(text) + 5, row + 14 - 1, -1508896493);
            PartyPlates.item(canvas, each.getKey(), 0.0f, row + 1, 12.0f);
            context.text(text, 15, row + 3, -1183762);
            row += 14;
            ++drawn;
        }
        canvas.pop();
    }

    static String seconds(long millis) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf((float)millis / 1000.0f)).replace('.', ',') + " " + Lang.tr("hub.party.seconds");
    }

    static boolean item(HudCanvas canvas, String id, float x, float y, float size) {
        Object stack = PartyView.stack(canvas, id);
        boolean drawn = false;
        if (stack != null) {
            canvas.push();
            canvas.translate(x, y);
            canvas.scale(size / 16.0f);
            drawn = canvas.item(stack, 0, 0);
            canvas.pop();
        }
        String spare = "minecraft:ender_pearl".equals(id) ? "pf-pearl" : ("minecraft:golden_apple".equals(id) ? "pf-apple" : null);
        return drawn || spare != null && PxArt.icon(canvas, spare, x, y, size, false, -1);
    }
}

