/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

import net.millida.core.hud.setting.Labeled;

public enum LightQuality implements Labeled
{
    LOW("\u042d\u043a\u043e\u043d\u043e\u043c\u043d\u043e", 4, 12, 4, 0.75),
    MEDIUM("\u0421\u0440\u0435\u0434\u043d\u0435", 2, 24, 8, 0.4),
    HIGH("\u041f\u043b\u0430\u0432\u043d\u043e", 1, 48, 16, 0.15);

    private final String label;
    public final int intervalTicks;
    public final int sources;
    public final int sectionsPerTick;
    public final double moveThreshold;

    private LightQuality(String label, int intervalTicks, int sources, int sectionsPerTick, double moveThreshold) {
        this.label = label;
        this.intervalTicks = intervalTicks;
        this.sources = sources;
        this.sectionsPerTick = sectionsPerTick;
        this.moveThreshold = moveThreshold;
    }

    @Override
    public String label() {
        return this.label;
    }

    public static LightQuality of(String stored) {
        for (LightQuality quality : LightQuality.values()) {
            if (!quality.name().equalsIgnoreCase(stored)) continue;
            return quality;
        }
        return MEDIUM;
    }
}

