/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.play.NameMask;
import net.millida.core.i18n.Lang;

public final class StreamerNames {
    public static final int CHAT = 0;
    public static final int SCOREBOARD = 1;
    public static final int TAB = 2;
    public static final int TITLES = 3;
    static final int PLACES = 4;
    static final String[] OWN_OPTIONS = new String[]{"chatOwn", "scoreboardOwn", "tabOwn", "titlesOwn"};
    static final String[] OTHER_OPTIONS = new String[]{"chatOthers", "scoreboardOthers", "tabOthers", null};
    public static final String REPLACEMENT = "replacement";
    public static final String MORE_OWN_NAMES = "moreOwnNames";
    static final long REFRESH_NANOS = 500000000L;
    static final int MAX_ALIASES = 4096;
    private static final NameMask[] OFF = new NameMask[4];
    private static final Map<String, Integer> ALIASES = new HashMap<String, Integer>();
    private static volatile NameMask[] masks = OFF;
    private static volatile long builtAt = -4611686018427387904L;

    private StreamerNames() {
    }

    public static NameMask mask(int place, Roster roster) {
        if (System.nanoTime() - builtAt >= 500000000L) {
            StreamerNames.rebuild(roster);
        }
        return masks[place];
    }

    private static synchronized void rebuild(Roster roster) {
        long now = System.nanoTime();
        if (now - builtAt < 500000000L) {
            return;
        }
        Hud hud = HudHooks.hud();
        ModuleState state = hud != null && hud.active("streamer_mode") ? hud.state("streamer_mode") : null;
        masks = state == null ? OFF : StreamerNames.build(state, roster);
        builtAt = now;
    }

    private static NameMask[] build(ModuleState state, Roster roster) {
        boolean[] own = new boolean[4];
        boolean[] others = new boolean[4];
        for (int place = 0; place < 4; ++place) {
            own[place] = state.bool(OWN_OPTIONS[place]);
            others[place] = OTHER_OPTIONS[place] != null && state.bool(OTHER_OPTIONS[place]);
        }
        return StreamerNames.build(own, others, state.text(REPLACEMENT), state.text(MORE_OWN_NAMES), roster);
    }

    static NameMask[] build(boolean[] own, boolean[] others, String replacement, String moreOwnNames, Roster roster) {
        Iterable<String> online;
        String self;
        String with = replacement == null || replacement.trim().isEmpty() ? Lang.tr("hud.streamer.own") : replacement.trim();
        LinkedHashMap<String, String> mine = new LinkedHashMap<String, String>();
        String string = self = roster == null ? null : roster.own();
        if (self != null) {
            mine.put(self, with);
        }
        if (moreOwnNames != null) {
            for (String extra : moreOwnNames.split("[,;\\s]+")) {
                if (extra.isEmpty()) continue;
                mine.put(extra, with);
            }
        }
        LinkedHashMap<String, String> theirs = new LinkedHashMap<String, String>();
        if (roster != null && StreamerNames.any(others) && (online = roster.others()) != null) {
            for (String name : online) {
                String key = NameMask.key(name);
                if (key == null || StreamerNames.owns(mine, key)) continue;
                theirs.put(name, Lang.tr("hud.streamer.other", StreamerNames.aliasNumber(key)));
            }
        }
        NameMask ownOnly = new NameMask(mine);
        NameMask othersOnly = new NameMask(theirs);
        LinkedHashMap<String, String> both = new LinkedHashMap<String, String>(mine);
        both.putAll(theirs);
        NameMask everyone = new NameMask(both);
        NameMask[] out = new NameMask[4];
        for (int place = 0; place < 4; ++place) {
            NameMask chosen = own[place] ? (others[place] ? everyone : ownOnly) : (others[place] ? othersOnly : null);
            out[place] = chosen == null || chosen.isEmpty() ? null : chosen;
        }
        return out;
    }

    private static boolean any(boolean[] flags) {
        for (boolean flag : flags) {
            if (!flag) continue;
            return true;
        }
        return false;
    }

    private static boolean owns(Map<String, String> mine, String key) {
        for (String name : mine.keySet()) {
            if (!key.equals(NameMask.key(name))) continue;
            return true;
        }
        return false;
    }

    static synchronized int aliasNumber(String key) {
        Integer known = ALIASES.get(key);
        if (known != null) {
            return known;
        }
        if (ALIASES.size() >= 4096) {
            ALIASES.clear();
        }
        int next = ALIASES.size() + 1;
        ALIASES.put(key, next);
        return next;
    }

    public static interface Roster {
        public String own();

        public Iterable<String> others();
    }
}

