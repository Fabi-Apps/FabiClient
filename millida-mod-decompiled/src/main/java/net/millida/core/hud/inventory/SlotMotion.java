/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.visual.budget.EffectBudget;

public final class SlotMotion {
    public static final String SPEED_OPTION = "speed";
    public static final String HOVER_OPTION = "hover";
    public static final String ONLY_MINE_OPTION = "onlyMine";
    public static final int DEFAULT_SPEED = 5;
    static final int SPEED_PERCENT = 20;
    static final long FLIGHT_MS = 240L;
    static final long POP_MS = 200L;
    static final long HOVER_MS = 90L;
    static final long SETTLE_MS = 300L;
    static final int MAX_CHANGES = 12;
    static final int SLOT = 16;
    static final int HALF = 8;
    static final float LIFT = 1.5f;
    static final float HOVER_SCALE = 0.08f;
    static final float FLIGHT_SCALE = 0.1f;
    static final float POP_GROW = 0.16f;
    static final float POP_SHRINK = 0.1f;
    static final float STILL = 0.001f;
    private static final SlotMotion CLIENT = new SlotMotion();
    private static final Frame BUFFER = new Frame();
    private WeakReference<Object> owner = new WeakReference<Object>(null);
    private int known = -1;
    private Object[] ref = new Object[0];
    private int[] slotX = new int[0];
    private int[] slotY = new int[0];
    private Object[] item = new Object[0];
    private int[] amount = new int[0];
    private boolean[] mine = new boolean[0];
    private Object carried;
    private int carriedAmount;
    private Change carriedSource;
    private Flight[] flights = new Flight[0];
    private long[] popAt = new long[0];
    private float[] popStrength = new float[0];
    private float[] hover = new float[0];
    private long settleUntil;
    private long lastFrame = Long.MIN_VALUE;
    private long flightMs = 240L;
    private long popMs = 200L;
    private long hoverMs = 90L;
    private boolean hoverOn = true;
    private boolean onlyMine;
    private final float[] pose = new float[3];
    private final List<Change> losses = new ArrayList<Change>();
    private final List<Change> gains = new ArrayList<Change>();

    public static SlotMotion client() {
        return CLIENT;
    }

    public static Frame buffer(int slots) {
        BUFFER.size(slots);
        return BUFFER;
    }

    public static boolean wanted(long now) {
        if (!HudHooks.active("live_inventory")) {
            return false;
        }
        EffectBudget budget = EffectBudget.client();
        return budget.quality(budget.slot("live_inventory"), now) != 0;
    }

    public static void observe(Object screen, Frame frame, long now) {
        ModuleState state = HudHooks.state("live_inventory");
        int stored = state == null ? 0 : state.integer(SPEED_OPTION);
        int speed = stored > 0 ? stored : 5;
        boolean lift = state == null || state.bool(HOVER_OPTION);
        boolean own = state != null && state.bool(ONLY_MINE_OPTION);
        long started = System.nanoTime();
        CLIENT.frame(screen, frame, speed * 20, lift, own, now);
        EffectBudget.client().slot("live_inventory").spent(System.nanoTime() - started, now);
    }

    public static long scaled(long base, int percent) {
        return base * 100L / (long)Math.max(1, percent);
    }

    public synchronized void frame(Object screen, Frame frame, int percent, boolean lift, boolean own, long now) {
        this.flightMs = SlotMotion.scaled(240L, percent);
        this.popMs = SlotMotion.scaled(200L, percent);
        this.hoverMs = SlotMotion.scaled(90L, percent);
        this.hoverOn = lift;
        boolean fresh = this.owner.get() != screen || this.known != frame.count || own != this.onlyMine;
        this.onlyMine = own;
        if (fresh) {
            this.adopt(screen, frame);
            this.settleUntil = now + 300L;
        } else if (now < this.settleUntil) {
            this.remember(frame);
        } else {
            this.diff(frame, now);
            this.remember(frame);
        }
        this.hover(frame, now);
        this.lastFrame = now;
    }

    private void adopt(Object screen, Frame frame) {
        this.owner = new WeakReference<Object>(screen);
        this.known = frame.count;
        int n = frame.count;
        this.ref = new Object[n];
        this.slotX = new int[n];
        this.slotY = new int[n];
        this.item = new Object[n];
        this.amount = new int[n];
        this.mine = new boolean[n];
        this.flights = new Flight[n];
        this.popAt = new long[n];
        this.popStrength = new float[n];
        this.hover = new float[n];
        Arrays.fill(this.popAt, Long.MIN_VALUE);
        this.lastFrame = Long.MIN_VALUE;
        this.carriedSource = null;
        this.remember(frame);
    }

    private void remember(Frame frame) {
        int n = Math.min(this.known, frame.count);
        System.arraycopy(frame.ref, 0, this.ref, 0, n);
        System.arraycopy(frame.x, 0, this.slotX, 0, n);
        System.arraycopy(frame.y, 0, this.slotY, 0, n);
        System.arraycopy(frame.item, 0, this.item, 0, n);
        System.arraycopy(frame.amount, 0, this.amount, 0, n);
        System.arraycopy(frame.mine, 0, this.mine, 0, n);
        this.carried = frame.carried;
        this.carriedAmount = frame.carriedAmount;
    }

    private boolean counted(Frame frame, int index) {
        return !this.onlyMine || frame.mine[index];
    }

    private void diff(Frame frame, long now) {
        this.losses.clear();
        this.gains.clear();
        int changes = 0;
        for (int i = 0; i < this.known; ++i) {
            Object was = this.item[i];
            Object is = frame.item[i];
            int before = this.amount[i];
            int after = frame.amount[i];
            if (SlotMotion.same(was, is) && before == after || !this.counted(frame, i)) continue;
            ++changes;
            if (SlotMotion.same(was, is)) {
                if (after > before) {
                    this.gains.add(new Change(i, is, after - before, frame.x[i], frame.y[i], true));
                    continue;
                }
                this.losses.add(new Change(i, was, before - after, this.visualX(i, now), this.visualY(i, now), true));
                continue;
            }
            if (was != null) {
                this.losses.add(new Change(i, was, before, this.visualX(i, now), this.visualY(i, now), false));
            }
            if (is == null) continue;
            this.gains.add(new Change(i, is, after, frame.x[i], frame.y[i], false));
        }
        if (changes == 0) {
            if (!SlotMotion.same(this.carried, frame.carried)) {
                this.carriedSource = null;
            }
            return;
        }
        if (changes > 12) {
            this.carriedSource = null;
            return;
        }
        this.cursorChange(frame);
        for (Change gain : this.gains) {
            Change source = this.source(gain);
            if (gain.merged) {
                this.pop(gain.index, 0.16f, now);
                SlotMotion.consume(source, gain.left);
                continue;
            }
            if (source != null && frame.flights) {
                this.flights[gain.index] = new Flight(source.x, source.y, now, this.flightMs);
                this.popAt[gain.index] = Long.MIN_VALUE;
            }
            SlotMotion.consume(source, gain.left);
        }
        for (Change loss : this.losses) {
            if (loss.index < 0 || !loss.merged || loss.left <= 0) continue;
            this.pop(loss.index, -0.1f, now);
        }
    }

    private void cursorChange(Frame frame) {
        Change pickedUp;
        Object was = this.carried;
        Object is = frame.carried;
        boolean sameStack = SlotMotion.same(was, is);
        Change change = pickedUp = !sameStack && is != null ? this.source(new Change(-1, is, frame.carriedAmount, 0.0f, 0.0f, false)) : null;
        if (!(was == null || sameStack && frame.carriedAmount >= this.carriedAmount)) {
            int lost = sameStack ? this.carriedAmount - frame.carriedAmount : this.carriedAmount;
            float x = this.carriedSource == null ? frame.cursorX - 8.0f : this.carriedSource.x;
            float y = this.carriedSource == null ? frame.cursorY - 8.0f : this.carriedSource.y;
            this.losses.add(new Change(-1, was, lost, x, y, sameStack));
        }
        if (!sameStack) {
            this.carriedSource = pickedUp;
        }
    }

    private Change source(Change gain) {
        Change best = null;
        for (Change loss : this.losses) {
            if (loss.left <= 0 || !SlotMotion.same(loss.item, gain.item) || loss.index == gain.index || best != null && (loss.left != gain.left || best.left == gain.left)) continue;
            best = loss;
        }
        return best;
    }

    private static void consume(Change source, int taken) {
        if (source != null) {
            source.left = Math.max(0, source.left - taken);
        }
    }

    private void pop(int index, float strength, long now) {
        if (index < 0 || index >= this.known || this.flying(index, now)) {
            return;
        }
        this.popAt[index] = now;
        this.popStrength[index] = strength;
    }

    private boolean flying(int index, long now) {
        Flight flight = this.flights[index];
        return flight != null && now - flight.start < flight.duration;
    }

    private float visualX(int index, long now) {
        return (float)this.slotX[index] + this.offset(index, now, true);
    }

    private float visualY(int index, long now) {
        return (float)this.slotY[index] + this.offset(index, now, false);
    }

    private float offset(int index, long now, boolean horizontal) {
        Flight flight = this.flights[index];
        if (flight == null) {
            return 0.0f;
        }
        float t = SlotMotion.progress(flight.start, now, flight.duration);
        if (t >= 1.0f) {
            return 0.0f;
        }
        float rest = 1.0f - Curves.easeMove(t);
        return horizontal ? (flight.fromX - (float)this.slotX[index]) * rest : (flight.fromY - (float)this.slotY[index]) * rest;
    }

    private void hover(Frame frame, long now) {
        long dt = this.lastFrame == Long.MIN_VALUE ? 0L : Math.max(0L, now - this.lastFrame);
        float step = this.hoverMs <= 0L ? 1.0f : 1.0f - (float)Math.exp((double)(-dt) / (double)this.hoverMs);
        int hovered = this.hoverOn ? this.hovered(frame) : -1;
        for (int i = 0; i < this.known; ++i) {
            float target = i == hovered ? 1.0f : 0.0f;
            int n = i;
            this.hover[n] = this.hover[n] + (target - this.hover[i]) * step;
            if (!(Math.abs(target - this.hover[i]) < 0.001f)) continue;
            this.hover[i] = target;
        }
    }

    private int hovered(Frame frame) {
        for (int i = 0; i < this.known; ++i) {
            if (frame.item[i] == null || !this.counted(frame, i)) continue;
            float dx = frame.cursorX - (float)frame.x[i];
            float dy = frame.cursorY - (float)frame.y[i];
            if (!(dx >= -1.0f) || !(dx < 17.0f) || !(dy >= -1.0f) || !(dy < 17.0f)) continue;
            return i;
        }
        return -1;
    }

    public synchronized float[] pose(Object slot, int hint, long now) {
        float t;
        int index = this.index(slot, hint);
        if (index < 0) {
            return null;
        }
        float dx = this.offset(index, now, true);
        float dy = this.offset(index, now, false);
        float scale = 1.0f;
        Flight flight = this.flights[index];
        if (flight != null) {
            t = SlotMotion.progress(flight.start, now, flight.duration);
            if (t >= 1.0f) {
                this.flights[index] = null;
            } else {
                scale *= 1.0f + 0.1f * (float)Math.sin(Math.PI * (double)t);
            }
        }
        if (this.popAt[index] != Long.MIN_VALUE) {
            t = SlotMotion.progress(this.popAt[index], now, this.popMs);
            if (t >= 1.0f) {
                this.popAt[index] = Long.MIN_VALUE;
            } else {
                scale *= 1.0f + this.popStrength[index] * (float)Math.sin(Math.PI * (double)t);
            }
        }
        float lift = this.hover[index];
        dy -= 1.5f * lift;
        scale *= 1.0f + 0.08f * lift;
        if (Math.abs(dx) < 0.001f && Math.abs(dy) < 0.001f && Math.abs(scale - 1.0f) < 0.001f) {
            return null;
        }
        this.pose[0] = dx;
        this.pose[1] = dy;
        this.pose[2] = scale;
        return this.pose;
    }

    private int index(Object slot, int hint) {
        if (slot == null) {
            return -1;
        }
        if (hint >= 0 && hint < this.known && this.ref[hint] == slot) {
            return hint;
        }
        for (int i = 0; i < this.known; ++i) {
            if (this.ref[i] != slot) continue;
            return i;
        }
        return -1;
    }

    public static float pivot(int corner) {
        return corner + 8;
    }

    static float progress(long start, long now, long duration) {
        if (duration <= 0L || now - start >= duration) {
            return 1.0f;
        }
        return now <= start ? 0.0f : (float)(now - start) / (float)duration;
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    public synchronized void reset() {
        this.owner = new WeakReference<Object>(null);
        this.known = -1;
        Arrays.fill(this.ref, null);
        Arrays.fill(this.item, null);
        this.carried = null;
        this.lastFrame = Long.MIN_VALUE;
    }

    static final class Flight {
        final float fromX;
        final float fromY;
        final long start;
        final long duration;

        Flight(float fromX, float fromY, long start, long duration) {
            this.fromX = fromX;
            this.fromY = fromY;
            this.start = start;
            this.duration = duration;
        }
    }

    public static final class Frame {
        int count;
        Object[] ref = new Object[0];
        int[] x = new int[0];
        int[] y = new int[0];
        Object[] item = new Object[0];
        int[] amount = new int[0];
        boolean[] mine = new boolean[0];
        Object carried;
        int carriedAmount;
        float cursorX;
        float cursorY;
        boolean flights = true;

        public void size(int slots) {
            this.count = Math.max(0, slots);
            if (this.ref.length < this.count) {
                this.ref = new Object[this.count];
                this.x = new int[this.count];
                this.y = new int[this.count];
                this.item = new Object[this.count];
                this.amount = new int[this.count];
                this.mine = new boolean[this.count];
            }
            this.carried = null;
            this.carriedAmount = 0;
            this.flights = true;
        }

        public void slot(int index, Object slot, int left, int top, Object kind, int stackSize, boolean own) {
            if (index < 0 || index >= this.count) {
                return;
            }
            this.ref[index] = slot;
            this.x[index] = left;
            this.y[index] = top;
            this.item[index] = stackSize > 0 ? kind : null;
            this.amount[index] = kind == null ? 0 : Math.max(0, stackSize);
            this.mine[index] = own;
        }

        public void cursor(Object kind, int stackSize, float mouseX, float mouseY) {
            this.carried = stackSize > 0 ? kind : null;
            this.carriedAmount = this.carried == null ? 0 : stackSize;
            this.cursorX = mouseX;
            this.cursorY = mouseY;
        }

        public void flights(boolean allowed) {
            this.flights = allowed;
        }
    }

    private static final class Change {
        final int index;
        final Object item;
        final float x;
        final float y;
        final boolean merged;
        int left;

        Change(int index, Object item, int amount, float x, float y, boolean merged) {
            this.index = index;
            this.item = item;
            this.left = amount;
            this.x = x;
            this.y = y;
            this.merged = merged;
        }
    }
}

