package com.fabiclient.mod.core;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
    private static final long WINDOW_NS = 1_000_000_000L;
    private static final long PEAK_WINDOW_NS = 10_000_000_000L;
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean prevLeft;
    private boolean prevRight;
    private int peakLeft;
    private long peakLeftAt;
    private int peakRight;
    private long peakRightAt;
    private long totalLeft;
    private long totalRight;

    public synchronized void updateButtons(boolean leftDown, boolean rightDown) {
        long now = System.nanoTime();
        if (leftDown && !prevLeft) {
            left.addLast(now);
            totalLeft++;
        }
        if (rightDown && !prevRight) {
            right.addLast(now);
            totalRight++;
        }
        prevLeft = leftDown;
        prevRight = rightDown;
        prune(left, now);
        prune(right, now);
        updatePeak(left.size(), right.size(), now);
    }

    public synchronized int leftCps() {
        long now = System.nanoTime();
        prune(left, now);
        return left.size();
    }

    public synchronized int rightCps() {
        long now = System.nanoTime();
        prune(right, now);
        return right.size();
    }

    public synchronized int peakLeft() {
        long now = System.nanoTime();
        prune(left, now);
        if (now - peakLeftAt > PEAK_WINDOW_NS || left.size() > peakLeft) {
            peakLeft = left.size();
            peakLeftAt = now;
        }
        return peakLeft;
    }

    public synchronized int peakRight() {
        long now = System.nanoTime();
        prune(right, now);
        if (now - peakRightAt > PEAK_WINDOW_NS || right.size() > peakRight) {
            peakRight = right.size();
            peakRightAt = now;
        }
        return peakRight;
    }

    public boolean leftDown() {
        return prevLeft;
    }

    public boolean rightDown() {
        return prevRight;
    }

    public synchronized long totalLeft() {
        return totalLeft;
    }

    public synchronized long totalRight() {
        return totalRight;
    }

    private void updatePeak(int l, int r, long now) {
        if (l >= peakLeft || now - peakLeftAt > PEAK_WINDOW_NS) {
            peakLeft = l;
            peakLeftAt = now;
        }
        if (r >= peakRight || now - peakRightAt > PEAK_WINDOW_NS) {
            peakRight = r;
            peakRightAt = now;
        }
    }

    private static void prune(Deque<Long> q, long now) {
        long cutoff = now - WINDOW_NS;
        while (!q.isEmpty() && q.peekFirst() < cutoff) {
            q.removeFirst();
        }
    }
}
