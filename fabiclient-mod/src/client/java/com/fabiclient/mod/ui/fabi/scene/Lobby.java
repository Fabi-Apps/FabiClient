package com.fabiclient.mod.ui.fabi.scene;

abstract class Lobby {
	final BlockScene scene;

	Lobby(BlockScene scene) {
		this.scene = scene;
	}

	abstract float[] frame(SceneShot shot, float seconds);

	abstract float[] intro();

	boolean still() {
		return false;
	}

	abstract float[] hub();

	static Lobby create(SceneStyle style) {
		return switch (style) {
			case MOUNTAINS -> new MountainLobby();
			case OCEAN -> new OceanLobby();
			case SAKURA -> new SakuraLobby();
			case NETHER -> new NetherLobby();
			case WINTER -> new WinterLobby();
			case NIGHT_FOREST -> new NightForestLobby();
			case END -> new EndLobby();
			case NEW_YEAR -> new NewYearLobby();
			case HALLOWEEN -> new HalloweenLobby();
			case AUTUMN -> new AutumnLobby();
			case SPRING -> new SpringLobby();
			case WORLD -> {
				Lobby remembered = WorldLobby.of(WorldMemory.latest());
				yield remembered != null ? remembered : new CaveLobby(CaveScene.build());
			}
			default -> new CaveLobby(CaveScene.build());
		};
	}

	static float[] shot(float ex, float ey, float ez, float tx, float ty, float tz, float fov) {
		return new float[] {ex, ey, ez, tx, ty, tz, fov};
	}

	static float[] sway(float[] frame, float seconds, float amount) {
		frame[0] = frame[0] + (float) Math.sin(seconds * 0.21f) * amount;
		frame[1] = frame[1] + (float) Math.sin(seconds * 0.17f) * amount * 0.5f;
		frame[2] = frame[2] + (float) Math.cos(seconds * 0.19f) * amount;
		return frame;
	}

	static float[] orbit(float cx, float cy, float cz, float radius, float height, float angle, float lookDown, float fov) {
		return shot(cx + (float) Math.sin(angle) * radius, cy + height, cz + (float) Math.cos(angle) * radius,
				cx, cy - lookDown, cz, fov);
	}

	static float[] rgb(int color) {
		return new float[] {
			(float) ((color >> 16) & 0xFF) / 255.0f,
			(float) ((color >> 8) & 0xFF) / 255.0f,
			(float) (color & 0xFF) / 255.0f
		};
	}
}
