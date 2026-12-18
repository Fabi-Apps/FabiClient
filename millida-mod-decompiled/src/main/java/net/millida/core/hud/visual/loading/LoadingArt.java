/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.millida.core.platform.Resources;

final class LoadingArt {
    static final String MOJANG_LOGO = "/assets/minecraft/textures/gui/title/mojangstudios.png";
    private static final Object LOCK = new Object();
    private static int mojangSize;
    private static int[] mojang;
    private static boolean mojangRead;

    private LoadingArt() {
    }

    static int mojangSize() {
        LoadingArt.loadMojang();
        return mojangSize;
    }

    static int[] mojang() {
        LoadingArt.loadMojang();
        return mojang;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void loadMojang() {
        Object object = LOCK;
        synchronized (object) {
            if (mojangRead) {
                return;
            }
            mojangRead = true;
            BufferedImage image = LoadingArt.image(MOJANG_LOGO);
            if (image == null || image.getWidth() != image.getHeight()) {
                return;
            }
            mojangSize = image.getWidth();
            mojang = image.getRGB(0, 0, mojangSize, mojangSize, null, 0, mojangSize);
        }
    }

    static BufferedImage image(String path) {
        return LoadingArt.image(Resources.open(path));
    }

    private static BufferedImage image(InputStream stream) {
        if (stream == null) {
            return null;
        }
        try (InputStream in = stream;){
            return ImageIO.read(in);
        }
        catch (Exception | LinkageError unreadable) {
            return null;
        }
    }
}

