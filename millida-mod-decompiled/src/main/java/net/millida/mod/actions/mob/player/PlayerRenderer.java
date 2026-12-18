/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10042
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10201
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_12079$class_10726
 *  net.minecraft.class_12079$class_12081
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1664
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4050
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_5321
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_742
 *  net.minecraft.class_7833
 *  net.minecraft.class_8685
 *  net.minecraft.class_9334
 *  org.joml.Quaternionfc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.constant.DataTickets
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.mob.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.bedrock.BonePattern;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.player.PaperDoll;
import net.millida.mod.actions.mob.player.PlayerQueries;
import net.millida.mod.actions.mob.player.PlayerRenderState;
import net.millida.mod.actions.mob.player.PlayerRendering;
import net.millida.mod.actions.mob.player.PlayerWingsLayer;
import net.millida.mod.actions.mob.player.ShoulderParrotLayer;
import net.millida.mod.actions.render.LayerSubmitter;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.millida.mod.actions.render.UiRender;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10201;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_12079;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1664;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4050;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_5321;
import net.minecraft.class_5617;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import net.minecraft.class_8685;
import net.minecraft.class_9334;
import org.joml.Quaternionfc;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PlayerRenderer
extends ReplacedMobRenderer<class_1657> {
    private static final List<RenderLayer.MaterialRule> CAPE_MATERIALS = List.of(new RenderLayer.MaterialRule(new BonePattern("*"), RenderKind.CUTOUT));
    private final class_10201 equipmentAssets;
    public static boolean cameraFadeEnabled = !"false".equalsIgnoreCase(System.getProperty("ans.cameraFade", "true"));
    static final double FADE_DISTANCE = 0.8;
    static final float FADE_MIN = 0.15f;
    private static final class_1664[] SKIN_PARTS = new class_1664[]{class_1664.field_7563, class_1664.field_7564, class_1664.field_7568, class_1664.field_7570, class_1664.field_7566, class_1664.field_7565};
    private static final String[] SKIN_BONES = new String[]{"hat", "jacket", "leftsleeve", "rightsleeve", "leftpants", "rightpants"};
    static final Map<String, class_2960> TEST_CAPES = new ConcurrentHashMap<String, class_2960>();

    public PlayerRenderer(class_5617.class_5618 context, AnimatedMob<class_1657> mob) {
        super(context, mob, null);
        this.equipmentAssets = context.method_64071();
        this.field_4673 = 0.5f;
        this.withRenderLayer(new PlayerWingsLayer(this, context));
        this.withRenderLayer((software.bernie.geckolib.renderer.layer.GeoRenderLayer)new ShoulderParrotLayer(this, context));
    }

    public class_10042 createRenderState(MobAnimatable animatable, class_1657 entity) {
        return new PlayerRenderState();
    }

    @Override
    public void addRenderData(MobAnimatable animatable, class_1657 entity, class_10042 state, float partialTick) {
        class_742 p;
        class_742 player;
        PlayerRenderState s;
        PlayerRenderState ps = state instanceof PlayerRenderState ? (s = (PlayerRenderState)state) : null;
        class_742 class_7422 = player = entity instanceof class_742 ? (p = (class_742)entity) : null;
        if (ps != null && player != null) {
            PlayerRenderer.extract(player, ps, partialTick);
            ps.cameraFade = 1.0f;
        }
        if (ps != null && player != null && UiRender.active()) {
            PaperDoll.tick(this.mob, player, (class_10042)ps, class_310.method_1551().method_61966().method_60637(true));
        } else {
            super.addRenderData(animatable, entity, state, partialTick);
        }
        if (ps != null && player != null) {
            PlayerRenderer.hideModelParts(player, ps);
            this.addCape(player, ps);
            if (!UiRender.active()) {
                ps.cameraFade = PlayerRenderer.cameraFade(player, partialTick);
            }
        }
    }

    static float cameraFade(class_742 player, float partialTick) {
        class_310 mc = class_310.method_1551();
        if (cameraFadeEnabled && player == mc.method_1560() && !player.method_7325()) {
            double dz;
            double dy;
            class_4184 camera = Client.camera(mc);
            if (!camera.method_19333()) {
                return 1.0f;
            }
            class_243 at = player.method_30950(partialTick);
            class_238 box = player.method_5829().method_997(at.method_1020(player.method_73189()));
            class_243 c = camera.method_71156();
            double dx = Math.max(Math.max(box.field_1323 - c.field_1352, 0.0), c.field_1352 - box.field_1320);
            double d = Math.sqrt(dx * dx + (dy = Math.max(Math.max(box.field_1322 - c.field_1351, 0.0), c.field_1351 - box.field_1325)) * dy + (dz = Math.max(Math.max(box.field_1321 - c.field_1350, 0.0), c.field_1350 - box.field_1324)) * dz);
            return d >= 0.8 ? 1.0f : (float)Math.clamp((double)0.15f + (double)0.85f * d / 0.8, (double)0.15f, 1.0);
        }
        return 1.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void submit(class_10042 state, class_4587 poseStack, class_11659 renderTasks, class_12075 camera) {
        float fade;
        if (state instanceof PlayerRenderState) {
            fade = ((PlayerRenderState)state).cameraFade;
        } else {
            fade = 1.0f;
        }
        if (fade >= 1.0f) {
            super.method_3936((class_10042)((class_10017)state), poseStack, renderTasks, camera);
        } else {
            float previous = LayerSubmitter.fade(fade);
            try {
                super.method_3936((class_10042)((class_10017)state), poseStack, renderTasks, camera);
            }
            finally {
                LayerSubmitter.fade(previous);
            }
        }
    }

    static void hideModelParts(class_742 p, PlayerRenderState s) {
        FrameResult frame = (FrameResult)s.getGeckolibData(FrameResult.TICKET);
        if (frame != null) {
            ArrayList<RenderLayer.VisibilityRule> hidden = null;
            for (int i = 0; i < SKIN_PARTS.length; ++i) {
                if (p.method_74091(SKIN_PARTS[i])) continue;
                if (hidden == null) {
                    hidden = new ArrayList<RenderLayer.VisibilityRule>();
                }
                hidden.add(new RenderLayer.VisibilityRule(new BonePattern(SKIN_BONES[i]), false));
            }
            if (hidden != null) {
                ArrayList<RenderLayer> layers = new ArrayList<RenderLayer>(frame.layers().size());
                for (RenderLayer l : frame.layers()) {
                    if (!l.model().equals((Object)PlayerRendering.WIDE_GEOMETRY) && !l.model().equals((Object)PlayerRendering.SLIM_GEOMETRY)) {
                        layers.add(l);
                        continue;
                    }
                    ArrayList<RenderLayer.VisibilityRule> vis = new ArrayList<RenderLayer.VisibilityRule>(l.visibility());
                    vis.addAll(hidden);
                    layers.add(new RenderLayer(l.model(), l.texture(), l.materials(), List.copyOf(vis), l.tint(), l.hurtOverlay(), l.ignoreLighting(), l.uvOffsetU(), l.uvOffsetV(), l.changeColor(), l.overlay(), l.uvScaleU(), l.uvScaleV()));
                }
                s.addGeckolibData(FrameResult.TICKET, new FrameResult(frame.pose(), List.copyOf(layers), frame.scaleX(), frame.scaleY(), frame.scaleZ()));
            }
        }
    }

    private static void extract(class_742 p, PlayerRenderState s, float pt) {
        class_2960 testCape;
        s.skin = p.method_52814();
        class_2960 class_29602 = testCape = TEST_CAPES.isEmpty() ? null : TEST_CAPES.get(p.method_7334().name());
        if (testCape != null) {
            s.skin = new class_8685(s.skin.comp_1626(), (class_12079.class_12081)new class_12079.class_10726(testCape, testCape), null, s.skin.comp_1629(), true);
        }
        s.showCape = p.method_74091(class_1664.field_7559);
        s.isSpectator = p.method_7325();
        s.parrotOnLeftShoulder = p.method_74191(true);
        s.parrotOnRightShoulder = p.method_74191(false);
        s.field_55303 = p.method_6068();
        s.field_53410 = p.method_18276();
        s.field_53411 = p.method_6128();
        s.fallFlyingTimeInTicks = (float)p.method_6003() + pt;
        s.field_53412 = p.method_20232();
        s.field_53413 = p.method_5765();
        s.field_53405 = PlayerQueries.glidingSpeed((class_1309)p);
        s.field_53403 = p.method_6024(pt);
        s.field_53409 = p.method_6058();
        s.field_53406 = class_1764.method_7775((class_1799)p.method_6030(), (class_1309)p);
        s.field_53407 = p.method_75120(pt);
        s.field_53414 = p.method_6115();
        s.field_53415 = p.field_52447.method_61404(pt);
        s.field_53416 = p.field_52447.method_61405(pt);
        s.field_53417 = p.field_52447.method_61406(pt);
        s.field_55309 = p.method_6118(class_1304.field_6169).method_7972();
        s.field_53418 = p.method_6118(class_1304.field_6174).method_7972();
        s.field_53419 = p.method_6118(class_1304.field_6172).method_7972();
        s.field_53420 = p.method_6118(class_1304.field_6166).method_7972();
    }

    /*
     * Exception decompiling
     */
    private void addCape(class_742 player, PlayerRenderState s) {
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

    boolean hasLayer(class_1799 stack, class_10186.class_10190 type) {
        class_10192 e = (class_10192)stack.method_58694(class_9334.field_54196);
        return e != null && e.comp_3176().isPresent() && !this.equipmentAssets.method_64087((class_5321)e.comp_3176().get()).method_63996(type).isEmpty();
    }

    @Override
    protected void applyRotations(RenderPassInfo<class_10042> info, class_4587 poseStack, float nativeScale) {
        class_10042 state = (class_10042)info.renderState();
        if (state.getGeckolibData((DataTicket)DataTickets.ENTITY_POSE) == class_4050.field_18078 && state.field_53449 <= 0.0f) {
            Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40716.rotationDegrees(180.0f - ((Float)state.getOrDefaultGeckolibData((DataTicket)DataTickets.ENTITY_BODY_YAW, (Object)Float.valueOf(0.0f))).floatValue()));
        } else {
            super.applyRotations(info, poseStack, nativeScale);
            if (state instanceof PlayerRenderState) {
                PlayerRenderState ps = (PlayerRenderState)state;
                if (ps.field_53411 && !ps.field_53459 && state.field_53449 <= 0.0f) {
                    Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40714.rotationDegrees(ps.method_64259() * (-90.0f - ps.field_53448)));
                }
            }
        }
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<class_10042> info) {
        this.applyRotations(info, info.poseStack(), ((class_10042)info.renderState()).field_53453);
        info.poseStack().method_46416(0.0f, 0.01f, 0.0f);
    }

    public void applyRenderLayers(RenderPassInfo<class_10042> info, class_11659 renderTasks) {
        block3: {
            block2: {
                GeoRenderState geoRenderState = info.renderState();
                if (!(geoRenderState instanceof PlayerRenderState)) break block2;
                PlayerRenderState s = (PlayerRenderState)geoRenderState;
                if (s.isSpectator) break block3;
            }
            super.applyRenderLayers(info, renderTasks);
        }
    }

    static GeoBone bone(GeoModel<?> geoModel, FrameResult frame, String name) {
        for (RenderLayer layer : frame.layers()) {
            Optional bone;
            BakedGeoModel model = geoModel.getBakedModel(layer.model());
            if (Geo.missing(model) || !(bone = model.getBone(name)).isPresent()) continue;
            return (GeoBone)bone.get();
        }
        return null;
    }
}

