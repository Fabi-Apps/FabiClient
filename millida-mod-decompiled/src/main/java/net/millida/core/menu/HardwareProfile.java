/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

public final class HardwareProfile {
    public static final int PARTICLES_ALL = 0;
    public static final int PARTICLES_DECREASED = 1;
    public static final int PARTICLES_MINIMAL = 2;
    public final int tier;
    public final int renderDistance;
    public final int simulationDistance;
    public final int particles;
    public final int maxFps;
    public final boolean vsync;
    public final int entityDistance;
    public final int chunkUpdates;
    public final int heapMb;

    private HardwareProfile(int tier, int render, int simulation, int particles, int maxFps, boolean vsync, int entity, int chunkUpdates, int heapMb) {
        this.tier = tier;
        this.renderDistance = render;
        this.simulationDistance = simulation;
        this.particles = particles;
        this.maxFps = maxFps;
        this.vsync = vsync;
        this.entityDistance = entity;
        this.chunkUpdates = chunkUpdates;
        this.heapMb = heapMb;
    }

    public static HardwareProfile of(int tier, int cores, long totalMemoryBytes) {
        int level = Math.max(0, Math.min(2, tier));
        long gigabytes = totalMemoryBytes <= 0L ? 8L : Math.round((double)totalMemoryBytes / 1.073741824E9);
        int trim = (cores > 0 && cores < 4 ? 2 : 0) + (gigabytes < 8L ? 2 : 0);
        int heapCap = (int)Math.max(1024L, Math.min(8192L, gigabytes * 1024L / 2L));
        switch (level) {
            case 0: {
                return new HardwareProfile(level, Math.max(6, 8 - trim / 2), Math.max(5, 6 - trim / 2), 2, 60, false, 60, 1, Math.min(2048, heapCap));
            }
            case 2: {
                return new HardwareProfile(level, Math.max(10, 16 - trim), Math.max(8, 12 - trim), 0, 260, false, 100, 2, Math.min(6144, heapCap));
            }
        }
        return new HardwareProfile(level, Math.max(8, 12 - trim), Math.max(6, 8 - trim), 1, 120, true, 80, 1, Math.min(4096, heapCap));
    }

    public String nameKey() {
        return this.tier == 0 ? "menu23.setup.fast" : (this.tier == 2 ? "menu23.setup.quality" : "menu23.setup.balance");
    }
}

