/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12247
 *  net.minecraft.class_12247$class_12248
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.particle;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.compat.Pipelines;
import net.millida.mod.actions.particle.ParticleDef;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

final class ParticleRenderTypes {
    private static final Map<Key, class_1921> CACHE = new ConcurrentHashMap<Key, class_1921>();
    private static Method create;
    private static boolean warned;

    private ParticleRenderTypes() {
    }

    static class_1921 get(class_2960 var0, ParticleDef.Render var1) {
        return CACHE.computeIfAbsent(new Key(var0, var1), var0x -> {
            class_12247.class_12248 var2 = Pipelines.particle(switch (var0x.render()) {
                case ParticleDef.Render.BLEND -> 1;
                case ParticleDef.Render.ADD -> 2;
                default -> 0;
            }).method_75934("Sampler0", var0x.texture()).method_75928();
            if ((var0x.render() == ParticleDef.Render.BLEND || var0x.render() == ParticleDef.Render.ADD) && Pipelines.sortsOnUpload()) {
                var2.method_75937();
            }
            try {
                return ParticleRenderTypes.create("ans_bedrock_particle_" + var0x.render().name().toLowerCase(Locale.ROOT), var2.method_75938());
            }
            catch (ReflectiveOperationException | RuntimeException var4) {
                if (!warned) {
                    ActionsCommon.LOGGER.warn("[ans] particle render type unavailable ({}); Bedrock particles are not drawn", (Object)var4.toString());
                }
                warned = true;
                return null;
            }
        });
    }

    private static class_1921 create(String var0, class_12247 var1) throws ReflectiveOperationException {
        if (create == null) {
            Method var2 = class_1921.class.getDeclaredMethod("create", String.class, class_12247.class);
            var2.setAccessible(true);
            create = var2;
        }
        return (class_1921)create.invoke(null, var0, var1);
    }

    private record Key(class_2960 texture, ParticleDef.Render render) {
    }
}

