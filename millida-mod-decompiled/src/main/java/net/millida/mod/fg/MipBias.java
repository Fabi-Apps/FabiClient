/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import java.util.Iterator;
import net.millida.mod.fg.FailSafe;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.IrisTerrainSamplers;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL33;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MipBias {
    private static final int MAX_TEXTURE_MAX_ANISOTROPY = 34047;
    private static final float MIN_BIAS = -2.5f;
    private static Float lastBias;
    private static Float lastAnisotropy;
    private static Object lastSamplerSet;
    private static long lastIrisSignature;
    private static final int TEXTURE_LOD_BIAS = 34049;
    private static final int TEXTURE_MAX_ANISOTROPY = 34046;
    private static boolean loggedUnavailable;
    private static float hardwareMaxAnisotropy;

    private MipBias() {
    }

    public static void apply(boolean enabled, float renderScale, float extraBias, int anisotropy) {
        if (FailSafe.noGlContext()) {
            return;
        }
        float target = 0.0f;
        if (enabled) {
            target = (float)(Math.log(renderScale) / Math.log(2.0)) + extraBias;
            if (target < -2.5f) {
                target = -2.5f;
            }
            if (target > 0.0f) {
                target = 0.0f;
            }
        }
        float aniso = enabled ? Math.max(1.0f, Math.min(MipBias.hardwareMaxAnisotropy(), (float)anisotropy)) : 1.0f;
        Object samplers = GpuCompat.samplerSetToken();
        if (samplers != null) {
            long irisSig = IrisTerrainSamplers.signature();
            if (samplers != lastSamplerSet || irisSig != lastIrisSignature || lastBias == null || lastBias.floatValue() != target || lastAnisotropy == null || lastAnisotropy.floatValue() != aniso) {
                int applied = GpuCompat.applyLodBias(target, aniso, MipBias.hardwareMaxAnisotropy() > 1.0f);
                int iris = 0;
                boolean irisAniso = MipBias.hardwareMaxAnisotropy() > 1.0f && aniso > 1.0f;
                for (Object s : IrisTerrainSamplers.gpuSamplers()) {
                    iris += GpuCompat.applyLodBiasToSampler(s, target, aniso, irisAniso) ? 1 : 0;
                }
                Iterator<Integer> iterator = IrisTerrainSamplers.irisGlIds().iterator();
                while (iterator.hasNext()) {
                    int id = (Integer)iterator.next();
                    GL33.glSamplerParameterf((int)id, (int)34049, (float)target);
                    if (irisAniso) {
                        GL33.glSamplerParameterf((int)id, (int)34046, (float)aniso);
                    }
                    ++iris;
                }
                lastIrisSignature = irisSig;
                if (applied == 0) {
                    if (!loggedUnavailable) {
                        Fg.LOGGER.info("FabiClient FG: mip-bias \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d (\u043d\u0435 GL backend / \u0441\u044d\u043c\u043f\u043b\u0435\u0440\u044b \u0435\u0449\u0451 \u043d\u0435 \u0441\u043e\u0437\u0434\u0430\u043d\u044b)");
                        loggedUnavailable = true;
                    }
                } else {
                    lastSamplerSet = samplers;
                    lastBias = Float.valueOf(target);
                    lastAnisotropy = Float.valueOf(aniso);
                    Fg.LOGGER.info("FabiClient FG: mip-bias {}, \u0430\u043d\u0438\u0437\u043e\u0442\u0440\u043e\u043f\u0438\u044f {}x \u043f\u0440\u0438\u043c\u0435\u043d\u0435\u043d\u044b \u043a {} \u0441\u044d\u043c\u043f\u043b\u0435\u0440\u0430\u043c (+{} \u0441\u044d\u043c\u043f\u043b\u0435\u0440\u043e\u0432 \u043b\u0430\u043d\u0434\u0448\u0430\u0444\u0442\u0430 Iris)", new Object[]{Float.valueOf(target), Float.valueOf(aniso), applied, iris});
                }
            }
        }
    }

    private static float hardwareMaxAnisotropy() {
        if (hardwareMaxAnisotropy < 0.0f) {
            float max = 1.0f;
            try {
                if (GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
                    max = Math.max(1.0f, GL11.glGetFloat((int)34047));
                }
            }
            catch (Throwable var2) {
                max = 1.0f;
            }
            hardwareMaxAnisotropy = max;
            Fg.LOGGER.info("FabiClient FG: \u043c\u0430\u043a\u0441\u0438\u043c\u0430\u043b\u044c\u043d\u0430\u044f \u0430\u043d\u0438\u0437\u043e\u0442\u0440\u043e\u043f\u0438\u044f \u0434\u0440\u0430\u0439\u0432\u0435\u0440\u0430 {}x", (Object)Float.valueOf(max));
        }
        return hardwareMaxAnisotropy;
    }

    static {
        hardwareMaxAnisotropy = -1.0f;
    }
}

