/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  net.minecraft.class_481
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import net.millida.core.hud.inventory.HotbarKeys;
import net.millida.core.hud.inventory.InventorySearch;
import net.millida.core.hud.inventory.InventoryTools;
import net.millida.core.hud.inventory.ItemFilter;
import net.millida.core.hud.inventory.SlotRarity;
import net.millida.core.hud.inventory.SlotView;
import net.millida.core.hud.inventory.XpColors;
import net.millida.mod.ui.PoseScale;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_5250;
import net.minecraft.class_5348;

public final class HudSlotLook {
    private static final int CREATIVE_TABS = 28;
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static final float OVER_ITEMS = 350.0f;
    private static final int SLOT = 16;
    private static final int HOTBAR_CELL = 1;
    private static final int XP_HALF_WIDTH = 91;
    private static final int XP_FROM_BOTTOM = 29;
    private static final int LEVEL_FROM_BOTTOM = 35;
    private static final int OUTLINE = -16777216;

    private HudSlotLook() {
    }

    public static void slotBehind(Object graphics, class_1735 slot) {
        class_1799 stack = slot.method_7677();
        if (stack.method_7960() || !SlotRarity.wanted(false)) {
            return;
        }
        class_310 client = class_310.method_1551();
        SlotRarity.paint(PAINT.bind((class_332)graphics, client.field_1772), slot.field_7873, slot.field_7872, slot.field_7873 + 16, slot.field_7872 + 16, HudSlotLook.rarity(stack));
        PAINT.flush();
    }

    public static void slotOver(Object graphics, class_1735 slot) {
        InventorySearch.Verdict verdict;
        class_437 screen = HudSlotLook.searchable();
        if (screen == null || !InventorySearch.filtering(screen)) {
            return;
        }
        class_310 client = class_310.method_1551();
        class_1799 stack = slot.method_7677();
        InventorySearch.Verdict verdict2 = verdict = stack.method_7960() ? InventorySearch.check(null, null) : InventorySearch.check(stack, lore -> HudSlotLook.describe(client, stack, lore));
        if (verdict == InventorySearch.Verdict.NONE) {
            return;
        }
        class_332 drawing = (class_332)graphics;
        PoseScale.push(drawing);
        PoseScale.lift(drawing, 350.0f);
        InventorySearch.paintSlot(PAINT.bind(drawing, client.field_1772), slot.field_7873, slot.field_7872, verdict);
        PAINT.flush();
        PoseScale.pop(drawing);
    }

    public static void searchField(Object graphics, Object screen, int left, int top, int width) {
        if (!(screen instanceof class_465)) {
            return;
        }
        class_310 client = class_310.method_1551();
        class_332 drawing = (class_332)graphics;
        PoseScale.push(drawing);
        PoseScale.lift(drawing, 350.0f);
        InventorySearch.paintField(PAINT.bind(drawing, client.field_1772), screen, left, screen instanceof class_481 ? top - 28 : top, width, System.currentTimeMillis());
        PAINT.flush();
        PoseScale.pop(drawing);
    }

    public static void sendClick(int containerId, int slot, int button, int type) {
        class_310 client = class_310.method_1551();
        if (client.field_1761 == null || client.field_1724 == null) {
            return;
        }
        client.field_1761.method_2906(containerId, slot, button, type == 1 ? class_1713.field_7794 : class_1713.field_7790, (class_1657)client.field_1724);
    }

    public static void tools(Object graphics, SlotView view, int left, int top, int mouseX, int mouseY) {
        class_310 client = class_310.method_1551();
        class_332 drawing = (class_332)graphics;
        PoseScale.push(drawing);
        PoseScale.lift(drawing, 350.0f);
        InventoryTools.paint(PAINT.bind(drawing, client.field_1772), view, left, top, mouseX, mouseY, InventoryTools.busy());
        PAINT.flush();
        PoseScale.pop(drawing);
    }

    public static boolean key(int key, int mods) {
        class_437 screen = HudSlotLook.searchable();
        return screen != null && InventorySearch.onKey(screen, key, mods, screen.method_25399() instanceof class_342);
    }

    public static boolean typed(int codepoint) {
        class_437 screen = HudSlotLook.searchable();
        return screen != null && InventorySearch.onChar(screen, codepoint);
    }

    public static boolean click(double x, double y, int button) {
        class_437 screen = HudSlotLook.searchable();
        return screen != null && InventorySearch.onClick(screen, x, y, button);
    }

    private static class_437 searchable() {
        class_437 screen = class_310.method_1551().field_1755;
        if (!(screen instanceof class_465)) {
            return null;
        }
        return screen;
    }

    public static void hotbarBehind(Object graphics, int x, int y, class_1799 stack) {
        if (stack == null || stack.method_7960() || !SlotRarity.wanted(true)) {
            return;
        }
        class_310 client = class_310.method_1551();
        SlotRarity.paint(PAINT.bind((class_332)graphics, client.field_1772), x - 1, y - 1, x + 16 + 1, y + 16 + 1, HudSlotLook.rarity(stack));
        PAINT.flush();
    }

    public static void hotbarOver(Object graphics, int x, int y, int seed) {
        int slot = seed - 1;
        if (!HotbarKeys.shown() || slot < 0 || slot >= 9) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (client.field_1690 == null || slot >= client.field_1690.field_1852.length) {
            return;
        }
        String name = client.field_1690.field_1852[slot].method_16007().getString();
        class_332 drawing = (class_332)graphics;
        PoseScale.push(drawing);
        PoseScale.lift(drawing, 350.0f);
        HotbarKeys.paint(PAINT.bind(drawing, client.field_1772), x - 1, y - 1, slot, name);
        PAINT.flush();
        PoseScale.pop(drawing);
    }

    public static void xpBar(Object graphics) {
        HudSlotLook.xpBar(graphics, ((class_332)graphics).method_51421() / 2 - 91);
    }

    public static void xpBar(Object graphics, int left) {
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null || !XpColors.recolors()) {
            return;
        }
        class_332 drawing = (class_332)graphics;
        XpColors.paintBar(PAINT.bind(drawing, client.field_1772), left, drawing.method_51443() - 29, client.field_1724.field_7510, System.currentTimeMillis());
        PAINT.flush();
    }

    public static int xpLevelColor(int vanilla) {
        return XpColors.levelColor(vanilla, System.currentTimeMillis());
    }

    public static void xpLevel(Object graphics, class_327 font, int level) {
        class_332 drawing = (class_332)graphics;
        class_5250 text = class_2561.method_43469((String)"gui.experience.level", (Object[])new Object[]{level});
        int x = (drawing.method_51421() - font.method_27525((class_5348)text)) / 2;
        int y = drawing.method_51443() - 35;
        drawing.method_51439(font, (class_2561)text, x + 1, y, -16777216, false);
        drawing.method_51439(font, (class_2561)text, x - 1, y, -16777216, false);
        drawing.method_51439(font, (class_2561)text, x, y + 1, -16777216, false);
        drawing.method_51439(font, (class_2561)text, x, y - 1, -16777216, false);
        drawing.method_51439(font, (class_2561)text, x, y, HudSlotLook.xpLevelColor(-8323296), false);
    }

    private static String rarity(class_1799 stack) {
        return SlotRarity.of(stack.method_7932().name(), stack.method_7942());
    }

    static String describe(class_310 client, class_1799 stack, boolean lore) {
        String name = stack.method_7964().getString();
        String id = stack.method_7909().method_7876();
        if (!lore) {
            return ItemFilter.haystack(name, id);
        }
        ArrayList<String> parts = new ArrayList<String>();
        parts.add(name);
        parts.add(id);
        try {
            for (class_2561 line : class_437.method_25408((class_310)client, (class_1799)stack)) {
                parts.add(line.getString());
            }
        }
        catch (RuntimeException unreadable) {
            return ItemFilter.haystack(name, id);
        }
        return ItemFilter.haystack(parts.toArray(new String[0]));
    }
}

