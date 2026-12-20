#version 330

uniform sampler2D SceneSampler;
uniform sampler2D BloomSampler;

layout(std140) uniform PostInfo {
    vec4 Texel;
    vec4 Params;
    vec4 Tint;
};

in vec2 texCoord;

out vec4 fragColor;

vec3 sceneAt(vec2 uv) {
    if (Params.w > 1.05) {
        vec2 o = Texel.xy * Params.w * 0.25;
        return 0.25 * (texture(SceneSampler, uv + vec2(-o.x, -o.y)).rgb + texture(SceneSampler, uv + vec2(o.x, -o.y)).rgb
                + texture(SceneSampler, uv + vec2(-o.x, o.y)).rgb + texture(SceneSampler, uv + vec2(o.x, o.y)).rgb);
    }
    return texture(SceneSampler, uv).rgb;
}

vec3 smoothEdges(vec2 uv) {
    vec2 px = Texel.xy * max(Params.w, 1.0);
    vec3 weights = vec3(0.299, 0.587, 0.114);
    vec3 middle = sceneAt(uv);
    float lumaNW = dot(sceneAt(uv + vec2(-1.0, -1.0) * px), weights);
    float lumaNE = dot(sceneAt(uv + vec2(1.0, -1.0) * px), weights);
    float lumaSW = dot(sceneAt(uv + vec2(-1.0, 1.0) * px), weights);
    float lumaSE = dot(sceneAt(uv + vec2(1.0, 1.0) * px), weights);
    float lumaM = dot(middle, weights);
    float lumaMin = min(lumaM, min(min(lumaNW, lumaNE), min(lumaSW, lumaSE)));
    float lumaMax = max(lumaM, max(max(lumaNW, lumaNE), max(lumaSW, lumaSE)));
    if (lumaMax - lumaMin < max(0.0312, lumaMax * 0.125)) {
        return middle;
    }
    vec2 dir = vec2(-((lumaNW + lumaNE) - (lumaSW + lumaSE)), (lumaNW + lumaSW) - (lumaNE + lumaSE));
    float reduce = max((lumaNW + lumaNE + lumaSW + lumaSE) * 0.03125, 0.0078125);
    float scale = 1.0 / (min(abs(dir.x), abs(dir.y)) + reduce);
    dir = clamp(dir * scale, vec2(-8.0), vec2(8.0)) * px;
    vec3 near = 0.5 * (sceneAt(uv + dir * (1.0 / 3.0 - 0.5)) + sceneAt(uv + dir * (2.0 / 3.0 - 0.5)));
    vec3 wide = near * 0.5 + 0.25 * (sceneAt(uv - dir * 0.5) + sceneAt(uv + dir * 0.5));
    float lumaWide = dot(wide, weights);
    return lumaWide < lumaMin || lumaWide > lumaMax ? near : wide;
}

void main() {
    vec2 uv = texCoord;
    float water = Texel.z;
    float time = Texel.w;
    if (water > 0.0) {
        uv += vec2(sin(uv.y * 23.0 + time * 1.7), cos(uv.x * 19.0 + time * 1.3)) * 0.0022 * water;
    }
    vec3 color = smoothEdges(uv) + texture(BloomSampler, uv).rgb * Params.x;
    color = color / (1.0 + 0.18 * color) * 1.18;
    vec2 centered = texCoord - 0.5;
    color *= 1.0 - Params.y * smoothstep(0.12, 0.6, dot(centered, centered) * 2.0);
    fragColor = vec4(mix(Tint.rgb, color, Params.z), 1.0);
}
