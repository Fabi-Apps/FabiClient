/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_5617
 */
package net.millida.mod.actions.mob;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.mixin.client.EntityRenderersInvoker;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.ReplacedEntityRenderer;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_5617;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class AnimatedMobs {
    private static final Map<class_1299<?>, AnimatedMob<?>> MOBS = new LinkedHashMap();
    private static boolean renderersRegistered;

    private AnimatedMobs() {
    }

    public static synchronized <E extends class_1297> AnimatedMob<E> register(AnimatedMob<E> mob) {
        AnimatedMob<E> previous = (AnimatedMob<E>)((Map)MOBS).put(mob.type(), mob);
        if (previous != null) {
            ActionsCommon.LOGGER.warn("[ans] {} replaces earlier registration {}", mob, previous);
        }
        if (renderersRegistered) {
            AnimatedMobs.registerRenderer(mob);
        }
        return mob;
    }

    public static AnimatedMob<?> get(class_1299<?> type) {
        return MOBS.get(type);
    }

    public static Collection<AnimatedMob<?>> all() {
        return Collections.unmodifiableCollection(MOBS.values());
    }

    public static synchronized void registerRenderers() {
        for (AnimatedMob<?> mob : MOBS.values()) {
            AnimatedMobs.registerRenderer(mob);
        }
        renderersRegistered = true;
        ActionsCommon.LOGGER.info("[ans] Replaced renderers for {} mob type(s): {}", (Object)MOBS.size(), MOBS.values());
    }

    private static <E extends class_1297> void registerRenderer(AnimatedMob<E> mob) {
        if (!mob.effectsOnly()) {
            class_5617 vanilla = AnimatedMobs.vanillaProvider(mob.type());
            AnimatedMob.RendererFactory custom = mob.renderer();
            class_5617 replaced = custom != null ? context -> custom.create(context, mob, vanilla) : context -> {
                if (mob.living()) {
                    return new ReplacedMobRenderer(context, mob, vanilla);
                }
                return new ReplacedEntityRenderer(context, mob, vanilla);
            };
            EntityRenderersInvoker.actions$register(mob.type(), context -> vanilla != null && !ActionsSwitch.live() ? vanilla.create(context) : ActionsLayers.built(replaced.create(context)));
        }
    }

    private static <E extends class_1297> class_5617<E> vanillaProvider(class_1299<E> type) {
        return (class_5617)EntityRenderersInvoker.actions$providers().get(type);
    }
}

