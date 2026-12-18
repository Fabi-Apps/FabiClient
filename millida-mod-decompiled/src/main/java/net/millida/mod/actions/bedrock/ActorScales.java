/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.bedrock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ActorScales {
    private static final Map<class_1299<?>, ToDoubleFunction<class_1309>> PROVIDERS = new ConcurrentHashMap();

    private ActorScales() {
    }

    public static <E extends class_1297> void register(class_1299<E> type, ToDoubleFunction<E> scale) {
        PROVIDERS.put((class_1299<class_1297>)type, e -> scale.applyAsDouble((E)e));
    }

    public static float correction(class_1297 entity) {
        ToDoubleFunction<class_1309> p = PROVIDERS.get(entity.method_5864());
        if (p != null && entity instanceof class_1309) {
            class_1309 living = (class_1309)entity;
            float age = living.method_17825();
            return age > 0.0f ? (float)p.applyAsDouble(living) / age : 1.0f;
        }
        return 1.0f;
    }
}

