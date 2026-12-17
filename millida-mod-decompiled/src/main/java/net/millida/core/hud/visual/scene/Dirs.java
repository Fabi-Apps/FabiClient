/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

final class Dirs {
    static final int EAST = 0;
    static final int WEST = 1;
    static final int UP = 2;
    static final int DOWN = 3;
    static final int SOUTH = 4;
    static final int NORTH = 5;
    static final int[] DX = new int[]{1, -1, 0, 0, 0, 0};
    static final int[] DY = new int[]{0, 0, 1, -1, 0, 0};
    static final int[] DZ = new int[]{0, 0, 0, 0, 1, -1};
    static final String[] NAME = new String[]{"east", "west", "up", "down", "south", "north"};
    static final int[] SIDES = new int[]{5, 4, 0, 1};

    private Dirs() {
    }

    static int opposite(int dir) {
        return dir ^ 1;
    }

    static int named(String name) {
        for (int i = 0; i < NAME.length; ++i) {
            if (!NAME[i].equals(name)) continue;
            return i;
        }
        return -1;
    }
}

