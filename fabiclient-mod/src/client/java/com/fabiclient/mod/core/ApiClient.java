package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ApiClient {
    public static final String CDN_BASE = "https://cdn.fabiapps.us.ci";

    private final HttpClient http;
    private final Path cacheDir;
    private final ExecutorService executor;
    private final Map<String, CachedResponse> etagCache = new ConcurrentHashMap<>();
    private volatile String apiRoot;
    private volatile String token;

    public record Reply(int status, String body, String etag, boolean notModified) {
        public boolean ok() { return status >= 200 && status < 300; }
    }

    private record CachedResponse(String etag, String body) {}

    public ApiClient(Path gameDir, String apiRoot, String token) {
        this.apiRoot = (apiRoot == null || apiRoot.isBlank()) ? FabiConfig.DEFAULT_API_ROOT : apiRoot.replaceAll("/+$", "");
        this.token = token == null ? "" : token;
        this.cacheDir = gameDir.resolve("fabiclient").resolve("cache");
        this.http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
        this.executor = Executors.newFixedThreadPool(3, r -> {
            Thread t = new Thread(r, "fabiclient-net");
            t.setDaemon(true);
            return t;
        });
        try {
            Files.createDirectories(cacheDir);
        } catch (IOException ignored) {
        }
    }

    public void updateAuth(String apiRoot, String token) {
        if (apiRoot != null && !apiRoot.isBlank()) {
            this.apiRoot = apiRoot.replaceAll("/+$", "");
        }
        if (token != null) {
            this.token = token;
        }
    }

    public String apiRoot() { return apiRoot; }

    public void async(Runnable task) {
        executor.submit(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                FabiClientMod.LOGGER.debug("Error en tarea de red FabiClient", t);
            }
        });
    }

    public Reply get(String pathOrUrl, boolean useEtag) {
        String url = resolveUrl(pathOrUrl);
        CachedResponse cached = useEtag ? etagCache.get(url) : null;
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(12))
            .header("User-Agent", "FabiClient-Mod/1.0 (Fabric 1.21.11)")
            .header("Accept", "application/json")
            .GET();
        if (!token.isEmpty()) {
            req.header("Authorization", "Bearer " + token);
        }
        if (cached != null && cached.etag != null && !cached.etag.isEmpty()) {
            req.header("If-None-Match", cached.etag);
        }
        try {
            HttpResponse<String> res = http.send(req.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = res.statusCode();
            String etag = res.headers().firstValue("ETag").orElse("");
            if (code == 304 && cached != null) {
                return new Reply(200, cached.body, cached.etag, true);
            }
            if (useEtag && code >= 200 && code < 300 && !etag.isEmpty() && res.body() != null) {
                etagCache.put(url, new CachedResponse(etag, res.body()));
            }
            return new Reply(code, res.body(), etag, false);
        } catch (Exception e) {
            return new Reply(-1, null, "", false);
        }
    }

    public Reply postJson(String pathOrUrl, String jsonBody, boolean useEtag) {
        String url = resolveUrl(pathOrUrl);
        String cacheKey = url + "\n" + jsonBody;
        CachedResponse cached = useEtag ? etagCache.get(cacheKey) : null;
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(12))
            .header("User-Agent", "FabiClient-Mod/1.0 (Fabric 1.21.11)")
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "{}" : jsonBody, StandardCharsets.UTF_8));
        if (!token.isEmpty()) {
            req.header("Authorization", "Bearer " + token);
        }
        if (cached != null && cached.etag != null && !cached.etag.isEmpty()) {
            req.header("If-None-Match", cached.etag);
        }
        try {
            HttpResponse<String> res = http.send(req.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = res.statusCode();
            String etag = res.headers().firstValue("ETag").orElse("");
            if (code == 304 && cached != null) {
                return new Reply(200, cached.body, cached.etag, true);
            }
            if (useEtag && code >= 200 && code < 300 && !etag.isEmpty() && res.body() != null) {
                etagCache.put(cacheKey, new CachedResponse(etag, res.body()));
            }
            return new Reply(code, res.body(), etag, false);
        } catch (Exception e) {
            return new Reply(-1, null, "", false);
        }
    }

    public byte[] fetchBytesCached(String url, long maxAgeMillis) {
        if (url == null || url.isBlank()) return null;
        String resolved = resolveUrl(url);
        Path diskFile = cacheDir.resolve(sha1Hex(resolved) + ".bin");
        try {
            if (Files.isRegularFile(diskFile)) {
                long age = System.currentTimeMillis() - Files.getLastModifiedTime(diskFile).toMillis();
                if (age < maxAgeMillis) {
                    byte[] cached = Files.readAllBytes(diskFile);
                    if (cached.length >= 8) {
                        return cached;
                    }
                }
            }
        } catch (IOException ignored) {
        }
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(resolved))
            .timeout(Duration.ofSeconds(15))
            .header("User-Agent", "FabiClient-Mod/1.0")
            .GET();
        try {
            HttpResponse<byte[]> res = http.send(req.build(), HttpResponse.BodyHandlers.ofByteArray());
            if (res.statusCode() >= 200 && res.statusCode() < 300 && res.body() != null && res.body().length >= 8) {
                try {
                    Files.write(diskFile, res.body());
                } catch (IOException ignored) {
                }
                return res.body();
            }
            if (Files.isRegularFile(diskFile)) {
                byte[] cached = Files.readAllBytes(diskFile);
                if (cached.length >= 8) return cached;
            }
        } catch (Exception ignored) {
            try {
                if (Files.isRegularFile(diskFile)) {
                    byte[] cached = Files.readAllBytes(diskFile);
                    if (cached.length >= 8) return cached;
                }
            } catch (IOException ignored2) {
            }
        }
        return null;
    }

    public String resolveUrl(String pathOrUrl) {
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")) {
            return pathOrUrl;
        }
        if (pathOrUrl.startsWith("/")) {
            return apiRoot + pathOrUrl;
        }
        return apiRoot + "/" + pathOrUrl;
    }

    private static String sha1Hex(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return Integer.toHexString(text.hashCode());
        }
    }
}
