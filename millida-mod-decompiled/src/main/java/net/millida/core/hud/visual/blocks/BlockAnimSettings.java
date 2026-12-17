/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import java.util.EnumSet;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.blocks.BlockKind;

public final class BlockAnimSettings {
    public static final String SHULKERS = "shulkers";
    public static final String LANTERNS = "lanterns";
    public static final String SWAY = "sway";
    public static final String SPEED = "speed";
    public static final String RADIUS = "radius";
    final Set<BlockKind> kinds = EnumSet.noneOf(BlockKind.class);
    boolean shulkers;
    boolean lanterns;
    float sway = 0.5f;
    int speed = 100;
    int radius = 16;

    public static BlockAnimSettings of(boolean everything) {
        BlockAnimSettings settings = new BlockAnimSettings();
        if (everything) {
            settings.kinds.addAll(EnumSet.allOf(BlockKind.class));
            settings.shulkers = true;
            settings.lanterns = true;
        }
        return settings;
    }

    public static BlockAnimSettings current() {
        if (!HudHooks.active("block_animations")) {
            return null;
        }
        ModuleState state = HudHooks.state("block_animations");
        if (state == null) {
            return null;
        }
        BlockAnimSettings settings = new BlockAnimSettings();
        for (BlockKind kind : BlockKind.values()) {
            if (!state.bool(kind.option())) continue;
            settings.kinds.add(kind);
        }
        settings.shulkers = state.bool(SHULKERS);
        settings.lanterns = state.bool(LANTERNS);
        settings.sway = (float)state.integer(SWAY) / 100.0f;
        settings.speed = state.integer(SPEED);
        settings.radius = state.integer(RADIUS);
        return settings;
    }

    public boolean wants(BlockKind kind) {
        return kind != null && this.kinds.contains((Object)kind);
    }

    public boolean shulkers() {
        return this.shulkers;
    }

    public boolean lanterns() {
        return this.lanterns && this.sway > 0.0f;
    }

    public float sway() {
        return this.sway;
    }

    public int speed() {
        return this.speed;
    }

    public int radius() {
        return this.radius;
    }

    public BlockAnimSettings with(int speedPercent, int radiusBlocks, float swayStrength) {
        this.speed = speedPercent;
        this.radius = radiusBlocks;
        this.sway = swayStrength;
        return this;
    }
}

