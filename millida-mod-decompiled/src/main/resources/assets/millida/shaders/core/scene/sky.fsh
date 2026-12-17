#version 330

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

in vec2 texCoord;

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

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 cell = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(cell), hash(cell + vec2(1.0, 0.0)), f.x),
            mix(hash(cell + vec2(0.0, 1.0)), hash(cell + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    return 0.55 * noise(p) + 0.28 * noise(p * 2.1) + 0.17 * noise(p * 4.3);
}

void main() {
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 dir = normalize(Forward.xyz + ndc.x * Forward.w * Right.w * Right.xyz + ndc.y * Forward.w * Up.xyz);
    vec3 color = skyColor(dir);
    float sun = max(dot(dir, Sun.xyz), 0.0);
    color += vec3(1.0, 0.95, 0.85) * Sun.w * smoothstep(0.9990, 0.9996, sun);
    if (Extra.y > 0.0 && dir.y > 0.0) {
        vec3 cell = floor(dir * 180.0);
        float star = hash(cell.xy + cell.z * 17.0);
        if (star > 0.996) {
            color += vec3(Extra.y * (0.55 + 0.45 * sin(Camera.w * 2.0 + star * 50.0)) * smoothstep(0.0, 0.3, dir.y));
        }
    }
    if (Extra.x > 0.0 && dir.y < -0.02) {
        vec2 p = dir.xz / -dir.y * 3.0 + vec2(Camera.w * 0.02, 0.0);
        float cloud = smoothstep(0.42, 0.72, fbm(p)) * Extra.x * smoothstep(0.02, 0.12, -dir.y);
        vec3 tone = mix(SkyHorizon.rgb, vec3(1.0), 0.6) * (0.85 + 0.3 * sun);
        color = mix(color, tone, cloud);
    }
    color += vec3(0.55, 0.85, 1.0) * shafts(Camera.xyz, dir, 40.0) * 0.45;
    fragColor = vec4(color, 1.0);
}
