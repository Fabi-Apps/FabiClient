/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.tooltip;

import java.util.Collections;
import java.util.List;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.tooltip.ContainerGrid;
import net.millida.core.hud.tooltip.TooltipLines;

public final class Tooltips {
    private Tooltips() {
    }

    public static boolean linesWanted() {
        return HudHooks.active("tooltip_info");
    }

    public static List<TooltipLines.Line> lines(int maxDamage, int damage, boolean advanced, boolean edible, int nutrition, float saturation) {
        ModuleState state;
        ModuleState moduleState = state = Tooltips.linesWanted() ? HudHooks.state("tooltip_info") : null;
        if (state == null) {
            return Collections.emptyList();
        }
        return TooltipLines.build(state.bool("durability"), state.bool("food"), maxDamage, damage, advanced, edible, nutrition, saturation);
    }

    public static boolean previewWanted(boolean shiftDown) {
        if (!HudHooks.active("container_preview")) {
            return false;
        }
        return shiftDown || !HudHooks.bool("container_preview", "shift");
    }

    public static ContainerGrid.Layout preview(int lastUsed, int slots, int mouseX, int mouseY, int tipWidth, int tipLines, int screenWidth, int screenHeight) {
        int rows = ContainerGrid.rows(lastUsed, slots, HudHooks.bool("container_preview", "compact"));
        return ContainerGrid.place(rows, mouseX, mouseY, tipWidth, tipLines, screenWidth, screenHeight);
    }
}

