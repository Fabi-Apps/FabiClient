/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import net.millida.core.hud.overlay.EntityBoxes;
import net.millida.core.hud.overlay.HitboxLook;
import net.millida.core.hud.overlay.MarkMesh;

final class Hitboxes
implements EntityBoxes.Visitor {
    static final int MAX_BOXES = 160;
    static final int EDGES = 12;
    static final double RANGE = 64.0;
    static final float PIXEL = 0.0011f;
    static final float MIN_HALF = 0.003f;
    private MarkMesh mesh;
    private HitboxLook look;
    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private boolean thirdPerson;
    private int boxes;

    Hitboxes() {
    }

    void build(MarkMesh target, HitboxLook wanted, double x, double y, double z, boolean third, boolean reducedInfo, float partial, EntityBoxes source) {
        this.mesh = target;
        this.look = wanted;
        this.cameraX = x;
        this.cameraY = y;
        this.cameraZ = z;
        this.thirdPerson = third;
        this.boxes = 0;
        if (!reducedInfo) {
            source.each(partial, this);
        }
        this.mesh = null;
        this.look = null;
    }

    int boxes() {
        return this.boxes;
    }

    static boolean shown(HitboxLook look, int kind, boolean own, boolean hidden, boolean thirdPerson) {
        if (hidden || own && !thirdPerson) {
            return false;
        }
        switch (kind) {
            case 0: {
                return look.players;
            }
            case 1: {
                return look.mobs;
            }
            case 2: {
                return look.items;
            }
            case 3: {
                return look.projectiles;
            }
        }
        return false;
    }

    static boolean near(double centerX, double centerY, double centerZ) {
        return centerX * centerX + centerY * centerY + centerZ * centerZ <= 4096.0;
    }

    @Override
    public void box(int kind, boolean own, boolean hidden, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        if (this.boxes >= 160 || !Hitboxes.shown(this.look, kind, own, hidden, this.thirdPerson)) {
            return;
        }
        float x0 = (float)(minX - this.cameraX);
        float x1 = (float)(maxX - this.cameraX);
        float y0 = (float)(minY - this.cameraY);
        float y1 = (float)(maxY - this.cameraY);
        float z0 = (float)(minZ - this.cameraZ);
        float z1 = (float)(maxZ - this.cameraZ);
        if (!Hitboxes.near((double)(x0 + x1) * 0.5, (double)(y0 + y1) * 0.5, (double)(z0 + z1) * 0.5)) {
            return;
        }
        ++this.boxes;
        float half = (float)this.look.width * 0.0011f * 0.5f;
        int color = this.look.color;
        this.line(x0, y0, z0, x1, y0, z0, half, color);
        this.line(x0, y0, z1, x1, y0, z1, half, color);
        this.line(x0, y1, z0, x1, y1, z0, half, color);
        this.line(x0, y1, z1, x1, y1, z1, half, color);
        this.line(x0, y0, z0, x0, y0, z1, half, color);
        this.line(x1, y0, z0, x1, y0, z1, half, color);
        this.line(x0, y1, z0, x0, y1, z1, half, color);
        this.line(x1, y1, z0, x1, y1, z1, half, color);
        this.line(x0, y0, z0, x0, y1, z0, half, color);
        this.line(x1, y0, z0, x1, y1, z0, half, color);
        this.line(x0, y0, z1, x0, y1, z1, half, color);
        this.line(x1, y0, z1, x1, y1, z1, half, color);
    }

    private void line(float ax, float ay, float az, float bx, float by, float bz, float half, int color) {
        this.mesh.edge(ax, ay, az, bx, by, bz, half, 0.003f, color, 1.0f);
    }
}

