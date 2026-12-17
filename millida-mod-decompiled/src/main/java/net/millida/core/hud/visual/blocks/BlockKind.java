/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

public enum BlockKind {
    DOOR("doors", 280L, true, true),
    TRAPDOOR("trapdoors", 240L, true, true),
    GATE("gates", 260L, true, true),
    LEVER("levers", 170L, true, true),
    BUTTON("buttons", 130L, true, true),
    BARREL("barrels", 220L, false, false),
    PLACE("place", 170L, false, false),
    BREAK("breaking", 150L, true, false);

    private final String option;
    private final long baseMillis;
    private final boolean drawsOld;
    private final boolean hides;

    private BlockKind(String option, long baseMillis, boolean drawsOld, boolean hides) {
        this.option = option;
        this.baseMillis = baseMillis;
        this.drawsOld = drawsOld;
        this.hides = hides;
    }

    public String option() {
        return this.option;
    }

    public long baseMillis() {
        return this.baseMillis;
    }

    public boolean drawsOld() {
        return this.drawsOld;
    }

    public boolean hides() {
        return this.hides;
    }

    public boolean swaps() {
        return this == DOOR || this == TRAPDOOR || this == GATE || this == LEVER || this == BUTTON;
    }

    public boolean split() {
        return this == GATE || this == LEVER;
    }

    public long millis(int speedPercent) {
        int speed = Math.max(25, Math.min(400, speedPercent));
        return Math.max(40L, this.baseMillis * 100L / (long)speed);
    }
}

