/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

final class Atlas {
    static final int SIZE = 512;
    private static final int GAP = 1;
    private static final Map<String, List<Page>> PAGES = new HashMap<String, List<Page>>();
    private static final List<Page> DIRTY = new ArrayList<Page>();
    private static Boolean supported;

    private Atlas() {
    }

    static synchronized boolean supported(HudCanvas canvas) {
        if (supported == null) {
            Object probe = Gfx.texture(canvas, "atlas.probe", 2, 2, new Gfx.Source(){

                @Override
                public int[] pixels() {
                    return new int[]{0, 0, 0, 0};
                }
            });
            supported = probe != null && canvas.imageRegion(probe, 0, 0, 1, 1, 2, 2, 0, 0, 1, 1, 0xFFFFFF);
        }
        return supported;
    }

    static synchronized Slot place(HudCanvas canvas, String font, int width, int height, int[] argb) {
        Page page;
        if (width + 1 > 512 || height + 1 > 512) {
            return null;
        }
        List<Page> pages = PAGES.get(font);
        if (pages == null) {
            pages = new ArrayList<Page>();
            PAGES.put(font, pages);
        }
        Page page2 = page = pages.isEmpty() ? null : pages.get(pages.size() - 1);
        if (page == null || !Atlas.fits(page, width, height)) {
            page = new Page("atlas." + font + "." + pages.size());
            pages.add(page);
        }
        if (page.cursorX + width + 1 > 512) {
            page.cursorX = 0;
            page.cursorY += page.shelf + 1;
            page.shelf = 0;
        }
        int u = page.cursorX;
        int v = page.cursorY;
        for (int row = 0; row < height; ++row) {
            System.arraycopy(argb, row * width, page.pixels, (v + row) * 512 + u, width);
        }
        page.cursorX += width + 1;
        page.shelf = Math.max(page.shelf, height);
        if (page.handle == null) {
            final Page created = page;
            page.handle = Gfx.texture(canvas, page.key, 512, 512, new Gfx.Source(){

                @Override
                public int[] pixels() {
                    return created.pixels;
                }
            });
            if (page.handle == null) {
                pages.remove(page);
                return null;
            }
        } else if (!page.dirty) {
            page.dirty = true;
            DIRTY.add(page);
        }
        return new Slot(page, u, v);
    }

    private static boolean fits(Page page, int width, int height) {
        if (page.cursorX + width + 1 <= 512) {
            return page.cursorY + Math.max(page.shelf, height) + 1 <= 512;
        }
        return page.cursorY + page.shelf + 1 + height + 1 <= 512;
    }

    static synchronized void flush(HudCanvas canvas) {
        if (DIRTY.isEmpty()) {
            return;
        }
        for (Page page : DIRTY) {
            page.dirty = false;
            canvas.textureUpdate(page.handle, page.key, 512, 512, page.pixels);
        }
        DIRTY.clear();
    }

    static synchronized void forget() {
        PAGES.clear();
        DIRTY.clear();
        supported = null;
    }

    static final class Page {
        final String key;
        final int[] pixels = new int[262144];
        Object handle;
        int cursorX;
        int cursorY;
        int shelf;
        boolean dirty;

        Page(String key) {
            this.key = key;
        }
    }

    static final class Slot {
        final Page page;
        final int u;
        final int v;

        Slot(Page page, int u, int v) {
            this.page = page;
            this.u = u;
            this.v = v;
        }
    }
}

