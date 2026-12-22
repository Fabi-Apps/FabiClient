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
    private long totalLeft;
    private long totalRight;

    public synchronized void recordLeftClick() {
        leftClicks.addLast(System.nanoTime());
        totalLeft++;
    }

    public synchronized void recordRightClick() {
        rightClicks.addLast(System.nanoTime());
        totalRight++;
    }

    public synchronized int leftCps() {
        prune(leftClicks, System.nanoTime());
        return leftClicks.size();
    }

    public synchronized int rightCps() {
        prune(rightClicks, System.nanoTime());
        return rightClicks.size();
    }

    public synchronized long totalLeft() {
        return totalLeft;
    }

    public synchronized long totalRight() {
        return totalRight;
    }

    public synchronized void reset() {
        leftClicks.clear();
        rightClicks.clear();
        totalLeft = 0L;
        totalRight = 0L;
    }

    private static void prune(Deque<Long> queue, long now) {
        long cutoff = now - WINDOW_NANOS;
        while (!queue.isEmpty() && queue.peekFirst().longValue() < cutoff) {
            queue.removeFirst();
        }
    }
}
