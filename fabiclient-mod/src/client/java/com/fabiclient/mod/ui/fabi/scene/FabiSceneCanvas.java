package com.fabiclient.mod.ui.fabi.scene;

public interface FabiSceneCanvas {
	void fill(int x0, int y0, int x1, int y1, int argb);

	void circle(float cx, float cy, float radius, int argb);
}
