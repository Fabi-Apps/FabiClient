#version 330

uniform sampler2D InSampler;
uniform sampler2D BeforeSampler;
uniform sampler2D MaskSampler;
uniform sampler2D GlowSampler;
uniform sampler2D TintSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

#define SCENE(at) texture(InSampler, at).rgb
#define BEFORE(at) texture(BeforeSampler, at).rgb
#define MASK(at) texture(MaskSampler, at).a
#define GLOW(at) texture(GlowSampler, at).a

const float TAU = 6.28318530718;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 5; i++) {
        value += amplitude * noise(p);
        p = p * 2.03 + vec2(17.1, 9.2);
        amplitude *= 0.5;
    }
    return value;
}

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

vec3 paint(vec3 first, vec3 second, float t) {
    return mix(first, second, clamp(t, 0.0, 1.0));
}

float sweep(vec2 p, float time) {
    return 0.5 + 0.5 * sin((p.x * 0.8 + p.y) * 5.0 - time * 0.9);
}

vec3 flowing(vec3 first, vec3 second, vec2 uv, float aspect, float time) {
    return paint(first, second, sweep(vec2(uv.x * aspect, uv.y), time));
}

vec3 effect(float style, vec2 uv, vec2 px, float aspect, float time, float fill, vec3 first, vec3 second, vec3 scene, float hand) {
    vec2 p = vec2(uv.x * aspect, uv.y);
    float ring = min(min(MASK(uv + vec2(px.x * 2.0, 0.0)), MASK(uv - vec2(px.x * 2.0, 0.0))),
            min(MASK(uv + vec2(0.0, px.y * 2.0)), MASK(uv - vec2(0.0, px.y * 2.0))));
    float edge = clamp(hand - ring, 0.0, 1.0);
    vec3 before = BEFORE(uv);
    if (style < 1.5) {
        vec2 grad = vec2(luma(SCENE(uv + vec2(px.x, 0.0))) - luma(SCENE(uv - vec2(px.x, 0.0))),
                luma(SCENE(uv + vec2(0.0, px.y))) - luma(SCENE(uv - vec2(0.0, px.y))));
        vec2 wobble = vec2(noise(p * 6.0 + time * 0.2), noise(p * 6.0 - time * 0.2)) - 0.5;
        vec3 through = BEFORE(uv + grad * 0.06 + wobble * 0.012 * (0.5 + fill));
        vec3 tint = paint(first, second, sweep(p, time));
        float spec = pow(max(0.0, sin((p.x + p.y) * 9.0 - time * 1.4)), 28.0);
        return mix(through, through * 0.85 + tint * 0.25, 0.6) + tint * edge * 1.2 + vec3(spec * 0.45);
    }
    if (style < 2.5) {
        vec2 q = p * 3.5 + vec2(0.0, -time * 0.35);
        float n = fbm(q + vec2(fbm(q + time * 0.15), fbm(q - time * 0.11)) * 1.5);
        float body = smoothstep(0.25, 0.85, n);
        vec3 tint = paint(first, second, n);
        vec3 smoke = mix(scene * 0.3 + before * 0.2, tint * (0.35 + body * 1.15), 0.8);
        return mix(before, smoke, 0.55 + 0.45 * body) + tint * edge * 0.8;
    }
    if (style < 3.5) {
        float flow = fbm(vec2(p.x * 2.0 + time * 0.1, time * 0.12));
        float band = sin((p.y + flow * 0.6) * 14.0 - time * 1.2) * 0.5 + 0.5;
        float curtain = pow(band, 3.0);
        vec3 tint = paint(first, second, 0.5 + 0.5 * sin((p.x * 0.6 + flow) * 5.0 + time * 0.3));
        vec3 light = tint * (0.35 + curtain * 1.3) + paint(second, first, band) * 0.25;
        return scene * 0.25 + light + tint * edge;
    }
    if (style < 4.5) {
        vec2 swirl = vec2(sin(uv.y * 40.0 + time * 3.0), cos(uv.x * 40.0 - time * 2.6)) * px * 6.0 * (0.5 + fill);
        vec3 shifted = vec3(SCENE(uv + swirl * 1.4).r, SCENE(uv + swirl).g, SCENE(uv + swirl * 0.6).b);
        vec3 warped = mix(before, shifted, MASK(uv + swirl));
        float rings = 0.5 + 0.5 * sin(length((uv - 0.5) * vec2(aspect, 1.0)) * 60.0 - time * 5.0);
        vec3 tint = paint(first, second, rings);
        return warped * 0.75 + tint * (0.25 + rings * 0.3) + tint * edge;
    }
    if (style < 5.5) {
        float lum = luma(scene);
        float lines = 0.65 + 0.35 * sin(uv.y / px.y * 0.9 + time * 9.0);
        float flicker = 0.88 + 0.12 * sin(time * 23.0) * sin(time * 7.3);
        float gap = smoothstep(0.0, 0.04, abs(fract(uv.y * 1.5 - time * 0.35) - 0.5));
        vec3 tint = paint(first, second, sweep(p, time));
        vec3 holo = tint * (0.25 + lum * 1.6) * lines * flicker;
        return mix(before, holo + tint * edge * 1.5, 0.78 * (0.6 + 0.4 * gap));
    }
    vec2 cell = p * 18.0;
    vec2 id = floor(cell);
    vec2 f = fract(cell);
    float best = 8.0;
    vec2 bestId = id;
    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 o = vec2(float(x), float(y));
            vec2 point = o + vec2(hash(id + o), hash(id + o + 19.7));
            float d = length(point - f);
            if (d < best) {
                best = d;
                bestId = id + o;
            }
        }
    }
    float facet = hash(bestId);
    float sparkle = pow(max(0.0, sin(time * 2.5 + facet * 40.0)), 24.0);
    vec3 tint = paint(first, second, facet);
    vec3 through = BEFORE(uv + (vec2(hash(bestId + 3.1), hash(bestId + 7.7)) - 0.5) * 0.03);
    return through * 0.35 + tint * (0.35 + facet * 0.55) + vec3(luma(scene) * 0.25 + sparkle) + tint * edge;
}

vec3 shade(vec2 uv, vec2 px, vec3 first, vec3 second, vec4 shape, vec2 style, vec3 scene) {
    float aspect = px.y / px.x;
    float time = shape.w;
    float strength = clamp(shape.z, 0.0, 2.0);
    float fill = clamp(strength, 0.0, 1.0);
    float hand = MASK(uv);
    vec3 color = scene;
    if (hand > 0.001 && style.x > 0.5) {
        color = mix(scene, effect(style.x, uv, px, aspect, time, fill, first, second, scene, hand), hand * fill);
    }
    float outline = mod(style.y, 2.0);
    float stars = floor(style.y / 2.0 + 0.01);
    if (outline > 0.5 || style.x < 0.5) {
        float glow = GLOW(uv);
        float alpha = clamp(glow * (style.x < 0.5 ? 2.6 : 1.6), 0.0, 1.0) * strength * (1.0 - step(0.001, hand));
        vec3 tint = flowing(first, second, uv, aspect, time);
        float star = stars * step(0.992, hash(floor(uv / px / 3.0) + floor(time * 3.0))) * glow * 1.5;
        color = mix(color, tint, clamp(alpha * 0.8, 0.0, 1.0)) + tint * alpha * 0.3 + vec3(star);
    }
    return clamp(color, 0.0, 1.0);
}

void main() {
    vec3 first = texelFetch(TintSampler, ivec2(0, 0), 0).rgb;
    vec3 second = texelFetch(TintSampler, ivec2(1, 0), 0).rgb;
    vec4 look = texelFetch(TintSampler, ivec2(2, 0), 0);
    vec4 clock = texelFetch(TintSampler, ivec2(3, 0), 0);
    float phase = (floor(clock.r * 255.0 + 0.5) * 256.0 + floor(clock.g * 255.0 + 0.5)) / 65535.0;
    float flags = floor(clock.b * 255.0 + 0.5);
    vec4 shape = vec4(look.r * 255.0, look.g * 255.0, look.b * 2.0, phase * 60.0);
    vec2 style = vec2(floor(flags / 16.0), mod(flags, 4.0));
    vec4 scene = texture(InSampler, texCoord);
    fragColor = vec4(shade(texCoord, 1.0 / InSize, first, second, shape, style, scene.rgb), scene.a);
}
