package com.fabiclient.mod.ui.fabi.scene;

import java.lang.ref.WeakReference;
import java.util.Arrays;

public final class ButtonCascade {
	static final long STEP_NANOS = 55000000L;
	static final long FADE_NANOS = 260000000L;
	static final long SETTLE_NANOS = 120000000L;
	static final long GIVE_UP_NANOS = 900000000L;
	private WeakReference<Object> owner = new WeakReference<>(null);
	private long enteredAt;
	private long startAt = -1L;
	private boolean finished;

	public synchronized void enter(Object screen, long now) {
		if (this.owner.get() == screen) {
			return;
		}
		this.owner = new WeakReference<>(screen);
		this.enteredAt = now;
		this.startAt = -1L;
		this.finished = false;
	}

	public synchronized void ready(long now) {
		if (this.startAt < 0L) {
			this.startAt = now + SETTLE_NANOS;
		}
	}

	public synchronized boolean running(int buttons, long now) {
		if (this.finished) {
			return false;
		}
		if (this.startAt < 0L && now - this.enteredAt >= GIVE_UP_NANOS) {
			this.startAt = now;
		}
		if (this.startAt >= 0L && now >= this.startAt + (long) Math.max(0, buttons - 1) * STEP_NANOS + FADE_NANOS) {
			this.finished = true;
		}
		return true;
	}

	public synchronized boolean abandon(Object screen) {
		if (this.finished || this.owner.get() != screen) {
			return false;
		}
		this.finished = true;
		return true;
	}

	public synchronized float alpha(int rank, long now) {
		if (this.finished) {
			return 1.0f;
		}
		if (this.startAt < 0L) {
			return 0.0f;
		}
		float t = (float) (now - this.startAt - (long) rank * STEP_NANOS) / (float) FADE_NANOS;
		float clamped = Math.max(0.0f, Math.min(1.0f, t));
		float rest = 1.0f - clamped;
		return 1.0f - rest * rest * rest;
	}

	public static int[] ranks(int[] xs, int[] ys) {
		Integer[] order = new Integer[xs.length];
		for (int i = 0; i < order.length; ++i) {
			order[i] = i;
		}
		Arrays.sort(order, (a, b) -> {
			int byRow = Integer.compare(ys[a], ys[b]);
			return byRow != 0 ? byRow : Integer.compare(xs[a], xs[b]);
		});
		int[] rank = new int[xs.length];
		for (int i = 0; i < order.length; ++i) {
			rank[order[i]] = i;
		}
		return rank;
	}
}
