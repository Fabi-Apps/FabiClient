/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.Pointer
 */
package net.millida.mod.fg;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import java.util.concurrent.locks.LockSupport;
import net.millida.mod.fg.Fg;

final class PreciseSleep {
    private static final int CREATE_WAITABLE_TIMER_HIGH_RESOLUTION = 2;
    private static final int TIMER_ALL_ACCESS = 2031619;
    private static final int WAIT_OBJECT_0 = 0;
    private static final int INFINITE = -1;
    private static volatile boolean unavailable = !System.getProperty("os.name", "").startsWith("Windows");
    private static boolean loggedUse;
    private static Function create;
    private static Function set;
    private static Function waitFor;
    private static Function closeHandle;
    private final String owner;
    private Pointer timer;
    private Memory due;

    PreciseSleep(String owner) {
        this.owner = owner;
    }

    void sleep(long nanos) {
        if (nanos > 0L) {
            if (!unavailable && (this.timer != null || this.open())) {
                try {
                    this.due.setLong(0L, -Math.max(1L, nanos / 100L));
                    if (set.invokeInt(new Object[]{this.timer, this.due, 0, null, null, 0}) != 0 && waitFor.invokeInt(new Object[]{this.timer, -1}) == 0) {
                        return;
                    }
                    this.fail(null);
                }
                catch (Throwable var4) {
                    this.fail(var4);
                }
            }
            LockSupport.parkNanos(nanos);
        }
    }

    void close() {
        if (this.timer != null) {
            try {
                closeHandle.invokeInt(new Object[]{this.timer});
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            this.timer = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean open() {
        try {
            Class<PreciseSleep> clazz = PreciseSleep.class;
            synchronized (PreciseSleep.class) {
                if (create == null) {
                    create = Function.getFunction((String)"kernel32", (String)"CreateWaitableTimerExW");
                    set = Function.getFunction((String)"kernel32", (String)"SetWaitableTimer");
                    waitFor = Function.getFunction((String)"kernel32", (String)"WaitForSingleObject");
                    closeHandle = Function.getFunction((String)"kernel32", (String)"CloseHandle");
                }
                // ** MonitorExit[var1_1] (shouldn't be in output)
                Pointer handle = (Pointer)create.invoke(Pointer.class, new Object[]{null, null, 2, 2031619});
                if (handle == null) {
                    this.fail(null);
                    return false;
                }
                this.timer = handle;
                this.due = new Memory(8L);
                Class<PreciseSleep> clazz2 = PreciseSleep.class;
                synchronized (PreciseSleep.class) {
                    if (!loggedUse) {
                        loggedUse = true;
                        Fg.LOGGER.info("FabiClient FG: \u0442\u043e\u0447\u043d\u044b\u0435 \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u044f \u043a\u0430\u0434\u0440\u0430 \u0441\u043f\u044f\u0442 \u043d\u0430 \u0442\u0430\u0439\u043c\u0435\u0440\u0435 \u0432\u044b\u0441\u043e\u043a\u043e\u0433\u043e \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u044f Windows");
                    }
                    // ** MonitorExit[var2_4] (shouldn't be in output)
                    return true;
                }
            }
        }
        catch (Throwable var6) {
            this.fail(var6);
            return false;
        }
    }

    private void fail(Throwable t) {
        this.close();
        if (!unavailable) {
            unavailable = true;
            Fg.LOGGER.info("FabiClient FG: \u0442\u0430\u0439\u043c\u0435\u0440 \u0432\u044b\u0441\u043e\u043a\u043e\u0433\u043e \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u044f \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d ({}: {}) \u2014 \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u044f \u043a\u0430\u0434\u0440\u0430 \u0441\u043f\u044f\u0442 \u043a\u0430\u043a \u0440\u0430\u043d\u044c\u0448\u0435", (Object)this.owner, (Object)(t == null ? "\u0432\u044b\u0437\u043e\u0432 Windows \u043e\u0442\u043a\u0430\u0437\u0430\u043b" : t.toString()));
        }
    }
}

