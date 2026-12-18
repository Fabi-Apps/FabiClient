/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_2371
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_4174
 *  net.minecraft.class_437
 *  net.minecraft.class_5348
 *  net.minecraft.class_9288
 *  net.minecraft.class_9334
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.tooltip.ContainerGrid;
import net.millida.core.hud.tooltip.TooltipFrame;
import net.millida.core.hud.tooltip.TooltipLines;
import net.millida.core.hud.tooltip.Tooltips;
import net.millida.mod.ui.HudTooltipPanel;
import net.minecraft.class_1799;
import net.minecraft.class_2371;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4174;
import net.minecraft.class_437;
import net.minecraft.class_5348;
import net.minecraft.class_9288;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudTooltips {
    private static final int SLOTS = 27;

    private HudTooltips() {
    }

    public static List<class_2561> lines(class_1799 stack, List<class_2561> lines, boolean advanced) {
        TooltipFrame.seen(stack.method_7932().name(), stack.method_7942(), System.currentTimeMillis());
        if (lines == null || lines.isEmpty() || !Tooltips.linesWanted()) {
            return lines;
        }
        class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
        List<TooltipLines.Line> extra = Tooltips.lines(stack.method_7963() ? stack.method_7936() : 0, stack.method_7919(), advanced, food != null, food == null ? 0 : food.comp_2491(), food == null ? 0.0f : food.comp_2492());
        if (extra.isEmpty()) {
            return lines;
        }
        ArrayList<class_2561> grown = new ArrayList<class_2561>(lines);
        for (TooltipLines.Line line : extra) {
            grown.add((class_2561)class_2561.method_43470((String)line.text).method_54663(line.rgb));
        }
        return grown;
    }

    public static void frame(Object graphics, int x, int y, int width, int height) {
        if (TooltipFrame.wanted(System.currentTimeMillis())) {
            HudTooltipPanel.frame(graphics, class_310.method_1551().field_1772, x, y, width, height);
        }
    }

    public static void panel(Object graphics, class_1799 stack, int mouseX, int mouseY, boolean shiftDown) {
        if (stack.method_7960() || !Tooltips.previewWanted(shiftDown)) {
            return;
        }
        class_9288 contents = (class_9288)stack.method_58694(class_9334.field_49622);
        if (contents == null) {
            return;
        }
        class_2371 items = class_2371.method_10213((int)27, (Object)class_1799.field_8037);
        contents.method_57492(items);
        int last = -1;
        for (int slot = 0; slot < 27; ++slot) {
            if (((class_1799)items.get(slot)).method_7960()) continue;
            last = slot;
        }
        if (last < 0) {
            return;
        }
        class_310 client = class_310.method_1551();
        List tip = class_437.method_25408((class_310)client, (class_1799)stack);
        int width = 0;
        for (Object lineIter : (tip)) {
            class_2561 line = (class_2561)lineIter;
            width = Math.max(width, client.field_1772.method_27525((class_5348)line));
        }
        ContainerGrid.Layout layout = Tooltips.preview(last, 27, mouseX, mouseY, width, tip.size(), client.method_22683().method_4486(), client.method_22683().method_4502());
        HudTooltipPanel.render(graphics, client.field_1772, (List<class_1799>)items, layout);
    }
}

