/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.map.diorama.DioramaCapture;
import net.millida.core.hud.map.diorama.DioramaChunk;
import net.millida.core.hud.map.diorama.DioramaPalette;
import net.millida.core.hud.map.diorama.DioramaProbe;
import net.millida.core.hud.map.diorama.DioramaStore;
import net.millida.core.platform.ModLogger;

final class DioramaMemory {
    static final long EVICT_TICKS = 100L;
    final String place;
    final DioramaCapture capture = new DioramaCapture();
    private final Path root;
    private final Executor io;
    private final ConcurrentLinkedQueue<DioramaStore.Stored> arrivals = new ConcurrentLinkedQueue();
    private long ticks;

    DioramaMemory(String place, Path root, Executor io) {
        this.place = place;
        this.root = root;
        this.io = io;
    }

    boolean persistent() {
        return this.place != null && !this.place.startsWith("session:") && DioramaStore.file(this.root, this.place, 0, 0) != null;
    }

    void tick(DioramaProbe probe, int chunkX, int chunkZ, int radius, int budget) {
        List<DioramaChunk> gone;
        DioramaStore.Stored arrived;
        while ((arrived = this.arrivals.poll()) != null) {
            this.capture.adopt(arrived);
        }
        this.capture.step(probe, chunkX, chunkZ, radius, budget);
        this.request(chunkX, chunkZ, radius);
        ++this.ticks;
        if (this.ticks % 100L == 0L && !(gone = this.capture.evict(chunkX, chunkZ, 16, 1024)).isEmpty()) {
            this.save(gone);
        }
    }

    void save() {
        this.save(Collections.emptyList());
    }

    private void request(int chunkX, int chunkZ, int radius) {
        if (!this.persistent()) {
            return;
        }
        for (Long region : this.capture.wanted(chunkX, chunkZ, radius)) {
            final Path file = DioramaStore.file(this.root, this.place, DioramaCapture.regionX(region), DioramaCapture.regionZ(region));
            this.io.execute(new Runnable(){

                @Override
                public void run() {
                    try {
                        DioramaStore.Stored stored = DioramaStore.read(file);
                        if (stored != null) {
                            DioramaMemory.this.arrivals.add(stored);
                        }
                    }
                    catch (IOException | RuntimeException failure) {
                        DioramaMemory.warn("FabiClient: the explored area of the block minimap could not be read: " + failure);
                    }
                }
            });
        }
    }

    private void save(List<DioramaChunk> evicted) {
        if (!this.persistent() || !this.capture.hasDirty() && evicted.isEmpty()) {
            return;
        }
        final Map<Long, List<DioramaChunk>> regions = this.capture.takeDirty(evicted);
        DioramaPalette palette = this.capture.palette();
        final String[] names = palette.names();
        final boolean[] opaque = palette.opaque();
        this.io.execute(new Runnable(){

            @Override
            public void run() {
                Path folder = null;
                for (Map.Entry region : regions.entrySet()) {
                    Path file = DioramaStore.file(DioramaMemory.this.root, DioramaMemory.this.place, DioramaCapture.regionX((Long)region.getKey()), DioramaCapture.regionZ((Long)region.getKey()));
                    folder = file.getParent();
                    try {
                        DioramaStore.merge(file, names, opaque, (List)region.getValue());
                    }
                    catch (IOException | RuntimeException failure) {
                        DioramaMemory.warn("FabiClient: the explored area of the block minimap could not be saved: " + failure);
                    }
                }
                try {
                    DioramaStore.prune(folder, 1024);
                }
                catch (IOException | RuntimeException failure) {
                    DioramaMemory.warn("FabiClient: old explored areas of the block minimap could not be removed: " + failure);
                }
            }
        });
    }

    private static void warn(String message) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(message);
        }
    }
}

