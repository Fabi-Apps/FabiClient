/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudLayout {
    public static final int THRESHOLD = 4;
    public static final int EDGE_MARGIN = 2;
    public static final int NO_GUIDE = Integer.MIN_VALUE;
    public static final int AVOID_GAP = 2;
    static final int AVOID_ROUNDS = 3;

    private HudLayout() {
    }

    public static Snap snap(Box moving, int screenWidth, int screenHeight, List<Box> others, int grid) {
        int[] horizontal = HudLayout.axis(moving.x, moving.width, screenWidth, others, true, grid);
        int[] vertical = HudLayout.axis(moving.y, moving.height, screenHeight, others, false, grid);
        int x = HudLayout.clamp(horizontal[0], moving.width, screenWidth);
        int y = HudLayout.clamp(vertical[0], moving.height, screenHeight);
        return new Snap(x, y, horizontal[1], vertical[1]);
    }

    public static Snap free(Box moving, int screenWidth, int screenHeight) {
        return new Snap(HudLayout.clamp(moving.x, moving.width, screenWidth), HudLayout.clamp(moving.y, moving.height, screenHeight), Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    private static int[] axis(int start, int size, int span, List<Box> others, boolean horizontal, int grid) {
        int nearest;
        int best = start;
        int guide = Integer.MIN_VALUE;
        int bestDistance = 5;
        int[] targets = HudLayout.screenTargets(span);
        int[] own = new int[]{0, size / 2, size};
        for (int target : targets) {
            for (int part : own) {
                int distance = Math.abs(start + part - target);
                if (distance >= bestDistance) continue;
                bestDistance = distance;
                best = target - part;
                guide = target;
            }
        }
        if (others != null) {
            java.util.Iterator object = others.iterator();
            while (object.hasNext()) {
                int[] lines;
                Box other = (Box)object.next();
                int otherStart = horizontal ? other.x : other.y;
                int otherSize = horizontal ? other.width : other.height;
                for (int target : lines = new int[]{otherStart, otherStart + otherSize / 2, otherStart + otherSize}) {
                    for (int part : own) {
                        int distance = Math.abs(start + part - target);
                        if (distance >= bestDistance) continue;
                        bestDistance = distance;
                        best = target - part;
                        guide = target;
                    }
                }
            }
        }
        if (guide == Integer.MIN_VALUE && grid > 1 && Math.abs((nearest = Math.round((float)start / (float)grid) * grid) - start) <= 4) {
            best = nearest;
        }
        return new int[]{best, guide};
    }

    private static int[] screenTargets(int span) {
        return new int[]{2, span / 2, span - 2};
    }

    static int clamp(int start, int size, int span) {
        if (size >= span) {
            return 0;
        }
        return Math.max(0, Math.min(span - size, start));
    }

    public static int scaled(int size, float scale) {
        return Math.max(1, Math.round((float)size * scale));
    }

    public static Box avoid(Box box, List<Box> obstacles, int screenWidth, int screenHeight) {
        if (obstacles == null || obstacles.isEmpty() || !HudLayout.hitsAny(box, obstacles)) {
            return box;
        }
        Box best = null;
        int bestDistance = Integer.MAX_VALUE;
        List<Box> frontier = Collections.singletonList(box);
        for (int round = 0; round < 3 && !frontier.isEmpty(); ++round) {
            ArrayList<Box> next = new ArrayList<Box>();
            for (Box at : frontier) {
                for (Box obstacle : obstacles) {
                    Box[] moves;
                    if (!at.overlaps(obstacle)) continue;
                    for (Box moved : moves = new Box[]{new Box(at.x, obstacle.y + obstacle.height + 2, at.width, at.height), new Box(obstacle.x - at.width - 2, at.y, at.width, at.height), new Box(obstacle.x + obstacle.width + 2, at.y, at.width, at.height)}) {
                        if (moved.x < 0 || moved.y < 0 || moved.x + moved.width > screenWidth || moved.y + moved.height > screenHeight) continue;
                        if (HudLayout.hitsAny(moved, obstacles)) {
                            next.add(moved);
                            continue;
                        }
                        int distance = Math.abs(moved.x - box.x) + Math.abs(moved.y - box.y);
                        if (distance >= bestDistance) continue;
                        best = moved;
                        bestDistance = distance;
                    }
                }
            }
            frontier = next;
        }
        return best == null ? box : best;
    }

    private static boolean hitsAny(Box box, List<Box> obstacles) {
        for (Box obstacle : obstacles) {
            if (!box.overlaps(obstacle)) continue;
            return true;
        }
        return false;
    }

    public static final class Box {
        public final int x;
        public final int y;
        public final int width;
        public final int height;

        public Box(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
        }

        public boolean contains(int px, int py) {
            return px >= this.x && px < this.x + this.width && py >= this.y && py < this.y + this.height;
        }

        public boolean overlaps(Box other) {
            return this.x < other.x + other.width && other.x < this.x + this.width && this.y < other.y + other.height && other.y < this.y + this.height;
        }
    }

    public static final class Snap {
        public final int x;
        public final int y;
        public final int guideX;
        public final int guideY;

        Snap(int x, int y, int guideX, int guideY) {
            this.x = x;
            this.y = y;
            this.guideX = guideX;
            this.guideY = guideY;
        }
    }
}

