/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.visual.fx.FxRarity;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class DropLabelBoard {
    public static final int MAX = 32;
    static final int SCAN_MAX = 96;
    private final double[] scan = new double[576];
    private final String[] scanIds = new String[96];
    private final double[] x = new double[32];
    private final double[] y = new double[32];
    private final double[] z = new double[32];
    private final double[] distance = new double[32];
    private final int[] tier = new int[32];
    private final String[] id = new String[32];
    private final String[] label = new String[32];
    private int count;

    public int refresh(WorldProbe probe, double px, double py, double pz, double radius, int minTier, int limit) {
        this.count = 0;
        if (probe == null) {
            return 0;
        }
        int cap = Math.max(1, Math.min(32, limit));
        int found = Math.min(96, probe.things(px, py, pz, radius, this.scan, this.scanIds));
        for (int i = 0; i < found; ++i) {
            double dz;
            double dy;
            double dx;
            double d;
            int slot;
            int itemTier;
            int at = i * 6;
            if ((int)this.scan[at] != 1 || (itemTier = FxRarity.tier((int)this.scan[at + 4], this.scanIds[i])) < minTier || (slot = this.place(d = (dx = this.scan[at + 1] - px) * dx + (dy = this.scan[at + 2] - py) * dy + (dz = this.scan[at + 3] - pz) * dz, cap)) < 0) continue;
            this.x[slot] = this.scan[at + 1];
            this.y[slot] = this.scan[at + 2];
            this.z[slot] = this.scan[at + 3];
            this.distance[slot] = Math.sqrt(d);
            this.tier[slot] = itemTier;
            this.id[slot] = this.scanIds[i];
            String shown = probe.itemName((int)this.scan[at + 5]);
            this.label[slot] = shown == null || shown.isEmpty() ? DropLabelBoard.name(this.scanIds[i]) : shown;
        }
        return this.count;
    }

    private int place(double d, int cap) {
        int last;
        int at;
        for (at = this.count; at > 0 && this.distance[at - 1] * this.distance[at - 1] > d; --at) {
        }
        if (at >= cap) {
            return -1;
        }
        for (int i = last = Math.min(this.count, cap - 1); i > at; --i) {
            this.x[i] = this.x[i - 1];
            this.y[i] = this.y[i - 1];
            this.z[i] = this.z[i - 1];
            this.distance[i] = this.distance[i - 1];
            this.tier[i] = this.tier[i - 1];
            this.id[i] = this.id[i - 1];
            this.label[i] = this.label[i - 1];
        }
        if (this.count < cap) {
            ++this.count;
        }
        return at;
    }

    public int size() {
        return this.count;
    }

    public double x(int i) {
        return this.x[i];
    }

    public double y(int i) {
        return this.y[i];
    }

    public double z(int i) {
        return this.z[i];
    }

    public double distance(int i) {
        return this.distance[i];
    }

    public int tier(int i) {
        return this.tier[i];
    }

    public String label(int i) {
        return this.label[i];
    }

    public void clear() {
        this.count = 0;
    }

    public static String name(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return "";
        }
        String plain = HudSnapshot.itemId(itemId);
        String bare = plain.substring(plain.indexOf(58) + 1);
        StringBuilder out = new StringBuilder(bare.length());
        boolean start = true;
        for (int i = 0; i < bare.length(); ++i) {
            char c = bare.charAt(i);
            if (c == '_' || c == '/' || c == '.') {
                out.append(' ');
                start = true;
                continue;
            }
            out.append(start ? Character.toUpperCase(c) : Character.toLowerCase(c));
            start = false;
        }
        return out.toString();
    }
}

