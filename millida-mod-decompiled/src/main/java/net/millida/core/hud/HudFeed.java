/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleText;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

public final class HudFeed {
    public static final long NOTICE_MILLIS = 2600L;
    static final int MAX_QUEUED = 4;
    public static final int HISTORY = 20;
    private final Deque<Notice> queue = new ArrayDeque<Notice>();
    private final Deque<Notice> history = new ArrayDeque<Notice>();
    private Notice current;
    private final Set<String> effects = new HashSet<String>();
    private boolean effectsSeeded;
    private final Map<String, Clock> clocks = new HashMap<String, Clock>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<Listener>();

    public void listen(Listener listener) {
        if (listener != null && !this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
    }

    public void post(int icon, String title, String detail, boolean positive) {
        this.post(icon, title, detail, positive, Cue.NOTICE);
    }

    void post(int icon, String title, String detail, boolean positive, Cue cue) {
        this.post(icon, title, detail, positive, cue, null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void post(int icon, String title, String detail, boolean positive, Cue cue, String kind) {
        Notice notice = new Notice(icon, title, detail, positive, 0L, cue);
        HudFeed hudFeed = this;
        synchronized (hudFeed) {
            if (this.queue.size() >= 4) {
                this.queue.pollFirst();
            }
            this.queue.addLast(notice);
        }
        for (Listener listener : this.listeners) {
            listener.posted(notice, kind);
        }
    }

    public synchronized Notice current(long now) {
        if (this.current != null && now - this.current.shownAt >= 2600L) {
            this.current = null;
        }
        if (this.current == null && !this.queue.isEmpty()) {
            this.current = this.queue.pollFirst().at(now);
            this.remember(this.current);
            this.current.cue.play();
        }
        return this.current;
    }

    private void remember(Notice notice) {
        this.history.addFirst(notice);
        while (this.history.size() > 20) {
            this.history.pollLast();
        }
    }

    public synchronized List<Notice> history() {
        return new ArrayList<Notice>(this.history);
    }

    public void launcher(String kind, String title, String detail, boolean positive) {
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        this.post(HudFeed.launcherIcon(kind), title, detail, positive, HudFeed.launcherCue(kind), kind == null ? "" : kind);
    }

    static Cue launcherCue(String kind) {
        return "msg".equals(kind) || "room".equals(kind) ? Cue.MESSAGE : Cue.NOTICE;
    }

    static int launcherIcon(String kind) {
        return "clip".equals(kind) ? 57633 : 57437;
    }

    void toggled(HudModule module, boolean on) {
        this.post(on ? 57456 : 57778, ModuleText.name(module), on ? Lang.tr("toast.module_on") : Lang.tr("toast.module_off"), on, on ? Cue.TOGGLE_ON : Cue.TOGGLE_OFF);
    }

    synchronized void tick(HudSnapshot game, long now) {
        if (!game.inWorld) {
            this.effects.clear();
            this.effectsSeeded = false;
            this.clocks.clear();
            return;
        }
        HashSet<String> seen = new HashSet<String>();
        for (HudSnapshot.Effect effect : game.effects) {
            String key = effect.id.isEmpty() ? effect.name : effect.id;
            seen.add(key);
            if (!this.effectsSeeded || this.effects.contains(key)) continue;
            String level = effect.amplifier > 0 ? " " + HudFeed.roman(effect.amplifier + 1) : "";
            this.post(57562, effect.name + level, effect.duration < 0 ? Lang.tr("toast.effect") : Lang.tr("toast.effect_for", HudFeed.clock((long)effect.duration * 50L)), !effect.harmful, Cue.SILENT);
        }
        this.effects.clear();
        this.effects.addAll(seen);
        this.effectsSeeded = true;
        HashSet<String> cooling = new HashSet<String>();
        for (HudSnapshot.Cooldown cooldown : game.cooldowns) {
            cooling.add(cooldown.id);
            Clock clock = this.clocks.get(cooldown.id);
            if (clock != null && !(cooldown.fraction > clock.startFraction + 0.01f)) continue;
            this.clocks.put(cooldown.id, new Clock(now, cooldown.fraction));
        }
        this.clocks.keySet().retainAll(cooling);
    }

    public synchronized long remaining(HudSnapshot.Cooldown cooldown, long now) {
        Clock clock = this.clocks.get(cooldown.id);
        if (clock == null) {
            return -1L;
        }
        float fallen = clock.startFraction - cooldown.fraction;
        long elapsed = now - clock.startAt;
        if (fallen < 0.02f || elapsed <= 0L) {
            return -1L;
        }
        return Math.round((double)cooldown.fraction * ((double)elapsed / (double)fallen));
    }

    public static String roman(int number) {
        String[] numerals = new String[]{"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return number >= 1 && number <= numerals.length ? numerals[number - 1] : String.valueOf(number);
    }

    public static String clock(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        return seconds / 60L + ":" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L;
    }

    static enum Cue {
        SILENT,
        NOTICE,
        MESSAGE,
        TOGGLE_ON,
        TOGGLE_OFF;


        void play() {
            switch (this.ordinal()) {
                case 1: {
                    UiSounds.notice();
                    break;
                }
                case 2: {
                    UiSounds.message();
                    break;
                }
                case 3: {
                    UiSounds.toggle(true);
                    break;
                }
                case 4: {
                    UiSounds.toggle(false);
                    break;
                }
            }
        }
    }

    public static final class Notice {
        public final int icon;
        public final String title;
        public final String detail;
        public final boolean positive;
        public final long shownAt;
        final Cue cue;

        Notice(int icon, String title, String detail, boolean positive, long shownAt, Cue cue) {
            this.icon = icon;
            this.title = title == null ? "" : title;
            this.detail = detail == null ? "" : detail;
            this.positive = positive;
            this.shownAt = shownAt;
            this.cue = cue == null ? Cue.SILENT : cue;
        }

        Notice at(long now) {
            return new Notice(this.icon, this.title, this.detail, this.positive, now, this.cue);
        }
    }

    public static interface Listener {
        public void posted(Notice var1, String var2);
    }

    private static final class Clock {
        final long startAt;
        final float startFraction;

        Clock(long startAt, float startFraction) {
            this.startAt = startAt;
            this.startFraction = startFraction;
        }
    }
}

