/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_1297
 *  net.minecraft.class_742
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.mob.player;

import java.util.Map;
import java.util.WeakHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityBundles;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangVars;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_1297;
import net.minecraft.class_742;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PaperDoll {
    private static final int V_IS_PAPERDOLL = MolangVars.id("is_paperdoll");
    private static final Map<class_1297, EntityRuntime> RUNTIMES = new WeakHashMap<class_1297, EntityRuntime>();
    private static boolean failed;
    private static long lastLog;

    private PaperDoll() {
    }

    static boolean tick(AnimatedMob<?> mob, class_742 player, class_10042 state, float partialTick) {
        if (failed) {
            return false;
        }
        EntityBundle bundle = EntityBundles.get(mob.id(), mob.bundleFor((class_1297)player));
        if (bundle == null) {
            return false;
        }
        try {
            FrameResult frame = PaperDoll.runtime(player, bundle).tick((class_1297)player, partialTick, (GeoRenderState)state);
            state.addGeckolibData(FrameResult.TICKET, frame);
            if (ReplacedMobRenderer.debug && System.currentTimeMillis() - lastLog > 2000L) {
                lastLog = System.currentTimeMillis();
                ActionsCommon.LOGGER.info("[ans] paper doll {}: {} layers={}", new Object[]{player.method_5477().getString(), RUNTIMES.get(player).describe(false), frame.layers().stream().map(l -> l.model().method_12832() + "|" + l.texture().method_12832()).toList()});
            }
            return true;
        }
        catch (RuntimeException var6) {
            failed = true;
            ActionsCommon.LOGGER.error("[ans] paper-doll runtime failed; the doll draws its rest pose from now on (logged once)", (Throwable)var6);
            return false;
        }
    }

    private static EntityRuntime runtime(class_742 player, EntityBundle bundle) {
        EntityRuntime rt = RUNTIMES.get(player);
        if (rt == null || rt.bundle() != bundle || rt.generation() != AnimationLookup.generation()) {
            rt = new EntityRuntime("player", bundle).firstPerson(false, PaperDoll::engineVariables).ui(true);
            RUNTIMES.put((class_1297)player, rt);
        }
        return rt;
    }

    private static void engineVariables(MolangContext c) {
        c.vars.set(V_IS_PAPERDOLL, 1.0);
    }

    public static EntityRuntime runtime(class_1297 player) {
        return RUNTIMES.get(player);
    }
}

