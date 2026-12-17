/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_12247
 *  net.minecraft.class_12247$class_12248
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.compat;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.millida.mod.actions.ActionsCommon;
import net.minecraft.class_10789;
import net.minecraft.class_12247;
import net.minecraft.class_290;
import net.minecraft.class_2960;

public final class Pipelines {
    public static final int PARTICLE_ALPHA = 0;
    public static final int PARTICLE_BLEND = 1;
    public static final int PARTICLE_ADD = 2;
    private static final class_2960 LEGACY_PARTICLE_SHADER = class_2960.method_60655((String)"millida", (String)"core/actions_particle");
    private static final boolean ADDITIVE_DEPTH_BIAS = !"false".equalsIgnoreCase(System.getProperty("ans.additiveDepthBias", "true"));
    private static final RenderPipeline.Snippet MATRICES_FOG = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withUniform("Fog", class_10789.field_60031).buildSnippet();
    private static final RenderPipeline ADDITIVE_ALPHA = Pipelines.additive("bedrock_additive_alpha", BlendFunction.LIGHTNING);
    private static final RenderPipeline ADDITIVE_ONE = Pipelines.additive("bedrock_additive_one", BlendFunction.ADDITIVE);
    private static final RenderPipeline.Snippet PARTICLE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{MATRICES_FOG}).withVertexShader("core/particle").withFragmentShader(LEGACY_PARTICLE_SHADER).withSampler("Sampler0").withSampler("Sampler2").withVertexFormat(class_290.field_1584, VertexFormat.class_5596.field_27382).withCull(false).buildSnippet();
    private static final RenderPipeline ALPHA = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{PARTICLE}).withLocation(ActionsCommon.id("pipeline/bedrock_particle_alpha")).withShaderDefine("ALPHA_CUTOFF", 0.5f).build();
    private static final RenderPipeline BLEND = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{PARTICLE}).withLocation(ActionsCommon.id("pipeline/bedrock_particle_blend")).withShaderDefine("ALPHA_CUTOFF", 0.0019607844f).withBlend(BlendFunction.TRANSLUCENT).withDepthWrite(false).build();
    private static final RenderPipeline ADD = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{PARTICLE}).withLocation(ActionsCommon.id("pipeline/bedrock_particle_add")).withShaderDefine("ALPHA_CUTOFF", 0.0019607844f).withBlend(BlendFunction.LIGHTNING).withDepthWrite(false).build();

    private Pipelines() {
    }

    public static class_12247.class_12248 additive(boolean one) {
        return class_12247.method_75927((RenderPipeline)(one ? ADDITIVE_ONE : ADDITIVE_ALPHA));
    }

    public static boolean sortsOnUpload() {
        return true;
    }

    public static class_12247.class_12248 particle(int kind) {
        return class_12247.method_75927((RenderPipeline)(kind == 1 ? BLEND : (kind == 2 ? ADD : ALPHA)));
    }

    private static RenderPipeline additive(String name, BlendFunction blend) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{MATRICES_FOG}).withLocation(ActionsCommon.id("pipeline/" + name)).withVertexShader("core/entity").withFragmentShader("core/entity").withShaderDefine("EMISSIVE").withShaderDefine("NO_OVERLAY").withShaderDefine("NO_CARDINAL_LIGHTING").withShaderDefine("APPLY_TEXTURE_MATRIX").withSampler("Sampler0").withBlend(blend).withCull(false).withVertexFormat(class_290.field_1580, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withDepthBias(ADDITIVE_DEPTH_BIAS ? -1.0f : 0.0f, ADDITIVE_DEPTH_BIAS ? -1.0f : 0.0f).build();
    }
}

