#version 330

uniform sampler2D InSampler;

layout(std140) uniform PostInfo {
    vec4 Texel;
    vec4 Params;
    vec4 Tint;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec3 sum = texture(InSampler, texCoord + Texel.xy * vec2(-1.0, -1.0)).rgb;
    sum += texture(InSampler, texCoord + Texel.xy * vec2(1.0, -1.0)).rgb;
    sum += texture(InSampler, texCoord + Texel.xy * vec2(-1.0, 1.0)).rgb;
    sum += texture(InSampler, texCoord + Texel.xy * vec2(1.0, 1.0)).rgb;
    vec3 color = sum * 0.25;
    float peak = max(color.r, max(color.g, color.b));
    float keep = smoothstep(Params.x, Params.x + 0.3, peak);
    fragColor = vec4(color * keep, 1.0);
}
