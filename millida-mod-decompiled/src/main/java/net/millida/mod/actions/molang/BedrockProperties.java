/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_2960
 *  net.minecraft.class_5321
 *  net.minecraft.class_6880
 *  net.minecraft.class_9331
 */
package net.millida.mod.actions.molang;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.millida.mod.actions.compat.Mc;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_2960;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9331;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class BedrockProperties {
    private static final Map<String, Function<class_1297, Object>> GLOBAL = new ConcurrentHashMap<String, Function<class_1297, Object>>();
    private static final Map<String, Map<class_1299<?>, Function<class_1297, Object>>> PER_TYPE = new ConcurrentHashMap();

    private BedrockProperties() {
    }

    public static void register(String name, Function<class_1297, Object> provider) {
        GLOBAL.put(name, provider);
    }

    public static <E extends class_1297> void register(class_1299<E> type, String name, Function<E, Object> provider) {
        PER_TYPE.computeIfAbsent(name, var0x -> new ConcurrentHashMap<class_1299<?>, Function<class_1297, Object>>()).put(type, e -> provider.apply((E)e));
    }

    public static Object get(class_1297 entity, String name) {
        Function<class_1297, Object> f;
        if (entity == null) {
            return null;
        }
        Map<class_1299<?>, Function<class_1297, Object>> perType = PER_TYPE.get(name);
        if (perType != null && (f = perType.get(entity.method_5864())) != null) {
            return f.apply(entity);
        }
        f = GLOBAL.get(name);
        return f == null ? null : f.apply(entity);
    }

    public static <T> String keyPath(class_6880<T> holder) {
        return holder == null ? null : (String)holder.method_40230().map(class_5321::method_29177).map(class_2960::method_12832).orElse(null);
    }

    private static Object climateVariant(class_1297 entity) {
        for (class_9331<? extends class_6880<?>> class_93312 : Mc.CLIMATE_COMPONENTS) {
            class_6880 holder = (class_6880)entity.method_58694(class_93312);
            if (holder == null) continue;
            return BedrockProperties.keyPath(holder);
        }
        return null;
    }

    static {
        BedrockProperties.register("minecraft:climate_variant", BedrockProperties::climateVariant);
    }
}

