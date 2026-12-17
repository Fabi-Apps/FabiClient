/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.render;

import java.lang.reflect.Method;
import net.millida.mod.actions.render.BedrockRenderTypes;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

public final class ShaderCompat {
    private static final String MODE = System.getProperty("ans.vanillaOutline", "auto").trim().toLowerCase();
    private static boolean irisResolved;
    private static Object irisApi;
    private static Method irisInUse;

    private ShaderCompat() {
    }

    public static boolean shadersActive() {
        if (MODE.equals("on") || MODE.equals("true")) {
            return true;
        }
        if (!MODE.equals("off") && !MODE.equals("false")) {
            if (!irisResolved) {
                irisResolved = true;
                try {
                    Class<?> var0 = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    irisApi = var0.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                    irisInUse = var0.getMethod("isShaderPackInUse", new Class[0]);
                }
                catch (Throwable var2) {
                    irisApi = null;
                    irisInUse = null;
                }
            }
            if (irisInUse == null) {
                return false;
            }
            try {
                return Boolean.TRUE.equals(irisInUse.invoke(irisApi, new Object[0]));
            }
            catch (Throwable var1) {
                return false;
            }
        }
        return false;
    }

    public static class_1921 additive(class_2960 var0, float var1, float var2, boolean var3) {
        return ShaderCompat.shadersActive() ? class_12249.method_76014((class_2960)var0) : BedrockRenderTypes.additive(var0, var1, var2, var3);
    }
}

