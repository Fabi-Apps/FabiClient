#version 330

uniform sampler2D InSampler;

layout(std140) uniform ColorGradeConfig {
    float Saturation;
    float Contrast;
};

in vec2 texCoord;

out vec4 fragColor;

const vec3 Gray = vec3(0.3, 0.59, 0.11);

void main() {
    vec3 color = texture(InSampler, texCoord).rgb;
    color = (color - 0.5) * Contrast + 0.5;
    color = mix(vec3(dot(color, Gray)), color, Saturation);
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
