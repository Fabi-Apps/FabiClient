/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11658
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1297
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_638
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Vector3d
 *  org.joml.Vector3dc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 */
package net.millida.mod.actions.particle;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.particle.BundleParticles;
import net.millida.mod.actions.particle.Emitter;
import net.millida.mod.actions.particle.ParticleDef;
import net.millida.mod.actions.particle.ParticleDefs;
import net.millida.mod.actions.particle.ParticleRenderTypes;
import net.millida.mod.actions.particle.RuntimeEffects;
import net.millida.mod.actions.particle.SurfaceQueries;
import net.millida.mod.actions.sound.PackSounds;
import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import org.joml.Matrix3fc;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import software.bernie.geckolib.cache.model.BakedGeoModel;

public final class BedrockParticles {
    private static final int MAX_EMITTERS = 3000;
    private static final int MAX_PARTICLES = 20000;
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final SplittableRandom RANDOM = new SplittableRandom();
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("ans.particles"));
    public static boolean DEBUG = Boolean.getBoolean("ans.debugParticles");
    private static long lastStats;
    private static long updateNanos;
    private static long updateFrames;
    private static final List<Emitter> EMITTERS;
    private static final List<Emitter> PENDING;
    private static final ArrayDeque<MolangContext> POOL;
    private static double lastTime;
    private static class_638 lastLevel;
    private static long frameId;
    private static int liveParticles;
    public static int lastEmitters;
    public static int lastParticles;
    public static int lastQuads;
    public static long spawnedEmitters;
    private static final Map<String, double[]> PROBE;
    private static final Map<String, String> PROBE_INFO;

    private BedrockParticles() {
    }

    public static void init() {
        if (ENABLED) {
            Path dir = class_310.method_1551().field_1697.toPath();
            if (Files.isRegularFile(dir.resolve("ans_particles_debug.txt"), new LinkOption[0])) {
                DEBUG = true;
            }
            SurfaceQueries.install();
        }
    }

    public static void capture(MobPose pose, Matrix4fc modelMatrix, class_243 camera) {
        Object object;
        if (ENABLED && (object = pose.owner) instanceof EntityRuntime) {
            EntityRuntime rt = (EntityRuntime)object;
            rt.particles().capture(modelMatrix, camera);
        }
    }

    public static void captureAttachable(EntityRuntime attachable, Matrix4fc holderModelMatrix, class_243 camera, FrameResult own, Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> anchors) {
        if (ENABLED) {
            attachable.particles().captureAttachable(holderModelMatrix, camera, own, anchors);
        }
    }

    private static MolangContext context() {
        MolangContext c = POOL.poll();
        if (c == null) {
            c = new MolangContext(new MolangScope());
            c.keepTemps = true;
            return c;
        }
        c.vars.clear();
        c.temps.clear();
        c.contextVars.clear();
        c.frameCache.clear();
        return c;
    }

    private static void release(MolangContext c) {
        c.actor = null;
        c.entity = null;
        c.owner = null;
        if (POOL.size() < 256) {
            POOL.push(c);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Emitter spawn(RuntimeEffects owner, class_1297 actor, BundleParticles.Effect e) {
        if (ENABLED && EMITTERS.size() + PENDING.size() < 3000) {
            ParticleDef def = ParticleDefs.get(e.effect());
            if (def == null) {
                return null;
            }
            Emitter em = new Emitter(def, BedrockParticles.context(), actor, owner, e.locator(), e.bound());
            em.setup(class_310.method_1551().method_61966().method_60637(false), 0.0, frameId);
            MolangContext previous = em.ctx.enter();
            try {
                if (def.creation != null) {
                    def.creation.exec(em.ctx);
                }
                if (e.preEffect() != null) {
                    e.preEffect().exec(em.ctx);
                }
            }
            finally {
                MolangContext.restore(previous);
            }
            PENDING.add(em);
            ++spawnedEmitters;
            if (DEBUG) {
                ActionsCommon.LOGGER.info("[ans-particle] {} #{} {} at {}{}", new Object[]{owner.runtime.mobId(), actor.method_5628(), e.effect(), e.locator() == null ? "origin" : "locator " + e.locator(), e.bound() ? "" : " (unbound)"});
            }
            return em;
        }
        return null;
    }

    static void event(Emitter src, String name, Emitter.P p) {
        ParticleDef.Event ev = src.def.events.get(name);
        if (ev != null) {
            try {
                BedrockParticles.run(src, ev, p, 0);
            }
            catch (RuntimeException var5) {
                Molang.warn("particle event " + src.def.id + "/" + name + ": " + String.valueOf(var5));
            }
        }
    }

    private static void run(Emitter src, ParticleDef.Event ev, Emitter.P p, int depth) {
        if (depth <= 8) {
            if (p != null) {
                src.bindParticle(p);
            }
            if (ev.expression() != null) {
                ev.expression().exec(src.ctx);
            }
            for (ParticleDef.Event s : ev.sequence()) {
                BedrockParticles.run(src, s, p, depth + 1);
            }
            if (!ev.randomize().isEmpty()) {
                double total = 0.0;
                for (double w : ev.weights()) {
                    total += Math.max(0.0, w);
                }
                double r = RANDOM.nextDouble() * total;
                for (int i = 0; i < ev.randomize().size(); ++i) {
                    if (!((r -= Math.max(0.0, ev.weights()[i])) <= 0.0)) continue;
                    BedrockParticles.run(src, ev.randomize().get(i), p, depth + 1);
                    break;
                }
            }
            if (ev.effect() != null) {
                BedrockParticles.child(src, ev, p);
            }
            if (ev.sound() != null && src.actor != null) {
                EntityRuntime rt = src.runtime();
                PackSounds.play(src.actor, src.ctx.partialTick, List.of(ev.sound()), rt == null ? "particle" : rt.mobId(), "particle " + src.def.id);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void child(Emitter src, ParticleDef.Event ev, Emitter.P p) {
        ParticleDef def;
        if (EMITTERS.size() + PENDING.size() < 3000 && ev.effect() != null && (def = ParticleDefs.get(ev.effect())) != null) {
            String type = ev.effectType() == null ? "emitter" : ev.effectType();
            boolean bound = type.equals("emitter_bound");
            Emitter em = new Emitter(def, BedrockParticles.context(), src.actor, src.owner, src.locator, bound && src.bound);
            em.pos.set((Vector3dc)src.pos);
            em.rot.set((Matrix3fc)src.rot);
            if (p != null && !bound) {
                src.worldPos(p, em.pos);
            }
            em.placed = true;
            if (type.startsWith("particle")) {
                em.burst = 1;
            }
            if (type.equals("particle_with_velocity") && p != null) {
                Vector3d v = new Vector3d((Vector3dc)p.vel);
                if (src.def.localPosition && src.def.localRotation) {
                    Vector3f t = src.rot.transform(new Vector3f((float)v.x, (float)v.y, (float)v.z));
                    v.set((double)t.x, (double)t.y, (double)t.z);
                }
                em.inheritVelocity = v;
            }
            em.setup(src.ctx.partialTick, 0.0, frameId);
            MolangContext previous = em.ctx.enter();
            try {
                if (def.creation != null) {
                    def.creation.exec(em.ctx);
                }
                if (ev.preEffect() != null) {
                    for (int i = 0; i < ev.tempSlots().length; ++i) {
                        Object v = src.ctx.temps.getOrNull(ev.tempSlots()[i]);
                        if (v == null) continue;
                        em.vars.set(ev.tempTargets()[i], v);
                    }
                    ev.preEffect().exec(em.ctx);
                }
            }
            finally {
                MolangContext.restore(previous);
            }
            PENDING.add(em);
        }
    }

    /*
     * Exception decompiling
     */
    private static void probe(Emitter em, Vector3d pos, class_243 cam, float sw, float sh, float tu0, float tv0, float tu1, float tv1, int color) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * java.lang.UnsupportedOperationException
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.NewAnonymousArray.getDimSize(NewAnonymousArray.java:142)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.isNewArrayLambda(LambdaRewriter.java:455)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteDynamicExpression(LambdaRewriter.java:409)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteDynamicExpression(LambdaRewriter.java:167)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteExpression(LambdaRewriter.java:105)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.rewriters.ExpressionRewriterHelper.applyForwards(ExpressionRewriterHelper.java:12)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.AbstractMemberFunctionInvokation.applyExpressionRewriterToArgs(AbstractMemberFunctionInvokation.java:101)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.AbstractMemberFunctionInvokation.applyExpressionRewriter(AbstractMemberFunctionInvokation.java:88)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewriteExpression(LambdaRewriter.java:103)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.StructuredAssignment.rewriteExpressions(StructuredAssignment.java:146)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.LambdaRewriter.rewrite(LambdaRewriter.java:88)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.rewriteLambdas(Op04StructuredStatement.java:1137)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:912)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static void dumpProbe() {
        if (!PROBE.isEmpty()) {
            ArrayList<String> ids = new ArrayList<String>(PROBE.keySet());
            ids.sort((a, b) -> Double.compare(PROBE.get(a)[2], PROBE.get(b)[2]));
            for (String id : ids) {
                double[] v = PROBE.get(id);
                ActionsCommon.LOGGER.info("[ans-particle-probe] quads={} maxHalf={} minCamDist={} {}", new Object[]{(int)v[0], String.format(Locale.ROOT, "%.3f", v[1]), String.format(Locale.ROOT, "%.2f", v[2]), PROBE_INFO.get(id)});
            }
            PROBE.clear();
            PROBE_INFO.clear();
        }
    }

    private static float[] gradient(ParticleDef.Gradient g, double t) {
        double[] k = g.keys();
        float[][] c = g.colors();
        if (!(t <= k[0]) && k.length != 1) {
            for (int i = 1; i < k.length; ++i) {
                if (!(t <= k[i])) continue;
                float f = (float)((t - k[i - 1]) / (k[i] - k[i - 1]));
                float[] a = c[i - 1];
                float[] b = c[i];
                return new float[]{a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f, a[3] + (b[3] - a[3]) * f};
            }
            return c[k.length - 1];
        }
        return c[0];
    }

    private static int argb(float a, float r, float g, float b) {
        return (int)(BedrockParticles.clamp(a) * 255.0f + 0.5f) << 24 | (int)(BedrockParticles.clamp(r) * 255.0f + 0.5f) << 16 | (int)(BedrockParticles.clamp(g) * 255.0f + 0.5f) << 8 | (int)(BedrockParticles.clamp(b) * 255.0f + 0.5f);
    }

    private static float clamp(float v) {
        return !(v > 0.0f) ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void frame(class_4587 poseStack, class_11658 levelState, class_11659 collector) {
        if (!ActionsSwitch.live()) {
            return;
        }
        class_310 mc = class_310.method_1551();
        class_638 level = mc.field_1687;
        if (level != lastLevel) {
            BedrockParticles.clear();
            lastLevel = level;
        }
        if (!(level == null || EMITTERS.isEmpty() && PENDING.isEmpty())) {
            Emitter em;
            int k;
            long t0 = System.nanoTime();
            float pt = mc.method_61966().method_60637(false);
            double now = (double)((float)level.method_75260() + pt) / 20.0;
            double dt = Double.isNaN(lastTime) ? 0.0 : Math.clamp(now - lastTime, 0.0, 0.25);
            lastTime = now;
            ++frameId;
            Frame f = new Frame(pt, now, level, levelState.field_63082);
            EMITTERS.addAll(PENDING);
            PENDING.clear();
            int particles = 0;
            for (k = 0; k < EMITTERS.size(); ++k) {
                em = EMITTERS.get(k);
                em.setup(pt, dt, frameId);
                MolangContext previous = em.ctx.enter();
                try {
                    em.update(dt, f);
                }
                catch (RuntimeException var19) {
                    Molang.warn("particle " + em.def.id + ": " + String.valueOf(var19));
                    em.expire();
                    em.particles.clear();
                }
                finally {
                    MolangContext.restore(previous);
                }
                particles += em.particles.size();
            }
            for (k = EMITTERS.size() - 1; k >= 0; --k) {
                em = EMITTERS.get(k);
                if (!em.finished()) continue;
                EMITTERS.remove(k);
                BedrockParticles.release(em.ctx);
            }
            liveParticles = particles;
            lastEmitters = EMITTERS.size();
            lastParticles = particles;
            lastQuads = f.quads;
            updateNanos += System.nanoTime() - t0;
            ++updateFrames;
            if (DEBUG && System.currentTimeMillis() - lastStats > 1000L) {
                lastStats = System.currentTimeMillis();
                ActionsCommon.LOGGER.info("[ans-particle] {} emitters, {} particles, {} quads, {} spawned total, update+build {} ms/frame: {}", new Object[]{lastEmitters, lastParticles, lastQuads, spawnedEmitters, String.format(Locale.ROOT, "%.3f", (double)updateNanos / 1000000.0 / (double)Math.max(1L, updateFrames)), BedrockParticles.describe()});
                updateNanos = 0L;
                updateFrames = 0L;
                BedrockParticles.dumpProbe();
            }
            for (Map.Entry<class_1921, Bucket> e : f.buckets.entrySet()) {
                Bucket b = e.getValue();
                if (b.n == 0) continue;
                collector.method_73483(poseStack, e.getKey(), (pose, vc) -> {
                    for (int v = 0; v < b.n; ++v) {
                        int o = v * 5;
                        vc.method_56824(pose, b.f[o], b.f[o + 1], b.f[o + 2]).method_22913(b.f[o + 3], b.f[o + 4]).method_39415(b.i[v * 2]).method_60803(b.i[v * 2 + 1]);
                    }
                });
            }
        } else {
            lastQuads = 0;
            lastParticles = 0;
            lastEmitters = 0;
        }
    }

    public static void clear() {
        for (Emitter e : EMITTERS) {
            BedrockParticles.release(e.ctx);
        }
        for (Emitter e : PENDING) {
            BedrockParticles.release(e.ctx);
        }
        EMITTERS.clear();
        PENDING.clear();
        lastTime = Double.NaN;
        liveParticles = 0;
    }

    public static int emitterCount() {
        return EMITTERS.size() + PENDING.size();
    }

    public static String describe() {
        LinkedHashMap<String, int[]> m = new LinkedHashMap<String, int[]>();
        for (Emitter e : EMITTERS) {
            int[] v = m.computeIfAbsent(e.def.id, var0x -> new int[2]);
            v[0] = v[0] + 1;
            v[1] = v[1] + e.particles.size();
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry e : m.entrySet()) {
            sb.append((String)e.getKey()).append('x').append(((int[])e.getValue())[0]).append('(').append(((int[])e.getValue())[1]).append(") ");
        }
        return sb.toString();
    }

    static {
        EMITTERS = new ArrayList<Emitter>();
        PENDING = new ArrayList<Emitter>();
        POOL = new ArrayDeque();
        lastTime = Double.NaN;
        PROBE = new LinkedHashMap<String, double[]>();
        PROBE_INFO = new LinkedHashMap<String, String>();
    }

    static final class Frame {
        final float partialTick;
        final double time;
        final class_638 level;
        final class_243 cam;
        final Vector3f camRight;
        final Vector3f camUp;
        final Map<class_1921, Bucket> buckets = new LinkedHashMap<class_1921, Bucket>();
        int spawned;
        int quads;
        private final Vector3d w = new Vector3d();
        private final Vector3f r = new Vector3f();
        private final Vector3f u = new Vector3f();
        private final Vector3f n = new Vector3f();
        private final Vector3f d = new Vector3f();
        private final Vector3f tmp = new Vector3f();

        Frame(float partialTick, double time, class_638 level, class_12075 camera) {
            this.partialTick = partialTick;
            this.time = time;
            this.level = level;
            this.cam = camera.field_63078;
            Quaternionf q = camera.field_63081;
            this.camRight = q.transform(new Vector3f(1.0f, 0.0f, 0.0f));
            this.camUp = q.transform(new Vector3f(0.0f, 1.0f, 0.0f));
        }

        boolean budget() {
            return liveParticles + this.spawned < 20000;
        }

        void draw(Emitter em, Emitter.P p) {
            ParticleDef def = em.def;
            if (def.texture != null && def.visible) {
                class_1921 type;
                MolangContext c = em.ctx;
                c.temps.clear();
                if (def.particlePerRender != null) {
                    def.particlePerRender.exec(c);
                }
                float sw = (float)def.size[0].eval(c);
                float sh = (float)def.size[1].eval(c);
                if (Float.isFinite(sw) && Float.isFinite(sh) && (!(Math.abs(sw) < 1.0E-5f) || !(Math.abs(sh) < 1.0E-5f)) && (type = ParticleRenderTypes.get(def.texture, def.render)) != null) {
                    double vs;
                    double us;
                    double v0;
                    double u0;
                    if (def.flipbook != null) {
                        ParticleDef.Flipbook fb = def.flipbook;
                        double maxFrame = Math.max(1.0, Math.floor(fb.maxFrame().eval(c)));
                        double fps = fb.stretch() ? (p.lifetime > 0.0 && Double.isFinite(p.lifetime) ? maxFrame / p.lifetime : 0.0) : fb.fps().eval(c);
                        double frame = Math.floor(p.age * fps);
                        frame = fb.loop() ? (frame %= maxFrame) : Math.min(frame, maxFrame - 1.0);
                        if (!(frame >= 0.0)) {
                            frame = 0.0;
                        }
                        u0 = fb.base()[0].eval(c) + fb.step()[0].eval(c) * frame;
                        v0 = fb.base()[1].eval(c) + fb.step()[1].eval(c) * frame;
                        us = fb.size()[0].eval(c);
                        vs = fb.size()[1].eval(c);
                    } else if (def.uv != null) {
                        u0 = def.uv[0].eval(c);
                        v0 = def.uv[1].eval(c);
                        us = def.uvSize != null ? def.uvSize[0].eval(c) : def.texWidth;
                        vs = def.uvSize != null ? def.uvSize[1].eval(c) : def.texHeight;
                    } else {
                        u0 = 0.0;
                        v0 = 0.0;
                        us = def.texWidth;
                        vs = def.texHeight;
                    }
                    float tu0 = (float)(u0 / def.texWidth);
                    float tv0 = (float)(v0 / def.texHeight);
                    float tu1 = (float)((u0 + us) / def.texWidth);
                    float tv1 = (float)((v0 + vs) / def.texHeight);
                    float cr = 1.0f;
                    float cg = 1.0f;
                    float cb = 1.0f;
                    float ca = 1.0f;
                    if (def.gradient != null) {
                        float[] col = BedrockParticles.gradient(def.gradient, def.gradient.interpolant().eval(c));
                        cr = col[0];
                        cg = col[1];
                        cb = col[2];
                        ca = col[3];
                    } else if (def.color != null) {
                        cr = (float)def.color[0].eval(c);
                        cg = (float)def.color[1].eval(c);
                        cb = (float)def.color[2].eval(c);
                        ca = (float)def.color[3].eval(c);
                    }
                    int color = BedrockParticles.argb(ca, cr, cg, cb);
                    if (color >>> 24 != 0 || def.render == ParticleDef.Render.ADD) {
                        Vector3d pos = em.worldPos(p, this.w);
                        int light = 0xF000F0;
                        if (def.lit && this.level != null) {
                            class_2338 bp = class_2338.method_49637((double)pos.x, (double)pos.y, (double)pos.z);
                            int n = light = this.level.method_22340(bp) ? Client.light(this.level, bp) : 0;
                        }
                        if (this.facing(em, p, pos)) {
                            double rad;
                            if (DEBUG) {
                                BedrockParticles.probe(em, pos, this.cam, sw, sh, tu0, tv0, tu1, tv1, color);
                            }
                            if ((rad = Math.toRadians(p.rotation)) != 0.0) {
                                float cs = (float)Math.cos(rad);
                                float sn = (float)Math.sin(rad);
                                this.tmp.set((Vector3fc)this.r).mul(cs).fma(sn, (Vector3fc)this.u);
                                this.u.mul(cs).fma(-sn, (Vector3fc)this.r);
                                this.r.set((Vector3fc)this.tmp);
                            }
                            float x = (float)(pos.x - this.cam.field_1352);
                            float y = (float)(pos.y - this.cam.field_1351);
                            float z = (float)(pos.z - this.cam.field_1350);
                            float rx = this.r.x * sw;
                            float ry = this.r.y * sw;
                            float rz = this.r.z * sw;
                            float ux = this.u.x * sh;
                            float uy = this.u.y * sh;
                            float uz = this.u.z * sh;
                            Bucket b = this.buckets.computeIfAbsent(type, var0 -> new Bucket());
                            b.vertex(x + rx - ux, y + ry - uy, z + rz - uz, tu1, tv1, color, light);
                            b.vertex(x + rx + ux, y + ry + uy, z + rz + uz, tu1, tv0, color, light);
                            b.vertex(x - rx + ux, y - ry + uy, z - rz + uz, tu0, tv0, color, light);
                            b.vertex(x - rx - ux, y - ry - uy, z - rz - uz, tu0, tv1, color, light);
                            ++this.quads;
                        }
                    }
                }
            }
        }

        private boolean facing(Emitter em, Emitter.P p, Vector3d pos) {
            ParticleDef def = em.def;
            Vector3f toCam = this.n.set((float)(this.cam.field_1352 - pos.x), (float)(this.cam.field_1351 - pos.y), (float)(this.cam.field_1350 - pos.z));
            block0 : switch (def.facing) {
                case ROTATE_XYZ: {
                    this.r.set((Vector3fc)this.camRight);
                    this.u.set((Vector3fc)this.camUp);
                    break;
                }
                case ROTATE_Y: {
                    this.u.set(0.0f, 1.0f, 0.0f);
                    this.r.set(this.camRight.x, 0.0f, this.camRight.z);
                    if (this.r.lengthSquared() < 1.0E-8f) {
                        this.r.set(1.0f, 0.0f, 0.0f);
                    }
                    this.r.normalize();
                    break;
                }
                case LOOKAT_XYZ: {
                    if (toCam.lengthSquared() < 1.0E-8f) {
                        return false;
                    }
                    toCam.normalize();
                    this.r.set(0.0f, 1.0f, 0.0f).cross((Vector3fc)toCam);
                    if (this.r.lengthSquared() < 1.0E-6f) {
                        this.r.set((Vector3fc)this.camRight);
                    }
                    this.r.normalize();
                    this.u.set((Vector3fc)toCam).cross((Vector3fc)this.r).normalize();
                    break;
                }
                case LOOKAT_Y: {
                    toCam.y = 0.0f;
                    if (toCam.lengthSquared() < 1.0E-8f) {
                        return false;
                    }
                    toCam.normalize();
                    this.u.set(0.0f, 1.0f, 0.0f);
                    this.r.set((Vector3fc)this.u).cross((Vector3fc)toCam).normalize();
                    break;
                }
                case EMITTER_TRANSFORM_XY: {
                    em.rot.transform(this.r.set(1.0f, 0.0f, 0.0f));
                    em.rot.transform(this.u.set(0.0f, 1.0f, 0.0f));
                    break;
                }
                case EMITTER_TRANSFORM_XZ: {
                    em.rot.transform(this.r.set(1.0f, 0.0f, 0.0f));
                    em.rot.transform(this.u.set(0.0f, 0.0f, -1.0f));
                    break;
                }
                case EMITTER_TRANSFORM_YZ: {
                    em.rot.transform(this.r.set(0.0f, 0.0f, -1.0f));
                    em.rot.transform(this.u.set(0.0f, 1.0f, 0.0f));
                    break;
                }
                default: {
                    MolangContext c = em.ctx;
                    if (def.customDirection && def.customDirectionExpr != null) {
                        this.d.set((float)def.customDirectionExpr[0].eval(c), (float)def.customDirectionExpr[1].eval(c), (float)def.customDirectionExpr[2].eval(c));
                    } else {
                        this.d.set((float)p.dir.x, (float)p.dir.y, (float)p.dir.z);
                    }
                    if (def.localPosition && def.localRotation) {
                        em.rot.transform(this.d);
                    }
                    if (this.d.lengthSquared() < 1.0E-10f) {
                        this.d.set(0.0f, 1.0f, 0.0f);
                    }
                    this.d.normalize();
                    Quaternionf q = new Quaternionf();
                    switch (def.facing) {
                        case DIRECTION_X: {
                            q.rotationTo(1.0f, 0.0f, 0.0f, this.d.x, this.d.y, this.d.z);
                            this.r.set((Vector3fc)this.d);
                            q.transform(this.u.set(0.0f, 1.0f, 0.0f));
                            break block0;
                        }
                        case DIRECTION_Y: {
                            q.rotationTo(0.0f, 1.0f, 0.0f, this.d.x, this.d.y, this.d.z);
                            this.u.set((Vector3fc)this.d);
                            q.transform(this.r.set(1.0f, 0.0f, 0.0f));
                            break block0;
                        }
                        case DIRECTION_Z: {
                            q.rotationTo(0.0f, 0.0f, 1.0f, this.d.x, this.d.y, this.d.z);
                            q.transform(this.r.set(1.0f, 0.0f, 0.0f));
                            q.transform(this.u.set(0.0f, 1.0f, 0.0f));
                            break block0;
                        }
                    }
                    this.r.set((Vector3fc)this.d);
                    this.u.set((Vector3fc)toCam).cross((Vector3fc)this.r);
                    if (this.u.lengthSquared() < 1.0E-8f) {
                        return false;
                    }
                    this.u.normalize();
                }
            }
            return true;
        }
    }

    static final class Bucket {
        float[] f = new float[1280];
        int[] i = new int[512];
        int n;

        Bucket() {
        }

        void vertex(float x, float y, float z, float u, float v, int color, int light) {
            if ((this.n + 1) * 5 > this.f.length) {
                this.f = Arrays.copyOf(this.f, this.f.length * 2);
                this.i = Arrays.copyOf(this.i, this.i.length * 2);
            }
            int o = this.n * 5;
            this.f[o] = x;
            this.f[o + 1] = y;
            this.f[o + 2] = z;
            this.f[o + 3] = u;
            this.f[o + 4] = v;
            this.i[this.n * 2] = color;
            this.i[this.n * 2 + 1] = light;
            ++this.n;
        }
    }
}

