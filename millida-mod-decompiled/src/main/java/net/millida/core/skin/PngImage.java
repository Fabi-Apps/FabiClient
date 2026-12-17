/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.millida.core.skin.TextureFetcher;

public final class PngImage {
    public static final int MAX_SIDE = 1024;
    private final int width;
    private final int height;
    private final int[] pixels;

    public PngImage(int width, int height, int[] pixels) {
        this.width = width;
        this.height = height;
        this.pixels = pixels;
    }

    public static PngImage read(byte[] png) {
        if (png == null || png.length == 0) {
            return null;
        }
        int[] declared = TextureFetcher.sizeOfPng(png);
        if (declared != null && (declared[0] > 1024 || declared[1] > 1024)) {
            return null;
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
            if (image == null) {
                return null;
            }
            int width = image.getWidth();
            int height = image.getHeight();
            if (width <= 0 || height <= 0 || width > 1024 || height > 1024) {
                return null;
            }
            int[] pixels = new int[width * height];
            image.getRGB(0, 0, width, height, pixels, 0, width);
            return new PngImage(width, height, pixels);
        }
        catch (IOException e) {
            return null;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    public byte[] toPng() {
        try {
            BufferedImage image = new BufferedImage(this.width, this.height, 2);
            image.setRGB(0, 0, this.width, this.height, this.pixels, 0, this.width);
            ByteArrayOutputStream sink = new ByteArrayOutputStream();
            if (!ImageIO.write((RenderedImage)image, "png", sink)) {
                return null;
            }
            return sink.toByteArray();
        }
        catch (IOException e) {
            return null;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public int[] pixels() {
        return this.pixels;
    }
}

