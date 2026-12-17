/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.cosmetics;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.animation.ClothSway;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.particle.CosmeticParticles;
import net.millida.core.particle.ParticleEffect;

public final class CosmeticMotion {
    public static final int FRAMES_PER_SECOND = 7;
    static final float MAX_STEP = 0.1f;
    static final long STARTED = System.currentTimeMillis();
    private final float[] scratch = new float[3];
    private final Map<UUID, Float> clocks = new ConcurrentHashMap<UUID, Float>();
    private final Map<String, CosmeticParticles> effects = new ConcurrentHashMap<String, CosmeticParticles>();

    public void frame() {
    }

    public void forget(UUID player) {
        this.clocks.remove(player);
        if (player == null) {
            return;
        }
        String prefix = player.toString() + "/";
        for (String key : new ArrayList<String>(this.effects.keySet())) {
            if (!key.startsWith(prefix)) continue;
            this.effects.remove(key);
        }
    }

    public void clear() {
        this.clocks.clear();
        this.effects.clear();
    }

    public float delta(UUID player, float seconds) {
        Float last = this.clocks.put(player, Float.valueOf(seconds));
        if (last == null) {
            return 0.0f;
        }
        float step = seconds - last.floatValue();
        return step <= 0.0f ? 0.0f : Math.min(0.1f, step);
    }

    public CosmeticParticles particles(UUID player, String itemId, Map<String, ParticleEffect> available) {
        if (player == null || itemId == null || available == null || available.isEmpty()) {
            return null;
        }
        String key = player.toString() + "/" + itemId;
        CosmeticParticles known = this.effects.get(key);
        if (known == null) {
            known = new CosmeticParticles(available);
            this.effects.put(key, known);
        }
        return known;
    }

    public float seconds(UUID player) {
        long offset = player == null ? 0L : Math.abs(player.getLeastSignificantBits() % 9000L);
        return (float)(System.currentTimeMillis() - STARTED + offset) / 1000.0f;
    }

    public float[] sway(CosmeticSlot slot, float flap, float lean, float lean2) {
        if (!ClothSway.hangs(slot)) {
            this.scratch[0] = 0.0f;
            this.scratch[1] = 0.0f;
            this.scratch[2] = 0.0f;
            return this.scratch;
        }
        ClothSway.angles(flap, lean, lean2, CosmeticMotion.strength(slot), this.scratch);
        return this.scratch;
    }

    public static int textureFrame(float seconds) {
        return (int)(seconds * 7.0f);
    }

    static float strength(CosmeticSlot slot) {
        return slot == CosmeticSlot.CAPE ? 1.0f : 0.55f;
    }
}

