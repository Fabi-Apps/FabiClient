/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads/saves one human-editable JSON file per module under
 * {@code ~/.velo-client/config/<module-id>.json} (design spec section 8).
 * Kept intentionally dumb: each module owns a small settings record and is
 * responsible for sane defaults if no file exists yet.
 */
public final class ConfigManager {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private ConfigManager() {
	}

	/** What an account wears - kept per Minecraft account ({@link FabiPaths#accountConfig}). */
	private static final java.util.Set<String> PER_ACCOUNT = java.util.Set.of("cosmetics-cape", "cosmetics-wings", "cosmetics-wear",
			"cosmetics-killfx", "cosmetics-aura", "cosmetics-emotes", "cosmetics-shield");

	private static Path fileFor(String moduleId) {
		return PER_ACCOUNT.contains(moduleId) ? FabiPaths.config().resolve(moduleId + ".json") : FabiPaths.config().resolve(moduleId + ".json");
	}

	/** Returns {@code defaultValue} if no config file exists yet or it fails to parse. */
	public static <T> T load(String moduleId, Class<T> type, T defaultValue) {
		Path file = fileFor(moduleId);
		if (!Files.exists(file)) {
			return defaultValue;
		}
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			T parsed = GSON.fromJson(reader, type);
			return parsed != null ? parsed : defaultValue;
		} catch (IOException | com.google.gson.JsonSyntaxException e) {
			return defaultValue;
		}
	}

	public static <T> void save(String moduleId, T value) {
		/* fabiclient: dirs exist */;
		Path file = fileFor(moduleId);
		byte[] bytes = GSON.toJson(value).getBytes(StandardCharsets.UTF_8);
		try {
			// in one rename: the launcher's Locker reads these files while the game runs (and the game reads its writes)
			Files.write(file, bytes, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
			throw new RuntimeException("Failed to save config for module " + moduleId, e);
		}
		/* fabiclient: no locker sync */
	}

	/** The Locker files as this game last read or wrote them - see {@code LockerFileSync}. */
	/* fabiclient: no locker file sync */

	/** A whole JSON object (not one cut off mid-write, not an empty file a writer just truncated). */
	public static boolean isJson(byte[] bytes) {
		try {
			return bytes.length > 0 && com.google.gson.JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).isJsonObject();
		} catch (RuntimeException e) {
			return false;
		}
	}
}
