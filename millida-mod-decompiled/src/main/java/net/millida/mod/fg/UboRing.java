/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.util.function.Supplier;
import net.millida.mod.fg.Fence;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.Ubo;

public final class UboRing
implements AutoCloseable {
    private static final int DEPTH = 6;
    private static final long WAIT_LIMIT_NANOS = 100000000L;
    private static long waits;
    private final Ubo[] slots = new Ubo[6];
    private final Fence[] fences = new Fence[6];
    private int current = -1;

    public UboRing(Supplier<String> name, int sizeBytes) {
        for (int i = 0; i < 6; ++i) {
            int slot = i;
            this.slots[i] = GpuCompat.createUbo(() -> (String)name.get() + " #" + slot, sizeBytes);
        }
    }

    public boolean lastUsePending() {
        return this.current >= 0 && this.fences[this.current] != null && !this.fences[this.current].signalled();
    }

    public Ubo next() {
        if (this.current >= 0 && this.fences[this.current] == null) {
            this.fences[this.current] = GpuCompat.fence();
        }
        this.current = (this.current + 1) % 6;
        Fence fence = this.fences[this.current];
        if (fence != null) {
            if (!fence.signalled()) {
                ++waits;
                fence.await(100000000L);
            }
            fence.close();
            this.fences[this.current] = null;
        }
        return this.slots[this.current];
    }

    public Ubo current() {
        return this.slots[Math.max(this.current, 0)];
    }

    public void used() {
        if (this.current >= 0) {
            if (this.fences[this.current] != null) {
                this.fences[this.current].close();
            }
            this.fences[this.current] = GpuCompat.fence();
        }
    }

    public static long takeWaits() {
        long taken = waits;
        waits = 0L;
        return taken;
    }

    @Override
    public void close() {
        for (int i = 0; i < 6; ++i) {
            this.slots[i].close();
            if (this.fences[i] == null) continue;
            this.fences[i].close();
            this.fences[i] = null;
        }
        this.current = -1;
    }
}

