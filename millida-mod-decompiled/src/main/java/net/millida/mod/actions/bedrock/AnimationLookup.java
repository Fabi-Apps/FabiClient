/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  software.bernie.geckolib.cache.BakedAnimationCache
 *  software.bernie.geckolib.cache.GeckoLibResources
 *  software.bernie.geckolib.cache.animation.Animation
 */
package net.millida.mod.actions.bedrock;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.compat.Geo;
import net.minecraft.class_2960;
import software.bernie.geckolib.cache.BakedAnimationCache;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.cache.animation.Animation;

public final class AnimationLookup {
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static BakedAnimationCache seenCache;
    private static int generation;

    private AnimationLookup() {
    }

    public static synchronized int generation() {
        BakedAnimationCache cache = GeckoLibResources.getBakedAnimations();
        if (cache != seenCache) {
            seenCache = cache;
            WARNED.clear();
            ++generation;
        }
        return generation;
    }

    public static Animation baked(class_2960 file, String name) {
        if (file == null) {
            return null;
        }
        Animation animation = Geo.animation(file, name);
        if (animation == null && WARNED.add(String.valueOf(file) + "|" + name)) {
            ActionsCommon.LOGGER.warn("[ans] Animation '{}' not found in GeckoLib animation file {}", (Object)name, (Object)file);
        }
        return animation;
    }
}

