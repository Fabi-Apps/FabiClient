package com.fabiclient.mod.ui.fabi.scene;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class WorldMemory {
	public static final String GLUE_CLASS = "com.fabiclient.mod.ui.fabi.scene.WorldCapture";
	public static final String MENU_SERVERS = "world_servers";
	public static final String FOLDER = "world-memory";
	static final String SUFFIX = ".fws";
	static final String PARTIAL = ".part";
	static final int KEEP = 3;
	static final long MAX_FILE_BYTES = 0x200000L;
	static final long GRAB_BUDGET_NANOS = 150000000L;
	static final int MIN_SOLID = 200;
	private static final Object FILES = new Object();
	private static final AtomicInteger REVISION = new AtomicInteger();
	private static final AtomicBoolean CUTTING = new AtomicBoolean();
	private static volatile Path root;
	private static volatile Probe probe;
	private static volatile boolean glueTried;

	private WorldMemory() {
	}

	public static void root(Path folder) {
		root = folder;
	}

	public static void install(Probe value) {
		probe = value;
	}

	public static int revision() {
		return REVISION.get();
	}

	public static String worldKey(String levelName) {
		return "world:" + levelName;
	}

	public static String serverKey(String address) {
		return "server:" + address.trim().toLowerCase(Locale.ROOT);
	}

	public static void leaving() {
		Path folder = root;
		if (folder == null || (!wanted(false) && !wanted(true))) {
			return;
		}
		Probe source = probe();
		if (source == null || CUTTING.get()) {
			return;
		}
		WorldCut.Grab grab;
		try {
			Spot spot = source.spot();
			if (spot == null || spot.key == null || spot.key.isEmpty() || !wanted(spot.server)) {
				return;
			}
			grab = WorldCut.grab(spot, GRAB_BUDGET_NANOS, WorldCut.SYSTEM);
		} catch (LinkageError | RuntimeException failure) {
			warn("FabiClient: no se pudo recordar el lugar donde saliste para el menú: " + failure);
			return;
		}
		if (grab == null) {
			warn("FabiClient: leer el mundo al salir tardó demasiado; el menú conserva la escena anterior");
			return;
		}
		if (!CUTTING.compareAndSet(false, true)) {
			return;
		}
		Thread thread = new Thread(() -> {
			try {
				remember(grab);
			} finally {
				CUTTING.set(false);
			}
		}, "FabiClient world memory");
		thread.setDaemon(true);
		thread.setPriority(Thread.MIN_PRIORITY);
		thread.start();
	}

	static boolean wanted(boolean server) {
		if (!FabiClientMod.menuStyleEnabled() || FabiClientMod.modules() == null) {
			return false;
		}
		FabiModule menu = FabiClientMod.modules().get("menu_style");
		boolean sceneOn = menu != null && menu.boolOpt("scene_enabled", true)
				&& SceneStyle.of(menu.strOpt("scene_style", "cave")) == SceneStyle.WORLD;
		return wanted(server, sceneOn, sceneOn && menu.boolOpt(MENU_SERVERS, true));
	}

	static boolean wanted(boolean server, boolean menuOn, boolean menuServers) {
		return menuOn && (!server || menuServers);
	}

	private static Probe probe() {
		Probe found = probe;
		if (found != null || glueTried) {
			return found;
		}
		glueTried = true;
		try {
			Class.forName(GLUE_CLASS).getMethod("install").invoke(null);
		} catch (LinkageError | ReflectiveOperationException absent) {
			FabiClientMod.LOGGER.debug("FabiClient: captura de mundo no disponible en esta sesión: {}", absent.getMessage());
		}
		return probe;
	}

	private static void remember(WorldCut.Grab grab) {
		WorldSnapshot snapshot;
		try {
			snapshot = WorldCut.build(grab, System.currentTimeMillis());
		} catch (LinkageError | RuntimeException failure) {
			warn("FabiClient: no se pudo construir la escena del mundo guardado: " + failure);
			return;
		}
		if (snapshot.solidCount() < MIN_SOLID) {
			return;
		}
		try {
			save(root, snapshot);
		} catch (IOException failure) {
			warn("FabiClient: no se pudo guardar la escena del mundo en disco: " + failure);
		}
	}

	static void save(Path folder, WorldSnapshot snapshot) throws IOException {
		if (folder == null) {
			return;
		}
		synchronized (FILES) {
			Files.createDirectories(folder);
			Path target = folder.resolve(fileName(snapshot.key));
			Path partial = folder.resolve(fileName(snapshot.key) + PARTIAL);
			try {
				try (OutputStream out = Files.newOutputStream(partial)) {
					snapshot.write(out);
				}
				if (Files.size(partial) > MAX_FILE_BYTES) {
					throw new IOException("the snapshot is larger than " + MAX_FILE_BYTES + " bytes");
				}
				try {
					Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException unsupported) {
					Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(partial);
			}
			prune(folder);
		}
		REVISION.incrementAndGet();
	}

	static void prune(Path folder) throws IOException {
		List<Path> kept = snapshots(folder);
		for (int i = KEEP; i < kept.size(); ++i) {
			Files.deleteIfExists(kept.get(i));
		}
	}

	public static WorldSnapshot latest() {
		return latest(root);
	}

	static WorldSnapshot latest(Path folder) {
		if (folder == null) {
			return null;
		}
		synchronized (FILES) {
			List<Path> found;
			try {
				found = snapshots(folder);
			} catch (IOException unreadable) {
				return null;
			}
			for (Path file : found) {
				WorldSnapshot snapshot = load(file, null);
				if (snapshot != null) {
					return snapshot;
				}
			}
			return null;
		}
	}

	public static WorldSnapshot find(String key) {
		return find(root, key);
	}

	static WorldSnapshot find(Path folder, String key) {
		if (folder == null || key == null || key.isEmpty()) {
			return null;
		}
		synchronized (FILES) {
			Path file = folder.resolve(fileName(key));
			return Files.isRegularFile(file) ? load(file, key) : null;
		}
	}

	private static WorldSnapshot load(Path file, String key) {
		try (InputStream in = Files.newInputStream(file)) {
			if (Files.size(file) > MAX_FILE_BYTES) {
				return null;
			}
			WorldSnapshot snapshot = WorldSnapshot.read(in);
			return key == null || key.equals(snapshot.key) ? snapshot : null;
		} catch (IOException | RuntimeException broken) {
			FabiClientMod.LOGGER.debug("FabiClient: snapshot de mundo omitido ({}): {}", file.getFileName(), broken.getMessage());
			return null;
		}
	}

	private static List<Path> snapshots(Path folder) throws IOException {
		ArrayList<Path> found = new ArrayList<>();
		if (!Files.isDirectory(folder)) {
			return found;
		}
		try (DirectoryStream<Path> listing = Files.newDirectoryStream(folder, "*" + SUFFIX)) {
			for (Path path : listing) {
				if (Files.isRegularFile(path)) {
					found.add(path);
				}
			}
		}
		ArrayList<Long> times = new ArrayList<>(found.size());
		for (Path each : found) {
			times.add(Files.getLastModifiedTime(each).toMillis());
		}
		ArrayList<Integer> order = new ArrayList<>(found.size());
		for (int i = 0; i < found.size(); ++i) {
			order.add(i);
		}
		order.sort(Comparator.comparing(times::get).reversed());
		ArrayList<Path> sorted = new ArrayList<>(found.size());
		for (Integer index : order) {
			sorted.add(found.get(index));
		}
		return sorted;
	}

	static String fileName(String key) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (int i = 0; i < 10; ++i) {
				hex.append(String.format(Locale.ROOT, "%02x", digest[i] & 0xFF));
			}
			return hex + SUFFIX;
		} catch (NoSuchAlgorithmException missing) {
			throw new IllegalStateException("SHA-1 is part of every Java runtime", missing);
		}
	}

	private static void warn(String message) {
		FabiClientMod.LOGGER.warn(message);
	}

	public interface Probe {
		Spot spot();
	}

	public static final class Spot {
		final String key;
		final boolean server;
		final double x;
		final double y;
		final double z;
		final float yawDegrees;
		final int dimension;
		final long dayTime;
		final Sight sight;

		public Spot(String key, boolean server, double x, double y, double z,
				float yawDegrees, int dimension, long dayTime, Sight sight) {
			this.key = key;
			this.server = server;
			this.x = x;
			this.y = y;
			this.z = z;
			this.yawDegrees = yawDegrees;
			this.dimension = dimension;
			this.dayTime = dayTime;
			this.sight = sight;
		}
	}

	public interface Sight {
		Object block(int x, int y, int z);
		boolean air(Object state);
		String name(Object state);
		int tint(int kind, int x, int y, int z);
		boolean opaque(Object state);
		boolean fluid(Object state);
		int emission(Object state);
	}
}
