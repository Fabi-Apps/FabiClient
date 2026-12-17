/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  org.jetbrains.annotations.Nullable
 */
package net.millida.mod.fg;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Locale;
import net.millida.mod.fg.Pipeline;
import net.millida.mod.fg.TexFmt;
import net.minecraft.class_10789;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public final class PipelineCompat {
    private static final String NAMESPACE = "millida";
    private static final String SHADERS = "core/fg/";

    private PipelineCompat() {
    }

    public static Pipeline fullScreen(String name, TexFmt output, String[] samplers, @Nullable String uniform) {
        return PipelineCompat.build(name, null, output, samplers, uniform, null);
    }

    public static Pipeline fullScreenWithDefine(String name, String define, TexFmt output, String[] samplers, @Nullable String uniform) {
        return PipelineCompat.build(name, null, output, samplers, uniform, define);
    }

    public static Pipeline ownVertexShader(String name, TexFmt output, String[] samplers, @Nullable String uniform) {
        return PipelineCompat.build(name, name, output, samplers, uniform, null);
    }

    private static Pipeline build(String name, @Nullable String ownVertexShader, TexFmt output, String[] samplers, @Nullable String uniform, @Nullable String define) {
        if (output == TexFmt.DEPTH32) {
            throw new IllegalArgumentException("a depth texture cannot be a pass output: " + name);
        }
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)NAMESPACE, (String)("pipeline/fg/" + name + (String)(define == null ? "" : "_" + define.toLowerCase(Locale.ROOT))))).withVertexShader(ownVertexShader == null ? class_2960.method_60656((String)"core/screenquad") : class_2960.method_60655((String)NAMESPACE, (String)(SHADERS + ownVertexShader))).withFragmentShader(class_2960.method_60655((String)NAMESPACE, (String)(SHADERS + name)));
        if (define != null) {
            builder = builder.withShaderDefine(define);
        }
        for (String sampler : samplers) {
            builder = builder.withSampler(sampler);
        }
        if (uniform != null) {
            builder = builder.withUniform(uniform, class_10789.field_60031);
        }
        RenderPipeline built = builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withoutBlend().withColorWrite(true, true).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
        return new PipelineHandle(built);
    }

    static RenderPipeline unwrap(Pipeline pipeline) {
        return ((PipelineHandle)pipeline).real;
    }

    private record PipelineHandle(RenderPipeline real) implements Pipeline
    {
    }
}

