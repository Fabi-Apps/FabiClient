package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public final class FabiMenuStyleDraw {
	private static boolean failed;
	private static AbstractWidget rowName;

	private FabiMenuStyleDraw() {
	}

	private static boolean isFabiOwnScreen(Screen screen) {
		return screen != null && screen.getClass().getName().startsWith("com.fabiclient.mod.");
	}

	public static boolean vanillaMenu() {
		if (failed || !FabiMenuStyle.enabled()) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		Screen screen = client.screen;
		if (screen == null || client.level != null) {
			return false;
		}
		if (screen instanceof TitleScreen || screen instanceof PauseScreen
				|| screen instanceof ConnectScreen || screen instanceof LevelLoadingScreen || screen instanceof ProgressScreen) {
			return false;
		}
		if (isFabiOwnScreen(screen)) {
			return false;
		}
		return SceneBackdrop.sceneEnabled();
	}

	private static void fail(Throwable broken) {
		failed = true;
		FabiClientMod.LOGGER.warn("Estilo de menús FabiClient desactivado: {}", String.valueOf(broken));
	}

	public static void worldRow(AbstractWidget name) {
		rowName = name;
	}

	public static boolean caption(AbstractWidget widget, GuiGraphics graphics) {
		if (!vanillaMenu()) {
			return false;
		}
		try {
			Minecraft client = Minecraft.getInstance();
			boolean row = rowName != null;
			if (!row && !onScreen(client.screen, widget)) {
				return false;
			}
			if (!(widget instanceof StringWidget)) {
				return false;
			}
			String text = widget.getMessage().getString().replace('\u202f', ' ').replace('\u00a0', ' ');
			boolean title = row ? widget == rowName : text.equals(client.screen.getTitle().getString());
			if (row) {
				float lineW = Math.min((float) widget.getWidth() + 8.0f, (float) MenuKit.width(client.font, MenuKit.uiBold(text)));
				FabiMenuStyle.caption(
						graphics,
						client.font,
						text,
						(float) widget.getX() + lineW / 2.0f,
						(float) widget.getY() + (float) widget.getHeight() / 2.0f,
						(float) widget.getWidth() + 8.0f,
						title,
						0xFF9F9D9A);
				return true;
			}
			float room = (float) Math.max(widget.getWidth(), client.font.width(text)) + 8.0f;
			float width = title ? 0.0f : Math.min(room, (float) MenuKit.width(client.font, MenuKit.ui(text)));
			float centre = title
					? (float) widget.getX() + (float) widget.getWidth() / 2.0f
					: (float) widget.getX() + width / 2.0f;
			FabiMenuStyle.caption(
					graphics,
					client.font,
					text,
					centre,
					(float) widget.getY() + (float) widget.getHeight() / 2.0f,
					room,
					title,
					0xFFC6C6C8);
			return true;
		} catch (LinkageError | RuntimeException broken) {
			fail(broken);
			return false;
		}
	}

	public static boolean title(GuiGraphics graphics, Font font, Component text, int x, int y) {
		if (text == null || !vanillaMenu()) {
			return false;
		}
		try {
			Screen screen = Minecraft.getInstance().screen;
			if (screen == null) {
				return false;
			}
			String words = text.getString();
			if (!words.equals(screen.getTitle().getString())) {
				return false;
			}
			FabiMenuStyle.caption(
					graphics,
					font,
					words,
					(float) x,
					(float) y + 9.0f / 2.0f,
					(float) screen.width - 16.0f,
					true,
					0xFFFFFFFF);
			return true;
		} catch (LinkageError | RuntimeException broken) {
			fail(broken);
			return false;
		}
	}

	public static boolean slider(AbstractWidget widget, GuiGraphics graphics, double value) {
		if (!vanillaMenu()) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		Screen screen = client.screen;
		if (screen == null || !onScreen(screen, widget)) {
			return false;
		}
		try {
			int x = widget.getX();
			int y = widget.getY();
			int w = widget.getWidth();
			int h = widget.getHeight();
			boolean hot = widget.isHovered() && widget.active;
			FabiMenuStyle.plate(graphics, x, y, w, h, hot, widget.active, 1.0f);
			int handle = 6;
			int hx = x + 3 + (int) Math.round(Math.max(0.0, Math.min(1.0, value)) * (double) Math.max(0, w - 6 - handle));
			FabiMenuStyle.sliderHandle(graphics, hx, y, handle, h, hot);
			FabiMenuStyle.label(graphics, client.font, widget.getMessage().getString(), null, x, y, w, h, 1.0f, widget.active ? 0xFFFFFFFF : 0xFF8A8A8D);
			return true;
		} catch (LinkageError | RuntimeException broken) {
			fail(broken);
			return false;
		}
	}

	public static boolean plate(AbstractWidget widget, GuiGraphics graphics) {
		if (!vanillaMenu()) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		Screen screen = client.screen;
		if (screen == null) {
			return false;
		}
		if (!(widget instanceof TabButton) && !onScreen(screen, widget)) {
			return false;
		}
		if (widget instanceof Checkbox || widget instanceof SpriteIconButton || widget instanceof ImageButton
				|| widget instanceof LockIconButton || widget instanceof EditBox) {
			return false;
		}
		try {
			boolean tab = widget instanceof TabButton;
			boolean chosen = tab && ((TabButton) widget).isSelected();
			boolean hot = widget.isHovered();
			float alpha = 1.0f;
			int x = widget.getX();
			int y = widget.getY();
			int w = widget.getWidth();
			int h = widget.getHeight();
			if (tab) {
				++x;
				w -= 2;
				y += (h - 18) / 2;
				h = 18;
				FabiMenuStyle.tab(graphics, x, y, w, h, chosen, hot && widget.active, alpha);
			} else {
				FabiMenuStyle.plate(graphics, x, y, w, h, hot && widget.active, widget.active, alpha);
			}
			String label = widget.getMessage().getString();
			int ink = chosen ? MenuKit.onAccent() : (widget.active ? 0xFFFFFFFF : 0xFF8A8A8D);
			if (tab) {
				FabiMenuStyle.label(graphics, client.font, label, null, x, y + (h - 20) / 2, w, 20, alpha, ink);
			} else {
				FabiMenuStyle.label(graphics, client.font, label, FabiButtonIcons.of(widget), x, y, w, h, alpha, ink);
			}
			return true;
		} catch (LinkageError | RuntimeException broken) {
			fail(broken);
			return false;
		}
	}

	static boolean onScreen(Screen screen, AbstractWidget widget) {
		return screen != null && within(screen.children(), widget, 0);
	}

	private static boolean within(List<? extends GuiEventListener> list, AbstractWidget widget, int depth) {
		for (GuiEventListener child : list) {
			if (child == widget) {
				return true;
			}
			if (depth < 4 && child instanceof ContainerEventHandler handler && within(handler.children(), widget, depth + 1)) {
				return true;
			}
		}
		return false;
	}
}
