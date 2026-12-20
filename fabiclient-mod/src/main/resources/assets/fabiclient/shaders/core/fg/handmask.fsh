#version 330

uniform sampler2D DepthSampler;
uniform sampler2D LowDepthSampler;

layout(std140) uniform HandMaskInfo {

    vec4 Params;
} maskInfo;

layout(location = 0) out vec4 fragColor;

float flipDepth(float d) {
    return maskInfo.Params.y > 0.5 ? 1.0 - d : d;
}

void main() {

    ivec2 px = ivec2(gl_FragCoord.xy);

    bool hand = flipDepth(texelFetch(DepthSampler, px, 0).r) < 0.9999;

    if (!hand && maskInfo.Params.x > 0.0) {
        vec2 uv = gl_FragCoord.xy / vec2(textureSize(DepthSampler, 0));
        hand = flipDepth(texture(LowDepthSampler, uv).r) < maskInfo.Params.x;
    }

    fragColor = vec4(hand ? 1.0 : 0.0, 0.0, 0.0, 1.0);
}
