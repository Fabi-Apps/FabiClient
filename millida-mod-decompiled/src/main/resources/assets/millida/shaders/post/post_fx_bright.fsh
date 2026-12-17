#version 330

uniform sampler2D InSampler;
uniform sampler2D DataSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

float threshold;

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

vec2 outSize;

void params() {
    threshold = value(15);
    outSize = OutSize;
}

const float KNEE = 0.2;

void main() {
    params();
    vec2 px = 1.0 / outSize;
    vec3 c = texture(InSampler, texCoord + vec2(-px.x, -px.y) * 0.5).rgb;
    c += texture(InSampler, texCoord + vec2(px.x, -px.y) * 0.5).rgb;
    c += texture(InSampler, texCoord + vec2(-px.x, px.y) * 0.5).rgb;
    c += texture(InSampler, texCoord + vec2(px.x, px.y) * 0.5).rgb;
    c *= 0.25;
    float level = dot(c, vec3(0.2126, 0.7152, 0.0722));
    float soft = clamp(level - threshold + KNEE, 0.0, 2.0 * KNEE);
    soft = soft * soft / (4.0 * KNEE + 0.0001);
    float keep = max(soft, level - threshold) / max(level, 0.0001);
    fragColor = vec4(c * keep, 1.0);
}
