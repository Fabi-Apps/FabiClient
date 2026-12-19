package net.millida.mod;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;

/**
 * Sets the FabiClient window title and dual GLFW icons:
 * - Small sizes (16, 20, 24) for the window title bar: black background icon.
 * - Large sizes (32, 48, 64, 128, 256) for the taskbar: transparent icon filled white inside.
 */
public final class FabiClientWindowIcon {
    private static final int[] WINDOW_SIZES = new int[]{16, 20, 24};
    private static final int[] TASKBAR_SIZES = new int[]{32, 48, 64, 128, 256};

    private static volatile boolean appliedOnce;
    private static volatile String appliedTitle;

    private FabiClientWindowIcon() {
    }

    public static String title() {
        String version = System.getenv("FABICLIENT_PACK_VERSION");
        if (version == null || version.trim().isEmpty()) {
            version = System.getProperty("fabiclient.packVersion");
        }
        if ((version == null || version.trim().isEmpty()) && Millida.started()) {
            version = Millida.platform().gameVersion();
        }
        if (version == null || version.trim().isEmpty()) {
            return "FabiClient";
        }
        return "FabiClient \u00b7 " + version.trim();
    }

    public static void applyTitle(long handle) {
        if (handle == 0L) {
            return;
        }
        try {
            String next = FabiClientWindowIcon.title();
            GLFW.glfwSetWindowTitle(handle, next);
            appliedTitle = next;
        }
        catch (Throwable ignored) {
        }
    }

    public static void ensureApplied(long handle) {
        if (handle == 0L) {
            return;
        }
        if (!appliedOnce) {
            FabiClientWindowIcon.apply(handle);
            FabiClientWindowIcon.applyTitle(handle);
            appliedOnce = true;
            return;
        }
        String want = FabiClientWindowIcon.title();
        if (!want.equals(appliedTitle)) {
            FabiClientWindowIcon.applyTitle(handle);
        }
    }

    public static void apply(long handle) {
        if (handle == 0L) {
            return;
        }
        BufferedImage windowSrc = FabiClientWindowIcon.load("/assets/millida/icon_window.png");
        if (windowSrc == null) {
            windowSrc = FabiClientWindowIcon.load("/assets/millida/icon.png");
        }
        BufferedImage taskbarSrc = FabiClientWindowIcon.load("/assets/millida/icon_taskbar.png");
        if (taskbarSrc == null) {
            taskbarSrc = windowSrc;
        }
        if (windowSrc == null) {
            return;
        }

        List<Entry> entries = new ArrayList<Entry>(WINDOW_SIZES.length + TASKBAR_SIZES.length);
        for (int size : WINDOW_SIZES) {
            entries.add(FabiClientWindowIcon.encode(FabiClientWindowIcon.scale(windowSrc, size)));
        }
        for (int size : TASKBAR_SIZES) {
            entries.add(FabiClientWindowIcon.encode(FabiClientWindowIcon.scale(taskbarSrc, size)));
        }

        GLFWImage.Buffer icons = GLFWImage.malloc(entries.size());
        try {
            for (int i = 0; i < entries.size(); ++i) {
                Entry entry = entries.get(i);
                icons.position(i);
                icons.width(entry.width);
                icons.height(entry.height);
                icons.pixels(entry.pixels);
            }
            icons.position(0);
            GLFW.glfwSetWindowIcon(handle, icons);
            appliedOnce = true;
        }
        catch (Throwable ignored) {
        }
        finally {
            icons.free();
        }
    }

    private static BufferedImage load(String resource) {
        try (InputStream in = FabiClientWindowIcon.class.getResourceAsStream(resource)) {
            if (in == null) {
                return null;
            }
            return ImageIO.read(in);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    private static BufferedImage scale(BufferedImage source, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(source, 0, 0, size, size, null);
        }
        finally {
            g.dispose();
        }
        return out;
    }

    private static Entry encode(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] argb = new int[width * height];
        image.getRGB(0, 0, width, height, argb, 0, width);
        ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
        for (int pixel : argb) {
            pixels.put((byte)(pixel >>> 16 & 0xFF));
            pixels.put((byte)(pixel >>> 8 & 0xFF));
            pixels.put((byte)(pixel & 0xFF));
            pixels.put((byte)(pixel >>> 24 & 0xFF));
        }
        pixels.flip();
        return new Entry(width, height, pixels);
    }

    private static final class Entry {
        final int width;
        final int height;
        final ByteBuffer pixels;

        Entry(int width, int height, ByteBuffer pixels) {
            this.width = width;
            this.height = height;
            this.pixels = pixels;
        }
    }
}
