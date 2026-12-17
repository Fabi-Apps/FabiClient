/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Reference2DoubleMap
 *  it.unimi.dsi.fastutil.objects.Reference2DoubleMaps
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1792
 *  net.minecraft.class_2960
 *  net.minecraft.class_746
 *  net.minecraft.class_9848
 *  software.bernie.geckolib.animation.AnimationProcessor
 *  software.bernie.geckolib.animation.object.LoopType
 *  software.bernie.geckolib.animation.state.AnimationPoint
 *  software.bernie.geckolib.animation.state.AnimationPoint$Axis
 *  software.bernie.geckolib.animation.state.AnimationPoint$Transform
 *  software.bernie.geckolib.animation.state.ControllerState
 *  software.bernie.geckolib.cache.animation.Animation
 *  software.bernie.geckolib.cache.animation.BoneAnimation
 *  software.bernie.geckolib.cache.animation.KeyframeStack
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.loading.math.value.Variable
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.bedrock;

import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import net.millida.mod.actions.bedrock.ActorScales;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.bedrock.BedrockRules;
import net.millida.mod.actions.bedrock.BonePattern;
import net.millida.mod.actions.bedrock.BoneTransforms;
import net.millida.mod.actions.bedrock.ChangeColors;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.GeoCompat;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RelativeBones;
import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.bedrock.ResourceOverrides;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.particle.BundleParticles;
import net.millida.mod.actions.particle.RuntimeEffects;
import net.millida.mod.actions.sound.BundleSounds;
import net.millida.mod.actions.sound.LocalPlayerSounds;
import net.millida.mod.actions.sound.PackSounds;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_2960;
import net.minecraft.class_746;
import net.minecraft.class_9848;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.animation.object.LoopType;
import software.bernie.geckolib.animation.state.AnimationPoint;
import software.bernie.geckolib.animation.state.ControllerState;
import software.bernie.geckolib.cache.animation.Animation;
import software.bernie.geckolib.cache.animation.BoneAnimation;
import software.bernie.geckolib.cache.animation.KeyframeStack;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.loading.math.value.Variable;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public final class EntityRuntime
implements MolangContext.BoneSource {
    private static final Reference2DoubleMap<Variable> NO_QUERY_VALUES = Reference2DoubleMaps.emptyMap();
    private static final AnimationPoint.Axis[] AXES = AnimationPoint.Axis.values();
    private static final int MAX_DEPTH = 12;
    private final EntityBundle bundle;
    private final String mobId;
    private final MolangScope vars = new MolangScope();
    private final MolangContext ctx = new MolangContext(this.vars);
    private final int generation;
    private boolean initialized;
    private double lastAge = Double.NaN;
    private double clock;
    private long frame;
    private List<EntryRun> animate = List.of();
    private GeoRenderState renderState;
    private MobPose pose = new MobPose();
    private MobPose lastPose;
    private List<class_2960> lastModels = List.of();
    private RuntimeEffects particles;
    private boolean relativeBones;
    private boolean clampWeights;
    private static final boolean SWAP_BLEND = !"false".equalsIgnoreCase(System.getProperty("ans.swapBlend", "true"));
    private static final double SWAP_WINDOW = 0.25;
    private class_1792 lastMainItem;
    private class_1792 lastOffItem;
    private double itemSwapAt = Double.NEGATIVE_INFINITY;
    private boolean firstPerson;
    private Consumer<MolangContext> engineHook;
    private boolean ui;
    private static final List<PreAnimationHook> PRE_ANIMATION_HOOKS = new CopyOnWriteArrayList<PreAnimationHook>();
    private static final boolean SCRIPT_TEMPS = !"false".equalsIgnoreCase(System.getProperty("ans.scriptTemps"));
    private static final double STEP_NUDGE = 2.5E-5;
    private static final Map<Animation, Animation> STEPPED = Collections.synchronizedMap(new WeakHashMap());
    public static volatile SampleTrace sampleTrace;
    private static final List<EntityBundle.Rule> DEFAULT_MATERIAL_RULES;
    private Function<String, double[]> boneTrsSource;
    private static final float[] NO_REST;
    private final Map<String, float[]> restRotations = new HashMap<String, float[]>();
    private int restGeneration = -1;

    private boolean swapBlendActive() {
        return SWAP_BLEND && this.clock - this.itemSwapAt <= 0.25;
    }

    private void trackItemSwap(class_1309 living) {
        if (living != null && !this.firstPerson && this.ctx.attachable == null) {
            class_1792 main = living.method_6047().method_7909();
            class_1792 off = living.method_6079().method_7909();
            if (this.lastMainItem != null && (main != this.lastMainItem || off != this.lastOffItem)) {
                this.itemSwapAt = this.clock;
            }
            this.lastMainItem = main;
            this.lastOffItem = off;
        }
    }

    public static void clampNegativeWeights(String mobId) {
    }

    public EntityRuntime firstPerson(boolean firstPerson, Consumer<MolangContext> engineHook) {
        this.firstPerson = firstPerson;
        this.engineHook = engineHook;
        return this;
    }

    public boolean isFirstPerson() {
        return this.firstPerson;
    }

    public EntityRuntime ui(boolean ui) {
        this.ui = ui;
        return this;
    }

    public boolean isUi() {
        return this.ui;
    }

    public EntityRuntime(String mobId, EntityBundle bundle) {
        this.mobId = mobId;
        this.bundle = bundle;
        this.generation = AnimationLookup.generation();
        this.ctx.owner = this;
    }

    public EntityBundle bundle() {
        return this.bundle;
    }

    public int generation() {
        return this.generation;
    }

    public MolangScope variables() {
        return this.vars;
    }

    public MolangContext context() {
        return this.ctx;
    }

    public String mobId() {
        return this.mobId;
    }

    public RuntimeEffects particles() {
        if (this.particles == null) {
            this.particles = new RuntimeEffects(this);
        }
        return this.particles;
    }

    public List<class_2960> lastModels() {
        return this.lastModels;
    }

    private boolean particlesOn() {
        return !this.bundle.particles.isEmpty() && !this.firstPerson && !this.ui && (this.ctx.attachable == null || !this.ctx.attachable.firstPerson());
    }

    public static void addPreAnimationHook(PreAnimationHook hook) {
        PRE_ANIMATION_HOOKS.add(hook);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void execScript(List<MolangExpr> script, MolangContext c) {
        if (SCRIPT_TEMPS && script.size() >= 2) {
            boolean keep = c.keepTemps;
            c.temps.clear();
            c.keepTemps = true;
            try {
                for (MolangExpr s : script) {
                    s.exec(c);
                }
            }
            finally {
                c.keepTemps = keep;
                c.temps.clear();
            }
        } else {
            for (MolangExpr s : script) {
                s.exec(c);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public FrameResult tick(class_1297 entity, float partialTick, GeoRenderState renderState) {
        FrameResult var25;
        class_1309 living;
        double age = (float)entity.field_6012 + partialTick;
        double dt = Double.isNaN(this.lastAge) ? 0.0 : Math.clamp((age - this.lastAge) / 20.0, 0.0, 0.5);
        this.lastAge = age;
        this.clock += dt;
        ++this.frame;
        this.renderState = renderState;
        if (entity instanceof class_746 && "player".equals(this.mobId) && !this.firstPerson && !this.ui) {
            LocalPlayerSounds.ran(entity.method_5628());
        }
        this.relativeBones = RelativeBones.enabled(this.mobId);
        this.clampWeights = BedrockRules.clampNegativeWeights(this.mobId);
        MolangContext c = this.ctx;
        c.actor = entity;
        c.entity = entity instanceof class_1309 ? (living = (class_1309)entity) : null;
        c.partialTick = partialTick;
        c.deltaTime = dt;
        c.clock = this.clock;
        c.frame = this.frame;
        c.animTime = 0.0;
        c.controller = null;
        c.arrays = null;
        c.frameCache.clear();
        c.firstPerson = this.firstPerson;
        this.trackItemSwap(c.entity);
        MolangContext previous = c.enter();
        try {
            BakedGeoModel m;
            EngineVariables.apply(entity, partialTick, this.vars);
            if (this.engineHook != null) {
                this.engineHook.accept(c);
            }
            if (!this.initialized) {
                this.initialized = true;
                EntityRuntime.execScript(this.bundle.initialize, c);
                this.animate = this.entries(this.bundle.animate, 0);
            }
            if (c.attachable == null) {
                for (PreAnimationHook h : PRE_ANIMATION_HOOKS) {
                    h.run(entity, this, c);
                }
            }
            EntityRuntime.execScript(this.bundle.preAnimation, c);
            this.pose = new MobPose();
            this.pose.owner = this;
            if (this.particlesOn()) {
                this.particles().ticked(entity, c.attachable != null);
            }
            this.tickEntries(this.animate, 1.0);
            c.controller = null;
            c.animTime = 0.0;
            float s = (float)this.eval(this.bundle.scale, 1.0) * ActorScales.correction(entity);
            float sx = s * (float)this.eval(this.bundle.scaleX, 1.0);
            float sy = s * (float)this.eval(this.bundle.scaleY, 1.0);
            float sz = s * (float)this.eval(this.bundle.scaleZ, 1.0);
            List<RenderLayer> layers = this.renderLayers(entity);
            if (this.relativeBones && !layers.isEmpty() && c.attachable == null && (m = BoneTransforms.model(layers.getFirst().model())) != null) {
                RelativeBones.resolve(this.pose, m);
            }
            this.lastPose = this.pose;
            ArrayList<class_2960> models = new ArrayList<class_2960>(layers.size());
            for (RenderLayer l : layers) {
                if (models.contains(l.model())) continue;
                models.add(l.model());
            }
            this.lastModels = models;
            var25 = new FrameResult(this.pose, layers, sx, sy, sz);
        }
        finally {
            MolangContext.restore(previous);
            c.entity = null;
            c.actor = null;
            this.renderState = null;
        }
        return var25;
    }

    private double eval(MolangExpr e, double fallback) {
        if (e == null) {
            return fallback;
        }
        double v = e.eval(this.ctx);
        return Double.isFinite(v) ? v : fallback;
    }

    private void playSounds(List<String> events, String origin) {
        class_1297 actor = this.ctx.actor;
        if (!(actor == null || events.isEmpty() || this.firstPerson || this.ui || this.ctx.attachable != null && this.ctx.attachable.firstPerson())) {
            try {
                PackSounds.play(actor, this.ctx.partialTick, events, this.mobId, origin);
            }
            catch (RuntimeException var5) {
                Molang.warn(this.mobId + ": could not play " + String.valueOf(events) + ": " + String.valueOf(var5));
            }
        }
    }

    private void startParticles(EntityBundle.ControllerDef controller, StateRun run) {
        if (run.particles == null) {
            List<BundleParticles.Effect> effects = this.particlesOn() ? this.bundle.particles.state(controller.key(), run.def.name()) : List.of();
            run.particles = effects.isEmpty() ? List.of() : this.particles().start(this.ctx.actor, effects);
        }
    }

    private void stopParticles(StateRun run) {
        if (run != null) {
            if (run.particles != null && !run.particles.isEmpty()) {
                RuntimeEffects.stop(run.particles);
            }
            for (EntryRun e : run.entries) {
                Player player = e.player;
                if (!(player instanceof ControllerPlayer)) continue;
                ControllerPlayer cp = (ControllerPlayer)player;
                this.stopParticles(cp.current);
                this.stopParticles(cp.previous);
                for (Fade f : cp.older) {
                    this.stopParticles(f.run());
                }
            }
        }
    }

    private List<EntryRun> entries(List<EntityBundle.Entry> defs, int depth) {
        ArrayList<EntryRun> out = new ArrayList<EntryRun>(defs.size());
        for (EntityBundle.Entry def : defs) {
            Player p = this.create(def.ref(), depth);
            if (p == null) continue;
            out.add(new EntryRun(def, p));
        }
        return out;
    }

    private Player create(String ref, int depth) {
        EntityBundle.AnimationDef a = this.bundle.animations.get(ref);
        if (a != null) {
            return new AnimationPlayer(a);
        }
        EntityBundle.ControllerDef c = this.bundle.controllers.get(ref);
        if (c != null) {
            if (depth >= 12) {
                Molang.warn(this.mobId + ": controller nesting too deep at '" + ref + "'");
                return null;
            }
            return new ControllerPlayer(c, depth + 1);
        }
        Molang.warn(this.mobId + ": '" + ref + "' is referenced but not defined (animation missing from the pack?); skipped");
        return null;
    }

    private void tickEntries(List<EntryRun> runs, double weight) {
        for (EntryRun run : runs) {
            double v;
            MolangExpr w = run.def.weight();
            double d = v = w == null ? 1.0 : w.eval(this.ctx);
            if (v < 0.0) {
                BedrockRules.negativeWeight(this.mobId, run.def.ref(), v);
            }
            if (v == 0.0 || !Double.isFinite(v) || this.clampWeights && v < 0.0) continue;
            run.player.tick(weight * v);
        }
    }

    private static Animation stepped(Animation a) {
        return STEPPED.computeIfAbsent(a, k -> new Animation(k.name(), k.length() + 2.5E-5, k.loopType(), k.boneAnimations(), k.usedVariables(), k.keyframeMarkers()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void sample(AnimationPlayer player, float weight) {
        Animation animation = player.baked;
        GeoRenderState state = this.renderState;
        if (animation != null && state != null) {
            List<String> rel;
            AnimationPoint point;
            boolean step = BedrockRules.stepKeyframes();
            Animation sampled = step ? EntityRuntime.stepped(animation) : animation;
            double at = step ? player.time + 2.5E-5 : player.time;
            player.point = point = player.point != null && player.point.animation() == sampled ? GeoCompat.next(player.point, at) : AnimationPoint.createFor((Animation)sampled, null, (LoopType)LoopType.PLAY_ONCE, (double)at);
            ControllerState cs = new ControllerState(point, null, -1.0, 0, false, null, state, NO_QUERY_VALUES);
            BoneAnimation[] bones = animation.boneAnimations();
            boolean override = player.def.overridePrevious();
            float keep = 1.0f - weight;
            if (this.relativeBones && (rel = this.bundle.relativeToEntity.get(player.def.key())) != null) {
                for (String r : rel) {
                    this.pose.markEntityRelative(r);
                }
            }
            MolangContext c = this.ctx;
            boolean bedrockThis = BedrockRules.animationThis();
            SampleTrace trace = sampleTrace;
            try {
                for (int b = 0; b < bones.length; ++b) {
                    BoneAnimation bone = bones[b];
                    float[] v = this.pose.bone(bone.boneName());
                    float[] before = trace != null ? (float[])v.clone() : null;
                    float[] rest = bedrockThis ? this.restRotation(bone.boneName()) : NO_REST;
                    for (AnimationPoint.Axis axis : AXES) {
                        float x;
                        int a = axis.index;
                        if (EntityRuntime.has(bone.rotationKeyFrames(), axis)) {
                            if (bedrockThis) {
                                c.thisValue = a == 2 ? Math.toDegrees(v[a] + rest[a]) : -Math.toDegrees(v[a] + rest[a]);
                            }
                            x = AnimationProcessor.findAnimationPointValue(null, (ControllerState)cs, (AnimationPoint)point, null, (int)b, (AnimationPoint.Transform)AnimationPoint.Transform.ROTATION, (AnimationPoint.Axis)axis, null);
                            float f = v[a] = override ? v[a] * keep + weight * x : v[a] + weight * x;
                        }
                        if (EntityRuntime.has(bone.positionKeyFrames(), axis)) {
                            if (bedrockThis) {
                                c.thisValue = v[3 + a];
                            }
                            x = AnimationProcessor.findAnimationPointValue(null, (ControllerState)cs, (AnimationPoint)point, null, (int)b, (AnimationPoint.Transform)AnimationPoint.Transform.TRANSLATION, (AnimationPoint.Axis)axis, null);
                            float f = v[3 + a] = override ? v[3 + a] * keep + weight * x : v[3 + a] + weight * x;
                        }
                        if (!EntityRuntime.has(bone.scaleKeyFrames(), axis)) continue;
                        if (bedrockThis) {
                            c.thisValue = v[6 + a];
                        }
                        float s = AnimationProcessor.findAnimationPointValue(null, (ControllerState)cs, (AnimationPoint)point, null, (int)b, (AnimationPoint.Transform)AnimationPoint.Transform.SCALE, (AnimationPoint.Axis)axis, null);
                        v[6 + a] = override ? v[6 + a] * keep + weight * s : v[6 + a] * (1.0f + weight * (s - 1.0f));
                    }
                    if (trace == null) continue;
                    trace.sampled(this, player.def.key(), bone.boneName(), weight, before, v);
                }
            }
            finally {
                c.thisValue = 0.0;
            }
        }
    }

    private static boolean has(KeyframeStack stack, AnimationPoint.Axis axis) {
        return axis.keyframes(stack).length > 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private List<RenderLayer> renderLayers(class_1297 entity) {
        MolangContext c = this.ctx;
        ArrayList<RenderLayer> out = new ArrayList<RenderLayer>(this.bundle.renderControllers.size());
        for (EntityBundle.RenderControllerDef rc : this.bundle.renderControllers) {
            if (rc.condition() != null && !rc.condition().test(c)) continue;
            c.arrays = rc.arrays();
            try {
                boolean colorOnLast;
                class_2960 texture;
                class_2960 model = this.resource(rc.geometry(), "geometry.", this.bundle.geometry);
                class_2960 class_29602 = texture = rc.textures().isEmpty() ? null : this.resource(rc.textures().getFirst(), "texture.", this.bundle.textures);
                if (model == null || texture == null) continue;
                List<EntityBundle.Rule> materialRules = rc.materials().isEmpty() && this.bundle.materials.containsKey("default") && BedrockRules.defaultMaterialFallback() ? DEFAULT_MATERIAL_RULES : rc.materials();
                ArrayList<RenderLayer.MaterialRule> materials = new ArrayList<RenderLayer.MaterialRule>(materialRules.size());
                boolean colorMask = false;
                boolean multiTexture = false;
                for (EntityBundle.Rule rule : materialRules) {
                    String s;
                    Object object = rule.expr().value(c);
                    EntityBundle.Material m = object instanceof String && (s = (String)object).startsWith("material.") ? this.bundle.materials.get(s.substring(9)) : null;
                    boolean masked = m != null && (m.bedrock().contains("change_color") || m.colorMask());
                    materials.add(new RenderLayer.MaterialRule(rule.pattern(), m != null ? m.kind() : RenderKind.CUTOUT, masked, m != null && (m.uvAnim() || m.kind().textureMatrixOffset()), m != null && m.glint()));
                    if (masked) {
                        colorMask = true;
                    }
                    if (m == null || !m.bedrock().contains("multitexture") && !m.bedrock().endsWith("_masked") && !m.bedrock().equals("llama") && !m.multiTexture()) continue;
                    multiTexture = true;
                }
                ArrayList<RenderLayer.VisibilityRule> visibility = new ArrayList<RenderLayer.VisibilityRule>(rc.partVisibility().size());
                for (EntityBundle.Rule r3 : rc.partVisibility()) {
                    visibility.add(new RenderLayer.VisibilityRule(r3.pattern(), r3.expr().test(c)));
                }
                float[] fArray = new float[]{1.0f, 1.0f, 1.0f, 1.0f};
                float[] rcColor = new float[]{1.0f, 1.0f, 1.0f, 1.0f};
                this.applyColor(rc.color(), rcColor, false);
                boolean bl = colorOnLast = multiTexture && rc.color() != null && rc.textures().size() > 1;
                if (!colorOnLast) {
                    for (int k = 0; k < 4; ++k) {
                        int n = k;
                        fArray[n] = fArray[n] * rcColor[k];
                    }
                }
                float[] mix = new float[]{0.0f, 0.0f, 0.0f, 0.0f};
                this.mixOverlay(rc.overlayColor(), mix);
                if (entity.method_5809()) {
                    this.mixOverlay(rc.onFireColor(), mix);
                }
                int overlayMix = mix[3] <= 0.001f ? 0 : class_9848.method_61318((float)mix[3], (float)mix[0], (float)mix[1], (float)mix[2]);
                boolean hurt = true;
                if (rc.isHurtColor() != null) {
                    boolean bl2 = hurt = rc.isHurtColor().a().eval(c) > 0.001;
                    if (entity instanceof class_1309) {
                        class_1309 living = (class_1309)entity;
                        if (living.field_6235 > 0 || living.field_6213 > 0) {
                            rc.isHurtColor().r().eval(c);
                            rc.isHurtColor().g().eval(c);
                            rc.isHurtColor().b().eval(c);
                        }
                    }
                }
                int argb = class_9848.method_61318((float)fArray[3], (float)fArray[0], (float)fArray[1], (float)fArray[2]);
                float uvU = 0.0f;
                float uvV = 0.0f;
                float uvSU = 1.0f;
                float uvSV = 1.0f;
                if (rc.uvAnim() != null) {
                    uvU = (float)(rc.uvAnim().offsetU().eval(c) % 1.0);
                    uvV = (float)(rc.uvAnim().offsetV().eval(c) % 1.0);
                    uvSU = (float)rc.uvAnim().scaleU().eval(c);
                    uvSV = (float)rc.uvAnim().scaleV().eval(c);
                    if (!Float.isFinite(uvSU)) {
                        uvSU = 1.0f;
                    }
                    if (!Float.isFinite(uvSV)) {
                        uvSV = 1.0f;
                    }
                    if (!Float.isFinite(uvU)) {
                        uvU = 0.0f;
                    }
                    if (!Float.isFinite(uvV)) {
                        uvV = 0.0f;
                    }
                }
                int changeColor = colorMask ? ChangeColors.get(entity, c.partialTick) : 0;
                float pt = c.partialTick;
                int first = multiTexture ? class_9848.method_61322((int)argb, (int)ChangeColors.textureTint(entity, pt, 0)) : argb;
                out.add(new RenderLayer(model, texture, List.copyOf(materials), List.copyOf(visibility), first, hurt, rc.ignoreLighting(), uvU, uvV, changeColor, overlayMix, uvSU, uvSV));
                for (int i = 1; multiTexture && i < rc.textures().size(); ++i) {
                    class_2960 extra = this.resource(rc.textures().get(i), "texture.", this.bundle.textures);
                    int extraTint = class_9848.method_61322((int)argb, (int)ChangeColors.textureTint(entity, pt, i));
                    if (colorOnLast && i == rc.textures().size() - 1) {
                        extraTint = class_9848.method_61322((int)extraTint, (int)class_9848.method_61318((float)rcColor[3], (float)rcColor[0], (float)rcColor[1], (float)rcColor[2]));
                    }
                    if (extra == null) continue;
                    out.add(new RenderLayer(model, extra, List.copyOf(materials), List.copyOf(visibility), extraTint, hurt, rc.ignoreLighting(), uvU, uvV, 0, overlayMix, uvSU, uvSV));
                }
            }
            finally {
                c.arrays = null;
            }
        }
        return out;
    }

    private class_2960 resource(MolangExpr expr, String prefix, Map<String, class_2960> map) {
        if (expr == null) {
            return null;
        }
        Object object = expr.value(this.ctx);
        if (object instanceof String) {
            class_2960 override;
            String s = (String)object;
            String var8 = s.toLowerCase(Locale.ROOT);
            if ("texture.".equals(prefix) && this.ctx.attachable != null && var8.startsWith("ans:derived/trim/")) {
                return class_2960.method_12829((String)var8);
            }
            if (!var8.startsWith(prefix)) {
                return null;
            }
            class_2960 class_29602 = override = this.ctx.attachable != null ? null : ResourceOverrides.resolve(this.ctx.actor, prefix, var8.substring(prefix.length()));
            if (override != null) {
                return override;
            }
            class_2960 id = map.get(var8.substring(prefix.length()));
            if (id == null) {
                Molang.warn(this.mobId + ": render controller references unknown " + var8);
            }
            return id;
        }
        return null;
    }

    private void mixOverlay(EntityBundle.Color color, float[] mix) {
        if (color != null) {
            MolangContext c = this.ctx;
            float r = (float)color.r().eval(c);
            float g = (float)color.g().eval(c);
            float b = (float)color.b().eval(c);
            float a = (float)color.a().eval(c);
            if (Float.isFinite(a) && !((a = Math.clamp(a, 0.0f, 1.0f)) <= 0.001f)) {
                float a0 = mix[3];
                float total = 1.0f - (1.0f - a0) * (1.0f - a);
                float[] rgb = new float[]{Math.clamp(Float.isFinite(r) ? r : 1.0f, 0.0f, 1.0f), Math.clamp(Float.isFinite(g) ? g : 1.0f, 0.0f, 1.0f), Math.clamp(Float.isFinite(b) ? b : 1.0f, 0.0f, 1.0f)};
                for (int k = 0; k < 3; ++k) {
                    mix[k] = (mix[k] * a0 * (1.0f - a) + rgb[k] * a) / total;
                }
                mix[3] = total;
            }
        }
    }

    private void applyColor(EntityBundle.Color color, float[] tint, boolean overlay) {
        if (color != null) {
            MolangContext c = this.ctx;
            double savedThis = c.thisValue;
            if (!overlay) {
                c.thisValue = 1.0;
            }
            float r = (float)color.r().eval(c);
            float g = (float)color.g().eval(c);
            float b = (float)color.b().eval(c);
            float a = (float)color.a().eval(c);
            c.thisValue = savedThis;
            if (Float.isFinite(a)) {
                if (overlay) {
                    if ((a = Math.clamp(a, 0.0f, 1.0f)) <= 0.001f) {
                        return;
                    }
                    tint[0] = tint[0] * (1.0f + (Math.clamp(r, 0.0f, 1.0f) - 1.0f) * a);
                    tint[1] = tint[1] * (1.0f + (Math.clamp(g, 0.0f, 1.0f) - 1.0f) * a);
                    tint[2] = tint[2] * (1.0f + (Math.clamp(b, 0.0f, 1.0f) - 1.0f) * a);
                } else {
                    tint[0] = tint[0] * Math.clamp(r, 0.0f, 1.0f);
                    tint[1] = tint[1] * Math.clamp(g, 0.0f, 1.0f);
                    tint[2] = tint[2] * Math.clamp(b, 0.0f, 1.0f);
                    tint[3] = tint[3] * Math.clamp(a, 0.0f, 1.0f);
                }
            }
        }
    }

    public void boneTrsSource(Function<String, double[]> source) {
        this.boneTrsSource = source;
    }

    @Override
    public double[] boneOrientationTrs(String bone) {
        double[] r;
        if (this.boneTrsSource != null && (r = this.boneTrsSource.apply(bone)) != null) {
            return r;
        }
        for (class_2960 id : this.lastModels) {
            BakedGeoModel model = BoneTransforms.model(id);
            GeoBone b = model == null ? null : BoneTransforms.resolve(model, id, bone);
            if (b == null) continue;
            return BoneTransforms.trs(b, this.lastPose);
        }
        return null;
    }

    @Override
    public double[] boneOrigin(String bone) {
        ArrayList<class_2960> ids = new ArrayList<class_2960>(this.lastModels);
        class_2960 def = this.bundle.geometry.get("default");
        if (def != null && !ids.contains(def)) {
            ids.add(def);
        }
        for (class_2960 id : ids) {
            BakedGeoModel model = BoneTransforms.model(id);
            GeoBone b = model == null ? null : BoneTransforms.resolve(model, id, bone);
            if (b == null) continue;
            return BoneTransforms.origin(b);
        }
        return null;
    }

    private float[] restRotation(String bone) {
        float[] r;
        if (!BedrockRules.animationThisRest()) {
            return NO_REST;
        }
        int generation = AnimationLookup.generation();
        if (generation != this.restGeneration) {
            this.restGeneration = generation;
            this.restRotations.clear();
        }
        if ((r = this.restRotations.get(bone)) != null) {
            return r;
        }
        r = NO_REST;
        ArrayList<class_2960> ids = new ArrayList<class_2960>(this.lastModels);
        for (class_2960 id : this.bundle.geometry.values()) {
            if (ids.contains(id)) continue;
            ids.add(id);
        }
        for (class_2960 idx : ids) {
            BakedGeoModel model = BoneTransforms.model(idx);
            GeoBone gb = model == null ? null : (GeoBone)((Map)model.boneLookup().get()).get(bone);
            if (gb == null || gb.baseRotX() == 0.0f && gb.baseRotY() == 0.0f && gb.baseRotZ() == 0.0f) continue;
            r = new float[]{gb.baseRotX(), gb.baseRotY(), gb.baseRotZ()};
            break;
        }
        if (!this.lastModels.isEmpty()) {
            this.restRotations.put(bone, r);
        }
        return r;
    }

    public long frameCount() {
        return this.frame;
    }

    public double clockSeconds() {
        return this.clock;
    }

    public MobPose lastPose() {
        return this.pose;
    }

    public String describe(boolean variables) {
        StringBuilder sb = new StringBuilder();
        this.describe(this.animate, sb, 0);
        if (variables) {
            sb.append(" | ").append(this.vars.describe("v."));
        }
        sb.append(" | pose ").append(this.pose.bones().size()).append(" bones");
        return sb.toString();
    }

    private void describe(List<EntryRun> runs, StringBuilder sb, int depth) {
        if (depth <= 4) {
            for (EntryRun r : runs) {
                Player player = r.player;
                if (player instanceof ControllerPlayer) {
                    ControllerPlayer cp = (ControllerPlayer)player;
                    sb.append(' ').append(cp.def.key()).append('=').append(cp.current.def.name());
                    if (cp.previous != null) {
                        sb.append("(<-").append(cp.previous.def.name()).append(')');
                    }
                    sb.append('[');
                    this.describe(cp.current.entries, sb, depth + 1);
                    sb.append(']');
                    continue;
                }
                player = r.player;
                if (!(player instanceof AnimationPlayer)) continue;
                AnimationPlayer ap = (AnimationPlayer)player;
                sb.append(' ').append(ap.def.key()).append(String.format(Locale.ROOT, "@%.2f", ap.time)).append(ap.finished ? "*" : "");
            }
        }
    }

    public String toString() {
        return "EntityRuntime[" + this.mobId + "]";
    }

    static {
        DEFAULT_MATERIAL_RULES = List.of(new EntityBundle.Rule(new BonePattern("*"), Molang.compile("material.default")));
        NO_REST = new float[3];
    }

    @FunctionalInterface
    public static interface PreAnimationHook {
        public void run(class_1297 var1, EntityRuntime var2, MolangContext var3);
    }

    private final class StateRun
    implements MolangContext.ControllerView {
        final EntityBundle.State def;
        final double enteredAt;
        final List<EntryRun> entries;
        List<?> particles;

        StateRun(EntityBundle.State def, int depth) {
            this.def = def;
            this.enteredAt = EntityRuntime.this.clock;
            this.entries = EntityRuntime.this.entries(def.animations(), depth);
        }

        @Override
        public double stateTime() {
            return EntityRuntime.this.clock - this.enteredAt;
        }

        @Override
        public boolean anyAnimationFinished() {
            for (EntryRun r : this.entries) {
                if (!r.player.isAnimation() || !r.player.finished()) continue;
                return true;
            }
            return false;
        }

        @Override
        public boolean allAnimationsFinished() {
            for (EntryRun r : this.entries) {
                if (!r.player.isAnimation() || r.player.finished()) continue;
                return false;
            }
            return true;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        void tick(double weight) {
            MolangContext c = EntityRuntime.this.ctx;
            MolangContext.ControllerView saved = c.controller;
            c.controller = this;
            try {
                EntityRuntime.this.tickEntries(this.entries, weight);
            }
            finally {
                c.controller = saved;
            }
        }
    }

    private record EntryRun(EntityBundle.Entry def, Player player) {
    }

    private static abstract class Player {
        private Player() {
        }

        abstract void tick(double var1);

        boolean finished() {
            return false;
        }

        boolean isAnimation() {
            return false;
        }
    }

    private final class ControllerPlayer
    extends Player {
        final EntityBundle.ControllerDef def;
        final int depth;
        StateRun current;
        StateRun previous;
        EntityBundle.Blend fade = EntityBundle.Blend.NONE;
        double fadeStart;
        final List<Fade> older = new ArrayList<Fade>(2);

        ControllerPlayer(EntityBundle.ControllerDef def, int depth) {
            this.def = def;
            this.depth = depth;
            this.current = this.enter(def.states().get(def.initialState()));
        }

        private StateRun enter(EntityBundle.State state) {
            EntityRuntime entityRuntime = EntityRuntime.this;
            Objects.requireNonNull(entityRuntime);
            StateRun run = entityRuntime.new StateRun(state, this.depth);
            MolangContext c = EntityRuntime.this.ctx;
            MolangContext.ControllerView saved = c.controller;
            c.controller = run;
            for (MolangExpr s : state.onEntry()) {
                s.exec(c);
            }
            c.controller = saved;
            return run;
        }

        @Override
        void tick(double weight) {
            MolangContext c = EntityRuntime.this.ctx;
            MolangContext.ControllerView saved = c.controller;
            EntityRuntime.this.startParticles(this.def, this.current);
            c.controller = this.current;
            c.animTime = 0.0;
            for (EntityBundle.Transition t : this.current.def.transitions()) {
                if (!t.condition().test(c)) continue;
                EntityBundle.State target = this.def.states().get(t.target());
                if (target != null) {
                    for (MolangExpr s : this.current.def.onExit()) {
                        s.exec(c);
                    }
                    EntityRuntime.this.stopParticles(this.current);
                    EntityBundle.Blend blend = this.current.def.blend();
                    boolean swap = EntityRuntime.this.swapBlendActive();
                    if (blend.seconds() <= 0.0 && target.blend().seconds() > 0.0 && swap) {
                        blend = target.blend();
                    }
                    if (this.previous != null && swap && blend.seconds() > 0.0 && EntityRuntime.this.clock - this.fadeStart < this.fade.seconds()) {
                        this.older.add(new Fade(this.previous, this.fade, this.fadeStart));
                    } else if (this.previous != null) {
                        EntityRuntime.this.stopParticles(this.previous);
                        this.dropOlder(this.older.size());
                    }
                    this.previous = blend.seconds() > 0.0 ? this.current : null;
                    this.fade = blend;
                    this.fadeStart = EntityRuntime.this.clock;
                    this.current = this.enter(target);
                    EntityRuntime.this.startParticles(this.def, this.current);
                    List<String> sounds = EntityRuntime.this.bundle.sounds.state(this.def.key(), target.name());
                    if (sounds.isEmpty()) break;
                    EntityRuntime.this.playSounds(sounds, "state " + this.def.key() + "/" + target.name());
                    break;
                }
                Molang.warn(EntityRuntime.this.mobId + ": controller '" + this.def.key() + "' has no state '" + t.target() + "'");
            }
            c.controller = saved;
            double fadeIn = 1.0;
            if (this.previous != null) {
                double tx = EntityRuntime.this.clock - this.fadeStart;
                if (tx >= this.fade.seconds()) {
                    EntityRuntime.this.stopParticles(this.previous);
                    this.previous = null;
                    this.dropOlder(this.older.size());
                } else {
                    double out = Math.clamp(this.fade.outgoing(tx), 0.0, 1.0);
                    fadeIn = 1.0 - out;
                    if (this.older.isEmpty()) {
                        this.previous.tick(weight * out);
                    } else {
                        this.tickChain(weight, out);
                    }
                }
            }
            this.current.tick(weight * fadeIn);
        }

        private void tickChain(double weight, double outNewest) {
            int k;
            int n = this.older.size();
            double[] outs = new double[n];
            for (int i = 0; i < n; ++i) {
                Fade f = this.older.get(i);
                double t = EntityRuntime.this.clock - f.start();
                outs[i] = t >= f.blend().seconds() ? 0.0 : Math.clamp(f.blend().outgoing(t), 0.0, 1.0);
            }
            int expired = -1;
            for (int i = n - 1; i >= 0; --i) {
                if (!(outs[i] <= 0.0)) continue;
                expired = i;
                break;
            }
            if (expired >= 0) {
                this.dropOlder(expired + 1);
                if (this.older.isEmpty()) {
                    this.previous.tick(weight * outNewest);
                    return;
                }
                n = this.older.size();
                outs = Arrays.copyOfRange(outs, expired + 1, expired + 1 + n);
            }
            double[] w = new double[n];
            double prod = outNewest;
            for (k = n - 1; k >= 0; --k) {
                w[k] = (prod *= outs[k]) * (k > 0 ? 1.0 - outs[k - 1] : 1.0);
            }
            for (k = 0; k < n; ++k) {
                if (!(w[k] > 0.0)) continue;
                this.older.get(k).run().tick(weight * w[k]);
            }
            this.previous.tick(weight * outNewest * (1.0 - outs[n - 1]));
        }

        private void dropOlder(int count) {
            for (int i = 0; i < count && !this.older.isEmpty(); ++i) {
                EntityRuntime.this.stopParticles(this.older.removeFirst().run());
            }
        }
    }

    private record Fade(StateRun run, EntityBundle.Blend blend, double start) {
    }

    private final class AnimationPlayer
    extends Player {
        final EntityBundle.AnimationDef def;
        double time;
        double prevTime = -1.0E-9;
        boolean finished;
        boolean started;
        double startDelay;
        double loopWait;
        Animation baked;
        boolean resolved;
        AnimationPoint point;

        AnimationPlayer(EntityBundle.AnimationDef def) {
            this.def = def;
        }

        @Override
        boolean finished() {
            return this.finished;
        }

        @Override
        boolean isAnimation() {
            return true;
        }

        double length() {
            if (!Double.isNaN(this.def.length())) {
                return this.def.length();
            }
            if (this.baked == null) {
                return 0.0;
            }
            double l = this.baked.length();
            return l >= 1.0E8 ? 0.0 : l;
        }

        @Override
        void tick(double weight) {
            MolangContext c = EntityRuntime.this.ctx;
            double dt = c.deltaTime;
            if (!this.resolved) {
                this.resolved = true;
                Animation animation = this.baked = this.def.animation() == null ? null : AnimationLookup.baked(EntityRuntime.this.bundle.animationFile, this.def.animation());
            }
            if (!this.started) {
                this.started = true;
                if (this.def.startDelay() != null) {
                    c.animTime = 0.0;
                    this.startDelay = this.def.startDelay().eval(c);
                }
            }
            if (this.startDelay > 0.0) {
                this.startDelay -= dt;
            } else {
                double next;
                double length = this.length();
                EntityBundle.Loop loop = this.def.loop();
                if (this.loopWait > 0.0) {
                    this.loopWait -= dt;
                    if (this.loopWait > 0.0) {
                        this.contribute(weight, length);
                        return;
                    }
                    this.time = 0.0;
                    this.prevTime = -1.0E-9;
                }
                c.animTime = this.time;
                double d = next = this.def.animTimeUpdate() != null ? this.def.animTimeUpdate().eval(c) : this.time + dt;
                if (!Double.isFinite(next)) {
                    next = this.time;
                }
                boolean contributes = true;
                if (loop == EntityBundle.Loop.LOOP) {
                    if (length <= 0.0) {
                        this.finished = true;
                    } else {
                        double wrapped = (next % length + length) % length;
                        if (wrapped < this.prevTime - 1.0E-9) {
                            this.fireTimeline(this.prevTime, length);
                            this.finished = true;
                            if (this.def.loopDelay() != null) {
                                c.animTime = length;
                                double wait = this.def.loopDelay().eval(c);
                                if (wait > 0.0) {
                                    this.loopWait = wait;
                                    this.time = length;
                                    this.prevTime = length;
                                    this.contribute(weight, length);
                                    return;
                                }
                            }
                            this.prevTime = -1.0E-9;
                        }
                        next = wrapped;
                        this.fireTimeline(this.prevTime, wrapped);
                    }
                } else {
                    boolean wasFinished = this.finished;
                    if (next >= length) {
                        next = length;
                        this.finished = true;
                    }
                    if (next < 0.0) {
                        next = 0.0;
                    }
                    this.fireTimeline(this.prevTime, next);
                    if (loop == EntityBundle.Loop.ONCE && wasFinished) {
                        contributes = false;
                    }
                }
                this.time = next;
                this.prevTime = next;
                if (contributes) {
                    this.contribute(weight, length);
                }
            }
        }

        private void contribute(double weight, double length) {
            MolangContext c = EntityRuntime.this.ctx;
            c.animTime = this.time;
            double w = weight * (this.def.blendWeight() == null ? 1.0 : this.def.blendWeight().eval(c));
            if (w < 0.0) {
                BedrockRules.negativeWeight(EntityRuntime.this.mobId, this.def.key() + " (blend_weight)", w);
            }
            if (!(this.baked == null || w == 0.0 || !Double.isFinite(w) || EntityRuntime.this.clampWeights && w < 0.0)) {
                EntityRuntime.this.sample(this, (float)w);
            }
        }

        private void fireTimeline(double prev, double next) {
            List<EntityBundle.TimelineEvent> events;
            if (next >= prev) {
                for (BundleSounds.Key k : EntityRuntime.this.bundle.sounds.animation(this.def.key())) {
                    if (!(k.time() > prev) || !(k.time() <= next)) continue;
                    EntityRuntime.this.playSounds(k.events(), "anim " + this.def.key() + "@" + k.time());
                }
                if (EntityRuntime.this.particlesOn()) {
                    for (BundleParticles.Key kx : EntityRuntime.this.bundle.particles.animation(this.def.key())) {
                        if (!(kx.time() > prev) || !(kx.time() <= next)) continue;
                        EntityRuntime.this.particles().fire(EntityRuntime.this.ctx.actor, kx.effects());
                    }
                }
            }
            if (!(events = this.def.timeline()).isEmpty() && !(next < prev)) {
                MolangContext c = EntityRuntime.this.ctx;
                for (EntityBundle.TimelineEvent e : events) {
                    if (!(e.time() > prev) || !(e.time() <= next)) continue;
                    c.animTime = e.time();
                    for (MolangExpr s : e.scripts()) {
                        s.exec(c);
                    }
                }
            }
        }
    }

    @FunctionalInterface
    public static interface SampleTrace {
        public void sampled(EntityRuntime var1, String var2, String var3, float var4, float[] var5, float[] var6);
    }
}

