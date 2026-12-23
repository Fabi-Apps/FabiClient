package com.fabiclient.mod.ui.fabi.scene;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class SceneBackdrop {
	static final long REAPPEAR_NANOS = 400000000L;
	static final long FADE_NANOS = 450000000L;
	static final int LOADING = -15396822;
	static final int DEFAULT_IDLE_FPS = 15;
	private static final long FRAME_SLACK_NANOS = 2000000L;
	private static final SceneBackdrop SHARED = new SceneBackdrop(System.nanoTime());
	private final long origin;
	private final SceneCamera camera;
	private final ButtonCascade cascade = new ButtonCascade();
	private final Map<SceneStyle, Lobby> lobbies = new EnumMap<>(SceneStyle.class);
	private final Set<SceneStyle> laying = EnumSet.noneOf(SceneStyle.class);
	private final Set<SceneStyle> broken = EnumSet.noneOf(SceneStyle.class);
	private volatile SceneQuality quality = SceneQuality.MEDIUM;
	private volatile int idleFps = DEFAULT_IDLE_FPS;
	private volatile boolean parallax = true;
	private volatile SceneStyle style = SceneStyle.CAVE;
	private boolean stageFailed;
	private SceneStyle shownStyle;
	private long renderedAt;
	private long lastDrawAt;
	private long shownAt = -1L;
	private int worldRevision = -1;
	private volatile long askedAt;
	private volatile float onScreen;
	private static volatile boolean motion = true;
	private static volatile SceneStyle choice;
	private static volatile boolean turning;
	private static volatile SceneShot menuShot;

	SceneBackdrop(long origin) {
		this.origin = origin;
		this.camera = new SceneCamera(origin);
	}

	public static void choice(SceneStyle style) {
		choice = style;
	}

	public static SceneStyle choice() {
		return choice;
	}

	public static void motion(boolean on) {
		motion = on;
	}

	public static boolean motion() {
		return motion;
	}

	public static void menuShot(SceneShot shot) {
		menuShot = shot;
	}

	public static SceneShot menuShot() {
		return menuShot;
	}

	public static void turning(boolean on) {
		turning = on;
	}

	public static boolean turning() {
		return turning;
	}

	public static SceneBackdrop shared() {
		return SHARED;
	}

	public static boolean sceneEnabled() {
		if (!FabiClientMod.menuStyleEnabled() || FabiClientMod.modules() == null) {
			return false;
		}
		FabiModule menu = FabiClientMod.modules().get("menu_style");
		return menu != null && menu.boolOpt("scene_enabled", true);
	}

	public boolean draw(FabiSceneCanvas canvas, int guiWidth, int guiHeight, int windowWidth, int windowHeight,
			SceneShot shot, float mouseX, float mouseY) {
		return this.draw(null, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY);
	}

	public float bare() {
		long asked = this.askedAt;
		if (asked == 0L || System.nanoTime() - asked > REAPPEAR_NANOS) {
			return 0.0f;
		}
		return 1.0f - this.onScreen;
	}

	public boolean draw(BlockStage stage, FabiSceneCanvas canvas, int guiWidth, int guiHeight,
			int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
		this.onScreen = 0.0f;
		this.askedAt = System.nanoTime();
		return this.drawScene(stage, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY);
	}

	public boolean drawSeasonal(BlockStage stage, FabiSceneCanvas canvas, int guiWidth, int guiHeight,
			int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
		this.onScreen = 0.0f;
		this.askedAt = System.nanoTime();
		if (canvas == null || guiWidth <= 0 || guiHeight <= 0) {
			return false;
		}
		this.settings();
		SceneStyle wanted = transitionStyle();
		return this.drawSceneWithStyle(stage, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY, wanted);
	}

	private boolean drawScene(BlockStage stage, FabiSceneCanvas canvas, int guiWidth, int guiHeight,
			int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
		if (canvas == null || guiWidth <= 0 || guiHeight <= 0 || !sceneEnabled()) {
			return false;
		}
		this.settings();
		return this.drawSceneWithStyle(stage, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY, this.style);
	}

	private boolean drawSceneWithStyle(BlockStage stage, FabiSceneCanvas canvas, int guiWidth, int guiHeight,
			int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY, SceneStyle wanted) {
		if (!wanted.flat() && (stage == null || this.stageFailed)) {
			return false;
		}
		long now = System.nanoTime();
		if (now - this.lastDrawAt > REAPPEAR_NANOS) {
			this.shownAt = -1L;
		}
		this.lastDrawAt = now;
		if (wanted == SceneStyle.WORLD) {
			this.forgetOldWorld();
		}
		if (wanted != this.shownStyle) {
			this.shownStyle = wanted;
			this.shownAt = -1L;
		}
		if (wanted.flat()) {
			if (this.shownAt < 0L) {
				this.shownAt = now;
			}
			float shown = Math.min(1.0f, (float) (now - this.shownAt) / (float) FADE_NANOS);
			FlatScene.draw(wanted, canvas, guiWidth, guiHeight, (float) (now - this.origin) / 1.0E9f,
					this.parallax ? mouseX : 0.0f, this.parallax ? mouseY : 0.0f,
					mouseX, mouseY, shown, this.quality);
			this.onScreen = shown;
			return true;
		}
		Lobby lobby = this.lobby(wanted);
		if (lobby == null) {
			if (this.isBroken(wanted)) {
				return false;
			}
			canvas.fill(0, 0, guiWidth, guiHeight, LOADING);
			return true;
		}
		int state;
		try {
			state = stage.prepare(lobby.scene);
		} catch (RuntimeException failure) {
			state = BlockStage.FAILED;
			warn("No se pudo preparar la escena 3D del menú, se usa el fondo estándar: " + failure);
		}
		if (state == BlockStage.FAILED) {
			this.stageFailed = true;
			return false;
		}
		if (state == BlockStage.BUILDING) {
			canvas.fill(0, 0, guiWidth, guiHeight, LOADING);
			return true;
		}
		this.camera.use(lobby, now);
		if (shot == null) {
			shot = menuShot;
		}
		this.camera.aim(shot == null && this.camera.shot() == null ? SceneShot.TITLE : shot, now);
		this.camera.mouse(-mouseX, mouseY, this.parallax && !turning);
		boolean spinning = lobby.still() && motion;
		int fps = spinning || this.camera.moving(now) ? this.quality.movingFps : this.idleFps;
		boolean fresh = this.renderedAt == 0L || this.shownAt < 0L
				|| now - this.renderedAt >= 1000000000L / (long) Math.max(1, fps) - FRAME_SLACK_NANOS;
		float fade = this.shownAt < 0L ? 0.0f : Math.min(1.0f, (float) (now - this.shownAt) / (float) FADE_NANOS);
		BlockStage.BlockView view = new BlockStage.BlockView(
				this.camera.pose(now),
				(float) (now - this.origin) / 1.0E9f,
				this.quality.scaleFor(windowWidth, windowHeight),
				fade, fresh, windowWidth, windowHeight);
		boolean drawn;
		try {
			drawn = stage.render(lobby.scene, view);
		} catch (RuntimeException failure) {
			drawn = false;
			warn("La escena 3D del menú se detuvo, se restaura el fondo estándar: " + failure);
		}
		if (!drawn) {
			this.stageFailed = true;
			return false;
		}
		if (fresh) {
			this.renderedAt = now;
		}
		if (this.shownAt < 0L) {
			this.shownAt = now;
		}
		this.onScreen = fade;
		return true;
	}

	public boolean cascading(Object screen, int buttons) {
		long now = System.nanoTime();
		this.cascade.enter(screen, now);
		if (this.shownAt >= 0L) {
			this.cascade.ready(now);
		}
		return this.cascade.running(buttons, now);
	}

	public boolean releaseButtons(Object screen) {
		return this.cascade.abandon(screen);
	}

	public float buttonAlpha(int rank) {
		return this.cascade.alpha(rank, System.nanoTime());
	}

	private synchronized void forgetOldWorld() {
		int now = WorldMemory.revision();
		if (now != this.worldRevision && !this.laying.contains(SceneStyle.WORLD)) {
			this.worldRevision = now;
			this.lobbies.remove(SceneStyle.WORLD);
			this.broken.remove(SceneStyle.WORLD);
		}
	}

	private synchronized boolean isBroken(SceneStyle wanted) {
		return this.broken.contains(wanted);
	}

	private synchronized Lobby lobby(SceneStyle wanted) {
		Lobby found = this.lobbies.get(wanted);
		if (found != null || this.broken.contains(wanted) || this.laying.contains(wanted)) {
			return found;
		}
		this.laying.add(wanted);
		Thread thread = new Thread(() -> this.lay(wanted), "FabiClient menu scene layout");
		thread.setDaemon(true);
		thread.setPriority(Math.max(Thread.MIN_PRIORITY, 3));
		thread.start();
		return null;
	}

	private void lay(SceneStyle wanted) {
		try {
			Lobby laid = Lobby.create(wanted);
			synchronized (this) {
				this.lobbies.put(wanted, laid);
				this.laying.remove(wanted);
			}
		} catch (RuntimeException failure) {
			synchronized (this) {
				this.broken.add(wanted);
				this.laying.remove(wanted);
			}
			warn("Fallo al generar la escena 3D " + wanted + ": " + failure);
		}
	}

	private static void warn(String message) {
		FabiClientMod.LOGGER.warn(message);
	}

	public static SceneStyle effectiveStyle() {
		if (choice != null) {
			return choice;
		}
		if (FabiClientMod.modules() == null) {
			return SceneStyle.CAVE;
		}
		FabiModule state = FabiClientMod.modules().get("menu_style");
		if (state == null) {
			return SceneStyle.CAVE;
		}
		if (state.boolOpt("scene_auto_season", false)) {
			return SceneStyle.seasonal();
		}
		return SceneStyle.of(state.strOpt("scene_style", "cave"));
	}

	private static SceneStyle transitionStyle() {
		FabiModule state = FabiClientMod.modules() != null ? FabiClientMod.modules().get("menu_style") : null;
		boolean autoSeason = state != null && state.boolOpt("scene_auto_season", false);
		if (autoSeason) {
			return SceneStyle.seasonal();
		}
		if (choice != null && choice != SceneStyle.CAVE) {
			return choice;
		}
		if (state != null) {
			SceneStyle stored = SceneStyle.of(state.strOpt("scene_style", "cave"));
			if (stored != SceneStyle.CAVE) {
				return stored;
			}
		}
		return SceneStyle.seasonal();
	}

	private void settings() {
		if (FabiClientMod.modules() == null) {
			return;
		}
		FabiModule state = FabiClientMod.modules().get("menu_style");
		if (state == null) {
			return;
		}
		boolean lowPc = FabiClientMod.config() != null && FabiClientMod.config().lowPcMode();
		this.quality = lowPc ? SceneQuality.LOW : SceneQuality.of(state.strOpt("scene_quality", "medium"));
		SceneStyle picked = choice;
		boolean autoSeason = state.boolOpt("scene_auto_season", false);
		this.style = picked != null ? picked : (autoSeason ? SceneStyle.seasonal() : SceneStyle.of(state.strOpt("scene_style", "cave")));
		int fps = state.intOpt("scene_idle_fps", DEFAULT_IDLE_FPS);
		this.idleFps = fps <= 0 ? DEFAULT_IDLE_FPS : Math.max(5, Math.min(60, fps));
		this.parallax = state.boolOpt("scene_parallax", true);
	}
}
