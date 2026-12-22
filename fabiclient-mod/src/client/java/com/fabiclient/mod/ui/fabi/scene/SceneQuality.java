package com.fabiclient.mod.ui.fabi.scene;

import java.util.Locale;

public enum SceneQuality {
	LOW("Bajo", 30, 0.75f),
	MEDIUM("Medio", 60, 1.0f),
	HIGH("Alto", 60, 1.75f),
	ULTRA("Ultra", 60, 2.0f);

	private final String label;
	final int movingFps;
	final float scale;
	static final float MAX_PIXELS = 8294400.0f;

	SceneQuality(String label, int movingFps, float scale) {
		this.label = label;
		this.movingFps = movingFps;
		this.scale = scale;
	}

	float scaleFor(int windowWidth, int windowHeight) {
		if (windowWidth <= 0 || windowHeight <= 0) {
			return this.scale;
		}
		float fit = (float) Math.sqrt(MAX_PIXELS / ((float) windowWidth * (float) windowHeight));
		return Math.max(Math.min(this.scale, 1.0f), Math.min(this.scale, fit));
	}

	public String label() {
		return this.label;
	}

	public static SceneQuality of(String stored) {
		if (stored != null) {
			String norm = stored.trim().toLowerCase(Locale.ROOT);
			for (SceneQuality each : values()) {
				if (each.name().toLowerCase(Locale.ROOT).equals(norm)) {
					return each;
				}
			}
		}
		return MEDIUM;
	}
}
