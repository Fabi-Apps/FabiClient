package com.fabiclient.legacy;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Contador real de CPS (ventana deslizante de 1 segundo) para clic izquierdo y derecho.
 */
public final class FabiLegacyCpsTracker {
    private static final long WINDOW_NANOS = 1000000000L;
    private final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private final Deque<Long> rightClicks = new ArrayDeque<Long>();

    public synchronized void recordLeftClick() {
        leftClicks.addLast(System.nanoTime());
    }

    public synchronized void recordRightClick() {
        rightClicks.addLast(System.nanoTime());
    }

    public synchronized int leftCps() {
        prune(leftClicks, System.nanoTime());
        return leftClicks.size();
    }

    public synchronized int rightCps() {
        prune(rightClicks, System.nanoTime());
        return rightClicks.size();
    }

    public synchronized void reset() {
        leftClicks.clear();
        rightClicks.clear();
    }

    private static void prune(Deque<Long> queue, long now) {
        long cutoff = now - WINDOW_NANOS;
        while (!queue.isEmpty() && queue.peekFirst().longValue() < cutoff) {
            queue.removeFirst();
        }
    }
}
