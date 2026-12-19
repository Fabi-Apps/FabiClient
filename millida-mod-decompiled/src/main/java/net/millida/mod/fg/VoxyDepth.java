/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL13
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GL30
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.LodDepth;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

public final class VoxyDepth {
    private static final int UNIT = 15;
    private static final String VS = "#version 330 core\nvoid main() {\n    vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2));\n    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n";
    private static final String FS = "#version 330 core\nuniform sampler2D Src;\nuniform vec2 Scale;\nvoid main() {\n    gl_FragDepth = texelFetch(Src, ivec2(gl_FragCoord.xy * Scale), 0).r;\n}\n";
    private static int program;
    private static int uniSrc;
    private static int uniScale;
    private static int vao;
    private static int sampler;
    private static final int[] fbos;
    private static final int[] fboTexIds;
    private static final Tex[] texs;
    private static final TexView[] views;
    private static int slot;
    private static int fbo;
    private static int fboTexId;
    private static boolean broken;
    private static Tex tex;
    private static TexView view;
    private static int texW;
    private static int texH;
    private static boolean valid;
    private static boolean prevValid;
    private static long lastProbeNanos;

    private VoxyDepth() {
    }

    public static void copy(int w, int h) {
        boolean hadFrame = valid;
        valid = false;
        prevValid = false;
        if (!broken && LodDepth.capture()) {
            try {
                if (VoxyDepth.ensureTexture(w, h)) {
                    hadFrame = false;
                }
                slot = 1 - slot;
                tex = texs[slot];
                view = views[slot];
                fbo = fbos[slot];
                fboTexId = fboTexIds[slot];
                int dstId = GpuCompat.glTextureIdOf(tex);
                if (dstId <= 0 || !VoxyDepth.ensureGl(dstId)) {
                    return;
                }
                VoxyDepth.fbos[VoxyDepth.slot] = fbo;
                VoxyDepth.fboTexIds[VoxyDepth.slot] = fboTexId;
                VoxyDepth.run(LodDepth.depthGlId(), (float)LodDepth.depthWidth() / (float)w, (float)LodDepth.depthHeight() / (float)h, w, h);
                valid = true;
                prevValid = hadFrame;
            }
            catch (Throwable var4) {
                broken = true;
                Fg.LOGGER.warn("FabiClient FG: \u043a\u043e\u043f\u0438\u044f \u0433\u043b\u0443\u0431\u0438\u043d\u044b \u043b\u043e\u0434\u043e\u0432 " + LodDepth.name() + " \u043d\u0435 \u0443\u0434\u0430\u043b\u0430\u0441\u044c -- \u043b\u043e\u0434\u044b \u0441\u043d\u043e\u0432\u0430 \u0441\u0447\u0438\u0442\u0430\u044e\u0442\u0441\u044f \u043d\u0430 \u0434\u0430\u043b\u044c\u043d\u0435\u0439 \u043f\u043b\u043e\u0441\u043a\u043e\u0441\u0442\u0438", var4);
            }
        }
    }

    public static void logProbe(@Nullable Tex mainDepth, int w, int h) {
        long now = System.nanoTime();
        if (valid && !broken && now - lastProbeNanos >= 10000000000L && FgConfig.get().isPerformanceOverlayEnabled()) {
            int mainId;
            lastProbeNanos = now;
            int n = mainId = mainDepth == null ? 0 : GpuCompat.glTextureIdOf(mainDepth);
            if (mainId > 0 && fbo != 0) {
                try {
                    int y = h / 2;
                    float[] main = VoxyDepth.readRow(0, mainId, w, y);
                    float[] copy = VoxyDepth.readRow(fbo, 0, w, y);
                    int voxyFbo = LodDepth.depthFramebuffer();
                    float[] src = voxyFbo > 0 && LodDepth.depthWidth() == w ? VoxyDepth.readRow(voxyFbo, 0, w, y) : null;
                    boolean mainRev = DepthConvention.reversed();
                    boolean vRev = LodDepth.reverseZ();
                    Matrix4f inv = new Matrix4f(LodDepth.mvp()).invert();
                    Vector4f p = new Vector4f();
                    int world = 0;
                    int lod = 0;
                    int sky = 0;
                    int marked = 0;
                    int mismatch = 0;
                    float[] dist = new float[w];
                    for (int x = 0; x < w; ++x) {
                        float v;
                        float m = mainRev ? 1.0f - main[x] : main[x];
                        float vRaw = copy[x];
                        float f = v = vRev ? 1.0f - vRaw : vRaw;
                        if (src != null && Math.abs(src[x] - vRaw) > 1.0E-5f) {
                            ++mismatch;
                        }
                        if (m < 0.9999995f) {
                            ++world;
                            continue;
                        }
                        if (v <= 0.0f) {
                            ++marked;
                            continue;
                        }
                        if (v < 0.99999f) {
                            p.set(((float)x + 0.5f) / (float)w * 2.0f - 1.0f, 0.0f, LodDepth.zeroToOne() ? vRaw : vRaw * 2.0f - 1.0f, 1.0f).mul((Matrix4fc)inv);
                            dist[lod++] = (float)Math.sqrt(p.x * p.x + p.y * p.y + p.z * p.z) / Math.abs(p.w);
                            continue;
                        }
                        ++sky;
                    }
                    Arrays.sort(dist, 0, lod);
                    Fg.LOGGER.info("FabiClient FG: \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u043b\u043e\u0434\u043e\u0432 {} (\u0441\u0442\u0440\u043e\u043a\u0430 \u043f\u043e \u0446\u0435\u043d\u0442\u0440\u0443, {}): \u043c\u0438\u0440 {} %, \u043b\u043e\u0434\u044b {} %, \u043d\u0435\u0431\u043e {} %, \u043f\u043e\u043c\u0435\u0447\u0435\u043d\u043e \u0442\u0440\u0430\u0444\u0430\u0440\u0435\u0442\u043e\u043c {} %; \u043b\u043e\u0434\u044b \u043d\u0430 {}..{} \u0431\u043b\u043e\u043a\u043e\u0432 (\u043c\u0435\u0434\u0438\u0430\u043d\u0430 {}); \u043a\u043e\u043f\u0438\u044f \u0440\u0430\u0441\u0445\u043e\u0434\u0438\u0442\u0441\u044f \u0441 \u0438\u0441\u0442\u043e\u0447\u043d\u0438\u043a\u043e\u043c \u0432 {} \u0438\u0437 {} \u0442\u043e\u0447\u0435\u043a", new Object[]{LodDepth.name(), LodDepth.depthTranslucent() ? "\u0441 \u0432\u043e\u0434\u043e\u0439" : "\u043d\u0435\u043f\u0440\u043e\u0437\u0440\u0430\u0447\u043d\u0430\u044f", 100 * world / w, 100 * lod / w, 100 * sky / w, 100 * marked / w, lod > 0 ? Integer.valueOf(Math.round(dist[0])) : "-", lod > 0 ? Integer.valueOf(Math.round(dist[lod - 1])) : "-", lod > 0 ? Integer.valueOf(Math.round(dist[lod / 2])) : "-", src != null ? Integer.valueOf(mismatch) : "?", w});
                }
                catch (Throwable var25) {
                    Fg.LOGGER.warn("FabiClient FG: \u0434\u0438\u0430\u0433\u043d\u043e\u0441\u0442\u0438\u043a\u0430 \u0433\u043b\u0443\u0431\u0438\u043d\u044b \u043b\u043e\u0434\u043e\u0432 " + LodDepth.name() + " \u043d\u0435 \u0443\u0434\u0430\u043b\u0430\u0441\u044c", var25);
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static float[] readRow(int readFbo, int texId, int w, int y) {
        int prevRead = GL11.glGetInteger((int)36010);
        int prevPack = GL11.glGetInteger((int)35053);
        int prevAlign = GL11.glGetInteger((int)3333);
        int temp = 0;
        FloatBuffer out = BufferUtils.createFloatBuffer((int)w);
        try {
            int target = readFbo;
            if (texId > 0) {
                temp = GL30.glGenFramebuffers();
                GL30.glBindFramebuffer((int)36008, (int)temp);
                GL30.glFramebufferTexture2D((int)36008, (int)36096, (int)3553, (int)texId, (int)0);
                target = temp;
            }
            GL30.glBindFramebuffer((int)36008, (int)target);
            GL15.glBindBuffer((int)35051, (int)0);
            GL11.glPixelStorei((int)3333, (int)4);
            GL11.glReadPixels((int)0, (int)y, (int)w, (int)1, (int)6402, (int)5126, (FloatBuffer)out);
        }
        finally {
            GL11.glPixelStorei((int)3333, (int)prevAlign);
            GL15.glBindBuffer((int)35051, (int)prevPack);
            GL30.glBindFramebuffer((int)36008, (int)prevRead);
            if (temp != 0) {
                GL30.glDeleteFramebuffers((int)temp);
            }
        }
        float[] row = new float[w];
        out.get(row);
        return row;
    }

    @Nullable
    public static TexView view() {
        return valid ? view : null;
    }

    public static int width() {
        return texW;
    }

    public static int height() {
        return texH;
    }

    @Nullable
    public static TexView prevView() {
        return valid && prevValid ? views[1 - slot] : null;
    }

    private static boolean ensureTexture(int w, int h) {
        if (texs[0] != null && texW == w && texH == h) {
            return false;
        }
        VoxyDepth.release();
        for (int i = 0; i < 2; ++i) {
            int s = i;
            VoxyDepth.texs[i] = GpuCompat.createCopyTexture(() -> "millida_fg_voxy_depth_" + s, TexFmt.DEPTH32, w, h);
            VoxyDepth.views[i] = GpuCompat.view(texs[i]);
        }
        texW = w;
        texH = h;
        return true;
    }

    private static boolean ensureGl(int dstId) {
        if (program == 0) {
            int vs = VoxyDepth.shader(35633, VS);
            int fs = VoxyDepth.shader(35632, FS);
            program = GL20.glCreateProgram();
            GL20.glAttachShader((int)program, (int)vs);
            GL20.glAttachShader((int)program, (int)fs);
            GL20.glLinkProgram((int)program);
            GL20.glDeleteShader((int)vs);
            GL20.glDeleteShader((int)fs);
            if (GL20.glGetProgrami((int)program, (int)35714) == 0) {
                throw new IllegalStateException("\u043b\u0438\u043d\u043a\u043e\u0432\u043a\u0430 \u043a\u043e\u043f\u0438\u0438 \u0433\u043b\u0443\u0431\u0438\u043d\u044b Voxy: " + GL20.glGetProgramInfoLog((int)program));
            }
            uniSrc = GL20.glGetUniformLocation((int)program, (CharSequence)"Src");
            uniScale = GL20.glGetUniformLocation((int)program, (CharSequence)"Scale");
            vao = GL30.glGenVertexArrays();
            sampler = GL33.glGenSamplers();
            GL33.glSamplerParameteri((int)sampler, (int)10241, (int)9728);
            GL33.glSamplerParameteri((int)sampler, (int)10240, (int)9728);
            GL33.glSamplerParameteri((int)sampler, (int)34892, (int)0);
        }
        if (fbo == 0 || fboTexId != dstId) {
            int prevDraw = GL11.glGetInteger((int)36006);
            if (fbo == 0) {
                fbo = GL30.glGenFramebuffers();
            }
            GL30.glBindFramebuffer((int)36009, (int)fbo);
            GL30.glFramebufferTexture2D((int)36009, (int)36096, (int)3553, (int)dstId, (int)0);
            GL11.glDrawBuffer((int)0);
            int status = GL30.glCheckFramebufferStatus((int)36009);
            GL30.glBindFramebuffer((int)36009, (int)prevDraw);
            if (status != 36053) {
                throw new IllegalStateException("\u043a\u0430\u0434\u0440\u043e\u0432\u044b\u0439 \u0431\u0443\u0444\u0435\u0440 \u043a\u043e\u043f\u0438\u0438 \u0433\u043b\u0443\u0431\u0438\u043d\u044b Voxy \u043d\u0435\u043f\u043e\u043b\u043e\u043d: " + status);
            }
            fboTexId = dstId;
        }
        return true;
    }

    private static int shader(int type, String src) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)src);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            throw new IllegalStateException("\u043a\u043e\u043c\u043f\u0438\u043b\u044f\u0446\u0438\u044f \u043a\u043e\u043f\u0438\u0438 \u0433\u043b\u0443\u0431\u0438\u043d\u044b Voxy: " + GL20.glGetShaderInfoLog((int)s));
        }
        return s;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void run(int srcId, float scaleX, float scaleY, int w, int h) {
        int drawFbo = GL11.glGetInteger((int)36006);
        int prog = GL11.glGetInteger((int)35725);
        int prevVao = GL11.glGetInteger((int)34229);
        int activeTex = GL11.glGetInteger((int)34016);
        GL13.glActiveTexture((int)33999);
        int unitTex = GL11.glGetInteger((int)32873);
        int unitSampler = GL11.glGetInteger((int)35097);
        int[] vp = new int[4];
        GL11.glGetIntegerv((int)2978, (int[])vp);
        boolean depthTest = GL11.glIsEnabled((int)2929);
        int depthFunc = GL11.glGetInteger((int)2932);
        boolean depthMask = GL11.glGetBoolean((int)2930);
        ByteBuffer cm = BufferUtils.createByteBuffer((int)16);
        GL11.glGetBooleanv((int)3107, (ByteBuffer)cm);
        boolean blend = GL11.glIsEnabled((int)3042);
        boolean scissor = GL11.glIsEnabled((int)3089);
        boolean cull = GL11.glIsEnabled((int)2884);
        boolean stencil = GL11.glIsEnabled((int)2960);
        try {
            GL30.glBindFramebuffer((int)36009, (int)fbo);
            GL11.glViewport((int)0, (int)0, (int)w, (int)h);
            GL11.glDisable((int)3042);
            GL11.glDisable((int)3089);
            GL11.glDisable((int)2884);
            GL11.glDisable((int)2960);
            GL11.glEnable((int)2929);
            GL11.glDepthFunc((int)519);
            GL11.glDepthMask((boolean)true);
            GL11.glColorMask((boolean)false, (boolean)false, (boolean)false, (boolean)false);
            GL20.glUseProgram((int)program);
            GL30.glBindVertexArray((int)vao);
            GL11.glBindTexture((int)3553, (int)srcId);
            GL33.glBindSampler((int)15, (int)sampler);
            GL20.glUniform1i((int)uniSrc, (int)15);
            GL20.glUniform2f((int)uniScale, (float)scaleX, (float)scaleY);
            GL11.glDrawArrays((int)4, (int)0, (int)3);
        }
        catch (Throwable throwable) {
            GL33.glBindSampler((int)15, (int)unitSampler);
            GL11.glBindTexture((int)3553, (int)unitTex);
            GL13.glActiveTexture((int)activeTex);
            GL30.glBindVertexArray((int)prevVao);
            GL20.glUseProgram((int)prog);
            GL11.glColorMask((cm.get(0) != 0 ? 1 : 0) != 0, (cm.get(1) != 0 ? 1 : 0) != 0, (cm.get(2) != 0 ? 1 : 0) != 0, (cm.get(3) != 0 ? 1 : 0) != 0);
            GL11.glDepthMask((boolean)depthMask);
            GL11.glDepthFunc((int)depthFunc);
            VoxyDepth.set(2929, depthTest);
            VoxyDepth.set(2960, stencil);
            VoxyDepth.set(2884, cull);
            VoxyDepth.set(3089, scissor);
            VoxyDepth.set(3042, blend);
            GL11.glViewport((int)vp[0], (int)vp[1], (int)vp[2], (int)vp[3]);
            GL30.glBindFramebuffer((int)36009, (int)drawFbo);
            throw throwable;
        }
        GL33.glBindSampler((int)15, (int)unitSampler);
        GL11.glBindTexture((int)3553, (int)unitTex);
        GL13.glActiveTexture((int)activeTex);
        GL30.glBindVertexArray((int)prevVao);
        GL20.glUseProgram((int)prog);
        GL11.glColorMask((cm.get(0) != 0 ? 1 : 0) != 0, (cm.get(1) != 0 ? 1 : 0) != 0, (cm.get(2) != 0 ? 1 : 0) != 0, (cm.get(3) != 0 ? 1 : 0) != 0);
        GL11.glDepthMask((boolean)depthMask);
        GL11.glDepthFunc((int)depthFunc);
        VoxyDepth.set(2929, depthTest);
        VoxyDepth.set(2960, stencil);
        VoxyDepth.set(2884, cull);
        VoxyDepth.set(3089, scissor);
        VoxyDepth.set(3042, blend);
        GL11.glViewport((int)vp[0], (int)vp[1], (int)vp[2], (int)vp[3]);
        GL30.glBindFramebuffer((int)36009, (int)drawFbo);
    }

    private static void set(int cap, boolean on) {
        if (on) {
            GL11.glEnable((int)cap);
        } else {
            GL11.glDisable((int)cap);
        }
    }

    public static void release() {
        valid = false;
        prevValid = false;
        for (int i = 0; i < 2; ++i) {
            if (views[i] != null) {
                views[i].close();
                VoxyDepth.views[i] = null;
            }
            if (texs[i] != null) {
                texs[i].close();
                VoxyDepth.texs[i] = null;
            }
            VoxyDepth.fboTexIds[i] = 0;
        }
        view = null;
        tex = null;
        texW = -1;
        texH = -1;
        fboTexId = 0;
    }

    static {
        fbos = new int[2];
        fboTexIds = new int[2];
        texs = new Tex[2];
        views = new TexView[2];
        texW = -1;
        texH = -1;
    }
}

