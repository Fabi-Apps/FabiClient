/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import net.millida.core.hosting.Hosting;

public final class HostingStatus {
    public static final String SLEEPING = "SLEEPING";
    public static final String QUEUED = "QUEUED";
    public static final String STARTING = "STARTING";
    public static final String RUNNING = "RUNNING";
    public static final String STOPPING = "STOPPING";
    public static final String MIGRATING = "MIGRATING";
    public static final String CRASHED = "CRASHED";
    public static final String ARCHIVED = "ARCHIVED";
    public static final String SUSPENDED = "SUSPENDED";
    public static final int GREEN = -10826138;
    public static final int YELLOW = -10166;
    public static final int RED = -1750963;
    public static final int GREY = -7697782;

    private HostingStatus() {
    }

    public static int dot(String status) {
        if (RUNNING.equals(status)) {
            return -10826138;
        }
        if (STARTING.equals(status) || STOPPING.equals(status) || QUEUED.equals(status) || MIGRATING.equals(status)) {
            return -10166;
        }
        if (CRASHED.equals(status) || SUSPENDED.equals(status)) {
            return -1750963;
        }
        return -7697782;
    }

    public static String key(String status) {
        if (RUNNING.equals(status)) {
            return "hosting.status.running";
        }
        if (STARTING.equals(status) || QUEUED.equals(status)) {
            return "hosting.status.starting";
        }
        if (STOPPING.equals(status)) {
            return "hosting.status.stopping";
        }
        if (MIGRATING.equals(status)) {
            return "hosting.status.migrating";
        }
        if (CRASHED.equals(status)) {
            return "hosting.status.crashed";
        }
        if (SUSPENDED.equals(status)) {
            return "hosting.status.suspended";
        }
        if (ARCHIVED.equals(status)) {
            return "hosting.status.archived";
        }
        return "hosting.status.off";
    }

    public static boolean canStart(String status) {
        return SLEEPING.equals(status) || CRASHED.equals(status) || ARCHIVED.equals(status);
    }

    public static boolean canStop(String status) {
        return RUNNING.equals(status) || STARTING.equals(status) || QUEUED.equals(status);
    }

    public static boolean canRestart(String status) {
        return RUNNING.equals(status);
    }

    public static boolean moving(String status) {
        return STARTING.equals(status) || STOPPING.equals(status) || QUEUED.equals(status) || MIGRATING.equals(status);
    }

    public static boolean joinable(Hosting.Server server) {
        if (RUNNING.equals(server.status)) {
            return true;
        }
        return SLEEPING.equals(server.status) && server.wakesOnJoin;
    }

    public static boolean blocked(String status) {
        return SUSPENDED.equals(status);
    }
}

