/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshPose;
import net.millida.core.model.SkinShell;
import net.millida.core.skin.SkinPart;

public final class SkinLayers {
    static final int LIMIT = 128;
    static final long RETRY_NANOS = 2000000000L;
    static final int LOW_QUALITY_REACH = 8;
    private static final Map<String, Shell> SHELLS = new HashMap<String, Shell>();
    private static final Map<String, Long> RETRY_AT = new HashMap<String, Long>();
    private static int builtDepth;

    private SkinLayers() {
    }

    public static int wanted(double distanceSquared) {
        ModuleState state = VisualEffects.state("skin_layers_3d");
        if (state == null) {
            return 0;
        }
        return SkinLayers.parts(state.bool("head"), state.bool("body"), state.bool("arms"), state.bool("legs"), state.integer("distance"), FxScene.lowQuality(), distanceSquared);
    }

    static int parts(boolean head, boolean body, boolean arms, boolean legs, int reach, boolean lowQuality, double distanceSquared) {
        int blocks;
        int n = blocks = lowQuality ? Math.min(reach, 8) : reach;
        if (!(distanceSquared <= (double)blocks * (double)blocks)) {
            return 0;
        }
        int bits = 0;
        if (head) {
            bits |= 1;
        }
        if (body) {
            bits |= 2;
        }
        if (arms) {
            bits |= 0xC;
        }
        if (legs) {
            bits |= 0x30;
        }
        return bits;
    }

    public static int shown(boolean hat, boolean jacket, boolean rightSleeve, boolean leftSleeve, boolean rightPants, boolean leftPants, boolean spectator) {
        int bits;
        int n = bits = hat ? 1 : 0;
        if (spectator) {
            return bits;
        }
        if (jacket) {
            bits |= 2;
        }
        if (rightSleeve) {
            bits |= 4;
        }
        if (leftSleeve) {
            bits |= 8;
        }
        if (rightPants) {
            bits |= 0x10;
        }
        if (leftPants) {
            bits |= 0x20;
        }
        return bits;
    }

    public static int covered(Set<SkinPart> parts) {
        int bits = 0;
        if (parts == null || parts.isEmpty()) {
            return bits;
        }
        if (parts.contains((Object)SkinPart.HEAD) || parts.contains((Object)SkinPart.HAT)) {
            bits |= 1;
        }
        if (parts.contains((Object)SkinPart.BODY) || parts.contains((Object)SkinPart.JACKET)) {
            bits |= 2;
        }
        if (parts.contains((Object)SkinPart.RIGHT_ARM) || parts.contains((Object)SkinPart.RIGHT_SLEEVE)) {
            bits |= 4;
        }
        if (parts.contains((Object)SkinPart.LEFT_ARM) || parts.contains((Object)SkinPart.LEFT_SLEEVE)) {
            bits |= 8;
        }
        if (parts.contains((Object)SkinPart.RIGHT_LEG) || parts.contains((Object)SkinPart.RIGHT_PANTS)) {
            bits |= 0x10;
        }
        if (parts.contains((Object)SkinPart.LEFT_LEG) || parts.contains((Object)SkinPart.LEFT_PANTS)) {
            bits |= 0x20;
        }
        return bits;
    }

    public static Shell shell(String texture, boolean slim) {
        int depth = SkinLayers.depth();
        if (depth != builtDepth) {
            SkinLayers.clear();
            builtDepth = depth;
        }
        return SHELLS.get(SkinLayers.key(texture, slim));
    }

    public static boolean due(String texture, boolean slim, long nanos) {
        Long at = RETRY_AT.get(SkinLayers.key(texture, slim));
        return at == null || nanos - at >= 0L;
    }

    public static Shell learn(String texture, boolean slim, int width, int height, int[] argb, long nanos) {
        GeometryMesh mesh;
        String key = SkinLayers.key(texture, slim);
        GeometryMesh geometryMesh = mesh = argb == null ? null : SkinShell.build(width, height, argb, slim, SkinLayers.depth());
        if (mesh == null) {
            if (RETRY_AT.size() >= 128) {
                RETRY_AT.clear();
            }
            RETRY_AT.put(key, nanos + 2000000000L);
            return null;
        }
        if (SHELLS.size() >= 128) {
            SHELLS.clear();
        }
        Shell shell = new Shell(mesh);
        SHELLS.put(key, shell);
        RETRY_AT.remove(key);
        return shell;
    }

    public static void clear() {
        SHELLS.clear();
        RETRY_AT.clear();
    }

    static int depth() {
        ModuleState state = VisualEffects.state("skin_layers_3d");
        return state == null ? 1 : state.integer("depth");
    }

    private static String key(String texture, boolean slim) {
        return slim ? texture + "|slim" : texture;
    }

    public static final class Shell {
        private final MeshPose pose;
        private final int parts;

        Shell(GeometryMesh mesh) {
            this.pose = new MeshPose(mesh);
            this.parts = SkinShell.parts(mesh);
        }

        public MeshPose pose() {
            return this.pose;
        }

        public int parts() {
            return this.parts;
        }
    }
}

