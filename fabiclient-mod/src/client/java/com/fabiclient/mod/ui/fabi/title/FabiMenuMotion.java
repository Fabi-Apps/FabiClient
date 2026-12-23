package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class FabiMenuMotion {
	private static final long DURATION_NS = 180_000_000L;
	private static WeakReference<Screen> tracked = new WeakReference<>(null);
	private static long openedAtNs;

	private FabiMenuMotion() {
	}

	public static boolean begin(GuiGraphics graphics, Screen screen) {
		long durationNs = durationFor(screen);
		if (durationNs <= 0L) {
			return false;
		}
		long now = System.nanoTime();
		if (tracked.get() != screen) {
			tracked = new WeakReference<>(screen);
			openedAtNs = now;
		}
		long elapsed = now - openedAtNs;
		if (elapsed >= durationNs || elapsed < 0L) {
			return false;
		}
		float t = (float) elapsed / (float) durationNs;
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

	private static long durationFor(Screen screen) {
		if (screen == null || screen.getClass().getName().startsWith("com.fabiclient.mod.")) {
			return 0L;
		}
		if (screen instanceof TitleScreen
				|| screen instanceof PauseScreen
				|| screen instanceof ConnectScreen
				|| screen instanceof LevelLoadingScreen
				|| screen instanceof ProgressScreen
				|| screen instanceof GenericMessageScreen
				|| screen instanceof ChatScreen) {
			return 0L;
		}
		// Inventarios y contenedores solo se animan si el módulo container_animations está activado.
		if (screen instanceof AbstractContainerScreen<?>) {
			if (FabiClientMod.modules() == null) {
				return 0L;
			}
			FabiModule mod = FabiClientMod.modules().get("container_animations");
			if (mod == null || !mod.isEnabled()) {
				return 0L;
			}
			double speed = Math.max(0.5, Math.min(2.5, mod.numOpt("speed", 1.0)));
			return Math.round(DURATION_NS / speed);
		}
		// Otros menús estándar solo se animan fuera de partida cuando "Animaciones de menús" está activo.
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.level != null) {
			return 0L;
		}
		boolean enabled = FabiClientMod.menuStyleEnabled()
				&& SceneBackdrop.motion()
				&& (FabiClientMod.config() == null || FabiClientMod.config().menuAnimations());
		return enabled ? DURATION_NS : 0L;
	}
}
