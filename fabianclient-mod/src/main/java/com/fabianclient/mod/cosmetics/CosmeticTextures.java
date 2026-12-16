package com.fabianclient.mod.cosmetics;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Supplier;

import com.fabianclient.mod.ClientPlatform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Caché de texturas de cosméticos.
 *
 * Descarga en segundo plano (URL http/s), resuelve rutas locales dentro de
 * fabianclient/cosmetics/ y recursos de demostración empaquetados en el mod,
 * guarda en fabianclient/cache/ y registra la textura en el render thread.
 */
public final class CosmeticTextures {
    private static final int RETRIES = 3;
    private static final long RETRY_AFTER_MILLIS = 400L;
    private static final ExecutorService DISK = Executors.newFixedThreadPool(2, CosmeticTextures.daemon("fabianclient-textures-disk"));

    private final ClientPlatform platform;
    private final Map<String, Identifier> ready = new ConcurrentHashMap<>();
    private final Map<String, long[]> retries = new ConcurrentHashMap<>();
    private final Set<String> failed = ConcurrentHashMap.newKeySet();
    private final Set<String> loading = ConcurrentHashMap.newKeySet();

    public CosmeticTextures(ClientPlatform platform) {
        this.platform = platform;
    }

    private static ThreadFactory daemon(String name) {
        return task -> {
            Thread thread = new Thread(task, name);
            thread.setDaemon(true);
            thread.setPriority(4);
            return thread;
        };
    }

    /** Identificador de la textura si ya está cargada; null mientras carga o si falló definitivamente. */
    public Identifier lookup(CosmeticItem item) {
        if (item == null || item.texture() == null) {
            return null;
        }
        String key = item.id();
        Identifier known = ready.get(key);
        if (known != null) {
            return known;
        }
        if (failed.contains(key)) {
            return null;
        }
        if (retries.containsKey(key) && !dueForRetry(key)) {
            return null;
        }
        if (loading.add(key)) {
            DISK.execute(() -> {
                byte[] data = resolve(item);
                if (data == null) {
                    noteFailure(key);
                    return;
                }
                MinecraftClient.getInstance().execute(() -> register(key, data));
            });
        }
        return null;
    }

    /** Resuelve los bytes de la textura: cache, archivo local o descarga. */
    private byte[] resolve(CosmeticItem item) {
        Path cache = platform.cacheDir().resolve(item.id() + ".png");
        if (Files.isRegularFile(cache)) {
            try {
                byte[] cached = Files.readAllBytes(cache);
                if (cached.length > 0) {
                    return cached;
                }
            } catch (Exception ignored) {
                // cache ilegible: se recarga de la fuente
            }
        }
        byte[] data = item.remote() ? download(item.texture()) : readLocal(item.texture());
        if (data != null && data.length > 0) {
            try {
                Files.createDirectories(platform.cacheDir());
                Files.write(cache, data);
            } catch (Exception ignored) {
                // sin cache en disco: se usa en memoria
            }
            return data;
        }
        return null;
    }

    private byte[] download(String url) {
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return null;
        }
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "FabiClient/1.0 (Fabric mod)");
            try (InputStream in = connection.getInputStream()) {
                return in.readAllBytes();
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** Ruta relativa dentro de fabianclient/cosmetics/, o recurso "demo/..." del propio mod. */
    private byte[] readLocal(String relative) {
        String clean = relative.replace('\\', '/');
        while (clean.startsWith("/")) {
            clean = clean.substring(1);
        }
        if (clean.startsWith("demo/")) {
            try (InputStream in = CosmeticTextures.class.getResourceAsStream("/assets/fabianclient/textures/" + clean)) {
                return in == null ? null : in.readAllBytes();
            } catch (Exception e) {
                return null;
            }
        }
        try {
            Path base = platform.dataDir().resolve("cosmetics").normalize();
            Path file = base.resolve(clean).normalize();
            if (!file.startsWith(base)) {
                return null; // rechaza rutas fuera de fabianclient/cosmetics
            }
            return Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void register(String key, byte[] data) {
        NativeImage image = null;
        try {
            image = NativeImage.read(new ByteArrayInputStream(data));
            Identifier id = Identifier.of("fabianclient", "dynamic/cosmetic/" + key);
            NativeImageBackedTexture texture = new NativeImageBackedTexture(
                    (Supplier<String>) () -> id.toString(), image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, (AbstractTexture) texture);
            ready.put(key, id);
            retries.remove(key);
            failed.remove(key);
            loading.remove(key);
        } catch (Exception e) {
            if (image != null) {
                image.close();
            }
            noteFailure(key);
            platform.logger().debug("Textura rechazada ({}): {}", key, e.toString());
        }
    }

    private void noteFailure(String key) {
        long[] state = retries.get(key);
        long tries = state == null ? 0 : state[0];
        if (tries + 1 >= RETRIES) {
            retries.remove(key);
            failed.add(key);
        } else {
            retries.put(key, new long[]{tries + 1, System.currentTimeMillis()});
        }
        loading.remove(key);
    }

    private boolean dueForRetry(String key) {
        long[] state = retries.get(key);
        return state != null && state[0] < RETRIES
                && System.currentTimeMillis() - state[1] >= RETRY_AFTER_MILLIS * (state[0] + 1);
    }
}
