package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.ui.fabi.FabiModsScreen;
import com.fabiclient.mod.ui.fabi.FabiMultiplayerScreen;
import com.fabiclient.mod.ui.fabi.FabiScreens;
import com.fabiclient.mod.ui.fabi.FabiSettingsScreen;
import com.fabiclient.mod.ui.fabi.SettingsTabScreen;
import com.fabiclient.mod.ui.fabi.ThemeEditorScreen;
import com.fabiclient.mod.ui.fabi.scene.ButtonCascade;
import com.fabiclient.mod.ui.fabi.scene.FabiScenePaint;
import com.fabiclient.mod.ui.fabi.scene.MenuWorld;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import com.fabiclient.mod.ui.fabi.scene.SceneShot;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class MenuBackdrop {
	private static final FabiScenePaint PAINT = new FabiScenePaint();

	private MenuBackdrop() {
	}

	public static boolean draw(GuiGraphics graphics, Screen screen) {
		return screen != null && draw(graphics, screen, shot(screen));
	}

	public static boolean draw(GuiGraphics graphics, Screen screen, SceneShot shot) {
		Minecraft client = Minecraft.getInstance();
		if (client.level != null || screen == null) {
			return false;
		}
		Window window = client.getWindow();
		int screenWidth = window.getScreenWidth();
		int screenHeight = window.getScreenHeight();
		int fbWidth = window.getWidth();
		int fbHeight = window.getHeight();
		float mouseX = screenWidth > 0 ? (float) (client.mouseHandler.xpos() / (double) screenWidth * 2.0 - 1.0) : 0.0f;
		float mouseY = screenHeight > 0 ? (float) (client.mouseHandler.ypos() / (double) screenHeight * 2.0 - 1.0) : 0.0f;
		boolean drawn;
		try {
			drawn = SceneBackdrop.shared().draw(
					MenuWorld.stage(),
					PAINT.bind(graphics),
					screen.width,
					screen.height,
					fbWidth,
					fbHeight,
					shot,
					mouseX,
					mouseY);
		} finally {
			PAINT.unbind();
		}
		if (screen instanceof TitleScreen && !FabiScreens.title()) {
			buttons(screen, drawn);
		}
		return drawn;
	}

	public static boolean drawMessageBackdrop(GuiGraphics graphics, Screen screen) {
		Minecraft client = Minecraft.getInstance();
		if (client == null || screen == null || client.getWindow() == null) {
			return false;
		}
		Window window = client.getWindow();
		int screenWidth = window.getScreenWidth();
		int screenHeight = window.getScreenHeight();
		int fbWidth = window.getWidth();
		int fbHeight = window.getHeight();
		float mouseX = screenWidth > 0 ? (float) (client.mouseHandler.xpos() / (double) screenWidth * 2.0 - 1.0) : 0.0f;
		float mouseY = screenHeight > 0 ? (float) (client.mouseHandler.ypos() / (double) screenHeight * 2.0 - 1.0) : 0.0f;
		try {
			return SceneBackdrop.shared().drawSeasonal(
					MenuWorld.stage(),
					PAINT.bind(graphics),
					screen.width,
					screen.height,
					fbWidth,
					fbHeight,
					SceneShot.TITLE,
					mouseX,
					mouseY);
		} finally {
			PAINT.unbind();
		}
	}

	public static SceneShot shot(Screen screen) {
		if (screen instanceof TitleScreen) {
			return SceneShot.TITLE;
		}
		if (screen instanceof SelectWorldScreen || screen instanceof CreateWorldScreen || screen instanceof FabiModsScreen) {
			return SceneShot.WORLDS;
		}
		if (screen instanceof JoinMultiplayerScreen || screen instanceof FabiMultiplayerScreen) {
			return SceneShot.SERVERS;
		}
		if (screen instanceof OptionsScreen || screen instanceof FabiSettingsScreen
				|| screen instanceof SettingsTabScreen || screen instanceof ThemeEditorScreen) {
			return SceneShot.OPTIONS;
		}
		ComponentContents contents = screen.getTitle().getContents();
		return SceneShot.byTitleKey(contents instanceof TranslatableContents tc ? tc.getKey() : null);
	}

	private static void buttons(Screen screen, boolean drawn) {
		List<AbstractWidget> widgets = new ArrayList<>();
		for (Object child : screen.children()) {
			if (child instanceof AbstractWidget widget && widget.visible) {
				widgets.add(widget);
			}
		}
		SceneBackdrop scene = SceneBackdrop.shared();
		if (!drawn) {
			if (scene.releaseButtons(screen)) {
				for (AbstractWidget widget : widgets) {
					widget.setAlpha(1.0f);
				}
			}
			return;
		}
		if (!scene.cascading(screen, widgets.size())) {
			return;
		}
		int[] xs = new int[widgets.size()];
		int[] ys = new int[widgets.size()];
		for (int i = 0; i < xs.length; ++i) {
			xs[i] = widgets.get(i).getX();
			ys[i] = widgets.get(i).getY();
		}
		int[] ranks = ButtonCascade.ranks(xs, ys);
		for (int i = 0; i < ranks.length; ++i) {
			widgets.get(i).setAlpha(scene.buttonAlpha(ranks[i]));
		}
	}
}
