package com.fabiclient.mod.core;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
    private static final long WINDOW_NS = 1_000_000_000L;
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean prevLeft;
    private boolean prevRight;

    public synchronized void updateButtons(boolean leftDown, boolean rightDown) {
        long now = System.nanoTime();
        if (leftDown && !prevLeft) {
            left.addLast(now);
        }
        if (rightDown && !prevRight) {
            right.addLast(now);
        }
        prevLeft = leftDown;
        prevRight = rightDown;
        prune(left, now);
        prune(right, now);
    }

    public synchronized int leftCps() {
        prune(left, System.nanoTime());
        return left.size();
    }

    public synchronized int rightCps() {
        prune(right, System.nanoTime());
        return right.size();
    }

    public boolean leftDown() {
        return prevLeft;
    }

    public boolean rightDown() {
        return prevRight;
    }

    private static void prune(Deque<Long> q, long now) {
        long cutoff = now - WINDOW_NS;
        while (!q.isEmpty() && q.peekFirst() < cutoff) {
            q.removeFirst();
        }
    }
}
