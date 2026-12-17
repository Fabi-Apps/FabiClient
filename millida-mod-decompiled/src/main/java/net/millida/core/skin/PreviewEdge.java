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

public final class PreviewEdge {
    private static final int SOLID = 16;
    private static final float STRENGTH = 0.55f;

    private PreviewEdge() {
    }

    public static byte[] add(byte[] png) {
        if (png == null) {
            return null;
        }
        try {
            ByteArrayOutputStream bytes;
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(png));
            if (source == null || source.getWidth() <= 2 || source.getHeight() <= 2) {
                return png;
            }
            BufferedImage out = PreviewEdge.edged(source);
            if (!ImageIO.write((RenderedImage)out, "png", bytes = new ByteArrayOutputStream(png.length + 1024))) {
                return png;
            }
            return bytes.toByteArray();
        }
        catch (IOException unreadable) {
            return png;
        }
        catch (RuntimeException unreadable) {
            return png;
        }
        catch (LinkageError headless) {
            return png;
        }
    }

    private static BufferedImage edged(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage out = new BufferedImage(width, height, 2);
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int pixel = source.getRGB(x, y);
                if ((pixel >>> 24 & 0xFF) >= 16) {
                    out.setRGB(x, y, pixel);
                    continue;
                }
                int near = Math.max(Math.max(PreviewEdge.alphaAt(source, x - 1, y), PreviewEdge.alphaAt(source, x + 1, y)), Math.max(PreviewEdge.alphaAt(source, x, y - 1), PreviewEdge.alphaAt(source, x, y + 1)));
                if (near < 16) {
                    out.setRGB(x, y, pixel);
                    continue;
                }
                int alpha = Math.min(255, Math.round((float)near * 0.55f));
                out.setRGB(x, y, alpha << 24 | 0xFFFFFF);
            }
        }
        return out;
    }

    private static int alphaAt(BufferedImage image, int x, int y) {
        if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
            return 0;
        }
        return image.getRGB(x, y) >>> 24 & 0xFF;
    }
}

