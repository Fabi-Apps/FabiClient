/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Persistent multi-profile manager backed by JSON snapshots under config/fabiclient/profiles/. */
public final class VeloProfileManager {

    private static final String DEFAULT_NAME = "Principal";

    private VeloProfileManager() {
    }

    public static Path profilesDir() {
        return FabiPaths.config().resolve("profiles");
    }

    private static String sanitize(String name) {
        if (name == null) return DEFAULT_NAME;
        String clean = name.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        return clean.isEmpty() ? DEFAULT_NAME : clean;
    }

    public static Path fileFor(String name) {
        return profilesDir().resolve(sanitize(name) + ".json");
    }

    public static String activeName() {
        String current = FabiClientMod.config().activeProfile();
        return (current == null || current.isBlank()) ? DEFAULT_NAME : current;
    }

    public static List<String> listProfileNames() {
        List<String> out = new ArrayList<>();
        Path dir = profilesDir();
        if (Files.isDirectory(dir)) {
            try (Stream<Path> s = Files.list(dir)) {
                s.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".json"))
                        .map(p -> {
                            String n = p.getFileName().toString();
                            return n.substring(0, n.length() - 5);
                        })
                        .sorted(Comparator.naturalOrder())
                        .forEach(out::add);
            } catch (IOException ignored) {
            }
        }
        String active = activeName();
        if (!out.contains(active)) {
            out.add(0, active);
        }
        return out;
    }

    public static Optional<String> loadByName(String name) {
        Path file = fileFor(name);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo leer el perfil {}", file, e);
            return Optional.empty();
        }
    }

    public static void saveSnapshot(String name, String json) {
        try {
            Files.createDirectories(profilesDir());
            Files.writeString(fileFor(name), json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar el perfil {}", name, e);
        }
    }

    public static boolean createProfile(String name) {
        String clean = sanitize(name);
        if (Files.exists(fileFor(clean))) {
            return false;
        }
        VeloProfileStore.saveActive();
        VeloProfileStore.saveSnapshotAs(clean);
        setActiveName(clean);
        return true;
    }

    public static boolean deleteProfile(String name) {
        String clean = sanitize(name);
        if (clean.equals(activeName()) || listProfileNames().size() <= 1) {
            return false;
        }
        try {
            return Files.deleteIfExists(fileFor(clean));
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo eliminar el perfil {}", clean, e);
            return false;
        }
    }

    public static void setActiveName(String name) {
        String clean = sanitize(name);
        FabiClientMod.config().activeProfile(clean);
        FabiClientMod.saveConfig();
    }
}
