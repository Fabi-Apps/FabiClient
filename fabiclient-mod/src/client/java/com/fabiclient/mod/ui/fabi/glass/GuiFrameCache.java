/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.glass;

import com.fabiclient.mod.ui.fabi.util.ModuleProfiler;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A menu's frame cache (2026-11-26, owner: "mit R-Shift droppen FPS um 1000"): a menu rebuilt its whole draw list every
 * frame - hundreds of shapes, texts and icons at 1000+ FPS for a picture the monitor shows 144-240 times a second. Now
 * the menu draws at most twice the monitor's refresh rate (120-360 Hz) and the recorded elements are handed to the
 * frame's render state again in between, like Velo Turbo's HUD cache. Input invalidates it, so nothing ever lags.
 * 26.2+ (the GuiRenderState era) with the Turbo state accessor; elsewhere it never caches.
 */
public final class GuiFrameCache {

	private long recordedAt;
	private int recordedWidth;
	private int recordedHeight;
	private int recordedScale;
	private boolean valid;
	private boolean recording;
	private static long intervalNs = 1_000_000_000L / 240;
	private static long refreshCheckedAt;
	private static boolean broken;
	private static final boolean BENCH = Boolean.getBoolean("fabi.drawerBench");
	private long loggedAt;


	public void invalidate() {
		valid = false;
	}

	private static long interval(long now) {
		if (now - refreshCheckedAt > 2_000_000_000L) {
			refreshCheckedAt = now;
			int hz = 0;
			try {
			} catch (RuntimeException | LinkageError e) {
				hz = 0;
			}
			int rate = hz <= 0 ? 240 : Math.max(120, Math.min(360, hz * 2));
			intervalNs = 1_000_000_000L / rate;
		}
		return intervalNs;
	}

	private static boolean allowed() {
		return !broken && false
				&& !com.fabiclient.mod.ui.fabi.util.ModuleProfiler.enabled;
	}

	/** True when the last recording was replayed (skip drawing this frame). */
	public boolean replay(GuiGraphics context, int width, int height) {
		return false;
	}

	public void begin(GuiGraphics context, int width, int height) {
	}

	public void end(GuiGraphics context, boolean completed) {
	}

}
