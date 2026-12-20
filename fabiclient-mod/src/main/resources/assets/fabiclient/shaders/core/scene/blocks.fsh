#version 330

uniform sampler2D Sampler0;

layout(std140) uniform SceneInfo {
    mat4 ViewProj;
    vec4 Camera;
    vec4 FogColor;
    vec4 Params;
    vec4 SkyTop;
    vec4 SkyHorizon;
    vec4 Sun;
    vec4 Forward;
    vec4 Right;
    vec4 Up;
    vec4 Extra;
};

in vec4 vertexColor;
in vec2 texCoord0;
in vec3 worldPos;
in vec2 lightLevel;

out vec4 fragColor;

vec3 skyColor(vec3 dir) {
    if (SkyTop.w < 0.5) {
        return FogColor.rgb;
    }
    vec3 color = dir.y > 0.0 ? mix(SkyHorizon.rgb, SkyTop.rgb, pow(clamp(dir.y, 0.0, 1.0), 0.55))
            : mix(SkyHorizon.rgb, FogColor.rgb, clamp(-dir.y * 3.0, 0.0, 1.0));
    float sun = max(dot(dir, Sun.xyz), 0.0);
    return color + SkyHorizon.rgb * Sun.w * (pow(sun, 8.0) * 0.5 + pow(sun, 64.0) * 0.8);
}

float shafts(vec3 from, vec3 dir, float span) {
    if (SkyHorizon.w <= 0.0 || Extra.w <= 0.0) {
        return 0.0;
    }
    vec2 slope = Sun.xz / max(Sun.y, 0.25);
    float reach = min(span, 40.0);
    float time = Camera.w;
    float total = 0.0;
    for (int i = 0; i < 10; i++) {
        vec3 p = from + dir * ((float(i) + 0.5) * 0.1 * reach);
        vec2 q = p.xz + slope * (Extra.w - p.y);
        float wave = sin(q.x * 0.31 + time * 0.11) * sin(q.y * 0.27 - time * 0.08)
                + 0.6 * sin((q.x + q.y) * 0.19 + time * 0.06);
        float beam = pow(clamp(wave * 0.55 + 0.45, 0.0, 1.0), 6.0);
        float fade = clamp((p.y - 2.0) / max(Extra.w - 2.0, 1.0), 0.0, 1.0);
        total += beam * (0.35 + 0.65 * fade);
    }
    return total * 0.1 * reach / 40.0 * SkyHorizon.w;
}

float caustic(vec2 p, float time) {
    float wave = sin(p.x * 1.7 + time * 1.1) + sin(p.y * 1.9 - time * 0.9) + sin((p.x + p.y) * 1.3 + time * 0.7)
            + sin((p.x - p.y) * 2.1 - time * 1.3);
    return pow(clamp(1.0 - abs(wave) * 0.5, 0.0, 1.0), 4.0);
}

vec4 atlas(vec2 uv, out float lod) {
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 du = dFdx(uv);
    vec2 dv = dFdy(uv);
    float footprint = max(length(du * size), length(dv * size));
    lod = max(0.0, log2(max(footprint, 1.0e-4)));
    if (footprint <= 1.0) {
        return texture(Sampler0, uv);
    }
    float level = max(0.0, lod - 1.0);
    return 0.25 * (textureLod(Sampler0, uv + du * 0.125 + dv * 0.375, level)
            + textureLod(Sampler0, uv - du * 0.125 - dv * 0.375, level)
            + textureLod(Sampler0, uv + du * 0.375 - dv * 0.125, level)
            + textureLod(Sampler0, uv - du * 0.375 + dv * 0.125, level));
}

void main() {
    float lod;
    vec4 tex = atlas(texCoord0, lod);
    float coverage = ALPHA_CUTOUT > 0.1 ? tex.a * (1.0 + min(lod, 4.0) * 0.25) : tex.a;
    if (coverage < ALPHA_CUTOUT) {
        discard;
    }
    float time = Camera.w;
    vec3 toFragment = worldPos - Camera.xyz;
    float span = max(length(toFragment), 0.001);
    vec3 dir = toFragment / span;
    float wave = sin(time * 6.1 + span * 0.37) * 0.6 + sin(time * 13.7 + span * 0.11) * 0.4;
    float flicker = 1.0 + Params.z * lightLevel.x * lightLevel.x * wave;
    vec3 lit = tex.rgb * vertexColor.rgb * 2.0 * flicker;
    float glow = 1.0 - vertexColor.a;
    float luma = dot(tex.rgb, vec3(0.299, 0.587, 0.114));
    lit += tex.rgb * glow * smoothstep(0.3, 0.85, luma) * 1.3;
    vec3 normal = normalize(cross(dFdx(worldPos), dFdy(worldPos)));
    if (dot(normal, toFragment) > 0.0) {
        normal = -normal;
    }
    float sky = lightLevel.y * lightLevel.y;
    lit += tex.rgb * SkyHorizon.rgb * Sun.w * max(dot(normal, Sun.xyz), 0.0) * sky * 0.6;
    if (Up.w > 0.0) {
        lit *= 1.0 + Up.w * caustic(worldPos.xz * 0.55, time) * (0.35 + 0.65 * max(normal.y, 0.0)) * sky;
    }
    float fog = smoothstep(Params.x, Params.y, span);
    vec3 color = mix(lit, skyColor(dir), fog) + vec3(0.55, 0.85, 1.0) * shafts(Camera.xyz, dir, span) * 0.45;
    fragColor = vec4(color, ALPHA_CUTOUT > 0.1 ? 1.0 : tex.a);
}
