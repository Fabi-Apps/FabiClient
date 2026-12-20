#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D DataSampler;

in vec2 texCoord;

out vec4 fragColor;

const int SUN = 0;
const int STRENGTH = 2;
const int TINT = 3;
const int SAMPLES = 6;
const int REACH = 7;
const int ASPECT = 8;
const int DECAY = 9;
const int HALO = 10;
const int HALO_SIZE = 11;
const int SOURCE = 12;
const int MAX_SAMPLES = 32;
const float SKY_DEPTH = 0.99999;
const float HALO_TAP = 0.004;
const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

float sky(vec2 uv) {
    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
        return 0.0;
    }
    return step(SKY_DEPTH, texture(DepthSampler, uv).r);
}

float light(vec2 uv, vec2 sun, float aspect, float source) {
    float open = sky(uv);
    if (open <= 0.0) {
        return 0.0;
    }
    vec2 offset = (uv - sun) * vec2(aspect, 1.0);
    float glow = 1.0 - smoothstep(0.0, source, length(offset));
    return open * glow * (0.35 + dot(texture(InSampler, uv).rgb, LUMA));
}

float hash(vec2 cell) {
    return fract(sin(dot(cell, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec3 base = texture(InSampler, texCoord).rgb;
    float strength = value(STRENGTH);
    if (strength <= 0.0) {
        fragColor = vec4(base, 1.0);
        return;
    }
    vec2 sun = vec2(value(SUN), value(SUN + 1));
    vec3 tint = vec3(value(TINT), value(TINT + 1), value(TINT + 2));
    int samples = int(value(SAMPLES));
    float aspect = value(ASPECT);
    float decay = value(DECAY);
    float source = value(SOURCE);
    vec2 stride = (sun - texCoord) * value(REACH) / float(max(samples, 1));
    vec2 uv = texCoord + stride * hash(gl_FragCoord.xy);
    float weight = 1.0;
    float sum = 0.0;
    float total = 0.0;
    for (int i = 0; i < MAX_SAMPLES; i++) {
        if (i >= samples) {
            break;
        }
        sum += light(uv, sun, aspect, source) * weight;
        total += weight;
        weight *= decay;
        uv += stride;
    }
    float rays = sum / max(total, 0.0001);
    float halo = 0.0;
    float haloStrength = value(HALO);
    if (haloStrength > 0.0) {
        float seen = (sky(sun) + sky(sun + vec2(HALO_TAP, 0.0)) + sky(sun - vec2(HALO_TAP, 0.0))
                + sky(sun + vec2(0.0, HALO_TAP)) + sky(sun - vec2(0.0, HALO_TAP))) * 0.2;
        vec2 offset = (texCoord - sun) * vec2(aspect, 1.0);
        float size = value(HALO_SIZE);
        halo = seen * haloStrength * exp(-dot(offset, offset) / (size * size));
    }
    fragColor = vec4(min(base + tint * (rays * strength + halo), vec3(1.0)), 1.0);
}
