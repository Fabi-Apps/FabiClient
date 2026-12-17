#version 330

uniform sampler2D InSampler;
uniform sampler2D TintSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform GlowConfig {
    vec2 Direction;
    float Seed;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    float scale = max(OutSize.y / 1080.0, 0.5);
    float sigma = max(texelFetch(TintSampler, ivec2(2, 0), 0).g * 255.0 * 1.6 * scale, 0.5);
    int radius = min(int(ceil(sigma * 2.5)), 64);
    vec2 stepUv = Direction / InSize;
    float sum = 0.0;
    float total = 0.0;
    for (int i = -radius; i <= radius; i++) {
        float x = float(i);
        float weight = exp(-x * x / (2.0 * sigma * sigma));
        sum += texture(InSampler, texCoord + stepUv * x).a * weight;
        total += weight;
    }
    fragColor = vec4(sum / total);
}
