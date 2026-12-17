/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import net.millida.core.rewind.Project;

public final class FrameLook {
    private FrameLook() {
    }

    public static BufferedImage draw(BufferedImage source, Project.Piece piece, long localMillis, int w, int h, boolean tall, BufferedImage reuse) {
        BufferedImage out = reuse != null && reuse.getWidth() == w && reuse.getHeight() == h && reuse.getType() == 1 ? reuse : new BufferedImage(w, h, 1);
        int sw = source.getWidth();
        int sh = source.getHeight();
        float shake = piece == null ? 0.0f : Math.max(0.0f, Math.min(1.0f, piece.shake));
        float zoom = piece == null ? 1.0f : Math.max(1.0f, Math.min(3.0f, piece.zoom));
        zoom = Math.max(zoom, 1.0f + shake * 0.08f);
        double cutW = (float)sw / zoom;
        double cutH = (float)sh / zoom;
        if (tall) {
            cutW = Math.min(cutW, cutH * 9.0 / 16.0);
        }
        double cx = (double)sw / 2.0;
        double cy = (double)sh / 2.0;
        if (shake > 0.0f) {
            double t = (double)localMillis / 1000.0;
            double room = ((double)sw - cutW) / 2.0;
            double roomY = ((double)sh - cutH) / 2.0;
            cx += room * 0.9 * (0.6 * Math.sin(t * 23.0) + 0.4 * Math.sin(t * 37.0 + 1.3));
            cy += roomY * 0.9 * (0.6 * Math.sin(t * 29.0 + 0.7) + 0.4 * Math.sin(t * 41.0 + 2.1));
        }
        int x0 = (int)Math.round(Math.max(0.0, Math.min((double)sw - cutW, cx - cutW / 2.0)));
        int y0 = (int)Math.round(Math.max(0.0, Math.min((double)sh - cutH, cy - cutH / 2.0)));
        int x1 = (int)Math.round(Math.min((double)sw, (double)x0 + cutW));
        int y1 = (int)Math.round(Math.min((double)sh, (double)y0 + cutH));
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, w, h, x0, y0, x1, y1, null);
        g.dispose();
        if (piece != null) {
            FrameLook.colour(out, piece.bright, piece.contrast, piece.saturation);
        }
        return out;
    }

    public static void colour(BufferedImage image, float bright, float contrast, float saturation) {
        int i;
        if (Math.abs(bright) < 0.001f && Math.abs(contrast) < 0.001f && Math.abs(saturation) < 0.001f) {
            return;
        }
        if (image.getType() != 1) {
            return;
        }
        int[] pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
        float add = bright * 90.0f;
        float gain = contrast >= 0.0f ? 1.0f + contrast * 1.2f : 1.0f + contrast * 0.8f;
        float colour = 1.0f + saturation;
        int[] table = new int[256];
        for (i = 0; i < 256; ++i) {
            table[i] = Math.max(0, Math.min(255, Math.round(((float)i - 128.0f) * gain + 128.0f + add)));
        }
        for (i = 0; i < pixels.length; ++i) {
            int p = pixels[i];
            int r = table[p >> 16 & 0xFF];
            int g = table[p >> 8 & 0xFF];
            int b = table[p & 0xFF];
            if (colour != 1.0f) {
                float grey = (float)r * 0.299f + (float)g * 0.587f + (float)b * 0.114f;
                r = Math.max(0, Math.min(255, Math.round(grey + ((float)r - grey) * colour)));
                g = Math.max(0, Math.min(255, Math.round(grey + ((float)g - grey) * colour)));
                b = Math.max(0, Math.min(255, Math.round(grey + ((float)b - grey) * colour)));
            }
            pixels[i] = r << 16 | g << 8 | b;
        }
    }
}

