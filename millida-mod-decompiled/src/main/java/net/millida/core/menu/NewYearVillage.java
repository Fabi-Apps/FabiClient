/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.menu.Ds;
import net.millida.core.menu.MenuBackground;
import net.millida.core.menu.NewYear;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class NewYearVillage {
    static final int W = 576;
    static final int H = 225;
    private static final int HORIZON = 150;
    private static final int[] BAYER = new int[]{0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
    private static final int[] SKY = new int[]{-15391654, -15127967, -14864280, -14600592, -14336904, -14007422, -13677940, -13217130};
    private static final int[] GROUND = new int[]{-10849117, -9862221, -8743998, -7559985, -6375973, -5192218, -4008721, -2891274, -1905414};
    private static final int[] BULBS = new int[]{-45747, -14020, -12136070, -11688193, -34087};
    private static final int WARM = -18340;
    private static final int WINDOW = -9846;
    private static final int WINDOW_HOT = -3902;
    private static final int WINDOW_EDGE = -1006020;
    private static final int[] STAR = new int[]{16, 56, 56, 511, 254, 124, 108, 198, 130};
    private static int[] art;
    private static int[] bulbs;
    private static int starX;
    private static int starY;

    private NewYearVillage() {
    }

    static synchronized int[] art() {
        if (art == null) {
            NewYearVillage.paintArt();
        }
        return art;
    }

    static synchronized int[] bulbs() {
        NewYearVillage.art();
        return bulbs;
    }

    static boolean paint(Ds d, long millis) {
        float y0;
        float s;
        float x0;
        int[] pixels = NewYearVillage.art();
        if (!Gfx.image(d.canvas, "menu.newyear.village", pixels, 576, 225, (x0 = (d.width - 576.0f * (s = Math.max(d.width / 576.0f, d.height / 225.0f))) / 2.0f) * d.u, (y0 = d.height - 225.0f * s) * d.u, 576.0f * s * d.u, 225.0f * s * d.u)) {
            return false;
        }
        NewYearVillage.lights(d, millis, x0, y0, s);
        return true;
    }

    private static void lights(Ds d, long millis, float x0, float y0, float s) {
        int[] all = NewYearVillage.bulbs();
        int step = (int)(millis / 520L);
        for (int i = 0; i < all.length / 3; ++i) {
            if ((i + step) % 3 == 0) continue;
            float x = x0 + (float)all[i * 3] * s;
            float y = y0 + (float)all[i * 3 + 1] * s;
            int colour = BULBS[all[i * 3 + 2]];
            d.rect(x - s, y - s, s * 3.0f, s * 3.0f, colour & 0xFFFFFF | 0x40000000);
            d.rect(x, y, s, s, colour);
        }
        float breath = 0.5f + 0.5f * (float)Math.sin((double)millis / 900.0);
        int halo = (int)(38.0f + 48.0f * breath) << 24 | 0xFFE27A;
        float cx = x0 + ((float)starX + 0.5f) * s;
        float cy = y0 + ((float)starY + 0.5f) * s;
        d.rect(cx - s * 7.5f, cy - s * 1.5f, s * 15.0f, s * 3.0f, halo);
        d.rect(cx - s * 1.5f, cy - s * 7.5f, s * 3.0f, s * 15.0f, halo);
        d.rect(cx - s * 3.5f, cy - s * 3.5f, s * 7.0f, s * 7.0f, halo);
    }

    private static void paintArt() {
        int[][] houses;
        int[] px = new int[129600];
        ArrayList<int[]> lamps = new ArrayList<int[]>();
        NewYearVillage.sky(px);
        NewYearVillage.stars(px);
        NewYearVillage.moon(px, 418, 34, 11);
        NewYearVillage.farHills(px);
        NewYearVillage.townGlow(px);
        NewYearVillage.forestLine(px);
        NewYearVillage.ground(px);
        NewYearVillage.path(px);
        NewYearVillage.pond(px, 432, 203, 40, 7);
        for (int[] house : houses = new int[][]{{164, 161, 18, 8}, {452, 159, 16, 7}, {390, 168, 26, 12}, {104, 175, 30, 14}, {318, 171, 28, 13}, {236, 179, 34, 15}, {28, 181, 32, 15}, {506, 176, 30, 14}}) {
            NewYearVillage.pool(px, house[0] + house[2] / 2, house[1] + 2, (float)house[2] * 0.55f, 4.0f, 0.42f);
        }
        int[][] posts = new int[][]{{146, 205}, {222, 197}, {300, 192}, {356, 199}, {468, 210}};
        for (int[] post : posts) {
            NewYearVillage.pool(px, post[0], post[1] + 1, 11.0f, 3.5f, 0.5f);
        }
        NewYearVillage.pool(px, 186.0f, 207.0f, 48.0f, 7.0f, 0.3f);
        NewYearVillage.spruce(px, 138, 160, 22, 0.55f, false);
        NewYearVillage.spruce(px, 196, 158, 20, 0.6f, false);
        NewYearVillage.spruce(px, 430, 158, 24, 0.55f, false);
        NewYearVillage.spruce(px, 486, 160, 20, 0.6f, false);
        NewYearVillage.house(px, houses[0]);
        NewYearVillage.house(px, houses[1]);
        NewYearVillage.spruce(px, 362, 168, 30, 0.35f, false);
        NewYearVillage.spruce(px, 412, 166, 26, 0.4f, false);
        NewYearVillage.house(px, houses[2]);
        NewYearVillage.spruce(px, 296, 172, 28, 0.3f, false);
        NewYearVillage.spruce(px, 148, 176, 34, 0.25f, false);
        NewYearVillage.spruce(px, 62, 177, 40, 0.25f, false);
        NewYearVillage.spruce(px, 540, 176, 44, 0.25f, false);
        NewYearVillage.house(px, houses[3]);
        NewYearVillage.house(px, houses[4]);
        NewYearVillage.spruce(px, 278, 182, 24, 0.2f, false);
        NewYearVillage.house(px, houses[5]);
        NewYearVillage.house(px, houses[6]);
        NewYearVillage.house(px, houses[7]);
        NewYearVillage.bigTree(px, 186, 207, 150, 44);
        for (int[] post : posts) {
            NewYearVillage.lantern(px, post[0], post[1], lamps);
        }
        NewYearVillage.foreground(px);
        NewYearVillage.spruce(px, 74, 222, 84, 0.0f, true);
        NewYearVillage.spruce(px, 492, 224, 92, 0.0f, true);
        NewYearVillage.spruce(px, 14, 226, 140, 0.0f, true);
        NewYearVillage.spruce(px, 566, 226, 150, 0.0f, true);
        java.util.Iterator object = lamps.iterator();
        while (object.hasNext()) {
            int[] lamp = (int[])object.next();
            NewYearVillage.halo(px, lamp[0], lamp[1], 9, -18340, 0.45f);
        }
        NewYearVillage.sparkle(px);
        art = px;
    }

    private static void sky(int[] px) {
        for (int y = 0; y < 225; ++y) {
            float t = Math.min(1.0f, (float)y / 150.0f);
            float v = (float)Math.pow(t, 1.3) * (float)(SKY.length - 1);
            int i = Math.min(SKY.length - 1, (int)v);
            float f = v - (float)i;
            for (int x = 0; x < 576; ++x) {
                px[y * 576 + x] = NewYearVillage.dither(x, y, f) && i + 1 < SKY.length ? SKY[i + 1] : SKY[i];
            }
        }
    }

    private static void stars(int[] px) {
        for (int i = 0; i < 420; ++i) {
            int colour;
            int dy;
            int dx;
            int x = (NewYear.hash(i, 101) >>> 1) % 576;
            int y = (NewYear.hash(i, 202) >>> 1) % 128;
            float keep = 1.0f - (float)y / 140.0f;
            if ((float)(NewYear.hash(i, 303) >>> 8 & 0xFF) / 255.0f > keep * keep || (dx = x - 418) * dx + (dy = y - 34) * dy < 900) continue;
            int kind = NewYear.hash(i, 404) >>> 4 & 0xF;
            int n = kind < 2 ? -5712 : (colour = kind < 6 ? -4205313 : -1);
            if (kind == 0 || kind == 9) {
                NewYearVillage.set(px, x, y, -1);
                for (int[] arm : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    NewYearVillage.blend(px, x + arm[0], y + arm[1], colour, 0.55f);
                }
                continue;
            }
            if (kind < 11) {
                NewYearVillage.blend(px, x, y, colour, 0.5f);
                continue;
            }
            NewYearVillage.set(px, x, y, colour);
        }
    }

    private static void moon(int[] px, int mx, int my, int r) {
        int[][] craters;
        NewYearVillage.halo(px, mx, my, r + 16, -9402174, 0.34f);
        for (int y = my - r; y <= my + r; ++y) {
            for (int x = mx - r; x <= mx + r; ++x) {
                float dx = x - mx;
                float dy = y - my;
                float dist = (float)Math.sqrt(dx * dx + dy * dy);
                if (dist > (float)r + 0.3f) continue;
                int colour = -724774;
                if ((dx * -0.6f + dy * 0.8f) / (float)r > 0.45f) {
                    colour = -1975617;
                }
                if (dist > (float)r - 0.9f) {
                    colour = -1514810;
                }
                NewYearVillage.set(px, x, y, colour);
            }
        }
        for (int[] c : craters = new int[][]{{-4, -3, 2}, {3, 2, 3}, {-2, 5, 1}, {5, -5, 1}}) {
            for (int y = -c[2]; y <= c[2]; ++y) {
                for (int x = -c[2]; x <= c[2]; ++x) {
                    if (x * x + y * y > c[2] * c[2]) continue;
                    NewYearVillage.set(px, mx + c[0] + x, my + c[1] + y, -2699602);
                }
            }
        }
    }

    private static void farHills(int[] px) {
        for (int x = 0; x < 576; ++x) {
            int top = NewYearVillage.farTop(x);
            boolean lit = NewYearVillage.farTop(x + 3) > NewYearVillage.farTop(x - 3);
            for (int y = top; y < 154; ++y) {
                int colour = y == top ? -8875575 : (y == top + 1 && lit ? -10059588 : (lit ? -11507288 : -12231268));
                NewYearVillage.set(px, x, y, colour);
            }
        }
    }

    private static int farTop(int x) {
        float n = NewYearVillage.noise((float)x / 95.0f, 11) * 0.62f + NewYearVillage.noise((float)x / 37.0f, 12) * 0.28f + NewYearVillage.noise((float)x / 13.0f, 13) * 0.1f;
        return Math.round(142.0f - n * 34.0f);
    }

    private static void townGlow(int[] px) {
        for (int y = 96; y < 154; ++y) {
            float fy = (float)(y - 96) / 58.0f;
            for (int x = 40; x < 536; ++x) {
                float fx = 1.0f - (float)Math.abs(x - 260) / 240.0f;
                if (!(fx > 0.0f)) continue;
                NewYearVillage.light(px, x, y, -7704946, fy * fy * fx * 0.32f);
            }
        }
    }

    private static void forestLine(int[] px) {
        int x = -4;
        int i = 0;
        while (x < 580) {
            int h = 5 + (NewYear.hash(i, 61) >>> 4 & 7) + (NewYear.hash(i, 62) >>> 4 & 3);
            int base = 152 + (NewYear.hash(i, 63) >>> 4 & 1);
            for (int r = 0; r < h; ++r) {
                int half = Math.max(0, (r * 2 + 1) / 3 - (r % 3 == 0 && r > 2 ? 1 : 0));
                for (int dx = -half; dx <= half; ++dx) {
                    boolean tip = r == 0 || r % 3 == 0 && Math.abs(dx) == half && dx > 0;
                    NewYearVillage.set(px, x + dx, base - h + r, tip && (NewYear.hash(i, r) & 1) == 0 ? -9796938 : -15655112);
                }
            }
            x += 3 + (NewYear.hash(i, 64) >>> 4 & 3);
            ++i;
        }
    }

    private static void ground(int[] px) {
        for (int x = 0; x < 576; ++x) {
            int top;
            for (int y = top = NewYearVillage.groundTop(x); y < 225; ++y) {
                int i;
                int colour;
                float t = (float)(y - 146) / 79.0f;
                float wave = (NewYearVillage.noise((float)x / 23.0f + (float)y * 0.11f, 21) - 0.5f) * 0.9f;
                float v = Math.max(0.0f, Math.min((float)GROUND.length - 1.001f, (float)Math.pow(t, 0.8) * (float)(GROUND.length - 1) + wave));
                int n = colour = NewYearVillage.dither(x, y, v - (float)(i = (int)v)) ? GROUND[i + 1] : GROUND[i];
                if (y == top) {
                    colour = GROUND[Math.min(GROUND.length - 1, i + 2)];
                }
                NewYearVillage.set(px, x, y, colour);
            }
        }
    }

    private static int groundTop(int x) {
        return 148 + Math.round(NewYearVillage.noise((float)x / 41.0f, 31) * 6.0f);
    }

    private static void path(int[] px) {
        for (int y = 182; y < 225; ++y) {
            float t = (float)(y - 182) / 43.0f;
            float centre = 252.0f + 44.0f * (float)Math.pow(t, 1.4) + (float)Math.sin((double)t * 3.4) * 7.0f;
            float half = 2.5f + t * 12.0f;
            for (int x = Math.round(centre - half); x <= Math.round(centre + half); ++x) {
                int was = NewYearVillage.get(px, x, y);
                NewYearVillage.set(px, x, y, NewYearVillage.mix(was, -9468232, 0.28f));
            }
            if (y % 5 != 0) continue;
            int side = y / 5 % 2 == 0 ? -1 : 1;
            int fx = Math.round(centre + (float)side * half * 0.35f);
            NewYearVillage.set(px, fx, y, NewYearVillage.mix(NewYearVillage.get(px, fx, y), -11639146, 0.45f));
        }
    }

    private static void pond(int[] px, int cx, int cy, int rx, int ry) {
        for (int y = cy - ry; y <= cy + ry; ++y) {
            for (int x = cx - rx; x <= cx + rx; ++x) {
                int colour;
                float dx = (float)(x - cx) / (float)rx;
                float dy = (float)(y - cy) / (float)ry;
                float r = dx * dx + dy * dy;
                if (r > 1.0f) continue;
                int n = colour = r > 0.8f ? -7360292 : -10649421;
                if (r <= 0.8f && ((x + y * 3) % 17 == 0 || (x - y * 2 + 40) % 23 < 2)) {
                    colour = -8544048;
                }
                if (Math.abs(x - 418) <= 1 && (y + x) % 2 == 0 && r < 0.8f) {
                    colour = -3548946;
                }
                NewYearVillage.set(px, x, y, colour);
            }
        }
    }

    private static void pool(int[] px, float cx, float cy, float rx, float ry, float strength) {
        for (int y = Math.round(cy - ry); y <= Math.round(cy + ry); ++y) {
            for (int x = Math.round(cx - rx); x <= Math.round(cx + rx); ++x) {
                float dx = ((float)x - cx) / rx;
                float dy = ((float)y - cy) / ry;
                float r = dx * dx + dy * dy;
                if (!(r < 1.0f)) continue;
                NewYearVillage.light(px, x, y, -18340, strength * (1.0f - r));
            }
        }
    }

    private static void halo(int[] px, int cx, int cy, int radius, int colour, float strength) {
        for (int y = cy - radius; y <= cy + radius; ++y) {
            for (int x = cx - radius; x <= cx + radius; ++x) {
                float dist = (float)Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy)) / (float)radius;
                if (!(dist < 1.0f)) continue;
                NewYearVillage.light(px, x, y, colour, strength * (1.0f - dist) * (1.0f - dist));
            }
        }
    }

    private static void spruce(int[] px, int cx, int base, int h, float haze, boolean dark) {
        int night = -14930609;
        int deep = NewYearVillage.mix(dark ? -16114666 : -15782366, night, haze);
        int mid = NewYearVillage.mix(dark ? -15784419 : -15252944, night, haze);
        int lit = NewYearVillage.mix(dark ? -15321814 : -14526147, night, haze);
        int snow = NewYearVillage.mix(dark ? -4732958 : -1839881, -7428916, haze);
        int snowShade = NewYearVillage.mix(dark ? -8022084 : -4995872, -9402186, haze);
        int trunk = Math.max(2, h / 9);
        int crown = h - trunk;
        int top = base - h;
        int tiers = Math.max(3, crown / 9);
        float maxHalf = Math.max(2.0f, (float)h * 0.3f);
        int prevHalf = -1;
        for (int r = 0; r < crown; ++r) {
            float p = (float)r / (float)crown;
            int k = Math.min(tiers - 1, (int)(p * (float)tiers));
            float q = p * (float)tiers - (float)k;
            int half = Math.round(maxHalf * ((float)k + 1.0f) / (float)tiers * (0.42f + 0.58f * q));
            if (r == 0) {
                half = 0;
            }
            for (int dx = -half; dx <= half; ++dx) {
                boolean ledge;
                int colour = dx > half / 3 ? lit : (dx < -half / 3 ? deep : mid);
                boolean bl = ledge = Math.abs(dx) > prevHalf || r == 0;
                if (ledge && (dx >= 0 || (NewYear.hash(cx * 7 + dx, r) & 3) != 0)) {
                    colour = dx >= 0 ? snow : snowShade;
                }
                NewYearVillage.set(px, cx + dx, top + r, colour);
            }
            prevHalf = half;
        }
        int trunkHalf = Math.max(1, h / 40);
        for (int r = crown; r < h; ++r) {
            for (int dx = -trunkHalf; dx < trunkHalf; ++dx) {
                NewYearVillage.set(px, cx + dx, top + r, NewYearVillage.mix(dx < 0 ? -13426150 : -11914462, night, haze));
            }
        }
    }

    private static void house(int[] px, int[] house) {
        int chimneyTop;
        int xx;
        int yy;
        int x = house[0];
        int base = house[1];
        int w = house[2];
        int wall = house[3];
        int wallTop = base - 2 - wall;
        for (yy = base - 2; yy < base; ++yy) {
            for (xx = x; xx < x + w; ++xx) {
                NewYearVillage.set(px, xx, yy, (xx / 2 + yy & 1) == 0 ? -10656912 : -9735552);
            }
        }
        for (yy = wallTop; yy < base - 2; ++yy) {
            for (xx = x; xx < x + w; ++xx) {
                int colour;
                int n = colour = ((yy - wallTop) / 2 & 1) == 0 ? -9549012 : -10469345;
                if (xx < x + 2 || xx >= x + w - 2) {
                    colour = -12637674;
                }
                NewYearVillage.set(px, xx, yy, colour);
            }
        }
        int doorW = w >= 26 ? 4 : 3;
        int doorH = Math.min(7, wall - 1);
        int doorX = x + (w - doorW) / 2;
        for (int yy2 = base - 2 - doorH; yy2 < base - 2; ++yy2) {
            for (int xx2 = doorX; xx2 < doorX + doorW; ++xx2) {
                NewYearVillage.set(px, xx2, yy2, -12900844);
            }
        }
        NewYearVillage.set(px, doorX + doorW - 1, base - 2 - doorH / 2, -2513855);
        int winW = w >= 26 ? 5 : 4;
        int winY = wallTop + Math.max(2, (wall - 5) / 2);
        NewYearVillage.window(px, x + (doorX - x - winW) / 2 + 1, winY, winW, 4);
        NewYearVillage.window(px, doorX + doorW + (x + w - doorX - doorW - winW) / 2 - 1, winY, winW, 4);
        int over = 2;
        int half = w / 2 + over;
        int roofH = half + 1;
        int apex = x + w / 2;
        for (int r = 0; r < roofH; ++r) {
            int y = wallTop - roofH + r;
            int reach = Math.min(half, r + 1);
            for (int dx = -reach; dx <= reach; ++dx) {
                int edge = reach - Math.abs(dx);
                int colour = edge <= 2 || r < 3 ? (dx > 0 ? -985604 : -3549460) : ((r & 1) == 0 ? -11060961 : -11652325);
                NewYearVillage.set(px, apex + dx, y, colour);
            }
        }
        for (int dx = -half; dx <= half; ++dx) {
            NewYearVillage.set(px, apex + dx, wallTop, (dx & 3) == 0 ? -14015437 : -2300172);
            if ((NewYear.hash(x + dx, 77) & 7) != 0) continue;
            NewYearVillage.set(px, apex + dx, wallTop + 1, -4204043);
            if ((NewYear.hash(x + dx, 78) & 1) != 0) continue;
            NewYearVillage.set(px, apex + dx, wallTop + 2, -4204043);
        }
        if (roofH >= 9) {
            NewYearVillage.window(px, apex - 1, wallTop - roofH / 2 - 1, 3, 3);
        }
        int chimney = apex + half / 2 + 1;
        for (int yy3 = chimneyTop = wallTop - roofH + (chimney - apex) - 3; yy3 < wallTop - roofH + (chimney - apex) + 2; ++yy3) {
            for (int xx3 = chimney; xx3 < chimney + 3; ++xx3) {
                NewYearVillage.set(px, xx3, yy3, yy3 == chimneyTop ? -985604 : ((xx3 + yy3 & 1) == 0 ? -10656912 : -11775652));
            }
        }
        for (int i = 0; i < 4; ++i) {
            int sx = chimney + 1 + i * 2 + i / 2;
            int sy = chimneyTop - 2 - i * 3;
            int sr = 1 + i / 2;
            for (int yy4 = -sr; yy4 <= sr; ++yy4) {
                for (int xx4 = -sr; xx4 <= sr; ++xx4) {
                    if (xx4 * xx4 + yy4 * yy4 > sr * sr) continue;
                    NewYearVillage.blend(px, sx + xx4, sy + yy4, -5326382, 0.34f - (float)i * 0.07f);
                }
            }
        }
    }

    private static void window(int[] px, int x, int y, int w, int h) {
        int xx;
        int yy;
        for (yy = y - 1; yy <= y + h; ++yy) {
            for (xx = x - 1; xx <= x + w; ++xx) {
                NewYearVillage.set(px, xx, yy, -13886449);
            }
        }
        for (yy = y; yy < y + h; ++yy) {
            for (xx = x; xx < x + w; ++xx) {
                NewYearVillage.set(px, xx, yy, xx == x + w / 2 || yy == y + h / 2 ? -1006020 : -9846);
            }
        }
        NewYearVillage.set(px, x, y, -3902);
        NewYearVillage.halo(px, x + w / 2, y + h / 2, w + 3, -18340, 0.22f);
    }

    private static void bigTree(int[] px, int cx, int base, int h, int maxHalf) {
        int[][] baubles;
        int k;
        int r;
        int trunk = 8;
        int crown = h - trunk;
        int top = base - h;
        int tiers = 7;
        int prevHalf = -1;
        int[] halves = new int[crown];
        for (r = 0; r < crown; ++r) {
            float p = (float)r / (float)crown;
            k = Math.min(tiers - 1, (int)(p * (float)tiers));
            float q = p * (float)tiers - (float)k;
            int half = Math.round((float)maxHalf * (0.18f + 0.82f * ((float)k + 1.0f) / (float)tiers) * (0.38f + 0.62f * q));
            if (r < 2) {
                half = r;
            }
            halves[r] = half;
            for (int dx = -half; dx <= half; ++dx) {
                boolean ledge;
                int colour = dx > half / 3 ? -13989298 : (dx < -half / 3 ? -15775188 : -15244486);
                boolean bl = ledge = Math.abs(dx) > prevHalf;
                if (ledge && (NewYear.hash(dx, r) & 3) != 0) {
                    colour = dx >= 0 ? -1379846 : -4535580;
                } else if ((NewYear.hash(dx * 31 + 7, r) & 0xF) == 0 && Math.abs(dx) < half - 1) {
                    colour = dx > half / 3 ? -14782400 : -15975644;
                }
                NewYearVillage.set(px, cx + dx, top + r, colour);
            }
            prevHalf = half;
        }
        for (r = crown; r < h; ++r) {
            for (int dx = -2; dx < 2; ++dx) {
                NewYearVillage.set(px, cx + dx, top + r, dx < 0 ? -12966376 : -11192285);
            }
        }
        ArrayList<Integer> found = new ArrayList<Integer>();
        int colourIndex = 0;
        for (k = 1; k < tiers; ++k) {
            int tierTop = Math.round((float)k / (float)tiers * (float)crown);
            int tierBottom = Math.round(((float)k + 1.0f) / (float)tiers * (float)crown);
            int row = tierTop + Math.round((float)(tierBottom - tierTop) * 0.5f);
            int half = halves[Math.min(crown - 1, row)];
            int lastBulb = -99;
            for (int dx = -half + 1; dx <= half - 1; ++dx) {
                float u = (float)(dx + half) / (2.0f * (float)half);
                int y = top + row + Math.round((float)Math.sin((double)u * Math.PI) * 3.0f) + Math.round((u - 0.5f) * 4.0f);
                if (Math.abs(dx) > halves[Math.min(crown - 1, y - top)] - 1) continue;
                NewYearVillage.set(px, cx + dx, y, (dx & 1) == 0 ? -1522086 : -5207506);
                if (dx - lastBulb < 5) continue;
                lastBulb = dx;
                int colour = colourIndex++ % BULBS.length;
                NewYearVillage.set(px, cx + dx, y + 1, NewYear.dim(BULBS[colour]));
                found.add(cx + dx);
                found.add(y + 1);
                found.add(colour);
            }
        }
        for (int[] b : baubles = new int[][]{{-8, 34, 0}, {10, 52, 3}, {-18, 70, 1}, {14, 88, 4}, {-6, 98, 2}, {24, 112, 0}, {-28, 118, 3}, {4, 128, 1}}) {
            int bx = cx + b[0];
            int by = top + b[1];
            if (by - top >= crown || Math.abs(b[0]) > halves[by - top] - 2) continue;
            int colour = BULBS[b[2]];
            NewYearVillage.set(px, bx, by, colour);
            NewYearVillage.set(px, bx + 1, by, NewYear.dim(colour));
            NewYearVillage.set(px, bx, by + 1, NewYear.dim(colour));
            NewYearVillage.set(px, bx + 1, by + 1, NewYear.dim(NewYear.dim(colour)));
            NewYearVillage.set(px, bx, by - 1, -5207506);
        }
        bulbs = new int[found.size()];
        for (int i = 0; i < bulbs.length; ++i) {
            NewYearVillage.bulbs[i] = (Integer)found.get(i);
        }
        starX = cx;
        starY = top - 3;
        NewYearVillage.halo(px, starX, starY, 16, -9878, 0.4f);
        for (int r2 = 0; r2 < STAR.length; ++r2) {
            for (int c = 0; c < 9; ++c) {
                int colour;
                if ((STAR[r2] >> 8 - c & 1) == 0) continue;
                int n = colour = c >= 4 ? -11193 : -2054874;
                if (r2 >= 2 && r2 <= 4 && c >= 3 && c <= 5) {
                    colour = -3152;
                }
                NewYearVillage.set(px, cx - 4 + c, top - 7 + r2, colour);
            }
        }
        NewYearVillage.gift(px, cx - 32, base - 1, 9, 6, -2608070, -865972);
        NewYearVillage.gift(px, cx - 21, base - 1, 10, 9, -12947496, -854276);
        NewYearVillage.gift(px, cx + 13, base - 1, 11, 7, -13722025, -1947062);
        NewYearVillage.gift(px, cx + 26, base - 1, 7, 5, -7450664, -865972);
    }

    private static void gift(int[] px, int x, int bottom, int w, int h, int colour, int ribbon) {
        int shade = NewYear.dim(colour);
        for (int yy = bottom - h + 1; yy <= bottom; ++yy) {
            for (int xx = x; xx < x + w; ++xx) {
                int c;
                int n = c = xx >= x + w - 2 ? shade : colour;
                if (xx == x + w / 2 || yy == bottom - h / 2) {
                    c = ribbon;
                }
                NewYearVillage.set(px, xx, yy, c);
            }
        }
        NewYearVillage.set(px, x + w / 2 - 1, bottom - h, ribbon);
        NewYearVillage.set(px, x + w / 2 + 1, bottom - h, ribbon);
    }

    private static void lantern(int[] px, int x, int base, List<int[]> lamps) {
        int y;
        for (y = base - 12; y <= base; ++y) {
            NewYearVillage.set(px, x, y, -14540244);
        }
        for (y = base - 16; y <= base - 13; ++y) {
            for (int dx = -1; dx <= 1; ++dx) {
                NewYearVillage.set(px, x + dx, y, dx == 0 && y > base - 16 ? -3902 : -14540244);
            }
        }
        NewYearVillage.set(px, x - 1, base - 14, -9846);
        NewYearVillage.set(px, x + 1, base - 14, -9846);
        NewYearVillage.set(px, x - 2, base - 16, -985604);
        NewYearVillage.set(px, x + 2, base - 16, -985604);
        NewYearVillage.set(px, x - 1, base - 17, -985604);
        NewYearVillage.set(px, x, base - 17, -985604);
        NewYearVillage.set(px, x + 1, base - 17, -985604);
        lamps.add(new int[]{x, base - 14});
    }

    private static void foreground(int[] px) {
        for (int x = 0; x < 576; ++x) {
            int top;
            for (int y = top = 216 - Math.round(NewYearVillage.noise((float)x / 29.0f, 41) * 7.0f + NewYearVillage.noise((float)x / 9.0f, 42) * 2.0f); y < 225; ++y) {
                int colour = y == top ? -1445638 : (y < top + 2 ? -3746324 : (NewYearVillage.dither(x, y, (float)(y - top) / 14.0f) ? -7362866 : -5981990));
                NewYearVillage.set(px, x, y, colour);
            }
        }
    }

    private static void sparkle(int[] px) {
        for (int i = 0; i < 160; ++i) {
            int y;
            int x = (NewYear.hash(i, 501) >>> 1) % 576;
            int was = NewYearVillage.get(px, x, y = 156 + (NewYear.hash(i, 502) >>> 1) % 69);
            if ((was >> 16 & 0xFF) <= 176 || (was >> 8 & 0xFF) <= 192) continue;
            NewYearVillage.set(px, x, y, -1);
        }
    }

    private static boolean dither(int x, int y, float f) {
        return f * 16.0f > (float)BAYER[(y & 3) * 4 + (x & 3)] + 0.5f;
    }

    private static void light(int[] px, int x, int y, int colour, float amount) {
        int level;
        if (x < 0 || y < 0 || x >= 576 || y >= 225 || amount <= 0.0f) {
            return;
        }
        float steps = Math.min(1.0f, amount) * 4.0f;
        if (NewYearVillage.dither(x, y, steps - (float)(level = (int)steps))) {
            ++level;
        }
        if (level > 0) {
            px[y * 576 + x] = NewYearVillage.mix(px[y * 576 + x], colour, (float)level / 4.0f);
        }
    }

    private static void blend(int[] px, int x, int y, int colour, float f) {
        if (x >= 0 && y >= 0 && x < 576 && y < 225) {
            px[y * 576 + x] = NewYearVillage.mix(px[y * 576 + x], colour, f);
        }
    }

    private static void set(int[] px, int x, int y, int colour) {
        if (x >= 0 && y >= 0 && x < 576 && y < 225) {
            px[y * 576 + x] = colour;
        }
    }

    private static int get(int[] px, int x, int y) {
        return x >= 0 && y >= 0 && x < 576 && y < 225 ? px[y * 576 + x] : -16777216;
    }

    private static int mix(int a, int b, float f) {
        return MenuBackground.mix(a, b, f);
    }

    private static float noise(float x, int seed) {
        int i = (int)Math.floor(x);
        float f = x - (float)i;
        float a = (float)(NewYear.hash(i, seed) >>> 8 & 0xFFFF) / 65535.0f;
        float b = (float)(NewYear.hash(i + 1, seed) >>> 8 & 0xFFFF) / 65535.0f;
        float t = f * f * (3.0f - 2.0f * f);
        return a + (b - a) * t;
    }
}

