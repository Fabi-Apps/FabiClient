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
    vec2 dir = Texel.zw;
    vec3 sum = texture(InSampler, texCoord).rgb * 0.227027;
    sum += texture(InSampler, texCoord + dir * 1.384615).rgb * 0.316216;
    sum += texture(InSampler, texCoord - dir * 1.384615).rgb * 0.316216;
    sum += texture(InSampler, texCoord + dir * 3.230769).rgb * 0.070270;
    sum += texture(InSampler, texCoord - dir * 3.230769).rgb * 0.070270;
    fragColor = vec4(sum, 1.0);
}
