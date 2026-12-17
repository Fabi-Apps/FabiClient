/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL
 *  org.lwjgl.opengl.GL11C
 */
package net.millida.mod.fg;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;

public final class VramMonitor {
    private static final int TOTAL_AVAILABLE_KB = 36936;
    private static final int CURRENT_AVAILABLE_KB = 36937;
    private static final int EVICTION_COUNT = 36938;
    private static final int EVICTED_KB = 36939;
    private static int state;
    private static int lastEvictions;
    private static int lastEvictedKb;

    private VramMonitor() {
    }

    private static boolean available() {
        if (state == 0) {
            try {
                state = GL.getCapabilities().GL_NVX_gpu_memory_info ? 1 : 2;
            }
            catch (Throwable var1) {
                state = 2;
            }
        }
        return state == 1;
    }

    public static String describe() {
        if (!VramMonitor.available()) {
            return null;
        }
        int total = GL11C.glGetInteger((int)36936);
        int free = GL11C.glGetInteger((int)36937);
        int evictions = GL11C.glGetInteger((int)36938);
        int evictedKb = GL11C.glGetInteger((int)36939);
        int newEvictions = lastEvictions < 0 ? evictions : evictions - lastEvictions;
        int newEvictedKb = lastEvictions < 0 ? evictedKb : evictedKb - lastEvictedKb;
        lastEvictions = evictions;
        lastEvictedKb = evictedKb;
        return String.format("\u0432\u0438\u0434\u0435\u043e\u043f\u0430\u043c\u044f\u0442\u044c \u2014 \u0441\u0432\u043e\u0431\u043e\u0434\u043d\u043e %d \u041c\u0411 \u0438\u0437 %d, \u0432\u044b\u0442\u0435\u0441\u043d\u0435\u043d\u043e \u0441 \u043f\u0440\u043e\u0448\u043b\u043e\u0439 \u0441\u0442\u0440\u043e\u043a\u0438 %d \u0440\u0430\u0437 (%d \u041c\u0411)", free / 1024, total / 1024, newEvictions, newEvictedKb / 1024);
    }

    static {
        lastEvictions = -1;
    }
}

