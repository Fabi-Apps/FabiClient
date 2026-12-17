/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import net.millida.core.platform.Scheduler;

public abstract class ThreadPoolScheduler
implements Scheduler {
    private final ExecutorService executor;

    protected ThreadPoolScheduler(int threads) {
        final AtomicInteger counter = new AtomicInteger();
        this.executor = Executors.newFixedThreadPool(Math.max(1, threads), new ThreadFactory(){

            @Override
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(runnable, "millida-net-" + counter.incrementAndGet());
                thread.setDaemon(true);
                thread.setPriority(4);
                return thread;
            }
        });
    }

    @Override
    public void runOffThread(Runnable task) {
        if (!this.executor.isShutdown()) {
            this.executor.execute(task);
        }
    }

    public void shutdown() {
        this.executor.shutdownNow();
    }
}

