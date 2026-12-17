/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.Pipeline;
import net.millida.mod.fg.PipelineCompat;
import net.millida.mod.fg.TexFmt;

public final class FgPipelines {
    public static final Pipeline FXAA = PipelineCompat.fullScreen("fxaa", TexFmt.RGBA8, new String[]{"InSampler"}, "FxaaInfo");
    public static final Pipeline MEASU = PipelineCompat.fullScreen("measu", TexFmt.RGBA8, new String[]{"InSampler", "DepthSampler"}, "UpscaleInfo");
    public static final Pipeline ACCUMULATE = PipelineCompat.fullScreen("accumulate", TexFmt.RGBA8, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_10 = PipelineCompat.fullScreen("accumulate", TexFmt.RGB10A2, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_VOXY = PipelineCompat.fullScreenWithDefine("accumulate", "VOXY_DEPTH", TexFmt.RGBA8, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler", "VoxyDepthSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_VOXY_10 = PipelineCompat.fullScreenWithDefine("accumulate", "VOXY_DEPTH", TexFmt.RGB10A2, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler", "VoxyDepthSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_DEBUG = PipelineCompat.fullScreenWithDefine("accumulate", "DEBUG_HISTORY", TexFmt.RGBA8, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_SNAP = PipelineCompat.fullScreenWithDefine("accumulate", "TEXEL_SNAP", TexFmt.RGBA8, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler", "TexInfoSampler"}, "AccumInfo");
    public static final Pipeline ACCUMULATE_SNAP_10 = PipelineCompat.fullScreenWithDefine("accumulate", "TEXEL_SNAP", TexFmt.RGB10A2, new String[]{"HistorySampler", "DepthSampler", "LowResSampler", "GeomPrevSampler", "GeomCurrSampler", "EntityVelSampler", "TexInfoSampler"}, "AccumInfo");
    public static final Pipeline GEOM = PipelineCompat.fullScreen("geom", TexFmt.RGBA8, new String[]{"DepthSampler", "ColorSampler"}, "GeomInfo");
    public static final Pipeline TEXUP = PipelineCompat.fullScreen("texup", TexFmt.RGBA8, new String[]{"RawSampler", "InSampler", "DepthSampler", "TexInfoSampler"}, "TexUpInfo");
    public static final Pipeline CLASSIC = PipelineCompat.fullScreen("classic", TexFmt.RGBA8, new String[]{"InSampler"}, "ClassicInfo");
    public static final Pipeline CLASSIC_EDGES = PipelineCompat.fullScreenWithDefine("classic", "DEPTH_EDGES", TexFmt.RGBA8, new String[]{"InSampler", "DepthSampler"}, "ClassicInfo");
    public static final Pipeline CLASSIC_SNAP = PipelineCompat.fullScreenWithDefine("classic", "TEXEL_SNAP", TexFmt.RGBA8, new String[]{"InSampler", "DepthSampler", "TexInfoSampler"}, "ClassicInfo");
    public static final Pipeline TEXINFO = PipelineCompat.fullScreen("texinfo", TexFmt.RED8, new String[]{"DepthSampler"}, "TexelInfo");
    public static final Pipeline ENTITY_VEL = PipelineCompat.ownVertexShader("entityvel", TexFmt.RGBA8, new String[0], "EntityInfo");
    public static final Pipeline DENOISE = PipelineCompat.fullScreen("denoise", TexFmt.RGBA8, new String[]{"ColorSampler", "DepthSampler"}, "DenoiseInfo");
    public static final Pipeline DENOISE_VOXY = PipelineCompat.fullScreenWithDefine("denoise", "VOXY_DEPTH", TexFmt.RGBA8, new String[]{"ColorSampler", "DepthSampler", "VoxyDepthSampler"}, "DenoiseInfo");
    public static final Pipeline HAND_MASK = PipelineCompat.fullScreen("handmask", TexFmt.RED8, new String[]{"DepthSampler", "LowDepthSampler"}, "HandMaskInfo");
    public static final Pipeline UI_MASK = PipelineCompat.fullScreen("uimask", TexFmt.RGBA8, new String[]{"FullSampler", "WorldCurrSampler", "HandMaskSampler", "HandFrameSampler", "VignetteSampler"}, "UiMaskInfo");
    public static final Pipeline UI_DILATE = PipelineCompat.fullScreen("uidilate", TexFmt.RGBA8, new String[]{"UiMaskSampler"}, null);
    public static final Pipeline FRAMEGEN_REJECT = PipelineCompat.fullScreen("framegenreject", TexFmt.RGBA8, new String[]{"WorldPrevSampler", "WorldCurrSampler", "DepthSampler", "HandCurrSampler", "HandPrevSampler", "EntityVelSampler", "PrevDepthSampler"}, "FrameGenInfo");
    public static final Pipeline FRAMEGEN_REJECT_VOXY = PipelineCompat.fullScreenWithDefine("framegenreject", "VOXY_DEPTH", TexFmt.RGBA8, new String[]{"WorldPrevSampler", "WorldCurrSampler", "DepthSampler", "HandCurrSampler", "HandPrevSampler", "EntityVelSampler", "PrevDepthSampler", "VoxyDepthSampler", "VoxyPrevDepthSampler"}, "FrameGenInfo");
    public static final Pipeline FRAMEGEN_VOXY = PipelineCompat.fullScreenWithDefine("framegen", "VOXY_DEPTH", TexFmt.RGBA8, new String[]{"WorldPrevSampler", "WorldCurrSampler", "FullSampler", "DepthSampler", "UiMaskSampler", "UiNearbySampler", "HandCurrSampler", "HandPrevSampler", "RejectSampler", "EntityVelSampler", "PrevDepthSampler", "VignetteSampler", "VoxyDepthSampler", "VoxyPrevDepthSampler"}, "FrameGenInfo");
    public static final Pipeline FRAMEGEN = PipelineCompat.fullScreen("framegen", TexFmt.RGBA8, new String[]{"WorldPrevSampler", "WorldCurrSampler", "FullSampler", "DepthSampler", "UiMaskSampler", "UiNearbySampler", "HandCurrSampler", "HandPrevSampler", "RejectSampler", "EntityVelSampler", "PrevDepthSampler", "VignetteSampler"}, "FrameGenInfo");
    public static final Pipeline SIMPLE_MASK = PipelineCompat.fullScreen("simplemask", TexFmt.RED8, new String[]{"FullSampler", "LevelSampler", "WorldDepthSampler", "HandSampler", "VignetteSampler"}, "SimpleMaskInfo");
    public static final Pipeline FRAME_BLEND = PipelineCompat.fullScreen("frameblend", TexFmt.RGBA8, new String[]{"PrevSampler", "CurrSampler", "PrevMaskSampler", "CurrMaskSampler", "VignetteSampler"}, "BlendInfo");
    public static final Pipeline MCAS = PipelineCompat.fullScreen("mcas", TexFmt.RGBA8, new String[]{"InSampler", "CompareSampler"}, "McasInfo");

    private FgPipelines() {
    }
}

