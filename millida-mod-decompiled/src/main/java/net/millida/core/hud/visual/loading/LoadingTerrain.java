/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.loading.LoadingArt;

final class LoadingTerrain {
    static final int TILE = 16;
    static final String[] BLOCKS = new String[]{"stone", "andesite", "coal_ore", "iron_ore"};
    static final int STONE = 0;
    static final int ANDESITE = 1;
    static final int COAL = 2;
    static final int IRON = 3;
    static final int STAGES = 10;
    static final int CRACK_TILE = BLOCKS.length;
    static final int TILES = BLOCKS.length + 10;
    static final int WIDTH = TILES * 16;
    static final String[] FOLDERS = new String[]{"/assets/minecraft/textures/block/", "/assets/minecraft/textures/blocks/"};
    static final int[] FLAT = new int[]{0x7E7E7E, 0x88888A, 0x6E6E6E, 9077114};
    private static final Object UNSUPPORTED = new Object();
    private static final Object LOCK = new Object();
    private static boolean read;
    private static int[] atlas;
    private static Object texture;

    private LoadingTerrain() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Object texture(HudCanvas canvas) {
        Object object = LOCK;
        synchronized (object) {
            if (texture == null) {
                int[] pixels = LoadingTerrain.atlas();
                Object made = null;
                if (pixels != null) {
                    try {
                        made = canvas.texture("loading.terrain", WIDTH, 16, pixels);
                    }
                    catch (RuntimeException unsupported) {
                        made = null;
                    }
                }
                texture = made == null ? UNSUPPORTED : made;
            }
            return texture == UNSUPPORTED ? null : texture;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int[] atlas() {
        Object object = LOCK;
        synchronized (object) {
            if (!read) {
                read = true;
                atlas = LoadingTerrain.build();
            }
            return atlas;
        }
    }

    private static int[] build() {
        int[] out = new int[WIDTH * 16];
        int[] stone = LoadingTerrain.tile(BLOCKS[0]);
        if (stone == null) {
            return null;
        }
        for (int block = 0; block < BLOCKS.length; ++block) {
            int[] pixels = block == 0 ? stone : LoadingTerrain.tile(BLOCKS[block]);
            LoadingTerrain.put(out, block, pixels == null ? stone : pixels);
        }
        for (int stage = 0; stage < 10; ++stage) {
            int[] crack = LoadingTerrain.tile("destroy_stage_" + stage);
            if (crack == null) {
                return null;
            }
            LoadingTerrain.put(out, CRACK_TILE + stage, LoadingTerrain.multiply(crack));
        }
        return out;
    }

    static int[] multiply(int[] crack) {
        int[] out = new int[crack.length];
        for (int i = 0; i < crack.length; ++i) {
            int pixel = crack[i];
            int lum = ((pixel >> 16 & 0xFF) * 299 + (pixel >> 8 & 0xFF) * 587 + (pixel & 0xFF) * 114) / 1000;
            int alpha = (pixel >>> 24) * (255 - lum) / 255;
            out[i] = alpha << 24;
        }
        return out;
    }

    private static void put(int[] atlas, int index, int[] pixels) {
        for (int y = 0; y < 16; ++y) {
            System.arraycopy(pixels, y * 16, atlas, y * WIDTH + index * 16, 16);
        }
    }

    private static int[] tile(String name) {
        for (String folder : FOLDERS) {
            BufferedImage image = LoadingArt.image(folder + name + ".png");
            if (image == null || image.getWidth() <= 0 || image.getHeight() < image.getWidth()) continue;
            return LoadingTerrain.square(image);
        }
        return null;
    }

    private static int[] square(BufferedImage image) {
        int side = image.getWidth();
        int[] out = new int[256];
        ColorModel model = image.getColorModel();
        boolean grey = model.getColorSpace().getType() == 6;
        for (int y = 0; y < 16; ++y) {
            for (int x = 0; x < 16; ++x) {
                int sx = x * side / 16;
                int sy = y * side / 16;
                out[y * 16 + x] = grey ? LoadingTerrain.grey(image.getRaster(), model, sx, sy) : image.getRGB(sx, sy);
            }
        }
        return out;
    }

    private static int grey(Raster raster, ColorModel model, int x, int y) {
        int value = LoadingTerrain.eight(raster.getSample(x, y, 0), model.getComponentSize(0));
        int alpha = raster.getNumBands() > 1 ? LoadingTerrain.eight(raster.getSample(x, y, 1), model.getComponentSize(1)) : 255;
        return alpha << 24 | value << 16 | value << 8 | value;
    }

    private static int eight(int sample, int bits) {
        return bits == 8 ? sample : Math.round((float)sample * 255.0f / (float)((1 << bits) - 1));
    }
}

