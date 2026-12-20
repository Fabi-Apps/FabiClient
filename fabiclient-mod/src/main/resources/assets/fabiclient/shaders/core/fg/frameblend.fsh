#version 330

uniform sampler2D PrevSampler;
uniform sampler2D CurrSampler;
uniform sampler2D PrevMaskSampler;
uniform sampler2D CurrMaskSampler;

uniform sampler2D VignetteSampler;

layout(std140) uniform BlendInfo {
    mat4 CurrFromT;
    mat4 PrevFromT;
    vec4 Params;

    vec4 VigCurr;
    vec4 VigPrev;
    vec4 VigMap;
} blendInfo;

layout(location = 0) out vec4 fragColor;

vec3 vignetteAt(vec4 vig, vec2 uv) {
    if (vig.w < 0.5) {
        return vec3(1.0);
    }
    vec2 p = uv * vec2(textureSize(CurrSampler, 0));
    vec2 t = vec2(p.x * blendInfo.VigMap.x, (blendInfo.VigMap.z - p.y) * blendInfo.VigMap.y);
    return 1.0 - texture(VignetteSampler, t).rgb * vig.rgb;
}

vec3 unvignetted(sampler2D s, vec4 vig, vec2 uv) {
    return textureLod(s, uv, 0.0).rgb / max(vignetteAt(vig, uv), vec3(0.05));
}

bool turned(mat4 m, vec2 ndc, out vec2 uv) {
    vec4 c = m * vec4(ndc, 0.5, 1.0);
    if (c.w <= 1.0e-6) {
        uv = vec2(0.0);
        return false;
    }

    uv = c.xy / c.w * 0.5 + 0.5;
    return all(greaterThanEqual(uv, vec2(0.0))) && all(lessThanEqual(uv, vec2(1.0)));
}

void main() {
    ivec2 px = ivec2(gl_FragCoord.xy);
    vec3 here = texelFetch(CurrSampler, px, 0).rgb;
    if (texelFetch(CurrMaskSampler, px, 0).r > 0.5) {
        fragColor = vec4(here, 1.0);
        return;
    }

    vec2 ndc = gl_FragCoord.xy / vec2(textureSize(CurrSampler, 0)) * 2.0 - 1.0;
    vec2 uvC;
    vec2 uvP;
    bool okC = turned(blendInfo.CurrFromT, ndc, uvC) && textureLod(CurrMaskSampler, uvC, 0.0).r < 0.5;
    bool okP = blendInfo.Params.y > 0.5
        && turned(blendInfo.PrevFromT, ndc, uvP)
        && textureLod(PrevMaskSampler, uvP, 0.0).r < 0.5;

    vec3 color = here;
    vec3 vigHere = vignetteAt(blendInfo.VigCurr, gl_FragCoord.xy / vec2(textureSize(CurrSampler, 0)));
    if (okC && okP) {
        color = mix(unvignetted(PrevSampler, blendInfo.VigPrev, uvP), unvignetted(CurrSampler, blendInfo.VigCurr, uvC), blendInfo.Params.x) * vigHere;
    } else if (okC) {
        color = unvignetted(CurrSampler, blendInfo.VigCurr, uvC) * vigHere;
    } else if (okP) {
        color = unvignetted(PrevSampler, blendInfo.VigPrev, uvP) * vigHere;
    }

    fragColor = vec4(color, 1.0);
}
