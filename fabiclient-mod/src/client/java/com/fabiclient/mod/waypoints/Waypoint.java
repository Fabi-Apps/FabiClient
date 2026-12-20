package com.fabiclient.mod.waypoints;

import java.util.UUID;

public final class Waypoint {
    public String id;
    public String name;
    public String scope;     // ej. "server:play.ejemplo.net" o "local:MiMundo"
    public String dimension; // ej. "minecraft:overworld"
    public double x;
    public double y;
    public double z;
    public int color;
    public boolean visible = true;
    public long createdAt;

    public Waypoint() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = System.currentTimeMillis();
    }

    public Waypoint(String name, String scope, String dimension, double x, double y, double z, int color) {
        this();
        this.name = name;
        this.scope = scope;
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
    }

    public double distanceTo(double px, double py, double pz) {
        double dx = px - x;
        double dy = py - y;
        double dz = pz - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
