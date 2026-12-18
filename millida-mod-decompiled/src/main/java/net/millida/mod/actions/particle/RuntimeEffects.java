/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3d
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.mod.actions.bedrock.BoneTransforms;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.ModelLocator;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.molang.BedrockQueries;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.particle.BundleParticles;
import net.millida.mod.actions.particle.Emitter;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class RuntimeEffects {
    private static final long FRESH_NANOS = 250000000L;
    static final boolean PLAYER_EYE_EMITTERS = !"false".equalsIgnoreCase(System.getProperty("ans.playerEyeEmitters", "true"));
    static final boolean SPAWN_AT_TICK_POSITION = !"false".equalsIgnoreCase(System.getProperty("ans.effectSpawnTickPos", "true"));
    final EntityRuntime runtime;
    private final Matrix4f captured = new Matrix4f();
    private long capturedAt;
    private long tickedAt = System.nanoTime();
    private FrameResult ownFrame;
    private Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> anchors;
    private boolean attachable;
    private class_1297 actor;
    static final int OK = 0;
    static final int SUSPENDED = 1;
    static final int GONE = 2;
    private static final String AL = "0123456789abcdefghijklmnopqrstuvwxyz";

    public RuntimeEffects(EntityRuntime runtime) {
        this.runtime = runtime;
    }

    public void ticked(class_1297 actor, boolean attachable) {
        this.tickedAt = System.nanoTime();
        this.actor = actor;
        this.attachable = attachable;
    }

    public void capture(Matrix4fc cameraRelative, class_243 camera) {
        Matrix4f m = new Matrix4f(cameraRelative).translateLocal((float)camera.field_1352, (float)camera.field_1351, (float)camera.field_1350);
        class_1297 a = this.actor;
        if (a != null) {
            Vector3f t = m.getTranslation(new Vector3f());
            if (a.method_73189().method_1028((double)t.x, (double)t.y, (double)t.z) > 64.0) {
                return;
            }
        }
        this.captured.set((Matrix4fc)m);
        this.capturedAt = System.nanoTime();
    }

    public void captureAttachable(Matrix4fc cameraRelative, class_243 camera, FrameResult own, Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> anchors) {
        this.capture(cameraRelative, camera);
        this.ownFrame = own;
        this.anchors = anchors;
        this.attachable = true;
    }

    public void fire(class_1297 actor, List<BundleParticles.Effect> effects) {
        if (actor != null) {
            for (BundleParticles.Effect e : effects) {
                BedrockParticles.spawn(this, actor, e);
            }
        }
    }

    public List<Emitter> start(class_1297 actor, List<BundleParticles.Effect> effects) {
        if (actor != null && !effects.isEmpty()) {
            ArrayList<Emitter> out = new ArrayList<Emitter>(effects.size());
            for (BundleParticles.Effect e : effects) {
                Emitter em = BedrockParticles.spawn(this, actor, e);
                if (em == null) continue;
                out.add(em);
            }
            return out;
        }
        return List.of();
    }

    public static void stop(List<?> emitters) {
        if (emitters != null) {
            for (Object o : emitters) {
                if (!(o instanceof Emitter)) continue;
                Emitter e = (Emitter)o;
                e.expire();
            }
        }
    }

    int resolve(class_1297 actor, String locator, float partialTick, Vector3d pos, Matrix3f rot) {
        return this.resolve(actor, locator, partialTick, pos, rot, false);
    }

    int resolve(class_1297 actor, String locator, float partialTick, Vector3d pos, Matrix3f rot, boolean spawn) {
        boolean fresh;
        if (actor.method_31481()) {
            return 2;
        }
        long now = System.nanoTime();
        if (now - this.tickedAt > 60000000000L) {
            return 2;
        }
        if (now - this.tickedAt > 250000000L) {
            return 1;
        }
        boolean bl = fresh = now - this.capturedAt < 250000000L;
        if (this.attachable && !fresh) {
            return 1;
        }
        Matrix4f m = new Matrix4f();
        if (fresh) {
            m.set((Matrix4fc)this.captured);
        } else {
            RuntimeEffects.fallback(actor, partialTick, m);
        }
        if (locator != null) {
            if (this.attachable) {
                this.attachableLocator(m, locator);
            } else {
                this.entityLocator(m, locator);
            }
        } else if (!this.attachable) {
            float up;
            float f = up = PLAYER_EYE_EMITTERS ? (float)BedrockQueries.bedrockPositionOffset(actor) : 0.0f;
            if (spawn && SPAWN_AT_TICK_POSITION) {
                m.setTranslation((float)actor.method_23317(), (float)actor.method_23318() + up, (float)actor.method_23321());
            } else {
                m.translateLocal(0.0f, up, 0.0f);
            }
        }
        Vector3f t = m.getTranslation(new Vector3f());
        pos.set((double)t.x, (double)t.y, (double)t.z);
        m.get3x3(rot);
        RuntimeEffects.normalize(rot);
        return 0;
    }

    private static void fallback(class_1297 actor, float partialTick, Matrix4f m) {
        class_1309 lx;
        float f;
        class_243 p = actor.method_30950(partialTick);
        if (actor instanceof class_1309) {
            class_1309 l = (class_1309)actor;
            f = class_3532.method_17821((float)partialTick, (float)l.field_6220, (float)l.field_6283);
        } else {
            f = actor.method_61415(partialTick);
        }
        float yaw = f;
        m.translation((float)p.field_1352, (float)p.field_1351, (float)p.field_1350).rotateY((float)Math.toRadians(180.0f - yaw));
        if (actor instanceof class_1309 && (lx = (class_1309)actor).method_6109()) {
            m.scale(0.5f);
        }
    }

    private static void normalize(Matrix3f r) {
        Vector3f c = new Vector3f();
        for (int i = 0; i < 3; ++i) {
            r.getColumn(i, c);
            float len = c.length();
            if (!(len > 1.0E-6f)) continue;
            r.setColumn(i, (Vector3fc)c.div(len));
        }
    }

    private void entityLocator(Matrix4f m, String name) {
        ArrayList<class_2960> models = new ArrayList<class_2960>(this.runtime.lastModels());
        class_2960 def = this.runtime.bundle().geometry.get("default");
        if (def != null && !models.contains(def)) {
            models.add(def);
        }
        MobPose pose = this.runtime.lastPose();
        for (class_2960 id : models) {
            BakedGeoModel model = BoneTransforms.model(id);
            ModelLocator loc = model == null ? null : RuntimeEffects.locator(model, name);
            if (loc == null) continue;
            ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
            for (GeoBone b = loc.parent(); b != null; b = b.parent()) {
                chain.add(b);
            }
            for (int i = chain.size() - 1; i >= 0; --i) {
                RuntimeEffects.prep(m, (GeoBone)chain.get(i), pose);
            }
            RuntimeEffects.applyLocator(m, loc);
            return;
        }
    }

    private void attachableLocator(Matrix4f m, String name) {
        FrameResult own = this.ownFrame;
        Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> anchors = this.anchors;
        if (own != null && anchors != null) {
            Matrix4f base = new Matrix4f((Matrix4fc)m);
            for (RenderLayer layer : own.layers()) {
                BakedGeoModel model = BoneTransforms.model(layer.model());
                ModelLocator loc = model == null ? null : RuntimeEffects.locator(model, name);
                if (loc == null) continue;
                Map<String, Object> a = (Map<String, Object>)((Object)anchors.get(model));
                if (a == null) {
                    a = Map.of();
                }
                ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
                for (GeoBone x = loc.parent(); x != null; x = x.parent()) {
                    chain.add(x);
                }
                for (int i = chain.size() - 1; i >= 0; --i) {
                    GeoBone bone = (GeoBone)chain.get(i);
                    if (a.containsKey(bone.name())) {
                        Matrix4fc anchor = (Matrix4fc)a.get(bone.name());
                        if (anchor == null) {
                            return;
                        }
                        m.set((Matrix4fc)base).mul(anchor);
                    }
                    RuntimeEffects.prep(m, bone, own.pose());
                }
                RuntimeEffects.applyLocator(m, loc);
                return;
            }
        }
    }

    private static void prep(Matrix4f m, GeoBone b, MobPose pose) {
        float[] v = pose.get(b.name());
        if (v != null) {
            m.translate(-RuntimeEffects.fin(v[3], 0.0f) / 16.0f, RuntimeEffects.fin(v[4], 0.0f) / 16.0f, RuntimeEffects.fin(v[5], 0.0f) / 16.0f);
        }
        m.translate(b.pivotX() / 16.0f, b.pivotY() / 16.0f, b.pivotZ() / 16.0f);
        float rx = b.baseRotX() + (v == null ? 0.0f : RuntimeEffects.fin(v[0], 0.0f));
        float ry = b.baseRotY() + (v == null ? 0.0f : RuntimeEffects.fin(v[1], 0.0f));
        float rz = b.baseRotZ() + (v == null ? 0.0f : RuntimeEffects.fin(v[2], 0.0f));
        if (rx != 0.0f || ry != 0.0f || rz != 0.0f) {
            m.rotateZYX(rz, ry, rx);
        }
        if (v != null) {
            m.scale(RuntimeEffects.fin(v[6], 1.0f), RuntimeEffects.fin(v[7], 1.0f), RuntimeEffects.fin(v[8], 1.0f));
        }
        m.translate(-b.pivotX() / 16.0f, -b.pivotY() / 16.0f, -b.pivotZ() / 16.0f);
    }

    private static void applyLocator(Matrix4f m, ModelLocator loc) {
        m.translate(loc.offsetX() / 16.0f, loc.offsetY() / 16.0f, loc.offsetZ() / 16.0f);
        if (loc.rotX() != 0.0f || loc.rotY() != 0.0f || loc.rotZ() != 0.0f) {
            m.rotateZYX(loc.rotZ(), loc.rotY(), loc.rotX());
        }
    }

    private static float fin(float f, float fallback) {
        return Float.isFinite(f) ? f : fallback;
    }

    private static ModelLocator locator(BakedGeoModel model, String raw) {
        Map<String, ModelLocator> all = Geo.locators(model);
        if (all.isEmpty()) {
            return null;
        }
        ModelLocator l = all.get(raw);
        if (l != null) {
            return l;
        }
        String n = raw.toLowerCase(Locale.ROOT);
        l = all.get(n);
        if (l != null) {
            return l;
        }
        l = all.get(RuntimeEffects.decode(n));
        if (l != null) {
            return l;
        }
        for (Map.Entry<String, ModelLocator> e : all.entrySet()) {
            if (!e.getKey().equalsIgnoreCase(raw)) continue;
            return e.getValue();
        }
        return null;
    }

    private static String decode(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            int idx = AL.indexOf(c);
            sb.append(idx >= 2 && idx < 28 ? AL.charAt((idx + 8) % 36) : c);
        }
        return sb.toString();
    }
}

