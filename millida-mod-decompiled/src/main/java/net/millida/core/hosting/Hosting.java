/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class Hosting {
    public static final String CONTROL = "control";
    public static final String CONSOLE = "console";
    public static final String PLAYERS = "players";
    public static final String BACKUPS = "backups";

    private Hosting() {
    }

    public static final class Live {
        public final Server server;
        public final Stats stats;
        public final List<Player> players;

        public Live(Server server, Stats stats, List<Player> players) {
            this.server = server;
            this.stats = stats;
            this.players = players;
        }
    }

    public static final class Backup {
        public final String id;
        public final String kind;
        public final int sizeMb;
        public final String status;
        public final long createdAt;
        public final boolean locked;

        public Backup(String id, String kind, int sizeMb, String status, long createdAt, boolean locked) {
            this.id = id;
            this.kind = kind;
            this.sizeMb = sizeMb;
            this.status = status;
            this.createdAt = createdAt;
            this.locked = locked;
        }

        public boolean pending() {
            return "pending".equals(this.status);
        }

        public boolean failed() {
            return "failed".equals(this.status);
        }
    }

    public static final class Member {
        public final String id;
        public final String nickname;
        public final String role;
        public final boolean banned;

        public Member(String id, String nickname, String role, boolean banned) {
            this.id = id;
            this.nickname = nickname;
            this.role = role;
            this.banned = banned;
        }

        public boolean ownerRow() {
            return "OWNER".equals(this.role);
        }
    }

    public static final class Player {
        public final String name;
        public final int ping;

        public Player(String name, int ping) {
            this.name = name;
            this.ping = ping;
        }
    }

    public static final class Stats {
        public final boolean running;
        public final int memoryUsedMb;
        public final int memoryLimitMb;
        public final double cpuPercent;
        public final double cpuCores;
        public final int diskUsedMb;
        public final int diskLimitMb;

        public Stats(boolean running, int memoryUsedMb, int memoryLimitMb, double cpuPercent, double cpuCores, int diskUsedMb, int diskLimitMb) {
            this.running = running;
            this.memoryUsedMb = memoryUsedMb;
            this.memoryLimitMb = memoryLimitMb;
            this.cpuPercent = cpuPercent;
            this.cpuCores = cpuCores;
            this.diskUsedMb = diskUsedMb;
            this.diskLimitMb = diskLimitMb;
        }

        public double cpuShare() {
            double cores = this.cpuCores > 0.0 ? this.cpuCores : 1.0;
            return Stats.clamp(this.cpuPercent / (cores * 100.0));
        }

        public double memoryShare() {
            return this.memoryLimitMb > 0 ? Stats.clamp((double)this.memoryUsedMb / (double)this.memoryLimitMb) : 0.0;
        }

        public double diskShare() {
            return this.diskLimitMb > 0 ? Stats.clamp((double)this.diskUsedMb / (double)this.diskLimitMb) : 0.0;
        }

        private static double clamp(double value) {
            return value < 0.0 ? 0.0 : (value > 1.0 ? 1.0 : value);
        }
    }

    public static final class Server {
        public final String id;
        public final String name;
        public final String address;
        public final String status;
        public final int online;
        public final int slots;
        public final String core;
        public final String version;
        public final String planName;
        public final boolean free;
        public final boolean backupsAllowed;
        public final boolean owner;
        public final Set<String> permissions;
        public final String crashReason;
        public final boolean wakesOnJoin;
        public final boolean pendingRestart;
        public final int minutesLeft;
        public final List<Member> members;

        public Server(String id, String name, String address, String status, int online, int slots, String core, String version, String planName, boolean free, boolean backupsAllowed, boolean owner, Set<String> permissions, String crashReason, boolean wakesOnJoin, boolean pendingRestart, int minutesLeft, List<Member> members) {
            this.id = id;
            this.name = name;
            this.address = address;
            this.status = status;
            this.online = online;
            this.slots = slots;
            this.core = core;
            this.version = version;
            this.planName = planName;
            this.free = free;
            this.backupsAllowed = backupsAllowed;
            this.owner = owner;
            this.permissions = Collections.unmodifiableSet(permissions);
            this.crashReason = crashReason;
            this.wakesOnJoin = wakesOnJoin;
            this.pendingRestart = pendingRestart;
            this.minutesLeft = minutesLeft;
            this.members = Collections.unmodifiableList(members);
        }

        public boolean can(String permission) {
            return this.owner || this.permissions.contains(permission);
        }

        Server withStatus(String newStatus, int newOnline) {
            return new Server(this.id, this.name, this.address, newStatus, newOnline, this.slots, this.core, this.version, this.planName, this.free, this.backupsAllowed, this.owner, this.permissions, this.crashReason, this.wakesOnJoin, this.pendingRestart, this.minutesLeft, this.members);
        }

        Server withMembers(List<Member> list) {
            return new Server(this.id, this.name, this.address, this.status, this.online, this.slots, this.core, this.version, this.planName, this.free, this.backupsAllowed, this.owner, this.permissions, this.crashReason, this.wakesOnJoin, this.pendingRestart, this.minutesLeft, list);
        }
    }
}

