package com.fabiclient.mod.ui.fabi.scene;

final class FlatScene {
	static final int BANDS = 48;
	static final int COLUMN = 3;
	static final int MOTES = 90;
	static final int FLAKES = 220;
	static final float PARALLAX = 14.0f;
	static final int[] WAVES_SKY = new int[] {0xFF0B111A, 0xFF070C12, 0xFF030508};
	static final int[] SNOW_SKY = new int[] {0xFF0A1018, 0xFF141E2A, 0xFF2A3D52};
	static final int[] DUST_SKY = new int[] {0xFF0C0E12, 0xFF14171D, 0xFF2B2F3C};
	static final int DUST_COUNT = 80;
	static final float DUST_FADE_FROM = 0.8f;

	private FlatScene() {
	}

	static void draw(SceneStyle style, FabiSceneCanvas canvas, int width, int height, float seconds,
			float mouseX, float mouseY, float pointerX, float pointerY, float fade, SceneQuality quality) {
		float share = quality == SceneQuality.LOW ? 0.5f
				: (quality == SceneQuality.HIGH ? 1.4f : (quality == SceneQuality.ULTRA ? 1.75f : 1.0f));
		float shiftX = mouseX * PARALLAX;
		float shiftY = mouseY * PARALLAX * 0.5f;
		switch (style) {
			case DUST -> {
				sky(canvas, width, height, DUST_SKY);
				dust(canvas, width, height, seconds, Math.round(DUST_COUNT * share), shiftX, shiftY, fade);
				return;
			}
			case SNOWFALL -> {
				sky(canvas, width, height, SNOW_SKY);
				hills(canvas, width, height, seconds, shiftX, fade);
				snow(canvas, width, height, seconds, Math.round(FLAKES * share), shiftX, fade);
				return;
			}
			default -> {
				sky(canvas, width, height, WAVES_SKY);
				waves(canvas, width, height, seconds, shiftX, shiftY, fade);
				motes(canvas, width, height, seconds, Math.round(MOTES * share), shiftX, shiftY, 0xFFCFE6FF, fade);
			}
		}
	}

	static void sky(FabiSceneCanvas canvas, int width, int height, int[] stops) {
		for (int band = 0; band < BANDS; ++band) {
			int top = band * height / BANDS;
			int bottom = (band + 1) * height / BANDS;
			float t = ((float) band + 0.5f) / (float) BANDS;
			int color = t < 0.5f ? mix(stops[0], stops[1], t * 2.0f) : mix(stops[1], stops[2], (t - 0.5f) * 2.0f);
			canvas.fill(0, top, width, bottom, color);
		}
	}

	static void waves(FabiSceneCanvas canvas, int width, int height, float seconds, float shiftX, float shiftY, float fade) {
		float[][] layers = new float[][] {
			{0.58f, 0.075f, 0.0105f, 0.31f, 0.9f},
			{0.63f, 0.06f, 0.0082f, -0.23f, 1.4f},
			{0.68f, 0.05f, 0.0131f, 0.17f, 0.6f}
		};
		int[] colors = new int[] {0x3A5AA8FF, 0x2E7FD2FF, 0x26B6D8FF};
		for (int index = 0; index < layers.length; ++index) {
			float[] layer = layers[index];
			float base = (float) height * layer[0] + shiftY * layer[4];
			float amplitude = (float) height * layer[1];
			int color = colors[index];
			for (int x = 0; x < width; x += COLUMN) {
				float wx = (float) x + shiftX * layer[4];
				float phase = seconds * layer[3];
				float y = base + amplitude * (float) Math.sin(wx * layer[2] + phase * 2.4f)
						+ amplitude * 0.45f * (float) Math.sin(wx * layer[2] * 2.3f - phase * 3.1f);
				float thickness = (float) height * 0.012f * (1.6f + (float) Math.sin(wx * layer[2] * 0.7f + phase * 1.7f));
				glowColumn(canvas, x, y, thickness, color, fade);
			}
		}
	}

	static void glowColumn(FabiSceneCanvas canvas, int x, float centre, float thickness, int color, float fade) {
		int alpha = (color >>> 24) & 0xFF;
		int rgb = color & 0xFFFFFF;
		for (int ring = 3; ring >= 1; --ring) {
			float half = thickness * (float) ring;
			int a = Math.round((float) alpha / (float) (ring * ring));
			canvas.fill(x, Math.round(centre - half), x + COLUMN, Math.round(centre + half), fadeColor((a << 24) | rgb, fade));
		}
		canvas.fill(x, Math.round(centre - 0.5f), x + COLUMN, Math.round(centre + 0.5f),
				fadeColor((Math.min(255, alpha * 3) << 24) | 0xFFFFFF, fade));
	}

	static void motes(FabiSceneCanvas canvas, int width, int height, float seconds, int count,
			float shiftX, float shiftY, int tint, float fade) {
		for (int i = 0; i < count; ++i) {
			float depth = 0.3f + hash01(i, 1) * 0.7f;
			float speed = 4.0f + depth * 10.0f;
			float x = wrap(hash01(i, 2) * (float) width + (float) Math.sin(seconds * 0.3f + (float) i) * 6.0f + shiftX * depth, width);
			float y = wrap(hash01(i, 3) * (float) height - seconds * speed + shiftY * depth, height);
			float twinkle = 0.55f + 0.45f * (float) Math.sin(seconds * (1.2f + hash01(i, 4) * 2.0f) + (float) i * 1.7f);
			float radius = 0.5f + depth * 1.6f;
			int alpha = Math.round(255.0f * twinkle * (0.25f + depth * 0.6f));
			canvas.circle(x, y, radius * 2.4f, fadeColor(((alpha / 6) << 24) | (tint & 0xFFFFFF), fade));
			canvas.circle(x, y, radius, fadeColor((alpha << 24) | (tint & 0xFFFFFF), fade));
		}
	}

	static void hills(FabiSceneCanvas canvas, int width, int height, float seconds, float shiftX, float fade) {
		float[][] layers = new float[][] {
			{0.7f, 0.06f, 0.006f, 0.4f},
			{0.78f, 0.05f, 0.011f, 0.8f},
			{0.86f, 0.04f, 0.017f, 1.3f}
		};
		int[] colors = new int[] {0xFF1C2E42, 0xFF2B4158, 0xFFDCE7F5};
		for (int index = 0; index < layers.length; ++index) {
			float[] layer = layers[index];
			int color = fadeColor(colors[index], fade);
			for (int x = 0; x < width; x += COLUMN) {
				float wx = (float) x + shiftX * layer[3];
				float top = (float) height * layer[0]
						+ (float) height * layer[1] * (float) (Math.sin(wx * layer[2]) + 0.5 * Math.sin(wx * layer[2] * 2.7f + 1.3f));
				canvas.fill(x, Math.round(top), x + COLUMN, height, color);
			}
		}
	}

	static void snow(FabiSceneCanvas canvas, int width, int height, float seconds, int count, float shiftX, float fade) {
		for (int i = 0; i < count; ++i) {
			float depth = 0.25f + hash01(i, 11) * 0.75f;
			float fall = 8.0f + depth * 26.0f;
			float sway = (float) Math.sin(seconds * (0.6f + hash01(i, 12)) + (float) i) * (3.0f + depth * 6.0f);
			float x = wrap(hash01(i, 13) * (float) width + sway + shiftX * depth + seconds * 4.0f * depth, width);
			float y = wrap(hash01(i, 14) * (float) height + seconds * fall, height);
			float radius = 0.4f + depth * 1.3f;
			int alpha = Math.round(255.0f * (0.35f + depth * 0.6f));
			canvas.circle(x, y, radius, fadeColor((alpha << 24) | 0xF4FAFF, fade));
		}
	}

	static void dust(FabiSceneCanvas canvas, int width, int height, float seconds, int count,
			float shiftX, float shiftY, float fade) {
		for (int i = 0; i < count; ++i) {
			float life = 10.0f + hash01(i, 41) * 10.0f;
			float clock = seconds + hash01(i, 42) * life;
			int lap = (int) Math.floor(clock / life);
			float age = clock - (float) lap * life;
			int seed = i * 977 + lap;
			float vx = (hash01(seed, 43) - 0.5f) * 12.0f;
			float vy = (hash01(seed, 44) - 0.65f) * 12.0f;
			float size = 1.0f + hash01(seed, 45) * 1.6f;
			float alpha = 0.4f + hash01(seed, 46) * 0.45f;
			float fadeIn = Math.min(1.0f, age / 1.5f);
			float tail = life * (1.0f - DUST_FADE_FROM);
			float fadeOut = age > life * DUST_FADE_FROM ? 1.0f - (age - life * DUST_FADE_FROM) / tail : 1.0f;
			float x = hash01(seed, 47) * (float) width + vx * age + shiftX * 0.4f;
			float y = hash01(seed, 48) * (float) height + vy * age + shiftY * 0.4f;
			int a = Math.round(255.0f * alpha * fadeIn * Math.max(0.0f, fadeOut));
			int tone = hash01(seed, 49) < 0.5f ? 0xFFE682 : 0xFFF6AA;
			float halo = size * 3.0f;
			canvas.circle(x + size * 0.5f, y + size * 0.5f, halo * 0.5f, fadeColor((Math.round((float) a * 0.18f) << 24) | tone, fade));
			canvas.circle(x + size * 0.5f, y + size * 0.5f, size * 0.5f, fadeColor((a << 24) | tone, fade));
		}
	}

	private static int fadeColor(int argb, float fade) {
		int a = Math.round(((argb >>> 24) & 0xFF) * Math.max(0.0f, Math.min(1.0f, fade)));
		return (a << 24) | (argb & 0xFFFFFF);
	}

	static float wrap(float value, float span) {
		if (span <= 0.0f) {
			return 0.0f;
		}
		float out = value % span;
		return out < 0.0f ? out + span : out;
	}

	static float hash01(int index, int salt) {
		int h = index * 668265261 + salt * 374761393;
		h ^= h >>> 15;
		h *= -2048144789;
		h ^= h >>> 13;
		return (float) (h & 0xFFFFFF) / 1.6777216E7f;
	}

	static int mix(int from, int to, float t) {
		int r = Math.round((float) ((from >> 16) & 0xFF) * (1.0f - t) + (float) ((to >> 16) & 0xFF) * t);
		int g = Math.round((float) ((from >> 8) & 0xFF) * (1.0f - t) + (float) ((to >> 8) & 0xFF) * t);
		int b = Math.round((float) (from & 0xFF) * (1.0f - t) + (float) (to & 0xFF) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}
}
