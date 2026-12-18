/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 */
package net.millida.mod.actions.bedrock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntBiFunction;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ChangeColors {
    public static final int NONE = -1;
    private static final Map<class_1299<?>, ToIntBiFunction<class_1297, Float>> PROVIDERS = new ConcurrentHashMap();
    private static final Map<class_1299<?>, TextureTint<class_1297>> TEXTURE_TINTS = new ConcurrentHashMap();

    private ChangeColors() {
    }

    public static <E extends class_1297> void register(class_1299<E> type, ToIntBiFunction<E, Float> provider) {
        PROVIDERS.put((class_1299<class_1297>)type, (e, pt) -> provider.applyAsInt((E)e, pt));
    }

    public static int get(class_1297 entity, float partialTick) {
        ToIntBiFunction<class_1297, Float> p = PROVIDERS.get(entity.method_5864());
        return p == null ? -1 : p.applyAsInt(entity, Float.valueOf(partialTick));
    }

    public static <E extends class_1297> void registerTextureTints(class_1299<E> type, TextureTint<E> provider) {
        TEXTURE_TINTS.put((class_1299<class_1297>)type, (e, pt, i) -> provider.argb((E)e, pt, i));
    }

    public static int textureTint(class_1297 entity, float partialTick, int index) {
        TextureTint<class_1297> p = TEXTURE_TINTS.get(entity.method_5864());
        return p == null ? -1 : p.argb(entity, partialTick, index);
    }

    @FunctionalInterface
    public static interface TextureTint<E extends class_1297> {
        public int argb(E var1, float var2, int var3);
    }
}

