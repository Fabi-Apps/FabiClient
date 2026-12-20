package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class LauncherBridge {
    private static final Gson GSON = new Gson();

    private final Path gameDir;
    private String launcherName = "FabiClient";
    private String launcherVersion = "";
    private String apiBase = FabiConfig.DEFAULT_API_ROOT;
    private String token = "";
    private List<LocalCosmeticItem> localCosmetics = Collections.emptyList();

    public static final class LocalCosmeticItem {
        public String id;
        public String name;
        @SerializedName("type")
        public String type;
        public String rarity;
        public String texture;
    }

    private static final class LocalCatalogDoc {
        public int version;
        public List<LocalCosmeticItem> items;
    }

    public LauncherBridge(Path gameDir) {
        this.gameDir = gameDir;
        reload();
    }

    public void reload() {
        this.token = resolveToken();
        Path[] bridgeCandidates = new Path[] {
            gameDir.resolve("fabianclient").resolve("fabianclient-bridge.properties"),
            gameDir.resolve("fabiclient").resolve("fabiclient-bridge.properties")
        };
        for (Path propFile : bridgeCandidates) {
            if (!Files.isRegularFile(propFile)) continue;
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(propFile)) {
                props.load(in);
                String l = props.getProperty("launcher");
                if (l != null && !l.isBlank()) this.launcherName = l.trim();
                String lv = props.getProperty("launcher_version");
                if (lv != null && !lv.isBlank()) this.launcherVersion = lv.trim();
                String base = props.getProperty("api_base");
                if (isTrustedFabiApi(base)) {
                    this.apiBase = base.trim().replaceAll("/+$", "");
                }
                break;
            } catch (IOException e) {
                FabiClientMod.LOGGER.warn("No se pudo leer {}", propFile, e);
            }
        }

        Path[] catalogCandidates = new Path[] {
            gameDir.resolve("fabianclient").resolve("cosmetics.json"),
            gameDir.resolve("fabiclient").resolve("cosmetics.json")
        };
        for (Path catFile : catalogCandidates) {
            if (!Files.isRegularFile(catFile)) continue;
            try {
                String raw = Files.readString(catFile, StandardCharsets.UTF_8);
                LocalCatalogDoc doc = GSON.fromJson(raw, LocalCatalogDoc.class);
                if (doc != null && doc.items != null) {
                    this.localCosmetics = doc.items;
                    break;
                }
            } catch (Exception e) {
                FabiClientMod.LOGGER.warn("No se pudo leer catálogo local {}", catFile, e);
            }
        }
    }

    private static boolean isTrustedFabiApi(String raw) {
        if (raw == null || raw.isBlank()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        if (lower.contains("millida")) return false;
        try {
            URI uri = URI.create(raw.trim());
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            return "https".equalsIgnoreCase(uri.getScheme())
                && (host.equals("fabiapps.us.ci") || host.endsWith(".fabiapps.us.ci"));
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static String resolveToken() {
        for (String prop : new String[] { "fabiclient.token", "fabianclient.token" }) {
            String val = System.getProperty(prop);
            if (val != null && !val.isBlank()) return val.trim();
        }
        for (String env : new String[] { "FABICLIENT_TOKEN", "FABIANCLIENT_TOKEN" }) {
            String val = System.getenv(env);
            if (val != null && !val.isBlank()) return val.trim();
        }
        return "";
    }

    public Path localCosmeticsDir() {
        Path dir = gameDir.resolve("fabianclient").resolve("cosmetics");
        return Files.isDirectory(dir) ? dir : gameDir.resolve("fabiclient").resolve("cosmetics");
    }

    public Path gameDir() { return gameDir; }
    public String launcherName() { return launcherName; }
    public String launcherVersion() { return launcherVersion; }
    public String apiBase() { return apiBase; }
    public String token() { return token; }
    public boolean hasToken() { return token != null && !token.isEmpty(); }
    public List<LocalCosmeticItem> localCosmetics() { return localCosmetics; }
}
