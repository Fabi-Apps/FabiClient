/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

final class HostListLogic {
    static final float NEW_WIDTH = 280.0f;
    static final float NEW_HEIGHT = 52.0f;
    static final float HEADER = 76.0f;

    private HostListLogic() {
    }

    static boolean opensAlone(int servers, boolean sectionRequested) {
        return servers == 1 && sectionRequested;
    }

    static float newX(float x, float width) {
        return x + width - Math.min(280.0f, width);
    }

    static float newWidth(float width) {
        return Math.min(280.0f, width);
    }

    static int rowsFit(float height, float row) {
        return Math.max(0, (int)((height - 76.0f) / row));
    }
}

