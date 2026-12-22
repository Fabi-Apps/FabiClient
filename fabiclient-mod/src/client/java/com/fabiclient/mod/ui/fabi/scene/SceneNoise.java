package com.fabiclient.mod.ui.fabi.scene;

final class SceneNoise {
	private SceneNoise() {
	}

	static int hash(int a, int b, int c) {
		int h = a * 668265261 ^ b * 374761393 ^ c * 1640531527;
		h ^= h >>> 15;
		h *= 739982445;
		h ^= h >>> 12;
		h *= 695872825;
		h ^= h >>> 15;
		return h;
	}

	static float unit(int a, int b, int c) {
		return (float) (hash(a, b, c) & 0xFFFF) / 65535.0f;
	}

	static float noise(float x, float y, float z) {
		int x0 = (int) Math.floor(x);
		int y0 = (int) Math.floor(y);
		int z0 = (int) Math.floor(z);
		float fx = smooth(x - (float) x0);
		float fy = smooth(y - (float) y0);
		float fz = smooth(z - (float) z0);
		float result = 0.0f;
		for (int k = 0; k < 8; ++k) {
			int ox = k & 1;
			int oy = (k >> 1) & 1;
			int oz = (k >> 2) & 1;
			float weight = (ox == 1 ? fx : 1.0f - fx) * (oy == 1 ? fy : 1.0f - fy) * (oz == 1 ? fz : 1.0f - fz);
			result += weight * unit(x0 + ox, (y0 + oy) * 7919, z0 + oz);
		}
		return result;
	}

	static float fbm(float x, float y, float z) {
		return 0.55f * noise(x, y, z)
				+ 0.28f * noise(x * 2.1f, y * 2.1f, z * 2.1f)
				+ 0.17f * noise(x * 4.3f, y * 4.3f, z * 4.3f);
	}

	private static float smooth(float t) {
		return t * t * (3.0f - 2.0f * t);
	}
}
