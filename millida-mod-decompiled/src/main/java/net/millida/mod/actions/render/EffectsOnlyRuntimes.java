/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.render;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityBundles;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.AnimatedMobs;
import net.minecraft.class_10042;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class EffectsOnlyRuntimes {
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("ans.effectsOnly"));
    private static final long STALE_NANOS = 30000000000L;
    private static final long SWEEP_NANOS = 1000000000L;
    private static final Map<Integer, Run> RUNS = new HashMap<Integer, Run>();
    private static final Set<String> FAILED = new HashSet<String>();
    private static final class_10042 STATE = new class_10042();
    private static WeakReference<class_1937> level;
    private static long lastSweep;

    private EffectsOnlyRuntimes() {
    }

    public static void extracted(class_1297 entity, float partialTick) {
        AnimatedMob<?> mob;
        if (ENABLED && (mob = AnimatedMobs.get(entity.method_5864())) != null && mob.effectsOnly() && !FAILED.contains(mob.id())) {
            EntityBundle bundle;
            long now;
            class_1937 lvl = entity.method_73183();
            if (level == null || level.get() != lvl) {
                RUNS.clear();
                level = new WeakReference<class_1937>(lvl);
            }
            if ((now = System.nanoTime()) - lastSweep > 1000000000L) {
                EffectsOnlyRuntimes.sweep(now);
            }
            if ((bundle = EntityBundles.get(mob.id(), mob.bundleFor(entity))) != null) {
                Run run = RUNS.get(entity.method_5628());
                if (run == null || run.entity.get() != entity || run.runtime.bundle() != bundle) {
                    run = new Run(entity, new EntityRuntime(mob.id(), bundle));
                    RUNS.put(entity.method_5628(), run);
                }
                run.usedAt = now;
                try {
                    FrameResult frame = run.runtime.tick(entity, partialTick, (GeoRenderState)STATE);
                    for (String bone : mob.hiddenBones()) {
                        EffectsOnlyRuntimes.hide(frame.pose(), bone);
                    }
                }
                catch (RuntimeException var11) {
                    FAILED.add(mob.id());
                    RUNS.values().removeIf(r -> r.runtime.mobId().equals(mob.id()));
                    ActionsCommon.LOGGER.error("[ans] effects-only runtime of {} failed for {}; disabled for this type", new Object[]{mob, entity, var11});
                }
            }
        }
    }

    /*
     * Exception decompiling
     */
    private static void hide(MobPose pose, String bone) {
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

    private static void sweep(long now) {
        lastSweep = now;
        Iterator<Run> it = RUNS.values().iterator();
        while (it.hasNext()) {
            Run r = it.next();
            class_1297 e = (class_1297)r.entity.get();
            if (e != null && !e.method_31481() && now - r.usedAt <= 30000000000L) continue;
            it.remove();
        }
    }

    private static final class Run {
        final WeakReference<class_1297> entity;
        final EntityRuntime runtime;
        long usedAt;

        Run(class_1297 entity, EntityRuntime runtime) {
            this.entity = new WeakReference<class_1297>(entity);
            this.runtime = runtime;
        }
    }
}

