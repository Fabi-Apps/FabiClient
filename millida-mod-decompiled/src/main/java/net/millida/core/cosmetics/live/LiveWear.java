/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.millida.core.animation.CapeChain;
import net.millida.core.cosmetics.live.LiveMotion;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshBone;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;

public final class LiveWear {
    public static final float FOLD_DEGREES = 30.0f;
    public static final float SPREAD_DEGREES = 22.0f;
    public static final float FLAP_IDLE_DEGREES = 3.0f;
    public static final float FLAP_WALK_DEGREES = 10.5f;
    public static final float FLAP_RUN_DEGREES = 8.0f;
    public static final float FLAP_GLIDE_DEGREES = 0.6f;
    public static final float FORWARD_SPREAD_DEGREES = 16.0f;
    static final float IDLE_RATE = 2.4f;
    static final float WALK_RATE = 5.0f;
    static final float SETTLE_PER_TICK = 0.92f;
    static final float FOLD_RATE = 2.2f;
    static final long FOLD_AFTER_MILLIS = 500L;
    static final float BACKPACK_SWING = 0.07f;
    static final float BACKPACK_BOB = 0.6f;
    static final float CLOTH_STRENGTH = 0.55f;
    static final float MAX_BEND = 40.0f;
    static final float MAX_STEP = 0.1f;
    static final String[] BACKPACK_WORDS = new String[]{"backpack", "bag", "pack", "satchel", "\u0440\u044e\u043a\u0437\u0430\u043a"};
    static final String[] CLOTH_WORDS = new String[]{"tail", "scarf", "ribbon", "tassel", "\u0445\u0432\u043e\u0441\u0442", "\u0448\u0430\u0440\u0444"};
    private static final Map<GeometryMesh, Rig> RIGS = new WeakHashMap<GeometryMesh, Rig>();
    private float fold = 1.0f;
    private float phase;
    private float flapStrength = 3.0f;
    private float forward;
    private long updatedAt = -1L;
    private CapeChain chain;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Rig rig(GeometryMesh mesh) {
        Map<GeometryMesh, Rig> map = RIGS;
        synchronized (map) {
            Rig known = RIGS.get(mesh);
            if (known != null) {
                return known;
            }
        }
        List<MeshBone> bones = mesh.bones();
        ArrayList<Integer> wings = new ArrayList<Integer>();
        ArrayList<Float> sides = new ArrayList<Float>();
        ArrayList<Integer> carried = new ArrayList<Integer>();
        ArrayList<Integer> cloth = new ArrayList<Integer>();
        boolean backpack = false;
        float[] side = new float[bones.size()];
        for (int i = 0; i < bones.size(); ++i) {
            boolean parentIsWing;
            MeshBone bone = bones.get(i);
            String name = bone.name().toLowerCase(Locale.ROOT);
            side[i] = name.contains("wing") ? LiveWear.sideOf(name, bone.absoluteX()) : 0.0f;
            boolean bl = parentIsWing = bone.parent() >= 0 && side[bone.parent()] != 0.0f;
            if (side[i] != 0.0f && !parentIsWing) {
                wings.add(i);
                sides.add(Float.valueOf(side[i]));
            }
            if (bone.anchor() != null && bone.anchor() != PlayerAnchor.ROOT) {
                carried.add(i);
            }
            if (LiveWear.containsAny(name, CLOTH_WORDS)) {
                cloth.add(i);
            }
            if (!LiveWear.containsAny(name, BACKPACK_WORDS)) continue;
            backpack = true;
        }
        float[] wingSides = new float[sides.size()];
        for (int i = 0; i < wingSides.length; ++i) {
            wingSides[i] = ((Float)sides.get(i)).floatValue();
        }
        Rig made = new Rig(LiveWear.ints(wings), wingSides, LiveWear.ints(carried), LiveWear.ints(cloth), backpack);
        Map<GeometryMesh, Rig> map2 = RIGS;
        synchronized (map2) {
            RIGS.put(mesh, made);
        }
        return made;
    }

    static float sideOf(String name, float absoluteX) {
        if (name.contains("left") || name.endsWith("_l") || name.contains("_l_")) {
            return 1.0f;
        }
        if (name.contains("right") || name.endsWith("_r") || name.contains("_r_")) {
            return -1.0f;
        }
        if (absoluteX >= 1.0f) {
            return 1.0f;
        }
        if (absoluteX <= -1.0f) {
            return -1.0f;
        }
        return 0.0f;
    }

    public static boolean isBackpack(String itemId, GeometryMesh mesh) {
        if (itemId != null && LiveWear.containsAny(itemId.toLowerCase(Locale.ROOT), BACKPACK_WORDS)) {
            return true;
        }
        return LiveWear.rig((GeometryMesh)mesh).backpack;
    }

    public static boolean hasCloth(GeometryMesh mesh) {
        return LiveWear.rig((GeometryMesh)mesh).cloth.length > 0;
    }

    public static boolean hasWings(GeometryMesh mesh) {
        return LiveWear.rig((GeometryMesh)mesh).wings.length > 0;
    }

    public float step(long now) {
        float step = this.updatedAt < 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.updatedAt) / 1000.0f));
        this.updatedAt = now;
        return step;
    }

    public void wings(MeshPose pose, LiveMotion motion, float step, long now) {
        float rate;
        float targetStrength;
        Rig rig = LiveWear.rig(pose.mesh());
        if (rig.wings.length == 0) {
            return;
        }
        float want = motion.gliding() ? -0.73333335f : (motion.moving() || motion.idleMillis(now) < 500L ? 0.0f : 1.0f);
        this.fold += (want - this.fold) * Math.min(1.0f, step * 2.2f);
        float settle = 1.0f - (float)Math.pow(0.92f, step * 20.0f);
        float move = Math.min(1.0f, motion.speed());
        if (motion.gliding()) {
            targetStrength = 0.6f;
            rate = 2.4f;
        } else if (motion.moving()) {
            targetStrength = 10.5f + 8.0f * Math.max(0.0f, Math.min(1.0f, motion.speed() - 1.0f) * 2.0f) + 6.0f * move;
            rate = 2.4f + 5.0f * move;
        } else {
            targetStrength = 3.0f;
            rate = 2.4f;
        }
        this.flapStrength += (targetStrength - this.flapStrength) * settle;
        this.forward += (move - this.forward) * settle;
        float amplitude = this.flapStrength;
        this.phase += step * rate;
        if ((double)this.phase > 201.06192982974676) {
            this.phase -= 201.06194f;
        }
        float flap = (float)Math.toRadians(Math.sin(this.phase) * (double)amplitude);
        float opened = this.forward * 16.0f * (1.0f - Math.max(0.0f, this.fold));
        float folded = (float)Math.toRadians(this.fold * 30.0f - opened);
        for (int i = 0; i < rig.wings.length; ++i) {
            float side = rig.wingSides[i];
            pose.turnBone(rig.wings[i], 0.0f, -side * folded, side * flap);
        }
    }

    public float fold() {
        return this.fold;
    }

    public static void backpack(MeshPose pose, LiveMotion motion) {
        Rig rig = LiveWear.rig(pose.mesh());
        float speed = Math.min(1.2f, motion.speed());
        float swing = (float)Math.sin(motion.stride() * 2.0f) * 0.07f * speed + Math.min(0.12f, Math.max(0.0f, motion.speed() * 0.05f));
        float bob = -Math.abs((float)Math.sin(motion.stride())) * 0.6f * speed;
        for (int index : rig.carried) {
            pose.turnBone(index, swing, 0.0f, 0.0f);
            pose.shiftBone(index, 0.0f, bob, 0.0f);
        }
    }

    public void cloth(MeshPose pose, LiveMotion motion, float wind, float phaseOffset, float step) {
        Rig rig = LiveWear.rig(pose.mesh());
        int links = rig.cloth.length;
        if (links == 0) {
            return;
        }
        if (this.chain == null || this.chain.links() != links) {
            this.chain = new CapeChain(links);
        }
        float rest = 3.3000002f;
        float lean = motion.speed() * 86.0f;
        float target = rest + (lean / 2.0f + motion.vertical()) * 0.55f;
        this.chain.advance(step, target, wind, phaseOffset);
        float[] bends = new float[links];
        this.chain.bends(links, bends);
        for (int i = 0; i < links; ++i) {
            float bend = i == 0 ? bends[i] - rest : bends[i];
            bend = Math.max(-40.0f, Math.min(40.0f, bend));
            pose.turnBone(rig.cloth[i], (float)Math.toRadians(bend), 0.0f, 0.0f);
        }
    }

    public static void pulse(MeshPose pose, float beat) {
        if (!(beat > 0.0f)) {
            return;
        }
        float grow = 1.0f + 0.04f * beat;
        List<MeshBone> bones = pose.mesh().bones();
        for (int i = 0; i < bones.size(); ++i) {
            MeshBone bone = bones.get(i);
            if (bone.parent() >= 0 && bone.anchor() == null) continue;
            pose.scaleBone(i, grow, grow, grow);
        }
    }

    static boolean containsAny(String text, String[] words) {
        for (String word : words) {
            if (!text.contains(word)) continue;
            return true;
        }
        return false;
    }

    private static int[] ints(List<Integer> list) {
        int[] out = new int[list.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = list.get(i);
        }
        return out;
    }

    static final class Rig {
        final int[] wings;
        final float[] wingSides;
        final int[] carried;
        final int[] cloth;
        final boolean backpack;

        Rig(int[] wings, float[] wingSides, int[] carried, int[] cloth, boolean backpack) {
            this.wings = wings;
            this.wingSides = wingSides;
            this.carried = carried;
            this.cloth = cloth;
            this.backpack = backpack;
        }
    }
}

