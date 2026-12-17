#version 330

uniform sampler2D InSampler;
uniform sampler2D PreviousSampler;

layout(std140) uniform MotionBlurConfig {
    float Keep;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 current = texture(InSampler, texCoord);
    vec4 previous = texture(PreviousSampler, texCoord);
    fragColor = vec4(mix(current.rgb, previous.rgb, Keep), 1.0);
}
