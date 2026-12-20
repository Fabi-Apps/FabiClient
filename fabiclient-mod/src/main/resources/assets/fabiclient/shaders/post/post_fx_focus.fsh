#version 330

uniform sampler2D DepthSampler;
uniform sampler2D PrevSampler;
uniform sampler2D DataSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

const float SKY = 0.99999;
const float FAR = 512.0;
const float WIDE = 65535.0;

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

float distanceAt(vec2 uv, float near) {
    float depth = texture(DepthSampler, uv).r;
    if (depth >= SKY) {
        return FAR;
    }
    return min(near / max(1.0 - depth, 0.000001), FAR);
}

void main() {
    float near = value(26);
    float aspect = max(value(24), 0.1);
    float follow = clamp(value(28), 0.0, 1.0);
    vec2 o = vec2(0.015 / aspect, 0.015);
    float centre = distanceAt(vec2(0.5), near);
    float spread = distanceAt(vec2(0.5) + vec2(o.x, 0.0), near) + distanceAt(vec2(0.5) - vec2(o.x, 0.0), near)
            + distanceAt(vec2(0.5) + vec2(0.0, o.y), near) + distanceAt(vec2(0.5) - vec2(0.0, o.y), near);
    float target = (centre * 4.0 + spread) / 8.0;
    vec4 prev = texelFetch(PrevSampler, ivec2(0, 0), 0);
    float focus = target;
    if (prev.a > 0.5) {
        float stored = (floor(prev.r * 255.0 + 0.5) * 256.0 + floor(prev.g * 255.0 + 0.5)) / WIDE * FAR;
        focus = exp(mix(log(max(stored, 0.05)), log(max(target, 0.05)), follow));
    }
    float encoded = floor(clamp(focus / FAR, 0.0, 1.0) * WIDE + 0.5);
    float high = floor(encoded / 256.0);
    fragColor = vec4(high / 255.0, (encoded - high * 256.0) / 255.0, 0.0, 1.0);
}
