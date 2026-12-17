/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.SceneSupport;

final class BlockSceneBuilder {
    static final String AIR = "minecraft:air";
    final int width;
    final int height;
    final int depth;
    private final short[] cells;
    private final List<String> palette = new ArrayList<String>();
    private final Map<String, Integer> ids = new HashMap<String, Integer>();
    private final Map<String, Integer> colors = new HashMap<String, Integer>();
    private final Map<String, Float> gains = new HashMap<String, Float>();
    private final Map<String, Integer> glows = new HashMap<String, Integer>();
    private final Map<String, Float> sways = new HashMap<String, Float>();

    BlockSceneBuilder(int width, int height, int depth) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.cells = new short[width * height * depth];
        this.id(AIR);
    }

    void light(String block, int rgb) {
        this.light(block, rgb, 1.0f);
    }

    void light(String block, int rgb, float gain) {
        this.colors.put(block, rgb);
        this.gains.put(block, Float.valueOf(gain));
    }

    void glow(String block, int rgb, float gain, int level) {
        this.light(block, rgb, gain);
        this.glows.put(block, level);
    }

    void sway(String block, float amount) {
        this.sways.put(block, Float.valueOf(amount));
    }

    boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < this.width && y < this.height && z < this.depth;
    }

    void set(int x, int y, int z, String state) {
        if (this.inside(x, y, z)) {
            this.cells[(y * this.depth + z) * this.width + x] = (short)this.id(state);
        }
    }

    void fill(int x0, int y0, int z0, int x1, int y1, int z1, String state) {
        for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); ++y) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); ++z) {
                for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); ++x) {
                    this.set(x, y, z, state);
                }
            }
        }
    }

    boolean place(int x, int y, int z, String state) {
        if (!this.air(x, y, z)) {
            return false;
        }
        this.set(x, y, z, state);
        return true;
    }

    int top(int x, int z) {
        for (int y = this.height - 1; y >= 0; --y) {
            if (!this.solid(x, y, z)) continue;
            return y;
        }
        return -1;
    }

    int ground(int x, int z) {
        for (int y = this.height - 1; y >= 0; --y) {
            String state = this.get(x, y, z);
            if (state == null || !SceneSupport.sturdy(state)) continue;
            return y;
        }
        return -1;
    }

    boolean sturdy(int x, int y, int z) {
        String state = this.get(x, y, z);
        return state == null || SceneSupport.sturdy(state);
    }

    String get(int x, int y, int z) {
        return this.inside(x, y, z) ? this.palette.get(this.cells[(y * this.depth + z) * this.width + x]) : null;
    }

    boolean air(int x, int y, int z) {
        return this.inside(x, y, z) && this.cells[(y * this.depth + z) * this.width + x] == 0;
    }

    boolean solid(int x, int y, int z) {
        return this.inside(x, y, z) && this.cells[(y * this.depth + z) * this.width + x] != 0;
    }

    boolean is(int x, int y, int z, String block) {
        String state = this.get(x, y, z);
        return state != null && BlockSceneBuilder.block(state).equals(block);
    }

    BlockScene build(BlockScene.Look look) {
        String[] states = this.palette.toArray(new String[0]);
        int[] lights = new int[states.length];
        float[] strengths = new float[states.length];
        int[] levels = new int[states.length];
        float[] bends = new float[states.length];
        for (int i = 0; i < states.length; ++i) {
            Integer color = this.colors.get(BlockSceneBuilder.block(states[i]));
            Float gain = this.gains.get(BlockSceneBuilder.block(states[i]));
            Integer level = this.glows.get(BlockSceneBuilder.block(states[i]));
            lights[i] = color == null ? 16763024 : color;
            strengths[i] = gain == null ? 1.0f : gain.floatValue();
            levels[i] = level == null ? 0 : level;
            Float bend = this.sways.get(BlockSceneBuilder.block(states[i]));
            bends[i] = bend == null ? 0.0f : bend.floatValue();
        }
        return new BlockScene(this.width, this.height, this.depth, states, lights, strengths, levels, bends, (short[])this.cells.clone(), look);
    }

    static String block(String state) {
        int bracket = state.indexOf(91);
        return bracket < 0 ? state : state.substring(0, bracket);
    }

    private int id(String state) {
        Integer known = this.ids.get(state);
        if (known != null) {
            return known;
        }
        int next = this.palette.size();
        if (next > Short.MAX_VALUE) {
            throw new IllegalStateException("A menu scene uses more than 32767 block states");
        }
        this.palette.add(state);
        this.ids.put(state, next);
        return next;
    }
}

