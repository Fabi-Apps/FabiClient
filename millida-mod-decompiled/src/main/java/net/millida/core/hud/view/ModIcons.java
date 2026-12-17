/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.imageio.ImageIO;
import net.millida.core.mods.ModLibrary;
import net.millida.core.packs.PackCatalog;

final class ModIcons {
    static final int SIZE = 64;
    private static final PackCatalog.Picture NONE = new PackCatalog.Picture(0, 0, new int[0]);
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-mod-icons");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });
    private final Map<String, PackCatalog.Picture> pictures = new ConcurrentHashMap<String, PackCatalog.Picture>();

    ModIcons() {
    }

    PackCatalog.Picture get(final ModLibrary.Mod mod) {
        return this.get(ModIcons.key(mod), new Source(){

            @Override
            public byte[] read() {
                return mod.icon();
            }
        });
    }

    PackCatalog.Picture get(final String key, final Source source) {
        PackCatalog.Picture known = this.pictures.get(key);
        if (known != null) {
            return known == NONE ? null : known;
        }
        if (this.pictures.putIfAbsent(key, NONE) == null) {
            WORKER.execute(new Runnable(){

                @Override
                public void run() {
                    PackCatalog.Picture decoded = ModIcons.decode(source.read());
                    if (decoded != null) {
                        ModIcons.this.pictures.put(key, decoded);
                    }
                }
            });
        }
        return null;
    }

    static String key(ModLibrary.Mod mod) {
        return mod.file + (mod.nestedIn == null ? "" : "!" + mod.nestedIn) + ":" + mod.path().length() + ":" + mod.path().lastModified();
    }

    static PackCatalog.Picture decode(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            return image == null ? null : PackCatalog.fill(image, 64, 64);
        }
        catch (Exception unreadable) {
            return null;
        }
    }

    static interface Source {
        public byte[] read();
    }
}

