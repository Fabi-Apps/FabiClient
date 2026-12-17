/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1306
 *  net.minecraft.class_4587
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.viewmodel.render;

import java.util.ArrayList;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.BoneTransforms;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.viewmodel.config.ConfigManager;
import net.millida.mod.actions.viewmodel.render.ArmPoseDelta;
import net.minecraft.class_1306;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;

public final class ItemFollow {
    private static final Matrix4f OUTER = new Matrix4f();
    private static final Matrix4f[] CAMERA_DELTA = new Matrix4f[]{new Matrix4f(), new Matrix4f()};
    private static final boolean[] VALID = new boolean[2];
    private static final Matrix4f BLENDED = new Matrix4f();
    private static boolean outerCaptured;
    private static boolean warnedMissingBone;

    private ItemFollow() {
    }

    public static void beginDraw(class_4587 poseStack) {
        ItemFollow.VALID[1] = false;
        ItemFollow.VALID[0] = false;
        outerCaptured = ConfigManager.get().active();
        if (outerCaptured) {
            OUTER.set((Matrix4fc)poseStack.method_23760().method_23761());
        }
    }

    public static void captureModelRoot(class_4587 poseStack, FrameResult frame) {
        Matrix4f rel;
        ItemFollow.VALID[1] = false;
        ItemFollow.VALID[0] = false;
        if (outerCaptured && ConfigManager.get().active() && ItemFollow.isFinite(rel = new Matrix4f((Matrix4fc)OUTER).invert().mul((Matrix4fc)poseStack.method_23760().method_23761()))) {
            Matrix4f relInverse = new Matrix4f((Matrix4fc)rel).invert();
            MobPose pose = frame.pose();
            for (int arm = 0; arm < 2; ++arm) {
                String name = ArmPoseDelta.ARM_BONES[arm];
                float[] current = pose.get(name);
                if (current == null) continue;
                GeoBone bone = ItemFollow.findBone(frame, name);
                if (bone == null) {
                    if (warnedMissingBone) continue;
                    warnedMissingBone = true;
                    ActionsCommon.LOGGER.warn("[ans_viewmodel] A&S player geometry has no '{}' bone; vanilla-drawn held items will not follow the arm", (Object)name);
                    continue;
                }
                float[] original = ItemFollow.withoutContribution(current, ArmPoseDelta.contribution(arm));
                Matrix4f modified = ItemFollow.boneMatrix(bone, pose, null, null);
                Matrix4f unmodified = ItemFollow.boneMatrix(bone, pose, name, original);
                Matrix4f deltaModel = modified.mul((Matrix4fc)unmodified.invert());
                Matrix4f deltaCamera = CAMERA_DELTA[arm].set((Matrix4fc)rel).mul((Matrix4fc)deltaModel).mul((Matrix4fc)relInverse);
                ItemFollow.VALID[arm] = ItemFollow.isFinite(deltaCamera);
            }
        }
    }

    public static Matrix4f forSide(class_1306 side) {
        int arm = side == class_1306.field_6183 ? 0 : 1;
        return VALID[arm] ? CAMERA_DELTA[arm] : null;
    }

    public static Matrix4f bothHands() {
        if (VALID[0] && VALID[1]) {
            Matrix4f a = CAMERA_DELTA[0];
            Matrix4f b = CAMERA_DELTA[1];
            Vector3f t = a.getTranslation(new Vector3f()).lerp((Vector3fc)b.getTranslation(new Vector3f()), 0.5f);
            Vector3f s = a.getScale(new Vector3f()).lerp((Vector3fc)b.getScale(new Vector3f()), 0.5f);
            Quaternionf r = a.getUnnormalizedRotation(new Quaternionf()).normalize().slerp((Quaternionfc)b.getUnnormalizedRotation(new Quaternionf()).normalize(), 0.5f);
            return BLENDED.translationRotateScale((Vector3fc)t, (Quaternionfc)r, (Vector3fc)s);
        }
        return VALID[0] ? CAMERA_DELTA[0] : (VALID[1] ? CAMERA_DELTA[1] : null);
    }

    private static float[] withoutContribution(float[] current, float[] contribution) {
        int a;
        float[] out = (float[])current.clone();
        for (a = 0; a < 6; ++a) {
            out[a] = ItemFollow.finite(current[a], 0.0f) - contribution[a];
        }
        for (a = 6; a < 9; ++a) {
            float c = contribution[a];
            out[a] = Math.abs(c) > 1.0E-4f ? ItemFollow.finite(current[a], 1.0f) / c : 1.0f;
        }
        return out;
    }

    private static GeoBone findBone(FrameResult frame, String name) {
        for (RenderLayer layer : frame.layers()) {
            GeoBone bone;
            BakedGeoModel model = BoneTransforms.model(layer.model());
            if (model == null || (bone = (GeoBone)model.getBone(name).orElse(null)) == null) continue;
            return bone;
        }
        return null;
    }

    private static Matrix4f boneMatrix(GeoBone bone, MobPose pose, String overrideBone, float[] overrideValues) {
        ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
        for (GeoBone b = bone; b != null; b = b.parent()) {
            chain.add(b);
        }
        Matrix4f m = new Matrix4f();
        for (int i = chain.size() - 1; i >= 0; --i) {
            float[] v;
            GeoBone b = (GeoBone)chain.get(i);
            float[] fArray = v = b.name().equals(overrideBone) ? overrideValues : pose.get(b.name());
            if (v != null) {
                m.translate(-ItemFollow.finite(v[3], 0.0f) / 16.0f, ItemFollow.finite(v[4], 0.0f) / 16.0f, ItemFollow.finite(v[5], 0.0f) / 16.0f);
            }
            m.translate(b.pivotX() / 16.0f, b.pivotY() / 16.0f, b.pivotZ() / 16.0f);
            float rx = b.baseRotX() + (v == null ? 0.0f : ItemFollow.finite(v[0], 0.0f));
            float ry = b.baseRotY() + (v == null ? 0.0f : ItemFollow.finite(v[1], 0.0f));
            float rz = b.baseRotZ() + (v == null ? 0.0f : ItemFollow.finite(v[2], 0.0f));
            m.rotateZYX(rz, ry, rx);
            if (v != null) {
                m.scale(ItemFollow.finite(v[6], 1.0f), ItemFollow.finite(v[7], 1.0f), ItemFollow.finite(v[8], 1.0f));
            }
            m.translate(-b.pivotX() / 16.0f, -b.pivotY() / 16.0f, -b.pivotZ() / 16.0f);
        }
        return m;
    }

    private static float finite(float f, float fallback) {
        return Float.isFinite(f) ? f : fallback;
    }

    private static boolean isFinite(Matrix4f m) {
        return m.isFinite();
    }
}

