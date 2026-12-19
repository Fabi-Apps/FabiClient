/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_10868
 *  net.minecraft.class_156
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GL32
 */
package net.millida.mod.rewind;

import com.mojang.blaze3d.textures.GpuTexture;
import java.io.File;
import java.nio.ByteBuffer;
import net.millida.core.hud.media.Rewind;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.replay.Replays;
import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_10868;
import net.minecraft.class_156;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;

public final class RewindCapture {
    private static boolean started;
    private static boolean broken;
    private static int readFbo;
    private static int smallFbo;
    private static int smallTexture;
    private static int width;
    private static int height;
    private static final int[] buffers;
    private static final long[] fences;
    private static final int[] bufferWidth;
    private static final int[] bufferHeight;
    private static final long[] takenAt;
    private static int next;
    private static ByteBuffer grabBuffer;

    private RewindCapture() {
    }

    public static void frame() {
        if (broken) {
            return;
        }
        try {
            if (!started) {
                started = true;
                ClipRecorder.available(true);
                Rewind.files(new Rewind.Files(){

                    @Override
                    public void open(File file) {
                        class_156.method_668().method_672(file);
                    }
                });
            }
            ClipRecorder recorder = ClipRecorder.get();
            if (Replays.supported()) {
                boolean want;
                boolean bl = want = Replays.enabled() && !ReplaySession.active();
                if (recorder.enabled() != want) {
                    recorder.enabled(want);
                }
                int seconds = Replays.seconds();
                if (want && recorder.seconds() != seconds) {
                    recorder.seconds(seconds);
                }
                if (!want && !recorder.fullRecording()) {
                    return;
                }
            }
            RewindCapture.collect(recorder);
            long now = System.currentTimeMillis();
            if (!recorder.wants(now)) {
                return;
            }
            RewindCapture.take(now);
        }
        catch (Throwable failed) {
            broken = true;
            ClipRecorder.available(false);
            System.err.println("FabiClient Rewind: reading frames back failed, recording is off: " + String.valueOf(failed));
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
        int slot = next;
        if (fences[slot] != 0L) {
            return;
        }
        int th = Math.min(ClipRecorder.get().height(), main.field_1481) & 0xFFFFFFFE;
        int tw = Math.max(2, Math.round((float)(th * main.field_1482) / (float)main.field_1481)) & 0xFFFFFFFE;
        RewindCapture.ensureTarget(tw, th);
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
            GL30.glFramebufferTexture2D((int)36008, (int)36064, (int)3553, (int)((class_10868)main.method_30277()).method_68427(), (int)0);
            GL30.glBindFramebuffer((int)36009, (int)smallFbo);
            GL30.glBlitFramebuffer((int)0, (int)0, (int)main.field_1482, (int)main.field_1481, (int)0, (int)0, (int)tw, (int)th, (int)16384, (int)9729);
            GL30.glBindFramebuffer((int)36008, (int)smallFbo);
            if (buffers[slot] == 0) {
                RewindCapture.buffers[slot] = GL15.glGenBuffers();
            }
            GL15.glBindBuffer((int)35051, (int)buffers[slot]);
            if (bufferWidth[slot] != tw || bufferHeight[slot] != th) {
                GL15.glBufferData((int)35051, (long)((long)tw * (long)th * 4L), (int)35041);
                RewindCapture.bufferWidth[slot] = tw;
                RewindCapture.bufferHeight[slot] = th;
            }
            GL11.glPixelStorei((int)3333, (int)4);
            GL11.glPixelStorei((int)3330, (int)0);
            GL11.glPixelStorei((int)3332, (int)0);
            GL11.glPixelStorei((int)3331, (int)0);
            GL11.glReadPixels((int)0, (int)0, (int)tw, (int)th, (int)6408, (int)5121, (long)0L);
            RewindCapture.fences[slot] = GL32.glFenceSync((int)37143, (int)0);
            RewindCapture.takenAt[slot] = now;
            next = (slot + 1) % buffers.length;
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
    public static int[] grab(int targetHeight, int[] size) {
        int i;
        class_276 main = class_310.method_1551().method_1522();
        GpuTexture color = main.method_30277();
        if (!(color instanceof class_10868) || main.field_1482 <= 0 || main.field_1481 <= 0) {
            return null;
        }
        int th = Math.min(targetHeight, main.field_1481) & 0xFFFFFFFE;
        int tw = Math.max(2, Math.round((float)(th * main.field_1482) / (float)main.field_1481)) & 0xFFFFFFFE;
        RewindCapture.ensureTarget(tw, th);
        if (grabBuffer == null || grabBuffer.capacity() < tw * th * 4) {
            grabBuffer = BufferUtils.createByteBuffer((int)(tw * th * 4));
        }
        grabBuffer.clear();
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
            GL15.glBindBuffer((int)35051, (int)0);
            GL11.glPixelStorei((int)3333, (int)4);
            GL11.glPixelStorei((int)3330, (int)0);
            GL11.glPixelStorei((int)3332, (int)0);
            GL11.glPixelStorei((int)3331, (int)0);
            GL11.glReadPixels((int)0, (int)0, (int)tw, (int)th, (int)6408, (int)5121, (ByteBuffer)grabBuffer);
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
        int[] pixels = new int[tw * th];
        for (int y = 0; y < th; ++y) {
            int row = (th - 1 - y) * tw * 4;
            for (int x = 0; x < tw; ++x) {
                int at = row + x * 4;
                pixels[y * tw + x] = (grabBuffer.get(at) & 0xFF) << 16 | (grabBuffer.get(at + 1) & 0xFF) << 8 | grabBuffer.get(at + 2) & 0xFF;
            }
        }
        size[0] = tw;
        size[1] = th;
        return pixels;
    }

    private static void collect(ClipRecorder recorder) {
        int oldPack = -1;
        for (int i = 0; i < buffers.length; ++i) {
            long fence = fences[i];
            if (fence == 0L) continue;
            int status = GL32.glClientWaitSync((long)fence, (int)0, (long)0L);
            if (status != 37146 && status != 37148) {
                if (status != 37149) continue;
                GL32.glDeleteSync((long)fence);
                RewindCapture.fences[i] = 0L;
                continue;
            }
            GL32.glDeleteSync((long)fence);
            RewindCapture.fences[i] = 0L;
            if (oldPack < 0) {
                oldPack = GL11.glGetInteger((int)35053);
            }
            int w = bufferWidth[i];
            int h = bufferHeight[i];
            GL15.glBindBuffer((int)35051, (int)buffers[i]);
            ByteBuffer mapped = GL30.glMapBufferRange((int)35051, (long)0L, (long)((long)w * (long)h * 4L), (int)1);
            if (mapped == null) continue;
            byte[] copy = recorder.buffer(w * h * 4);
            mapped.get(copy);
            GL15.glUnmapBuffer((int)35051);
            recorder.offer(copy, w, h, takenAt[i]);
        }
        if (oldPack >= 0) {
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

    static {
        buffers = new int[3];
        fences = new long[3];
        bufferWidth = new int[3];
        bufferHeight = new int[3];
        takenAt = new long[3];
    }
}

