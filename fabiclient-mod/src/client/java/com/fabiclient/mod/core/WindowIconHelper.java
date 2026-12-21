package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import java.io.InputStream;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;

/**
 * Sets the Minecraft window titlebar icon (with background) and taskbar/Alt-Tab icon
 * (transparent background) via GLFW so both replace the default grass block.
 */
public final class WindowIconHelper {
    private static final String WINDOW_ICON_PATH = "/assets/fabiclient/icon_window.png";
    private static final String TASKBAR_ICON_PATH = "/assets/fabiclient/icon_taskbar.png";

    private static final int[] WINDOW_SIZES = new int[] { 16, 20, 24 };
    private static final int[] TASKBAR_SIZES = new int[] { 32, 48, 64, 128, 256 };

    private static boolean applied;
    private static long appliedHandle;

    private WindowIconHelper() {
    }

    public static void reset() {
        applied = false;
        appliedHandle = 0L;
    }

    public static void applyIfNeeded(Minecraft mc) {
        if (mc == null) return;
        Window window = mc.getWindow();
        if (window == null) return;
        long handle = window.handle();
        if (handle == 0L) return;
        if (applied && appliedHandle == handle) return;
        if (apply(handle)) {
            applied = true;
            appliedHandle = handle;
        }
    }

    public static boolean apply(long handle) {
        if (handle == 0L) return false;
        NativeImage windowSrc = null;
        NativeImage taskbarSrc = null;
        int total = WINDOW_SIZES.length + TASKBAR_SIZES.length;
        ByteBuffer[] buffers = new ByteBuffer[total];
        GLFWImage.Buffer images = null;
        try {
            windowSrc = loadPng(WINDOW_ICON_PATH);
            taskbarSrc = loadPng(TASKBAR_ICON_PATH);
            if (windowSrc == null && taskbarSrc == null) {
                FabiClientMod.LOGGER.warn("No se encontraron iconos de ventana/barra en assets/fabiclient/");
                return false;
            }
            if (windowSrc == null) windowSrc = taskbarSrc;
            if (taskbarSrc == null) taskbarSrc = windowSrc;

            images = GLFWImage.malloc(total);
            int idx = 0;
            for (int sz : WINDOW_SIZES) {
                ByteBuffer buf = scaleToRgba(windowSrc, sz, sz);
                buffers[idx] = buf;
                images.position(idx);
                images.width(sz);
                images.height(sz);
                images.pixels(buf);
                idx++;
            }
            for (int sz : TASKBAR_SIZES) {
                ByteBuffer buf = scaleToRgba(taskbarSrc, sz, sz);
                buffers[idx] = buf;
                images.position(idx);
                images.width(sz);
                images.height(sz);
                images.pixels(buf);
                idx++;
            }
            images.position(0);
            GLFW.glfwSetWindowIcon(handle, images);
            FabiClientMod.LOGGER.info("Iconos de ventana y barra de tareas aplicados (FabiClient).");
            return true;
        } catch (Throwable t) {
            FabiClientMod.LOGGER.warn("No se pudo aplicar el icono de ventana de FabiClient", t);
            return false;
        } finally {
            if (images != null) {
                images.free();
            }
            for (ByteBuffer buf : buffers) {
                if (buf != null) {
                    MemoryUtil.memFree(buf);
                }
            }
            if (windowSrc != null && windowSrc != taskbarSrc) {
                windowSrc.close();
            }
            if (taskbarSrc != null) {
                taskbarSrc.close();
            }
        }
    }

    private static NativeImage loadPng(String path) {
        try (InputStream in = WindowIconHelper.class.getResourceAsStream(path)) {
            if (in == null) return null;
            return NativeImage.read(in);
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("Error leyendo icono {}: {}", path, e.getMessage());
            return null;
        }
    }

    /** Area-averaged RGBA downscale returning a direct native-memory buffer suitable for GLFWImage. */
    private static ByteBuffer scaleToRgba(NativeImage src, int dstW, int dstH) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        float fx = sw / (float) dstW;
        float fy = sh / (float) dstH;
        ByteBuffer out = MemoryUtil.memAlloc(dstW * dstH * 4);
        for (int y = 0; y < dstH; y++) {
            float y0 = y * fy;
            float y1 = Math.min(sh, y0 + fy);
            int iy0 = Math.max(0, (int) Math.floor(y0));
            int iy1 = Math.min(sh, (int) Math.ceil(y1));
            for (int x = 0; x < dstW; x++) {
                float x0 = x * fx;
                float x1 = Math.min(sw, x0 + fx);
                int ix0 = Math.max(0, (int) Math.floor(x0));
                int ix1 = Math.min(sw, (int) Math.ceil(x1));
                float sa = 0f, sr = 0f, sg = 0f, sb = 0f, area = 0f;
                for (int sy = iy0; sy < iy1; sy++) {
                    float wy = Math.min(y1, sy + 1f) - Math.max(y0, sy);
                    for (int sx = ix0; sx < ix1; sx++) {
                        float wx = Math.min(x1, sx + 1f) - Math.max(x0, sx);
                        float w = wx * wy;
                        int argb = src.getPixel(sx, sy);
                        float a = ((argb >>> 24) & 0xFF) / 255f;
                        sa += a * w;
                        sr += ((argb >>> 16) & 0xFF) * a * w;
                        sg += ((argb >>> 8) & 0xFF) * a * w;
                        sb += (argb & 0xFF) * a * w;
                        area += w;
                    }
                }
                if (area <= 0f || sa <= 0.0001f) {
                    out.put((byte) 0).put((byte) 0).put((byte) 0).put((byte) 0);
                } else {
                    int r = clampByte(Math.round(sr / sa));
                    int g = clampByte(Math.round(sg / sa));
                    int b = clampByte(Math.round(sb / sa));
                    int a = clampByte(Math.round((sa / area) * 255f));
                    out.put((byte) r).put((byte) g).put((byte) b).put((byte) a);
                }
            }
        }
        out.flip();
        return out;
    }

    private static int clampByte(int v) {
        return v < 0 ? 0 : Math.min(255, v);
    }
}
