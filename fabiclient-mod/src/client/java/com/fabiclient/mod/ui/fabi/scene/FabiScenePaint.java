package com.fabiclient.mod.ui.fabi.scene;

import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import net.minecraft.client.gui.GuiGraphics;

public final class FabiScenePaint implements FabiSceneCanvas {
	private GuiGraphics graphics;

	public FabiScenePaint bind(GuiGraphics graphics) {
		this.graphics = graphics;
		return this;
	}

	public void unbind() {
		this.graphics = null;
	}

	@Override
	public void fill(int x0, int y0, int x1, int y1, int argb) {
		if (this.graphics == null || x1 <= x0 || y1 <= y0 || (argb >>> 24) == 0) {
			return;
		}
		this.graphics.fill(x0, y0, x1, y1, argb);
	}

	@Override
	public void circle(float cx, float cy, float radius, int argb) {
		if (this.graphics == null || radius <= 0.0f || (argb >>> 24) == 0) {
			return;
		}
		FabiDraw.fillCircle(this.graphics, cx, cy, radius, argb);
	}
}
