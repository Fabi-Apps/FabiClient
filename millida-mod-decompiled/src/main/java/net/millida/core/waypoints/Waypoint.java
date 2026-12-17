/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.util.Locale;

public final class Waypoint {
    public final String id;
    public final String name;
    public final double x;
    public final double y;
    public final double z;
    public final int color;
    public final Kind kind;
    public final long createdAt;
    public final boolean visible;

    public Waypoint(String id, String name, double x, double y, double z, int color, Kind kind, long createdAt, boolean visible) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color | 0xFF000000;
        this.kind = kind == null ? Kind.MANUAL : kind;
        this.createdAt = createdAt;
        this.visible = visible;
    }

    public Waypoint named(String value) {
        return new Waypoint(this.id, value, this.x, this.y, this.z, this.color, this.kind, this.createdAt, this.visible);
    }

    public Waypoint colored(int value) {
        return new Waypoint(this.id, this.name, this.x, this.y, this.z, value, this.kind, this.createdAt, this.visible);
    }

    public Waypoint shown(boolean value) {
        return new Waypoint(this.id, this.name, this.x, this.y, this.z, this.color, this.kind, this.createdAt, value);
    }

    public double centerX() {
        return Math.floor(this.x) + 0.5;
    }

    public double centerZ() {
        return Math.floor(this.z) + 0.5;
    }

    public double distanceTo(double px, double py, double pz) {
        double dx = this.x - px;
        double dy = this.y - py;
        double dz = this.z - pz;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static enum Kind {
        MANUAL,
        DEATH,
        SPAWN;


        public static Kind parse(String raw) {
            if (raw != null) {
                for (Kind kind : Kind.values()) {
                    if (!kind.name().equalsIgnoreCase(raw)) continue;
                    return kind;
                }
            }
            return MANUAL;
        }

        public String id() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}

