package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import java.lang.ref.WeakReference;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public final class FabiMenuMotion {
	private static final long DURATION_NS = 180_000_000L;
	private static WeakReference<Screen> tracked = new WeakReference<>(null);
	private static long openedAtNs;

	private FabiMenuMotion() {
	}

	public static boolean begin(GuiGraphics graphics, Screen screen) {
		if (!eligible(screen)) {
			return false;
		}
		long now = System.nanoTime();
		if (tracked.get() != screen) {
			tracked = new WeakReference<>(screen);
			openedAtNs = now;
		}
		long elapsed = now - openedAtNs;
		if (elapsed >= DURATION_NS || elapsed < 0L) {
			return false;
		}
		float t = (float) elapsed / (float) DURATION_NS;
		float eased = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
		float scale = 0.94f + 0.06f * eased;
		float dy = 8.0f * (1.0f - eased);
		float pivotX = screen.width / 2.0f;
		float pivotY = screen.height / 2.0f;
		graphics.pose().pushMatrix();
		graphics.pose().translate(pivotX, pivotY + dy);
		graphics.pose().scale(scale, scale);
		graphics.pose().translate(-pivotX, -pivotY);
		return true;
	}

	public static void end(GuiGraphics graphics, boolean pushed) {
		if (pushed) {
			graphics.pose().popMatrix();
		}
	}

	private static boolean eligible(Screen screen) {
		if (screen == null || !FabiClientMod.menuStyleEnabled() || !SceneBackdrop.motion()) {
			return false;
		}
		if (screen instanceof TitleScreen || screen instanceof PauseScreen
				|| screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen || screen instanceof ProgressScreen) {
			return false;
		}
		return !screen.getClass().getName().startsWith("com.fabiclient.mod.");
	}
}
