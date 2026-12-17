/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.party.PartyMarks;
import net.millida.core.waypoints.WaypointService;

public final class PartyGame
implements PartyFeed.Me {
    private final HudSnapshot game;
    private final WaypointService waypoints;
    private final PartyMarks marks;

    public PartyGame(HudSnapshot game, WaypointService waypoints, PartyMarks marks) {
        this.game = game;
        this.waypoints = waypoints;
        this.marks = marks;
    }

    @Override
    public boolean inWorld() {
        return this.game != null && this.game.inWorld;
    }

    @Override
    public String server() {
        return this.game.server;
    }

    @Override
    public String dimension() {
        return this.game.dimension;
    }

    @Override
    public double x() {
        return this.game.x;
    }

    @Override
    public double y() {
        return this.game.y;
    }

    @Override
    public double z() {
        return this.game.z;
    }

    @Override
    public float health() {
        return this.game.health;
    }

    @Override
    public float maxHealth() {
        return this.game.maxHealth;
    }

    @Override
    public int food() {
        return this.game.food;
    }

    @Override
    public List<PartyCodec.Item> inventory() {
        return PartyGame.items(this.game);
    }

    @Override
    public List<PartyCodec.Mark> marks() {
        return this.marks == null ? Collections.emptyList() : this.marks.current(this.waypoints);
    }

    @Override
    public Map<String, Long> cooldowns() {
        LinkedHashMap<String, Long> out = new LinkedHashMap<String, Long>();
        Hud hud = HudHooks.hud();
        HudFeed feed = hud == null ? null : hud.feed();
        long now = System.currentTimeMillis();
        for (HudSnapshot.Cooldown cooldown : this.game.cooldowns) {
            long left;
            String id = PartyCodec.resourceOf(cooldown.id);
            long l = left = feed == null ? -1L : feed.remaining(cooldown, now);
            if (id == null || left <= 0L || out.size() >= 8) continue;
            out.put(id, left);
        }
        return out;
    }

    static List<PartyCodec.Item> items(HudSnapshot game) {
        int i;
        ArrayList<PartyCodec.Item> out = new ArrayList<PartyCodec.Item>();
        for (i = 0; i < game.hotbar.length; ++i) {
            PartyGame.add(out, 0 + i, game.hotbar[i]);
        }
        for (i = 0; i < game.storage.length; ++i) {
            PartyGame.add(out, 9 + i, game.storage[i]);
        }
        for (i = 0; i < game.armor.length; ++i) {
            PartyGame.add(out, 36 + i, game.armor[i]);
        }
        PartyGame.add(out, 40, game.offHand);
        return out;
    }

    private static void add(List<PartyCodec.Item> out, int slot, HudSnapshot.Item item) {
        String id;
        String string = id = item == null || item.count < 1 ? null : PartyCodec.resourceOf(item.id);
        if (id == null) {
            return;
        }
        double wear = item.damageable() ? Math.max(0.0, Math.min(1.0, (double)item.damage / (double)item.maxDamage)) : -1.0;
        out.add(new PartyCodec.Item(slot, id, item.count, item.name, false, wear));
    }

    public static final class HudGate
    implements PartyFeed.Gate {
        @Override
        public boolean active() {
            return HudHooks.active("party");
        }

        @Override
        public boolean allows(String part) {
            return HudHooks.partActive("party", part);
        }

        @Override
        public boolean option(String id) {
            return HudHooks.bool("party", id);
        }
    }
}

