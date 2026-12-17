/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

public enum WebCursor {
    ARROW(221185),
    TEXT(221186),
    CROSSHAIR(221187),
    HAND(221188),
    RESIZE_EW(221189),
    RESIZE_NS(221190),
    RESIZE_NWSE(221191),
    RESIZE_NESW(221192),
    MOVE(221193),
    NOT_ALLOWED(221194);

    private static final int AWT_CROSSHAIR = 1;
    private static final int AWT_TEXT = 2;
    private static final int AWT_SOUTH_WEST = 4;
    private static final int AWT_SOUTH_EAST = 5;
    private static final int AWT_NORTH_WEST = 6;
    private static final int AWT_NORTH_EAST = 7;
    private static final int AWT_NORTH = 8;
    private static final int AWT_SOUTH = 9;
    private static final int AWT_WEST = 10;
    private static final int AWT_EAST = 11;
    private static final int AWT_HAND = 12;
    private static final int AWT_MOVE = 13;
    private final int glfwShape;

    private WebCursor(int glfwShape) {
        this.glfwShape = glfwShape;
    }

    public int glfwShape() {
        return this.glfwShape;
    }

    public static WebCursor awt(int type) {
        switch (type) {
            case 1: {
                return CROSSHAIR;
            }
            case 2: {
                return TEXT;
            }
            case 4: 
            case 7: {
                return RESIZE_NESW;
            }
            case 5: 
            case 6: {
                return RESIZE_NWSE;
            }
            case 8: 
            case 9: {
                return RESIZE_NS;
            }
            case 10: 
            case 11: {
                return RESIZE_EW;
            }
            case 12: {
                return HAND;
            }
            case 13: {
                return MOVE;
            }
        }
        return ARROW;
    }
}

