/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.millida.core.hosting.Hosting;
import net.millida.core.hosting.HostingStatus;
import net.millida.core.i18n.Lang;

public final class HostingText {
    public static final int TEXT = -1;
    public static final int MUTED = -6250336;
    public static final int BAR_BACK = -14013910;
    static final String DOT = " \u00b7 ";

    private HostingText() {
    }

    public static String row(Hosting.Server server) {
        String core;
        StringBuilder out = new StringBuilder(Lang.tr(HostingStatus.key(server.status)));
        if ("RUNNING".equals(server.status)) {
            out.append(DOT).append(HostingText.players(server.online, server.slots));
        }
        if (!(core = HostingText.core(server)).isEmpty()) {
            out.append(DOT).append(core);
        }
        if (!server.owner) {
            out.append(DOT).append(Lang.tr("hosting.row.shared"));
        }
        return out.toString();
    }

    public static String status(Hosting.Server server, boolean waitingToJoin) {
        StringBuilder out = new StringBuilder(waitingToJoin && !"RUNNING".equals(server.status) ? Lang.tr("hosting.status.waiting") : Lang.tr(HostingStatus.key(server.status)));
        if (server.pendingRestart && "RUNNING".equals(server.status)) {
            out.append(DOT).append(Lang.tr("hosting.row.pending"));
        }
        if (server.minutesLeft >= 0) {
            out.append(DOT).append(Lang.tr("hosting.free_left", server.minutesLeft));
        }
        return out.toString();
    }

    public static String core(Hosting.Server server) {
        String core;
        String string = core = server.core == null || server.core.isEmpty() ? "" : HostingText.coreName(server.core);
        if (server.version == null || server.version.isEmpty() || "latest".equals(server.version)) {
            return core;
        }
        return core.isEmpty() ? server.version : core + " " + server.version;
    }

    public static String coreName(String core) {
        if ("neoforge".equals(core)) {
            return "NeoForge";
        }
        if (core == null || core.isEmpty()) {
            return "?";
        }
        return Character.toUpperCase(core.charAt(0)) + core.substring(1);
    }

    public static String players(int online, int slots) {
        return slots > 0 ? online + "/" + slots : String.valueOf(online);
    }

    public static String percent(double share) {
        return Math.round(share * 100.0) + "%";
    }

    public static String memory(Hosting.Stats stats) {
        return HostingText.gigabytes(stats.memoryUsedMb) + " / " + HostingText.gigabytes(stats.memoryLimitMb);
    }

    static String gigabytes(int mb) {
        if (mb < 1024) {
            return mb + " " + Lang.tr("hosting.unit.mb");
        }
        double gb = (double)Math.round((double)mb / 102.4) / 10.0;
        String text = gb == Math.rint(gb) ? String.valueOf((long)gb) : String.valueOf(gb);
        return text + " " + Lang.tr("hosting.unit.gb");
    }

    public static int bar(double share) {
        if (share >= 0.9) {
            return -1750963;
        }
        if (share >= 0.7) {
            return -10166;
        }
        return -10826138;
    }

    public static int filled(double share, int width) {
        if (share <= 0.0 || width <= 0) {
            return 0;
        }
        return Math.max(1, Math.min(width, (int)Math.round(share * (double)width)));
    }

    public static String backup(Hosting.Backup backup, TimeZone zone) {
        SimpleDateFormat format = new SimpleDateFormat("dd.MM HH:mm", Locale.ROOT);
        format.setTimeZone(zone);
        StringBuilder out = new StringBuilder(backup.createdAt > 0L ? format.format(new Date(backup.createdAt)) : "--");
        if (backup.sizeMb > 0) {
            out.append(DOT).append(HostingText.gigabytes(backup.sizeMb));
        }
        out.append(DOT).append(Lang.tr("auto".equals(backup.kind) ? "hosting.backup.auto" : "hosting.backup.manual"));
        if (backup.pending()) {
            out.append(DOT).append(Lang.tr("hosting.backup.pending"));
        } else if (backup.failed()) {
            out.append(DOT).append(Lang.tr("hosting.backup.failed"));
        }
        return out.toString();
    }

    public static String fit(String text, int max, Width width) {
        int end;
        if (text == null || width.of(text) <= max) {
            return text == null ? "" : text;
        }
        String dots = "\u2026";
        for (end = text.length(); end > 0 && width.of(text.substring(0, end) + dots) > max; --end) {
        }
        return text.substring(0, end) + dots;
    }

    public static interface Width {
        public int of(String var1);
    }
}

