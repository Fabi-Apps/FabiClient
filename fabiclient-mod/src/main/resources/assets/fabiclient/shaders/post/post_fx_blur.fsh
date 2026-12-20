#version 330

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform PostFxBlur {
    vec2 Direction;
};

in vec2 texCoord;

out vec4 fragColor;

vec2 outSize;
vec2 direction;

void main() {
    outSize = OutSize;
    direction = Direction;
    float scale = max(outSize.y / 1080.0, 0.5) * 2.0;
    vec2 stepUv = direction * scale / outSize;
    vec3 sum = texture(InSampler, texCoord).rgb * 0.1964825501511404;
    sum += texture(InSampler, texCoord + stepUv * 1.411764705882353).rgb * 0.2969069646728344;
    sum += texture(InSampler, texCoord - stepUv * 1.411764705882353).rgb * 0.2969069646728344;
    sum += texture(InSampler, texCoord + stepUv * 3.2941176470588234).rgb * 0.09447039785044732;
    sum += texture(InSampler, texCoord - stepUv * 3.2941176470588234).rgb * 0.09447039785044732;
    sum += texture(InSampler, texCoord + stepUv * 5.176470588235294).rgb * 0.010381362401148057;
    sum += texture(InSampler, texCoord - stepUv * 5.176470588235294).rgb * 0.010381362401148057;
    fragColor = vec4(sum, 1.0);
}
