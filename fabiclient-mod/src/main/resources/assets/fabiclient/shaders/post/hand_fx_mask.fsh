#version 330

uniform sampler2D InSampler;
uniform sampler2D BeforeSampler;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec3 delta = abs(texture(InSampler, texCoord).rgb - texture(BeforeSampler, texCoord).rgb);
    fragColor = vec4(smoothstep(0.006, 0.03, max(delta.r, max(delta.g, delta.b))));
}
