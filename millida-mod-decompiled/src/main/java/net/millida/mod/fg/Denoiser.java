/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jetbrains.annotations.Nullable
 */
package net.millida.mod.fg;

import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import org.jetbrains.annotations.Nullable;

public final class Denoiser {
    private static final int DENOISE_INFO_BYTES = 32;
    private static Tex texture;
    private static TexView view;
    private static int width;
    private static int height;
    private static UboRing infoBuffer;
    private static boolean voxyLogged;

    private Denoiser() {
    }

    public static TexView filter(TexView colorView, TexView depthView, int lowWidth, int lowHeight, float strength, float skyStrength, @Nullable TexView voxyDepth, boolean voxyReversed, float voxyNearRatio) {
        if (!(strength <= 0.0f && skyStrength <= 0.0f || depthView == null)) {
            Denoiser.ensure(lowWidth, lowHeight);
            Denoiser.ensureBuffer();
            Encoder encoder = GpuCompat.encoder();
            Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
            try (MappedBuffer mapped = GpuCompat.map(encoder, infoBuffer.next());){
                GpuCompat.std140(mapped.data()).putVec4(lowWidth, lowHeight, strength, skyStrength).putVec4(voxyReversed ? 1.0f : 0.0f, DepthConvention.reversed() ? 1.0f : 0.0f, (float)FgConfig.get().getSkyDetailGuardPercent() * 0.01f, voxyNearRatio);
            }
            GpuTimer.begin(2);
            try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG denoise", view);){
                pass.setPipeline(voxyDepth != null ? FgPipelines.DENOISE_VOXY : FgPipelines.DENOISE);
                pass.bindTexture("ColorSampler", colorView, nearest);
                pass.bindTexture("DepthSampler", depthView, nearest);
                if (voxyDepth != null) {
                    pass.bindTexture("VoxyDepthSampler", voxyDepth, nearest);
                    if (!voxyLogged && voxyNearRatio > 0.0f) {
                        voxyLogged = true;
                        Fg.LOGGER.info("FabiClient FG: \u0448\u0443\u043c\u043e\u0434\u0430\u0432 -- \u043b\u043e\u0434\u044b Voxy \u0441\u0447\u0438\u0442\u0430\u044e\u0442\u0441\u044f \u0433\u0435\u043e\u043c\u0435\u0442\u0440\u0438\u0435\u0439 (\u0431\u043b\u0438\u0436\u043d\u044f\u044f Voxy / \u043c\u0438\u0440\u0430 = {})", (Object)Float.valueOf(voxyNearRatio));
                    }
                }
                pass.setUniform("DenoiseInfo", infoBuffer.current());
                GpuCompat.draw(pass, 3);
            }
            GpuTimer.end(2);
            return view;
        }
        Denoiser.release();
        return colorView;
    }

    public static void release() {
        if (texture != null) {
            view.close();
            texture.close();
            texture = null;
            view = null;
            width = -1;
            height = -1;
        }
    }

    private static void ensure(int w, int h) {
        if (texture == null || width != w || height != h) {
            if (texture != null) {
                view.close();
                texture.close();
            }
            texture = GpuCompat.createTexture(() -> "millida_fg_denoise", TexFmt.RGBA8, w, h);
            view = GpuCompat.view(texture);
            width = w;
            height = h;
        }
    }

    private static void ensureBuffer() {
        if (infoBuffer == null) {
            infoBuffer = new UboRing(() -> "millida_fg_denoise_info", 32);
        }
    }

    static {
        width = -1;
        height = -1;
    }
}

