#version 330

uniform sampler2D FullSampler;
uniform sampler2D LevelSampler;
uniform sampler2D WorldDepthSampler;
uniform sampler2D HandSampler;

uniform sampler2D VignetteSampler;

layout(std140) uniform SimpleMaskInfo {
    vec4 Params;

    vec4 VigColor;
    vec4 VigMap;
} maskInfo;

layout(location = 0) out vec4 fragColor;

vec3 vignetteAt(vec2 p) {
    if (maskInfo.VigColor.w < 0.5) {
        return vec3(1.0);
    }
    vec2 t = vec2(p.x * maskInfo.VigMap.x, (maskInfo.VigMap.z - p.y) * maskInfo.VigMap.y);
    return 1.0 - texture(VignetteSampler, t).rgb * maskInfo.VigColor.rgb;
}

void main() {
    ivec2 px = ivec2(gl_FragCoord.xy);
    bool pinned;
    if (maskInfo.Params.w > 0.5) {
        pinned = false;
        if (maskInfo.Params.y > 0.0) {
            vec2 uv = gl_FragCoord.xy / vec2(textureSize(FullSampler, 0));
            float depth = texture(WorldDepthSampler, uv).r;
            if (maskInfo.Params.z > 0.5) {
                depth = 1.0 - depth;
            }

            pinned = depth < maskInfo.Params.y;
        }
    } else {

        vec3 vig = vignetteAt(gl_FragCoord.xy);
        vec3 delta = abs(texelFetch(FullSampler, px, 0).rgb - texelFetch(LevelSampler, px, 0).rgb * vig);
        float eps = maskInfo.Params.x + (vig.r + vig.g + vig.b < 2.999 ? 1.0 / 255.0 : 0.0);
        pinned = max(max(delta.r, delta.g), delta.b) > eps
            || texelFetch(HandSampler, px, 0).r > 0.5;
    }

    fragColor = vec4(pinned ? 1.0 : 0.0, 0.0, 0.0, 1.0);
}
