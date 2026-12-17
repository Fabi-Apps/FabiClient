#version 330

uniform sampler2D InSampler;
uniform sampler2D GlowSampler;
uniform sampler2D MaskSampler;
uniform sampler2D TintSampler;

in vec2 texCoord;

out vec4 fragColor;

const float TAU = 6.28318530718;

vec3 tint(vec2 uv) {
    vec3 first = texelFetch(TintSampler, ivec2(0, 0), 0).rgb;
    vec3 second = texelFetch(TintSampler, ivec2(1, 0), 0).rgb;
    float phase = texelFetch(TintSampler, ivec2(3, 0), 0).r;
    vec2 p = uv * 2.0 - 1.0;
    float angle = sin(phase * TAU) * 0.45;
    p = mat2(cos(angle), -sin(angle), sin(angle), cos(angle)) * p;
    p += vec2(sin(phase * TAU) * 0.18, cos(phase * TAU * 0.82) * 0.16);
    float t = clamp((p.x + p.y) * 0.25 + 0.5, 0.0, 1.0);
    return mix(first, second, t);
}

void main() {
    vec4 scene = texture(InSampler, texCoord);
    float body = step(0.001, texture(MaskSampler, texCoord).a);
    float glow = texture(GlowSampler, texCoord).a;
    float intensity = texelFetch(TintSampler, ivec2(2, 0), 0).b * 2.0;
    float alpha = clamp(glow * 1.6, 0.0, 1.0) * intensity * (1.0 - body);
    vec3 color = tint(texCoord);
    vec3 lit = mix(scene.rgb, color, clamp(alpha * 0.8, 0.0, 1.0)) + color * alpha * 0.3;
    fragColor = vec4(clamp(lit, 0.0, 1.0), scene.a);
}
