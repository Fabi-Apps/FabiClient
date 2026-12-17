/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxMesh;

public final class FxPotions {
    public static final int MAX_EFFECTS = 6;
    static final float GOLDEN = 2.39996f;
    static final int TICK_MS = 50;
    static final float EYE_CLEAR = 0.45f;
    private static final String[] IDS = new String[]{"speed", "slowness", "haste", "strength", "jump_boost", "regeneration", "resistance", "fire_resistance", "water_breathing", "night_vision", "absorption", "levitation", "luck", "slow_falling", "conduit_power", "dolphins_grace", "poison", "wither", "hero_of_the_village", "weakness", "hunger", "nausea", "bad_omen", "health_boost", "mining_fatigue"};
    private static final int[] COLORS = new int[]{-8593409, -10851199, -7846, -49088, -8585365, -33080, -6641976, -26052, -10566401, -12755969, -11170, -855297, -10551414, -528160, -9702680, -7350017, -9715910, -9741702, -10551414, -7697782, -7705798, -8761440, -7594209, -38037, -9737398};
    private static final int[] CELLS = new int[]{2, 0, 2, 0, 6, 3, 1, 0, 4, 2, 0, 0, 2, 7, 4, 4, 4, 0, 2, 0, 0, 0, 0, 3, 6};
    private static final float[] RISE = new float[]{1.6f, 0.3f, 0.9f, 0.7f, 1.2f, 0.6f, 0.4f, 1.1f, 0.5f, 0.5f, 0.6f, 1.4f, 0.7f, -0.4f, 0.6f, 0.9f, 0.5f, 0.4f, 0.6f, 0.3f, 0.4f, 0.5f, 0.4f, 0.6f, 0.3f};
    public boolean on;
    public boolean shown = true;
    public boolean fromEyes;
    public int density = 5;
    public float size = 1.0f;
    public float glow = 0.6f;
    private final int[] effect = new int[6];
    private final int[] strength = new int[6];
    private int effects;
    private double prevX;
    private double prevY;
    private double prevZ;
    private double curX;
    private double curY;
    private double curZ;
    private float height = 1.8f;
    private long tickAt;
    private boolean placed;

    public void clear() {
        this.effects = 0;
    }

    public void add(String id, int amplifier) {
        if (this.effects >= 6 || id == null) {
            return;
        }
        for (int i = 0; i < IDS.length; ++i) {
            if (!IDS[i].equals(id)) continue;
            this.effect[this.effects] = i;
            this.strength[this.effects] = Math.max(0, amplifier);
            ++this.effects;
            return;
        }
    }

    int live() {
        return this.on && this.shown ? this.effects : 0;
    }

    void reset() {
        this.effects = 0;
        this.placed = false;
    }

    void tick(double x, double y, double z, float bodyHeight, long now) {
        if (!this.placed || Math.abs(x - this.curX) + Math.abs(z - this.curZ) > 8.0) {
            this.prevX = x;
            this.prevY = y;
            this.prevZ = z;
        } else {
            this.prevX = this.curX;
            this.prevY = this.curY;
            this.prevZ = this.curZ;
        }
        this.curX = x;
        this.curY = y;
        this.curZ = z;
        this.height = bodyHeight;
        this.tickAt = now;
        this.placed = true;
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        if (this.live() == 0 || !this.placed) {
            return;
        }
        float partial = FxEase.clamp((float)(now - this.tickAt) / 50.0f);
        double px = this.prevX + (this.curX - this.prevX) * (double)partial;
        double py = this.prevY + (this.curY - this.prevY) * (double)partial;
        double pz = this.prevZ + (this.curZ - this.prevZ) * (double)partial;
        float seconds = (float)now / 1000.0f;
        for (int e = 0; e < this.effects; ++e) {
            int kind = this.effect[e];
            int count = this.density * 2 + this.strength[e] * 2;
            int color = COLORS[kind];
            float r = FxColor.red(color);
            float g = FxColor.green(color);
            float b = FxColor.blue(color);
            float rise = RISE[kind];
            for (int k = 0; k < count; ++k) {
                float lift;
                float seed = (float)k * 0.618f + (float)e * 0.37f;
                float cycle = seconds * Math.abs(rise) * 0.35f + seed;
                float along = cycle - (float)Math.floor(cycle);
                float f = lift = rise >= 0.0f ? along : 1.0f - along;
                if (this.fromEyes && lift > 0.45f) continue;
                float angle = (float)k * 2.39996f + (float)e * 1.1f + seconds * (0.6f + 0.15f * (float)e);
                float radius = 0.55f + 0.15f * (float)Math.sin(seconds * 1.3f + (float)k);
                double mx = px + Math.cos(angle) * (double)radius;
                double my = py + (double)(lift * this.height) * 1.1;
                double mz = pz + Math.sin(angle) * (double)radius;
                float alpha = (float)Math.sin(Math.PI * (double)along);
                float half = 0.11f * this.size * (CELLS[kind] == 0 ? 0.85f : 1.0f);
                if (halos && this.glow > 0.0f) {
                    mesh.sprite(mx, my, mz, half * 3.2f, 0.0f, 0, r, g, b, alpha * this.glow * 0.6f);
                }
                mesh.sprite(mx, my, mz, half, angle, CELLS[kind], r, g, b, alpha);
            }
        }
    }
}

