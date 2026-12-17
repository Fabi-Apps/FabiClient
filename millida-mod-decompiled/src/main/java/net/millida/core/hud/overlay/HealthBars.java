/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import net.millida.core.hud.overlay.EntityBoxes;
import net.millida.core.hud.overlay.HealthBarLook;
import net.millida.core.hud.overlay.MarkMesh;
import net.millida.core.hud.visual.HealthColor;
import net.millida.core.hud.visual.HealthTrail;

final class HealthBars
implements EntityBoxes.LivingVisitor {
    static final int MAX_BARS = 48;
    static final int QUADS = 4;
    static final float BASE_WIDTH = 0.9f;
    static final float MIN_WIDTH = 0.7f;
    static final float MAX_WIDTH = 1.5f;
    static final float HEIGHT = 0.085f;
    static final float PLAYER_LIFT = 0.62f;
    static final float MOB_LIFT = 0.2f;
    static final float GROWTH_FROM = 12.0f;
    static final float MAX_GROWTH = 4.0f;
    static final float LAYER_NUDGE = 0.002f;
    static final int TRACK = -13619152;
    static final int CHIP = -724760;
    static final int GOLD = -670440;
    static final float EPSILON = 0.001f;
    private final HealthTrail trail = new HealthTrail();
    private MarkMesh mesh;
    private HealthBarLook look;
    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private long now;
    private int bars;

    HealthBars() {
    }

    void build(MarkMesh target, HealthBarLook wanted, double x, double y, double z, float partial, long time, EntityBoxes source) {
        this.mesh = target;
        this.look = wanted;
        this.cameraX = x;
        this.cameraY = y;
        this.cameraZ = z;
        this.now = time;
        this.bars = 0;
        source.eachLiving(partial, this);
        this.trail.sweep(time);
        this.mesh = null;
        this.look = null;
    }

    int bars() {
        return this.bars;
    }

    void reset() {
        this.trail.clear();
    }

    static boolean shown(HealthBarLook look, boolean player, boolean own, boolean hidden, boolean aimed, float health, float maxHealth) {
        boolean hurt;
        if (hidden || own || maxHealth <= 0.0f || health <= 0.0f || (player ? !look.players : !look.mobs)) {
            return false;
        }
        boolean bl = hurt = health < maxHealth - 0.001f;
        if ("always".equals(look.when)) {
            return true;
        }
        if ("hurt".equals(look.when)) {
            return hurt;
        }
        if ("aim".equals(look.when)) {
            return aimed;
        }
        return hurt || aimed;
    }

    static float growth(float distance) {
        return Math.max(1.0f, Math.min(4.0f, distance / 12.0f));
    }

    static float width(float boxWidth) {
        return Math.max(0.7f, Math.min(1.5f, 0.9f * (boxWidth + 0.3f)));
    }

    @Override
    public void living(int id, boolean player, boolean own, boolean hidden, boolean aimed, float health, float maxHealth, float absorption, double x, double top, double z, float boxWidth) {
        float dy;
        if (this.bars >= 48 || !HealthBars.shown(this.look, player, own, hidden, aimed, health, maxHealth)) {
            return;
        }
        float dx = (float)(x - this.cameraX);
        float dz = (float)(z - this.cameraZ);
        float flat = (float)Math.sqrt(dx * dx + dz * dz);
        float distance = (float)Math.sqrt(flat * flat + (dy = (float)(top - this.cameraY)) * dy);
        if (distance > (float)this.look.range || flat < 0.001f) {
            return;
        }
        float fraction = HealthColor.clamp(health / maxHealth);
        float scale = (float)this.look.size / 100.0f * HealthBars.growth(distance);
        float width = HealthBars.width(boxWidth) * scale;
        float height = 0.085f * scale;
        float lift = (player ? 0.62f : 0.2f) * scale + height;
        float rightX = -dz / flat;
        float rightZ = dx / flat;
        float cx = dx;
        float cy = dy + lift;
        float cz = dz;
        float half = width / 2.0f;
        float chip = this.look.chip ? this.trail.chip(id, fraction, this.now) : fraction;
        int tone = this.look.gradient ? HealthColor.gradient(fraction) : this.look.color;
        ++this.bars;
        float lost = Math.max(chip, fraction);
        this.layer(cx, cy, cz, rightX, rightZ, lost, 1.0f, half, height / 2.0f, -13619152, 0.9f, 0);
        if (chip > fraction) {
            this.layer(cx, cy, cz, rightX, rightZ, fraction, chip, half, height / 2.0f, -724760, 0.85f, 1);
        }
        this.layer(cx, cy, cz, rightX, rightZ, 0.0f, fraction, half, height / 2.0f, tone, 1.0f, 2);
        if (this.look.absorption && absorption > 0.0f) {
            float gold = HealthColor.clamp(absorption / maxHealth);
            this.layer(cx, cy + height * 0.5f, cz, rightX, rightZ, 0.0f, gold, half, height * 0.2f, -670440, 1.0f, 3);
        }
    }

    private void layer(float cx, float cy, float cz, float rightX, float rightZ, float from, float to, float half, float halfHeight, int argb, float alpha, int layer) {
        float span = Math.max(0.0f, to - from);
        if (span <= 0.0f) {
            return;
        }
        float middle = (from + span / 2.0f) * 2.0f * half - half;
        float x = cx + rightX * middle;
        float z = cz + rightZ * middle;
        float pull = 1.0f - 0.002f * (float)(layer + 1);
        this.mesh.rect(x * pull, cy * pull, z * pull, rightX, rightZ, span * half, halfHeight, argb, alpha);
    }
}

