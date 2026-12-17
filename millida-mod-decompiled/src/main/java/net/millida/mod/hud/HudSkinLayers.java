/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10055
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_4587
 *  net.minecraft.class_591
 *  net.minecraft.class_7920
 *  net.minecraft.class_922
 */
package net.millida.mod.hud;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import net.millida.core.hud.visual.SkinLayers;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;
import net.millida.core.model.SkinShell;
import net.millida.core.skin.SkinPart;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudBaby;
import net.millida.mod.hud.HudBodyView;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_7920;
import net.minecraft.class_922;

public final class HudSkinLayers {
    static final int[] SIZE = new int[2];
    private static Object decidedFor;
    private static int decided;
    private static SkinLayers.Shell shell;
    private static class_2960 texture;

    private HudSkinLayers() {
    }

    public static void hide(class_591 model, class_10055 state, Set<SkinPart> covered) {
        int parts = HudSkinLayers.decide(state, covered);
        if ((parts & 1) != 0) {
            model.field_3394.field_3665 = false;
        }
        if ((parts & 2) != 0) {
            model.field_3483.field_3665 = false;
        }
        if ((parts & 4) != 0) {
            model.field_3486.field_3665 = false;
        }
        if ((parts & 8) != 0) {
            model.field_3484.field_3665 = false;
        }
        if ((parts & 0x10) != 0) {
            model.field_3479.field_3665 = false;
        }
        if ((parts & 0x20) != 0) {
            model.field_3482.field_3665 = false;
        }
    }

    public static void submit(class_591 model, class_10055 state, class_4587 matrices, class_11659 queue, int light) {
        if (decidedFor != state || decided == 0) {
            return;
        }
        try {
            MeshPose pose = shell.pose();
            pose.reset();
            pose.anchor(PlayerAnchor.HEAD, Compat.partMatrix(model.field_3398));
            pose.anchor(PlayerAnchor.BODY, Compat.partMatrix(model.field_3391));
            pose.anchor(PlayerAnchor.RIGHT_ARM, Compat.partMatrix(model.field_3401));
            pose.anchor(PlayerAnchor.LEFT_ARM, Compat.partMatrix(model.field_27433));
            pose.anchor(PlayerAnchor.RIGHT_LEG, Compat.partMatrix(model.field_3392));
            pose.anchor(PlayerAnchor.LEFT_LEG, Compat.partMatrix(model.field_3397));
            for (int part = 0; part < 6; ++part) {
                if ((decided & 1 << part) != 0) continue;
                pose.hide(SkinShell.bone(part));
            }
            pose.bake();
            float[] vertices = (float[])pose.vertices().clone();
            int quads = pose.quadCount();
            int overlay = class_922.method_23622((class_10042)state, (float)0.0f);
            queue.method_73483(matrices, class_12249.method_76000((class_2960)texture), (at, consumer) -> Compat.drawMesh(vertices, quads, at, consumer, light, overlay));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    private static int decide(class_10055 state, Set<SkinPart> covered) {
        decidedFor = state;
        decided = 0;
        shell = null;
        texture = null;
        if (class_310.method_1551().field_1687 == null) {
            return 0;
        }
        if (state.field_53333 || state.field_53520 == null || HudBaby.marked(state)) {
            return 0;
        }
        int wanted = SkinLayers.wanted(state.field_53332) & SkinLayers.shown(state.field_53543, state.field_53544, state.field_53531, state.field_53530, state.field_53546, state.field_53545, state.field_53542) & ~SkinLayers.covered(covered) & ~HudBodyView.shell(state);
        if (wanted == 0) {
            return 0;
        }
        class_2960 skin = state.field_53520.comp_1626().comp_3627();
        boolean slim = state.field_53520.comp_1629() == class_7920.field_41122;
        String key = skin.toString();
        SkinLayers.Shell known = SkinLayers.shell(key, slim);
        if (known == null) {
            long now = System.nanoTime();
            if (!SkinLayers.due(key, slim, now)) {
                return 0;
            }
            int[] argb = HudSkinLayers.pixels(skin);
            known = SkinLayers.learn(key, slim, SIZE[0], SIZE[1], argb, now);
            if (known == null) {
                return 0;
            }
        }
        decided = wanted & known.parts();
        shell = known;
        texture = skin;
        return decided;
    }

    /*
     * Enabled aggressive exception aggregation
     */
    static int[] pixels(class_2960 skin) {
        class_310 client = class_310.method_1551();
        try {
            class_1011 kept;
            class_1044 loaded = client.method_1531().method_4619(skin);
            if (loaded instanceof class_1043 && (kept = ((class_1043)loaded).method_4525()) != null) {
                return HudSkinLayers.copy(kept);
            }
            Optional file = client.method_1478().method_14486(skin);
            if (!file.isPresent()) {
                return null;
            }
            try (InputStream in = ((class_3298)file.get()).method_14482();){
                int[] nArray;
                block16: {
                    class_1011 read = class_1011.method_4309((InputStream)in);
                    try {
                        nArray = HudSkinLayers.copy(read);
                        if (read == null) break block16;
                    }
                    catch (Throwable throwable) {
                        if (read != null) {
                            try {
                                read.close();
                            }
                            catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }
                        throw throwable;
                    }
                    read.close();
                }
                return nArray;
            }
        }
        catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    private static int[] copy(class_1011 image) {
        HudSkinLayers.SIZE[0] = image.method_4307();
        HudSkinLayers.SIZE[1] = image.method_4323();
        if (!SkinShell.fits(SIZE[0], SIZE[1])) {
            return null;
        }
        return image.method_61942();
    }
}

