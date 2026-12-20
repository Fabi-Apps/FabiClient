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
    int radius = int(ceil(texelFetch(TintSampler, ivec2(2, 0), 0).r * 255.0 * scale));
    vec2 stepUv = Direction / InSize;
    float cover = 0.0;
    for (int i = -radius; i <= radius; i++) {
        float a = texture(InSampler, texCoord + stepUv * float(i)).a;
        cover = max(cover, Seed > 0.5 ? step(0.001, a) : a);
    }
    fragColor = vec4(cover);
}
