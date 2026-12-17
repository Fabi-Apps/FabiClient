/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package net.millida.mod.skin;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Supplier;
import net.millida.core.MillidaCore;
import net.millida.core.cache.TextureStore;
import net.millida.core.skin.SkinTexture;
import net.millida.core.skin.TextureLimits;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.Millida;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class TextureBridge {
    private final MillidaCore core;
    private final Map<String, class_2960> ready = new ConcurrentHashMap<String, class_2960>();
    private final Map<String, State> states = new ConcurrentHashMap<String, State>();
    private static final int RETRIES = 3;
    private static final long RETRY_AFTER_MILLIS = 400L;
    private static final ExecutorService DISK = Executors.newFixedThreadPool(2, TextureBridge.daemon("millida-textures-disk"));
    private static final ExecutorService WARM = Executors.newFixedThreadPool(4, TextureBridge.daemon("millida-textures-warm"));
    private final Set<String> durable = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Map<String, long[]> retries = new ConcurrentHashMap<String, long[]>();

    private static ThreadFactory daemon(final String name) {
        return new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, name);
                thread.setDaemon(true);
                thread.setPriority(4);
                return thread;
            }
        };
    }

    public TextureBridge(MillidaCore core) {
        this.core = core;
    }

    public class_2960 lookup(final SkinTexture texture) {
        if (texture == null) {
            return null;
        }
        final String key = TextureBridge.keyOf(texture);
        class_2960 known = this.ready.get(key);
        if (known != null) {
            return known;
        }
        if (this.states.get(key) == State.FAILED && this.dueForRetry(key)) {
            this.states.remove(key);
        }
        if (this.states.putIfAbsent(key, State.LOADING) == null) {
            if (texture.isRemote() && texture.url().contains("/cosmetics/previews/")) {
                this.durable.add(key);
            }
            DISK.execute(new Runnable(){

                @Override
                public void run() {
                    final byte[] data = TextureBridge.this.core.textureFetcher().cached(texture);
                    if (data == null) {
                        TextureBridge.this.core.submit(new Runnable(){

                            @Override
                            public void run() {
                                TextureBridge.this.load(key, texture);
                            }
                        });
                        return;
                    }
                    class_310.method_1551().execute(new Runnable(){

                        @Override
                        public void run() {
                            TextureBridge.this.register(key, data);
                        }
                    });
                }
            });
        }
        return null;
    }

    public void warm(List<SkinTexture> textures) {
        for (final SkinTexture texture : textures) {
            if (texture == null) continue;
            WARM.execute(new Runnable(){

                @Override
                public void run() {
                    if (TextureBridge.this.ready.containsKey(TextureBridge.keyOf(texture)) || TextureBridge.this.core.textureFetcher().cached(texture) != null) {
                        return;
                    }
                    TextureBridge.this.core.textureFetcher().fetch(texture);
                }
            });
        }
    }

    private boolean dueForRetry(String key) {
        long[] state = this.retries.get(key);
        if (state == null || state[0] >= 3L) {
            return false;
        }
        return System.currentTimeMillis() - state[1] >= 400L * (state[0] + 1L);
    }

    private void noteFailure(String key) {
        long[] state = this.retries.get(key);
        long tries = state == null ? 0L : state[0];
        this.retries.put(key, new long[]{tries + 1L, System.currentTimeMillis()});
        this.states.put(key, State.FAILED);
    }

    static String keyOf(SkinTexture texture) {
        return TextureStore.keyOf(texture.identity());
    }

    public boolean failed(SkinTexture texture) {
        return texture == null || this.states.get(TextureBridge.keyOf(texture)) == State.FAILED;
    }

    public void forgetAll() {
        final class_310 client = class_310.method_1551();
        final HashMap<String, class_2960> copy = new HashMap<String, class_2960>(this.ready);
        copy.keySet().removeAll(this.durable);
        this.ready.keySet().removeAll(copy.keySet());
        this.states.keySet().retainAll(this.durable);
        client.execute(new Runnable(){

            @Override
            public void run() {
                for (class_2960 id : copy.values()) {
                    client.method_1531().method_4615(id);
                }
            }
        });
    }

    private void load(final String key, SkinTexture texture) {
        final byte[] data = this.core.textureFetcher().fetch(texture);
        if (data == null) {
            this.noteFailure(key);
            return;
        }
        class_310.method_1551().execute(new Runnable(){

            @Override
            public void run() {
                TextureBridge.this.register(key, data);
            }
        });
    }

    private void register(String key, byte[] data) {
        class_1011 image = null;
        try {
            image = class_1011.method_4309((InputStream)new ByteArrayInputStream(data));
            if (!TextureLimits.accepts(image.method_4307(), image.method_4323())) {
                image.close();
                this.noteFailure(key);
                return;
            }
            final class_2960 id = class_2960.method_60655((String)"millida", (String)("dynamic/" + key));
            class_1043 texture = new class_1043((Supplier)new Supplier<String>(){

                @Override
                public String get() {
                    return id.toString();
                }
            }, image);
            class_310.method_1551().method_1531().method_4616(id, (class_1044)texture);
            this.ready.put(key, id);
            this.states.put(key, State.READY);
        }
        catch (Exception e) {
            if (image != null) {
                image.close();
            }
            this.noteFailure(key);
            Millida.platform().logger().debug("Texture rejected: " + String.valueOf(e));
            ModTelemetry.error("texture", e);
        }
    }

    public void embed(final String key, final byte[] png) {
        if (key == null || png == null || png.length == 0 || this.ready.containsKey(key)) {
            return;
        }
        if (this.states.putIfAbsent(key, State.LOADING) != null) {
            return;
        }
        class_310.method_1551().execute(new Runnable(){

            @Override
            public void run() {
                TextureBridge.this.register(key, png);
            }
        });
    }

    public class_2960 embedded(String key) {
        return key == null ? null : this.ready.get(key);
    }

    private static enum State {
        LOADING,
        READY,
        FAILED;

    }
}

