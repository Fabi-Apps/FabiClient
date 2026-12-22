package com.fabiclient.mod.ui.fabi.scene;

final class CaveLobby extends Lobby {
	static final float TURN_SECONDS = 80.0f;
	static final float EYE = 4.2f;
	static final float LOOK_DOWN = 0.32f;
	private static final float SWAY = 0.3f;
	private static final float TWO_PI = (float) Math.PI * 2;
	private float angle = 0.6f;
	private float lastSeconds = Float.NaN;

	CaveLobby(BlockScene scene) {
		super(scene);
	}

	@Override
	boolean still() {
		return SceneBackdrop.turning();
	}

	@Override
	float[] frame(SceneShot shot, float seconds) {
		if (this.still()) {
			return this.turn(seconds);
		}
		return switch (shot) {
			case WORLDS -> sway(shot(20.5f, 11.2f, 25.5f, (float) CaveScene.CAMP[0] + 0.5f, 8.6f, (float) CaveScene.CAMP[1] + 0.5f, 56.0f), seconds, SWAY);
			case SERVERS -> sway(shot(40.5f, 10.4f, 31.5f, 62.0f, 9.9f, 31.5f, 54.0f), seconds, 0.18f);
			case OPTIONS -> sway(shot(
					CaveScene.GEODE[0] + CaveScene.MOUTH[0] * CaveScene.GEODE_VIEW,
					12.4f,
					CaveScene.GEODE[2] + CaveScene.MOUTH[1] * CaveScene.GEODE_VIEW,
					CaveScene.GEODE[0], CaveScene.GEODE[1] + 0.2f, CaveScene.GEODE[2], 60.0f), seconds, SWAY);
			default -> orbit(CaveScene.LAVA[0] + 0.5f, 10.0f, CaveScene.LAVA[1] + 0.5f,
					CaveScene.ORBIT_RADIUS, 4.0f + (float) Math.sin(seconds * 0.15f) * 0.4f,
					0.6f + seconds * 0.035f, 2.2f, 66.0f);
		};
	}

	private synchronized float[] turn(float seconds) {
		float step;
		if (!Float.isNaN(this.lastSeconds) && SceneBackdrop.motion()
				&& (step = seconds - this.lastSeconds) > 0.0f && step < 5.0f) {
			this.angle = (this.angle + step * TWO_PI / TURN_SECONDS) % TWO_PI;
		}
		this.lastSeconds = seconds;
		float x = CaveScene.LAVA[0] + 0.5f;
		float z = CaveScene.LAVA[1] + 0.5f;
		float y = 12.2f;
		float cosDown = (float) Math.cos(LOOK_DOWN);
		return shot(x, y, z,
				x + (float) Math.sin(this.angle) * cosDown * 10.0f,
				y - (float) Math.sin(LOOK_DOWN) * 10.0f,
				z + (float) Math.cos(this.angle) * cosDown * 10.0f, 70.0f);
	}

	@Override
	float[] intro() {
		if (this.still()) {
			return this.turn(Float.NaN);
		}
		return shot(CaveScene.LAVA[0] + 0.5f, 15.0f, 33.0f,
				CaveScene.LAVA[0] + 0.5f, 9.0f, CaveScene.LAVA[1] + 0.5f, 72.0f);
	}

	@Override
	float[] hub() {
		if (this.still()) {
			return new float[] {CaveScene.LAVA[0] + 0.5f, 12.2f, CaveScene.LAVA[1] + 0.5f};
		}
		return new float[] {CaveScene.LAVA[0] + 0.5f, 13.5f, CaveScene.LAVA[1] + 2.5f};
	}
}
