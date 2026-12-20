package com.fabiclient.mod.ui;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ToastOverlay {
    private record Toast(String title, String detail, int accent, long createdAt, long durationMs) {}

    private static final Deque<Toast> QUEUE = new ArrayDeque<>();

    private ToastOverlay() {}

    public static synchronized void push(String title, String detail, int accent) {
        if (QUEUE.size() >= 4) QUEUE.pollFirst();
        QUEUE.addLast(new Toast(title == null ? "" : title, detail == null ? "" : detail, accent, System.currentTimeMillis(), 2600L));
    }

    public static synchronized void render(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette) {
        if (QUEUE.isEmpty()) return;
        long now = System.currentTimeMillis();
        QUEUE.removeIf(t -> now - t.createdAt > t.durationMs);
        if (QUEUE.isEmpty()) return;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int y = sh - 46;
        for (Toast t : QUEUE) {
            long age = now - t.createdAt;
            float alpha = 1f;
            if (age < 160L) alpha = age / 160f;
            else if (age > t.durationMs - 260L) alpha = Math.max(0f, (t.durationMs - age) / 260f);

            int tw = Math.max(mc.font.width(t.title), mc.font.width(t.detail));
            int w = Math.max(130, Math.min(260, tw + 22));
            int x = sw - w - 12;
            int h = t.detail.isEmpty() ? 22 : 32;

            UiGfx.panel(gfx, x, y - h, w, h, ThemeManager.withAlpha(palette.panelBg(), alpha), ThemeManager.withAlpha(palette.border(), alpha), palette.pixel());
            gfx.fill(x, y - h + 2, x + 3, y - 2, ThemeManager.withAlpha(t.accent, alpha));
            gfx.drawString(mc.font, t.title, x + 9, y - h + 5, ThemeManager.withAlpha(palette.text(), alpha), false);
            if (!t.detail.isEmpty()) {
                gfx.drawString(mc.font, t.detail, x + 9, y - h + 17, ThemeManager.withAlpha(palette.muted(), alpha), false);
            }
            y -= h + 6;
        }
    }
}
