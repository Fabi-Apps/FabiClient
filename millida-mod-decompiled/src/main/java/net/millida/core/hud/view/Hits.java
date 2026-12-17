/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.sound.UiSounds;

final class Hits {
    private final List<Hit> hits = new ArrayList<Hit>();

    Hits() {
    }

    void clear() {
        this.hits.clear();
    }

    void add(int x, int y, int width, int height, Action action) {
        this.hits.add(new Hit(x, y, width, height, action));
    }

    void add(int x, int y, int width, int height, final Runnable action) {
        this.add(x, y, width, height, new Action(){

            @Override
            public void run(int button) {
                action.run();
            }
        });
    }

    int size() {
        return this.hits.size();
    }

    void truncate(int size) {
        while (this.hits.size() > Math.max(0, size)) {
            this.hits.remove(this.hits.size() - 1);
        }
    }

    void clip(int from, int top, int bottom) {
        for (int i = this.hits.size() - 1; i >= Math.max(0, from); --i) {
            Hit hit = this.hits.get(i);
            int y = Math.max(hit.y, top);
            int end = Math.min(hit.y + hit.height, bottom);
            if (end <= y) {
                this.hits.remove(i);
                continue;
            }
            if (y == hit.y && end == hit.y + hit.height) continue;
            this.hits.set(i, new Hit(hit.x, y, hit.width, end - y, hit.action));
        }
    }

    void addAt(int index, int x, int y, int width, int height, Action action) {
        this.hits.add(Math.max(0, Math.min(index, this.hits.size())), new Hit(x, y, width, height, action));
    }

    boolean click(int px, int py, int button) {
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (px < hit.x || px >= hit.x + hit.width || py < hit.y || py >= hit.y + hit.height) continue;
            boolean sounds = hit.action.sounds(px, py);
            int mark = UiSounds.mark();
            hit.action.run(button);
            if (sounds) {
                UiSounds.clickUnlessPlayed(mark);
            }
            return true;
        }
        return false;
    }

    static boolean over(int px, int py, int x, int y, int width, int height) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    private static final class Hit {
        final int x;
        final int y;
        final int width;
        final int height;
        final Action action;

        Hit(int x, int y, int width, int height, Action action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.action = action;
        }
    }

    static interface Action {
        public void run(int var1);

        default public boolean sounds(int x, int y) {
            return true;
        }
    }
}

