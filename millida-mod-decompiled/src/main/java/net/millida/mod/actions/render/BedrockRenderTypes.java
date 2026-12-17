/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12247
 *  net.minecraft.class_12247$class_12248
 *  net.minecraft.class_12249
 *  net.minecraft.class_12250
 *  net.minecraft.class_12250$class_12251
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.render;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.compat.Pipelines;
import net.minecraft.class_12247;
import net.minecraft.class_12249;
import net.minecraft.class_12250;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

public final class BedrockRenderTypes {
    private static final Map<Object, class_1921> CACHE = new ConcurrentHashMap<Object, class_1921>();
    private static Method create;

    private BedrockRenderTypes() {
    }

    public static class_1921 additive(class_2960 var0, float var1, float var2, boolean var3) {
        class_1921 var6;
        Key var4 = new Key(var3, var0, var1, var2);
        class_1921 var5 = CACHE.get(var4);
        if (var5 != null) {
            return var5;
        }
        if (CACHE.size() > 4096) {
            CACHE.clear();
        }
        try {
            class_12247.class_12248 var9 = Pipelines.additive(var3).method_75934("Sampler0", var0).method_75933((class_12250)new class_12250.class_12251(var1, var2));
            if (Pipelines.sortsOnUpload()) {
                var9.method_75937();
            }
            class_12247 var7 = var9.method_75938();
            var6 = BedrockRenderTypes.create("ans_additive", var7);
        }
        catch (ReflectiveOperationException | RuntimeException var8) {
            ActionsCommon.LOGGER.warn("[ans] additive render type unavailable ({}), using eyes", (Object)var8.toString());
            var6 = class_12249.method_76014((class_2960)var0);
        }
        CACHE.put(var4, var6);
        return var6;
    }

    private static class_1921 create(String var0, class_12247 var1) throws ReflectiveOperationException {
        if (create == null) {
            Method var2 = class_1921.class.getDeclaredMethod("create", String.class, class_12247.class);
            var2.setAccessible(true);
            create = var2;
        }
        return (class_1921)create.invoke(null, var0, var1);
    }

    private record Key(boolean one, class_2960 texture, float u, float v) {
    }
}

