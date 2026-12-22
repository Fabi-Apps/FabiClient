/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.fabiclient.mod.ui.fabi.widget.FabiButton;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.fabiclient.mod.ui.fabi.widget.FabiUi;
import com.fabiclient.mod.ui.fabi.window.FabiWindow;

import java.util.List;

/** A small "Are you sure?" window in the Velo style - used before deleting things. */
public final class FabiConfirmScreen extends FabiWindow {

	private final String message;
	private final String confirmLabel;
	private final Runnable onConfirm;
	private final String cancelLabel;
	private List<String> lines = List.of();

	public FabiConfirmScreen(Screen parent, String title, String message, String confirmLabel, Runnable onConfirm) {
		this(parent, title, message, "Cancel", confirmLabel, onConfirm, 280, 140);
	}

	/** A bigger notice: its own size and a different label on the dismiss button ("Got it"). */
	public FabiConfirmScreen(Screen parent, String title, String message, String cancelLabel, String confirmLabel, Runnable onConfirm, int width, int height) {
		super(Component.literal(title), width, height);
		this.message = message;
		this.cancelLabel = cancelLabel;
		this.confirmLabel = confirmLabel;
		this.onConfirm = onConfirm;
		returnTo(parent);
	}

	@Override
	protected void layoutContent() {
		this.clearWidgets();
		lines = FabiUi.wrap(message, contentWidth());
		int buttonWidth = (contentWidth() - 8) / 2;
		int y = contentBottom() - 20;
		addRenderableWidget(new FabiButton(contentX(), y, buttonWidth, 20, Component.literal(cancelLabel), b -> requestClose()));
		addRenderableWidget(new FabiButton(contentX() + buttonWidth + 8, y, buttonWidth, 20, Component.literal(confirmLabel), b -> {
			onConfirm.run();
			requestClose();
		}).primary());
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int y = contentY();
		for (String line : lines) {
			context.drawString(this.font, line, contentX(), y, FabiStyle.text());
			y += 11;
		}
	}
}
