/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.animation.CapeChain;
import net.millida.core.animation.cape.CapeMotion;
import net.millida.core.animation.cape.CapeRig;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxScene;

public final class CapeCloth {
    public static final String SMOOTH = "smooth";
    public static final String BLOCKY = "blocky";
    public static final String MILLIDA = "millida";
    public static final String VANILLA = "vanilla";
    public static final String SIMULATION = "simulation";
    public static final String SIMULATION_3D = "simulation_3d";
    public static final String DUNGEONS = "dungeons";
    public static final int GRAVITY = 25;
    public static final int HEIGHT = 6;
    public static final int STRAFE = 2;
    static final float WAVES_AT = 50.0f;
    public static final int SMOOTH_PIECES = 16;
    public static final int BLOCKY_PIECES = 4;
    static final int LINKS = 16;
    static final int LOW_QUALITY_LINKS = 8;
    static final int LIMIT = 256;
    static final long FORGET_NANOS = 10000000000L;
    private static final double NANOS = 1.0E9;
    private static final double PHASE_SPREAD = 0.6180339887498949;
    private static final Map<Integer, Worn> WORN = new HashMap<Integer, Worn>();

    private CapeCloth() {
    }

    public static boolean active() {
        return VisualEffects.state("wavey_cape") != null;
    }

    public static boolean simulated() {
        ModuleState state = VisualEffects.state("wavey_cape");
        return state != null && CapeCloth.kind(state.text("movement")) != null;
    }

    static CapeRig.Kind kind(String movement) {
        if (SIMULATION.equals(movement)) {
            return CapeRig.Kind.SIMPLE;
        }
        if (SIMULATION_3D.equals(movement)) {
            return CapeRig.Kind.FULL_3D;
        }
        if (DUNGEONS.equals(movement)) {
            return CapeRig.Kind.DUNGEONS;
        }
        return null;
    }

    public static float wind() {
        ModuleState state = VisualEffects.state("wavey_cape");
        return state == null ? 0.5f : Math.max(0.0f, Math.min(1.0f, (float)state.integer("wind") / 100.0f));
    }

    public static float phaseOf(int seed) {
        return CapeCloth.phase(seed);
    }

    public static int pieces() {
        ModuleState state = VisualEffects.state("wavey_cape");
        return CapeCloth.pieces(state == null ? SMOOTH : state.text("style"), FxScene.lowQuality());
    }

    static int pieces(String style, boolean lowQuality) {
        return lowQuality || BLOCKY.equals(style) ? 4 : 16;
    }

    static int links(int pieces, boolean lowQuality) {
        return lowQuality && 8 % pieces == 0 ? 8 : 16;
    }

    static float pitch(float flap, float lean, float response) {
        return 6.0f + (lean / 2.0f + flap) * response;
    }

    public static float leanFor(float pitchDegrees) {
        return (pitchDegrees - 6.0f) * 2.0f;
    }

    public static void pose(int entity, CapeMotion motion, long nanos, int pieces, float[] bends, float[] turns) {
        ModuleState state = VisualEffects.state("wavey_cape");
        if (state == null) {
            CapeCloth.rigid(CapeCloth.pitch(motion.flap(), motion.lean(), 1.0f), pieces, bends, turns);
            return;
        }
        CapeCloth.pose(state.text("movement"), state.integer("response"), state.integer("wind"), state.integer("gravity"), state.integer("height"), state.integer("strafe"), FxScene.lowQuality(), entity, motion, nanos, pieces, bends, turns);
    }

    static void pose(String movement, int response, int wind, int gravity, int height, int strafe, boolean lowQuality, int entity, CapeMotion motion, long nanos, int pieces, float[] bends, float[] turns) {
        CapeRig.Kind kind = CapeCloth.kind(movement);
        if (kind == null && VANILLA.equals(movement)) {
            CapeCloth.rigid(CapeCloth.pitch(motion.flap(), motion.lean(), (float)response / 100.0f), pieces, bends, turns);
            int span = 16 / pieces;
            float above = 0.0f;
            int piece = 0;
            while (piece < pieces) {
                float swing = CapeRig.windSwing(piece * span, nanos, motion.underwater(), (float)wind / 50.0f);
                int n = piece++;
                bends[n] = bends[n] + (swing - above);
                above = swing;
            }
            return;
        }
        Worn worn = CapeCloth.worn(entity, nanos);
        if (kind != null) {
            worn.chain = null;
            if (worn.rig == null || worn.rig.kind() != kind) {
                worn.rig = new CapeRig(kind);
            }
            worn.seen = nanos;
            worn.rig.advance(motion, nanos, gravity, height, strafe);
            worn.rig.pose(motion, nanos, pieces, (float)wind / 50.0f, bends, turns);
            return;
        }
        worn.rig = null;
        int links = CapeCloth.links(pieces, lowQuality);
        if (worn.chain == null || worn.chain.links() != links) {
            worn.chain = new CapeChain(links);
        }
        float target = CapeCloth.pitch(motion.flap(), motion.lean(), (float)response / 100.0f);
        float seconds = (float)((double)(nanos - worn.seen) / 1.0E9);
        worn.seen = nanos;
        worn.chain.advance(seconds, target, (float)wind / 100.0f, CapeCloth.phase(entity));
        worn.chain.bends(pieces, bends);
        for (int i = 0; i < pieces * 2; ++i) {
            turns[i] = 0.0f;
        }
    }

    private static void rigid(float pitch, int pieces, float[] bends, float[] turns) {
        bends[0] = pitch;
        for (int piece = 1; piece < pieces; ++piece) {
            bends[piece] = 0.0f;
        }
        for (int i = 0; i < pieces * 2; ++i) {
            turns[i] = 0.0f;
        }
    }

    public static void clear() {
        WORN.clear();
    }

    private static Worn worn(int entity, long nanos) {
        Integer key = entity;
        Worn worn = WORN.get(key);
        if (worn == null) {
            if (WORN.size() >= 256) {
                CapeCloth.forget(nanos);
            }
            worn = new Worn();
            worn.seen = nanos;
            WORN.put(key, worn);
        }
        return worn;
    }

    private static void forget(long nanos) {
        Iterator<Worn> each = WORN.values().iterator();
        while (each.hasNext()) {
            if (nanos - each.next().seen <= 10000000000L) continue;
            each.remove();
        }
        if (WORN.size() >= 256) {
            WORN.clear();
        }
    }

    static float phase(int entity) {
        double turn = (double)entity * 0.6180339887498949;
        return (float)((turn - Math.floor(turn)) * Math.PI * 2.0);
    }

    private static final class Worn {
        CapeChain chain;
        CapeRig rig;
        long seen;

        private Worn() {
        }
    }
}

