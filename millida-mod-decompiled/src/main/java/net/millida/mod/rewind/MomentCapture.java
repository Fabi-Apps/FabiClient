/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_10868
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GL32
 */
package net.millida.mod.rewind;

import com.mojang.blaze3d.textures.GpuTexture;
import java.nio.ByteBuffer;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.moments.Moments;
import net.minecraft.class_10868;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

public final class MomentCapture {
    private static boolean offered;
    private static boolean broken;
    private static int readFbo;
    private static int smallFbo;
    private static int smallTexture;
    private static int width;
    private static int height;
    private static int buffer;
    private static int bufferWidth;
    private static int bufferHeight;
    private static long fence;
    private static long takenAt;

    private MomentCapture() {
    }

    public static void frame() {
        if (broken) {
            return;
        }
        try {
            if (!offered && HudHooks.started()) {
                offered = true;
                Moments.ownReader();
                HudHooks.provide("visual.moments");
            }
            MomentCapture.collect();
            long now = System.currentTimeMillis();
            if (fence == 0L && Moments.claim(now)) {
                MomentCapture.take(now);
            }
        }
        catch (Throwable failed) {
            broken = true;
            System.err.println("FabiClient moments: reading frames back failed, moments are off: " + String.valueOf(failed));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void take(long now) {
        int i;
        class_276 main = class_310.method_1551().method_1522();
        GpuTexture color = main.method_30277();
        if (!(color instanceof class_10868) || main.field_1482 <= 0 || main.field_1481 <= 0) {
            return;
        }
        int th = Math.min(108, main.field_1481) & 0xFFFFFFFE;
        int tw = Math.max(2, Math.round((float)(th * main.field_1482) / (float)main.field_1481)) & 0xFFFFFFFE;
        MomentCapture.ensureTarget(tw, th);
        int oldRead = GL11.glGetInteger((int)36010);
        int oldDraw = GL11.glGetInteger((int)36006);
        int oldPack = GL11.glGetInteger((int)35053);
        boolean scissor = GL11.glIsEnabled((int)3089);
        int[] packNames = new int[]{3333, 3330, 3332, 3331};
        int[] packValues = new int[packNames.length];
        for (i = 0; i < packNames.length; ++i) {
            packValues[i] = GL11.glGetInteger((int)packNames[i]);
        }
        try {
            if (scissor) {
                GL11.glDisable((int)3089);
            }
            GL30.glBindFramebuffer((int)36008, (int)readFbo);
            GL30.glFramebufferTexture2D((int)36008, (int)36064, (int)3553, (int)((class_10868)color).method_68427(), (int)0);
            GL30.glBindFramebuffer((int)36009, (int)smallFbo);
            GL30.glBlitFramebuffer((int)0, (int)0, (int)main.field_1482, (int)main.field_1481, (int)0, (int)0, (int)tw, (int)th, (int)16384, (int)9729);
            GL30.glBindFramebuffer((int)36008, (int)smallFbo);
            if (buffer == 0) {
                buffer = GL15.glGenBuffers();
            }
            GL15.glBindBuffer((int)35051, (int)buffer);
            if (bufferWidth != tw || bufferHeight != th) {
                GL15.glBufferData((int)35051, (long)((long)tw * (long)th * 4L), (int)35041);
                bufferWidth = tw;
                bufferHeight = th;
            }
            GL11.glPixelStorei((int)3333, (int)4);
            GL11.glPixelStorei((int)3330, (int)0);
            GL11.glPixelStorei((int)3332, (int)0);
            GL11.glPixelStorei((int)3331, (int)0);
            GL11.glReadPixels((int)0, (int)0, (int)tw, (int)th, (int)6408, (int)5121, (long)0L);
            fence = GL32.glFenceSync((int)37143, (int)0);
            takenAt = now;
        }
        finally {
            for (i = 0; i < packNames.length; ++i) {
                GL11.glPixelStorei((int)packNames[i], (int)packValues[i]);
            }
            GL15.glBindBuffer((int)35051, (int)oldPack);
            GL30.glBindFramebuffer((int)36008, (int)oldRead);
            GL30.glBindFramebuffer((int)36009, (int)oldDraw);
            if (scissor) {
                GL11.glEnable((int)3089);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void collect() {
        if (fence == 0L) {
            return;
        }
        int status = GL32.glClientWaitSync((long)fence, (int)0, (long)0L);
        if (status != 37146 && status != 37148) {
            if (status == 37149) {
                GL32.glDeleteSync((long)fence);
                fence = 0L;
            }
            return;
        }
        GL32.glDeleteSync((long)fence);
        fence = 0L;
        int oldPack = GL11.glGetInteger((int)35053);
        try {
            GL15.glBindBuffer((int)35051, (int)buffer);
            ByteBuffer mapped = GL30.glMapBufferRange((int)35051, (long)0L, (long)((long)bufferWidth * (long)bufferHeight * 4L), (int)1);
            if (mapped != null) {
                byte[] copy = new byte[bufferWidth * bufferHeight * 4];
                mapped.get(copy);
                GL15.glUnmapBuffer((int)35051);
                Moments.offer(copy, bufferWidth, bufferHeight, takenAt);
            }
        }
        finally {
            GL15.glBindBuffer((int)35051, (int)oldPack);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void ensureTarget(int w, int h) {
        if (smallFbo != 0 && width == w && height == h) {
            return;
        }
        int oldDraw = GL11.glGetInteger((int)36006);
        int oldTexture = GL11.glGetInteger((int)32873);
        try {
            if (readFbo == 0) {
                readFbo = GL30.glGenFramebuffers();
            }
            if (smallFbo == 0) {
                smallFbo = GL30.glGenFramebuffers();
            }
            if (smallTexture != 0) {
                GL11.glDeleteTextures((int)smallTexture);
            }
            smallTexture = GL11.glGenTextures();
            GL11.glBindTexture((int)3553, (int)smallTexture);
            GL11.glTexImage2D((int)3553, (int)0, (int)32856, (int)w, (int)h, (int)0, (int)6408, (int)5121, (ByteBuffer)null);
            GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
            GL30.glBindFramebuffer((int)36009, (int)smallFbo);
            GL30.glFramebufferTexture2D((int)36009, (int)36064, (int)3553, (int)smallTexture, (int)0);
            width = w;
            height = h;
        }
        finally {
            GL11.glBindTexture((int)3553, (int)oldTexture);
            GL30.glBindFramebuffer((int)36009, (int)oldDraw);
        }
    }
}

