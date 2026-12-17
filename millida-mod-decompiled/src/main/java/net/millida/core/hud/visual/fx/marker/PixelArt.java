/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.marker.MarkerMode;

final class PixelArt {
    static final String[] SKULL = new String[]{"..aaaaa..", ".aaaaaaa.", "aaaaaaaaa", "a..aaa..a", "a..aaa..a", "aaaa.aaaa", ".aaaaaaa.", "..a.a.a..", "..aaaaa.."};
    static final String[] PIG = new String[]{"pppppppp", "pppppppp", "pwkppkwp", "pppppppp", "ppqqqqpp", "ppdqqdpp", "ppqqqqpp", "pppppppp"};
    static final String[] CAT = new String[]{"a.......a", "aa.....aa", "aaaaaaaaa", "aagaaagaa", "aagaaagaa", "aaaapaaaa", "waawawaaw", "..aaaaa.."};
    static final String[] HEART = new String[]{".rr.rr.", "rrrrrrr", "rrrrrrr", "rrrrrrr", ".rrrrr.", "..rrr..", "...r..."};
    static final String[] DIAMOND = new String[]{"...r...", "..rrr..", ".rrrrr.", "rrrrrrr", ".rrrrr.", "..rrr..", "...r..."};
    static final String[] SPADE = new String[]{"...a...", "..aaa..", ".aaaaa.", "aaaaaaa", ".aa.aa.", "...a...", "..aaa.."};
    static final String[] CLUB = new String[]{"..aaa..", "..aaa..", "aaaaaaa", "aaaaaaa", "aa.a.aa", "...a...", "..aaa.."};
    static final String[][] SUITS = new String[][]{HEART, SPADE, DIAMOND, CLUB};
    static final int WHITE = -855310;
    static final int RED = -50358;
    static final int PINK = -1007446;
    static final int PINK_LIGHT = -539446;
    static final int PINK_DARK = -6008742;
    static final int GREEN = -8585365;
    static final float FILL = 0.52f;

    private PixelArt() {
    }

    static int color(char code, int main) {
        switch (code) {
            case 'a': {
                return main;
            }
            case 'w': {
                return -855310;
            }
            case 'r': {
                return -50358;
            }
            case 'p': {
                return -1007446;
            }
            case 'q': {
                return -539446;
            }
            case 'd': {
                return -6008742;
            }
            case 'g': {
                return -8585365;
            }
        }
        return 0;
    }

    static int draw(FxMesh mesh, String[] art, double cx, double cy, double cz, float rx, float ry, float rz, float ux, float uy, float uz, int main, float alpha) {
        int rows = art.length;
        int drawn = 0;
        for (int row = 0; row < rows && !mesh.full(); ++row) {
            String line = art[row];
            int columns = line.length();
            float up = (float)(rows - 1) * 0.5f - (float)row;
            for (int column = 0; column < columns; ++column) {
                int color = PixelArt.color(line.charAt(column), main);
                if (color == 0) continue;
                float right = (float)column - (float)(columns - 1) * 0.5f;
                MarkerMode.panel(mesh, cx + (double)(rx * right) + (double)(ux * up), cy + (double)(ry * right) + (double)(uy * up), cz + (double)(rz * right) + (double)(uz * up), rx * 0.52f, ry * 0.52f, rz * 0.52f, ux * 0.52f, uy * 0.52f, uz * 0.52f, color, alpha);
                ++drawn;
            }
        }
        return drawn;
    }

    static int billboard(FxMesh mesh, float[] axes, String[] art, double cx, double cy, double cz, float pixel, float angle, int main, float alpha) {
        float cos = (float)Math.cos(angle) * pixel;
        float sin = (float)Math.sin(angle) * pixel;
        float rx = axes[0] * cos + axes[3] * sin;
        float ry = axes[1] * cos + axes[4] * sin;
        float rz = axes[2] * cos + axes[5] * sin;
        float ux = axes[3] * cos - axes[0] * sin;
        float uy = axes[4] * cos - axes[1] * sin;
        float uz = axes[5] * cos - axes[2] * sin;
        return PixelArt.draw(mesh, art, cx, cy, cz, rx, ry, rz, ux, uy, uz, main, alpha);
    }
}

