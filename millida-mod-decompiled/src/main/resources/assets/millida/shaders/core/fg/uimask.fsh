#version 330

uniform sampler2D FullSampler;
uniform sampler2D WorldCurrSampler;
uniform sampler2D HandMaskSampler;

uniform sampler2D HandFrameSampler;

uniform sampler2D VignetteSampler;

layout(std140) uniform UiMaskInfo {
    vec4 Params;

    vec4 VigColor;
    vec4 VigMap;
} uiInfo;

layout(location = 0) out vec4 fragColor;

vec3 vignetteAt(vec2 p) {
    if (uiInfo.VigColor.w < 0.5) {
        return vec3(1.0);
    }

    vec2 t = vec2(p.x * uiInfo.VigMap.x, (uiInfo.VigMap.z - p.y) * uiInfo.VigMap.y);
    return 1.0 - texture(VignetteSampler, t).rgb * uiInfo.VigColor.rgb;
}

const float GLOW_LUMA_LO = 0.70;
const float GLOW_LUMA_HI = 0.90;

bool differs(sampler2D s, ivec2 p, vec3 vig) {
    vec3 delta = abs(texelFetch(FullSampler, p, 0).rgb - texelFetch(s, p, 0).rgb * vig);
    float eps = uiInfo.Params.x + (vig.r + vig.g + vig.b < 2.999 ? 1.0 / 255.0 : 0.0);
    return max(max(delta.r, delta.g), delta.b) > eps;
}

void main() {

    ivec2 px = ivec2(gl_FragCoord.xy);
    vec3 vig = vignetteAt(gl_FragCoord.xy);

    float flag = texelFetch(HandMaskSampler, px, 0).r > 0.5 || differs(WorldCurrSampler, px, vig) ? 1.0 : 0.0;

    float hudOnly = differs(HandFrameSampler, px, vig) ? 1.0 : 0.0;

    float glowSource = 0.0;
    if (texelFetch(HandMaskSampler, px, 0).r > 0.5) {
        float luma = dot(texelFetch(FullSampler, px, 0).rgb, vec3(0.2126, 0.7152, 0.0722));
        glowSource = smoothstep(GLOW_LUMA_LO, GLOW_LUMA_HI, luma);
    }

    fragColor = vec4(flag, hudOnly, glowSource, 1.0);
}
