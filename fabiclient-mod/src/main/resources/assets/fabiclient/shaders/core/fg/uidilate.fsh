#version 330

uniform sampler2D UiMaskSampler;

layout(location = 0) out vec4 fragColor;

const float MARGIN_RADIUS = 3.0;

const float GLOW_RADIUS_SHARE = 0.018;
const int GLOW_RINGS = 6;
const vec2 GLOW_DIRS[8] = vec2[8](
    vec2(1.0, 0.0), vec2(0.7071, 0.7071), vec2(0.0, 1.0), vec2(-0.7071, 0.7071),
    vec2(-1.0, 0.0), vec2(-0.7071, -0.7071), vec2(0.0, -1.0), vec2(0.7071, -0.7071)
);

void main() {
    ivec2 maxCoord = textureSize(UiMaskSampler, 0) - ivec2(1);

    ivec2 base = ivec2(gl_FragCoord.xy) * 2 + ivec2(1);

    float nearby = 0.0;
    float nearbyHud = 0.0;
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            ivec2 offset = ivec2(x, y) * 2;
            ivec2 p = clamp(base + offset, ivec2(0), maxCoord);
            vec2 m = texelFetch(UiMaskSampler, p, 0).rg;
            float falloff = max(1.0 - length(vec2(offset)) * (1.0 / MARGIN_RADIUS), 0.0);
            nearby = max(nearby, (m.r > 0.5 ? 1.0 : 0.0) * falloff);
            nearbyHud = max(nearbyHud, (m.g > 0.5 ? 1.0 : 0.0) * falloff);
        }
    }

    float glowRadius = GLOW_RADIUS_SHARE * float(maxCoord.y + 1);
    float glow = texelFetch(UiMaskSampler, base, 0).b;
    for (int k = 0; k <= GLOW_RINGS; k++) {
        float r = k == 0 ? 2.0 : glowRadius * float(k) / float(GLOW_RINGS);
        float falloff = clamp(2.0 * (1.0 - r / glowRadius), 0.0, 1.0);
        for (int d = 0; d < 8; d++) {
            ivec2 p = clamp(base + ivec2(round(GLOW_DIRS[d] * r)), ivec2(0), maxCoord);
            glow = max(glow, texelFetch(UiMaskSampler, p, 0).b * falloff);
        }
    }

    fragColor = vec4(nearby, nearbyHud, glow, 1.0);
}
