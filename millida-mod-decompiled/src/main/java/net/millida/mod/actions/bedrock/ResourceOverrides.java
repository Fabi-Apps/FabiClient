/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.bedrock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_2960;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ResourceOverrides {
    private static final Map<class_1299<?>, Provider> GEOMETRY = new ConcurrentHashMap();
    private static final Map<class_1299<?>, Provider> TEXTURE = new ConcurrentHashMap();

    private ResourceOverrides() {
    }

    public static void geometry(class_1299<?> type, Provider provider) {
        GEOMETRY.put(type, provider);
    }

    public static void texture(class_1299<?> type, Provider provider) {
        TEXTURE.put(type, provider);
    }

    static class_2960 resolve(class_1297 entity, String prefix, String key) {
        Map<class_1299<?>, Provider> map;
        if (entity == null) {
            return null;
        }
        if (prefix.startsWith("geometry")) {
            map = GEOMETRY;
        } else if (prefix.startsWith("texture")) {
            map = TEXTURE;
        } else {
            map = null;
        }
        if (map != null && !map.isEmpty()) {
            Provider p = map.get(entity.method_5864());
            return p == null ? null : p.resolve(entity, key);
        }
        return null;
    }

    @FunctionalInterface
    public static interface Provider {
        public class_2960 resolve(class_1297 var1, String var2);
    }
}

