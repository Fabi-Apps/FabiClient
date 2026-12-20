#version 330

uniform sampler2D InSampler;
uniform sampler2D DataSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform GlassConfig {
    vec2 Direction;
    float Seed;
};

in vec2 texCoord;

out vec4 fragColor;

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

// Liquid glass under the HUD plates, blurred once a frame for every plate together in a small 480x270 buffer:
// the first pass reads the full picture and shrinks it while it blurs along x, the second blurs along y and, with
// Seed set, turns the picture over so the HUD reads it top row first like any texture. The radius comes at 1080p and
// is turned into the buffer's pixels, so the glass looks the same at any window size.
void main() {
    vec2 at = Seed > 0.5 ? vec2(texCoord.x, 1.0 - texCoord.y) : texCoord;
    float sigma = max(value(1) * 0.5 * OutSize.y / 1080.0, 0.6);
    int radius = min(int(ceil(sigma * 2.5)), 16);
    vec2 stepUv = Direction / OutSize;
    vec3 sum = vec3(0.0);
    float total = 0.0;
    for (int i = -radius; i <= radius; i++) {
        float x = float(i);
        float weight = exp(-x * x / (2.0 * sigma * sigma));
        sum += texture(InSampler, at + stepUv * x).rgb * weight;
        total += weight;
    }
    fragColor = vec4(sum / total, 1.0);
}
