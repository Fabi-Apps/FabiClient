/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.millida.core.cosmetics.live.LiveMotion;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshBone;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PartMatrix;
import net.millida.core.model.PlayerAnchor;

public final class PetCompanion {
    public static final float GROUND_Y = 24.0f;
    public static final float FLY_Y = -1.0f;
    public static final float HOME_SIDE = 15.0f;
    public static final float HOME_BACK = 5.0f;
    public static final float WALK_PIXELS_PER_SECOND = 69.0f;
    public static final float RUN_PIXELS_PER_SECOND = 150.0f;
    public static final float CATCH_UP = 1.3f;
    public static final float TELEPORT = 80.0f;
    public static final float ARRIVED = 1.5f;
    public static final float DASH_REACH = 40.0f;
    public static final long DASH_MILLIS = 900L;
    static final float TURN_RATE = 10.0f;
    static final float SLEEP_IN_RATE = 0.6f;
    static final float SLEEP_OUT_RATE = 3.0f;
    static final float HOP = 1.6f;
    static final float STRIDE_PIXELS = 3.0f;
    static final float MAX_STEP = 0.1f;
    private static final String[] FLYERS = new String[]{"bat", "ghast", "cherub", "bee", "fairy", "wisp", "phantom", "allay", "vex", "butterfly", "spirit", "ghost", "jelly", "angel"};
    private static final Map<GeometryMesh, float[]> BOTTOMS = new WeakHashMap<GeometryMesh, float[]>();
    private float x;
    private float z;
    private float yaw;
    private float stride;
    private float sleep;
    private boolean moving;
    private boolean placed;
    private long updatedAt = -1L;
    private long dashUntil;
    private float dashZ;

    public static boolean flies(String itemId) {
        if (itemId == null) {
            return false;
        }
        String id = itemId.toLowerCase(Locale.ROOT);
        for (String flyer : FLYERS) {
            if (!id.contains(flyer)) continue;
            return true;
        }
        return false;
    }

    public void dash(long now, float distanceBlocks) {
        float reach = Math.min(40.0f, Math.max(12.0f, distanceBlocks * 16.0f - 8.0f));
        this.dashZ = -reach;
        this.dashUntil = now + 900L;
    }

    public boolean dashing(long now) {
        return now < this.dashUntil;
    }

    public void update(LiveMotion motion, float side, boolean wantsSleep, long now) {
        float step = this.updatedAt < 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.updatedAt) / 1000.0f));
        this.updatedAt = now;
        float homeX = side * 15.0f;
        float homeZ = 5.0f;
        if (!this.placed) {
            this.x = homeX;
            this.z = homeZ;
            this.placed = true;
        }
        this.z += motion.speed() * 69.0f * step;
        boolean dashing = this.dashing(now);
        float targetX = dashing ? 0.0f : homeX;
        float targetZ = dashing ? this.dashZ : homeZ;
        float dx = targetX - this.x;
        float dz = targetZ - this.z;
        float distance = (float)Math.sqrt(dx * dx + dz * dz);
        float wantYaw = 0.0f;
        float travelled = 0.0f;
        if (distance > 80.0f) {
            this.x = targetX;
            this.z = targetZ;
            this.moving = false;
        } else if (distance > 1.5f) {
            float pace = dashing ? 150.0f : Math.max(34.5f, motion.speed() * 69.0f * 1.3f);
            travelled = Math.min(distance, pace * step);
            this.x += dx / distance * travelled;
            this.z += dz / distance * travelled;
            this.moving = true;
            wantYaw = (float)Math.atan2(-dx, -dz);
        } else {
            this.moving = false;
        }
        this.yaw += PetCompanion.wrap(wantYaw - this.yaw) * Math.min(1.0f, step * 10.0f);
        this.yaw = PetCompanion.wrap(this.yaw);
        this.stride += travelled / 3.0f * (float)Math.PI;
        if ((double)this.stride > 201.06192982974676) {
            this.stride -= 201.06194f;
        }
        boolean asleep = wantsSleep && !this.moving && !dashing;
        this.sleep += asleep ? Math.min(1.0f - this.sleep, step * 0.6f) : -Math.min(this.sleep, step * 3.0f);
    }

    public boolean moving() {
        return this.moving;
    }

    public float sleep() {
        return this.sleep;
    }

    public float x() {
        return this.x;
    }

    public float z() {
        return this.z;
    }

    public float yaw() {
        return this.yaw;
    }

    public float hop() {
        return this.moving ? Math.abs((float)Math.sin(this.stride)) * 1.6f : 0.0f;
    }

    public static PlayerAnchor carrier(GeometryMesh mesh) {
        PlayerAnchor found = null;
        for (MeshBone bone : mesh.bones()) {
            PlayerAnchor anchor = bone.anchor();
            if (anchor == null || anchor == PlayerAnchor.ROOT) continue;
            if (found != null && found != anchor) {
                return null;
            }
            found = anchor;
        }
        return found;
    }

    public void place(MeshPose pose, PlayerAnchor carrier, boolean flyer, float seconds) {
        float bottom = PetCompanion.bottom(pose.mesh(), carrier);
        float y = flyer ? -1.0f - bottom + (float)Math.sin(seconds * 2.2f) * 1.2f + this.sleep * 6.0f : 24.0f - bottom - this.hop() + this.sleep * 0.6f;
        float pitch = flyer ? 0.0f : this.sleep * 0.18f;
        pose.anchor(carrier, PartMatrix.of(this.x, y, this.z, pitch, this.yaw, 0.0f));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static float bottom(GeometryMesh mesh, PlayerAnchor carrier) {
        Map<GeometryMesh, float[]> map = BOTTOMS;
        synchronized (map) {
            float[] known = BOTTOMS.get(mesh);
            if (known != null && known[1] == (float)carrier.ordinal()) {
                return known[0];
            }
        }
        MeshPose probe = new MeshPose(mesh);
        probe.anchor(carrier, PartMatrix.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        probe.bake();
        float[] vertices = probe.vertices();
        float lowest = Float.NaN;
        int at = 0;
        while (at + 1 < vertices.length) {
            float y = vertices[at + 1];
            if (y != 0.0f || vertices[at] != 0.0f || vertices[at + 2] != 0.0f) {
                lowest = Float.isNaN(lowest) ? y : Math.max(lowest, y);
            }
            at += 8;
        }
        float pixels = Float.isNaN(lowest) ? 0.0f : lowest / 0.0625f;
        Map<GeometryMesh, float[]> map2 = BOTTOMS;
        synchronized (map2) {
            BOTTOMS.put(mesh, new float[]{pixels, carrier.ordinal()});
        }
        return pixels;
    }

    static float wrap(float radians) {
        double turn = Math.PI * 2;
        double value = (double)radians % turn;
        if (value > Math.PI) {
            value -= turn;
        } else if (value < -Math.PI) {
            value += turn;
        }
        return (float)value;
    }
}

