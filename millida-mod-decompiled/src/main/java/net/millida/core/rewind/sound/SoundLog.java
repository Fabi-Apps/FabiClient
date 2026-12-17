/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.prefs.Preferences;

public final class SoundLog {
    static final long KEEP_MILLIS = 150000L;
    static final long LONGEST_MILLIS = 900000L;
    static final long EFFECT_MILLIS = 30000L;
    private static final SoundLog INSTANCE = new SoundLog();
    private static volatile Callable<Long> clock;
    private final ArrayDeque<Event> events = new ArrayDeque();
    private final ArrayDeque<Pose> poses = new ArrayDeque();
    private long pinnedFrom = Long.MAX_VALUE;
    private volatile boolean enabled = true;

    public static SoundLog get() {
        return INSTANCE;
    }

    public static long now() {
        Callable<Long> override = clock;
        if (override != null) {
            try {
                Long value = override.call();
                if (value != null) {
                    return value;
                }
            }
            catch (Exception broken) {
                return System.currentTimeMillis();
            }
        }
        return System.currentTimeMillis();
    }

    public static void clock(Callable<Long> value) {
        clock = value;
    }

    SoundLog() {
    }

    private static Preferences prefs() {
        try {
            return Preferences.userRoot().node("net/millida/rewind");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public boolean enabled() {
        return this.enabled;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void enabled(boolean value) {
        Preferences prefs;
        this.enabled = value;
        if (this == INSTANCE && (prefs = SoundLog.prefs()) != null) {
            try {
                prefs.putBoolean("gameSound", value);
                prefs.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        if (!value) {
            SoundLog soundLog = this;
            synchronized (soundLog) {
                this.events.clear();
                this.poses.clear();
            }
        }
    }

    public synchronized void played(Event event) {
        if (!this.enabled || event == null || event.sound == null) {
            return;
        }
        this.events.addLast(event);
        this.prune(event.at);
    }

    public synchronized void stopped(int id, long at) {
        Iterator<Event> each = this.events.descendingIterator();
        while (each.hasNext()) {
            Event event = each.next();
            if (event.id != id || event.stoppedAt != Long.MAX_VALUE) continue;
            event.stoppedAt = Math.max(event.at, at);
            return;
        }
    }

    public synchronized void stoppedAll(long at) {
        for (Event event : this.events) {
            if (event.stoppedAt != Long.MAX_VALUE) continue;
            event.stoppedAt = Math.max(event.at, at);
        }
    }

    public synchronized void pose(Pose pose) {
        if (!this.enabled) {
            return;
        }
        Pose last = this.poses.peekLast();
        if (last != null && pose.at - last.at < 40L) {
            return;
        }
        this.poses.addLast(pose);
        this.prune(pose.at);
    }

    public synchronized void pin(long from) {
        this.pinnedFrom = Math.min(this.pinnedFrom, from);
    }

    public synchronized void unpin() {
        this.pinnedFrom = Long.MAX_VALUE;
    }

    private void prune(long now) {
        long keep = Math.min(now - 150000L, this.pinnedFrom);
        while (!this.events.isEmpty() && this.events.peekFirst().end() < keep) {
            this.events.removeFirst();
        }
        while (this.poses.size() > 1 && this.poses.peekFirst().at < keep) {
            this.poses.removeFirst();
        }
    }

    public synchronized Snapshot snapshot(long from, long to) {
        ArrayList<Event> heard = new ArrayList<Event>();
        for (Event event : this.events) {
            if (event.at >= to || event.end() <= from) continue;
            heard.add(event);
        }
        ArrayList<Pose> around = new ArrayList<Pose>();
        Pose before = null;
        for (Pose pose : this.poses) {
            if (pose.at < from) {
                before = pose;
                continue;
            }
            if (pose.at > to + 1000L) continue;
            around.add(pose);
        }
        if (before != null) {
            around.add(0, before);
        }
        return new Snapshot(heard, around);
    }

    static {
        Preferences prefs = SoundLog.prefs();
        SoundLog.INSTANCE.enabled = prefs == null || prefs.getBoolean("gameSound", true);
    }

    public static final class Event {
        final int id;
        final long at;
        final String sound;
        final float volume;
        final float pitch;
        final double x;
        final double y;
        final double z;
        final boolean relative;
        final float range;
        final boolean looping;
        final boolean stream;
        volatile long stoppedAt = Long.MAX_VALUE;

        public Event(int id, long at, String sound, float volume, float pitch, double x, double y, double z, boolean relative, float range, boolean looping, boolean stream) {
            this.id = id;
            this.at = at;
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
            this.x = x;
            this.y = y;
            this.z = z;
            this.relative = relative;
            this.range = range;
            this.looping = looping;
            this.stream = stream;
        }

        long end() {
            return Math.min(this.stoppedAt, this.at + (this.looping || this.stream ? 900000L : 30000L));
        }
    }

    public static final class Pose {
        final long at;
        final double x;
        final double y;
        final double z;
        final double rightX;
        final double rightY;
        final double rightZ;

        public Pose(long at, double x, double y, double z, double rightX, double rightY, double rightZ) {
            this.at = at;
            this.x = x;
            this.y = y;
            this.z = z;
            this.rightX = rightX;
            this.rightY = rightY;
            this.rightZ = rightZ;
        }
    }

    public static final class Snapshot {
        final List<Event> events;
        final List<Pose> poses;

        Snapshot(List<Event> events, List<Pose> poses) {
            this.events = events;
            this.poses = poses;
        }

        public boolean silent() {
            return this.events.isEmpty();
        }
    }
}

