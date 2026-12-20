#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D BeforeSampler;
uniform sampler2D AfterSampler;
uniform sampler2D DataSampler;

in vec2 texCoord;

out vec4 fragColor;

const int INVERSE_PROJECTION = 0;
const int PROJECTION = 16;
const int WORLD_FROM_VIEW = 32;
const int CAMERA = 41;
const int HORIZON = 44;
const int AMOUNT = 47;
const int COVERAGE = 48;
const int WATER_AMOUNT = 49;
const int SECONDS = 50;
const int GLOSS = 51;
const int STEPS = 28;
const int GLOSS_STEPS = 52;
const int REFINES = 5;
const float PATTERN_CELLS = 1024.0;

mat4 inverseProjection;
mat4 projection;

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

vec3 vector(int index) {
    return vec3(value(index), value(index + 1), value(index + 2));
}

mat4 matrix(int index) {
    return mat4(
        value(index), value(index + 1), value(index + 2), value(index + 3),
        value(index + 4), value(index + 5), value(index + 6), value(index + 7),
        value(index + 8), value(index + 9), value(index + 10), value(index + 11),
        value(index + 12), value(index + 13), value(index + 14), value(index + 15));
}

vec3 viewAt(vec2 uv, float depth) {
    vec4 p = inverseProjection * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}

vec3 screenAt(vec3 view) {
    vec4 clip = projection * vec4(view, 1.0);
    return vec3(clip.xy / clip.w, clip.z / clip.w) * 0.5 + 0.5;
}

float hash(vec2 cell) {
    cell = mod(cell, PATTERN_CELLS);
    return fract(sin(dot(cell, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 cell = floor(p);
    vec2 f = fract(p);
    vec2 s = f * f * (3.0 - 2.0 * f);
    float a = hash(cell);
    float b = hash(cell + vec2(1.0, 0.0));
    float c = hash(cell + vec2(0.0, 1.0));
    float d = hash(cell + vec2(1.0, 1.0));
    return mix(mix(a, b, s.x), mix(c, d, s.x), s.y);
}

float interleaved(vec2 pixel) {
    return fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
}

vec3 normalAt(sampler2D depths, vec3 center, vec2 uv, vec2 texel) {
    vec3 sx = viewAt(uv + vec2(texel.x, 0.0), texture(depths, uv + vec2(texel.x, 0.0)).r);
    vec3 bx = viewAt(uv - vec2(texel.x, 0.0), texture(depths, uv - vec2(texel.x, 0.0)).r);
    vec3 sy = viewAt(uv + vec2(0.0, texel.y), texture(depths, uv + vec2(0.0, texel.y)).r);
    vec3 by = viewAt(uv - vec2(0.0, texel.y), texture(depths, uv - vec2(0.0, texel.y)).r);
    vec3 dx = abs(sx.z - center.z) < abs(center.z - bx.z) ? sx - center : center - bx;
    vec3 dy = abs(sy.z - center.z) < abs(center.z - by.z) ? sy - center : center - by;
    vec3 n = normalize(cross(dx, dy));
    return dot(n, center) > 0.0 ? -n : n;
}

vec4 trace(vec3 origin, vec3 direction, float range, float gloss) {
    int steps = gloss > 0.5 ? GLOSS_STEPS : STEPS;
    float growth = gloss > 0.5 ? 1.09 : 1.16;
    float stride = 0.12 + range * 0.015;
    vec3 ray = origin + direction * stride * interleaved(gl_FragCoord.xy);
    vec3 previous = ray;
    for (int i = 0; i < steps; i++) {
        previous = ray;
        ray += direction * stride;
        stride *= growth;
        vec3 at = screenAt(ray);
        if (at.x < 0.0 || at.x > 1.0 || at.y < 0.0 || at.y > 1.0 || at.z < 0.0 || at.z > 1.0) {
            break;
        }
        float sceneDepth = texture(DepthSampler, at.xy).r;
        float gap = viewAt(at.xy, sceneDepth).z - ray.z;
        if (sceneDepth < 1.0 && gap > 0.0 && gap < stride * 2.5 + 0.35) {
            vec3 near = previous;
            vec3 far = ray;
            for (int j = 0; j < REFINES; j++) {
                vec3 middle = (near + far) * 0.5;
                vec3 probe = screenAt(middle);
                if (viewAt(probe.xy, texture(DepthSampler, probe.xy).r).z - middle.z > 0.0) {
                    far = middle;
                } else {
                    near = middle;
                }
            }
            vec2 hit = screenAt(far).xy;
            vec2 edge = min(hit, 1.0 - hit);
            float found = smoothstep(0.0, 0.07, min(edge.x, edge.y)) * (1.0 - smoothstep(0.55, 0.9, direction.z));
            return vec4(texture(InSampler, hit).rgb, found);
        }
    }
    return vec4(0.0);
}

vec3 reflection(vec3 origin, vec3 surface, float range, float gloss) {
    vec3 direction = normalize(reflect(normalize(origin), surface));
    vec4 hit = trace(origin, direction, range, gloss);
    return mix(vector(HORIZON), hit.rgb, hit.a);
}

float fresnel(vec3 origin, vec3 surface, float base) {
    float facing = clamp(dot(-normalize(origin), surface), 0.0, 1.0);
    return base + (1.0 - base) * pow(1.0 - facing, 5.0);
}

void main() {
    vec4 scene = texture(InSampler, texCoord);
    float amount = value(AMOUNT);
    float waterAmount = value(WATER_AMOUNT);
    float depth = texture(DepthSampler, texCoord).r;
    float afterDepth = texture(AfterSampler, texCoord).r;
    if (amount <= 0.0 && waterAmount <= 0.0 || min(depth, afterDepth) >= 1.0) {
        fragColor = scene;
        return;
    }
    inverseProjection = matrix(INVERSE_PROJECTION);
    projection = matrix(PROJECTION);
    mat3 worldFromView = mat3(vector(WORLD_FROM_VIEW), vector(WORLD_FROM_VIEW + 3), vector(WORLD_FROM_VIEW + 6));
    vec3 up = vec3(0.0, 1.0, 0.0) * worldFromView;
    vec2 texel = 1.0 / vec2(textureSize(DepthSampler, 0));

    vec3 surfaceView = viewAt(texCoord, afterDepth);
    float behind = viewAt(texCoord, texture(BeforeSampler, texCoord).r).z;
    bool translucent = afterDepth < 1.0 && surfaceView.z - behind > 0.02;

    if (translucent) {
        float range = length(surfaceView);
        float facesUp = smoothstep(0.8, 0.95, dot(normalAt(AfterSampler, surfaceView, texCoord, texel), up));
        float weight = waterAmount * facesUp * (1.0 - smoothstep(64.0, 128.0, range));
        if (weight <= 0.0) {
            fragColor = scene;
            return;
        }
        vec3 world = worldFromView * surfaceView + vector(CAMERA);
        float t = value(SECONDS);
        vec2 p = world.xz * 1.3;
        vec2 ripple = vec2(noise(p + vec2(t * 0.55, t * 0.2)) - noise(p - vec2(t * 0.3, t * 0.5) + 23.0),
                noise(p + vec2(-t * 0.25, t * 0.6) + 57.0) - noise(p + vec2(t * 0.45, -t * 0.35) + 91.0));
        vec3 surface = normalize(up + (vec3(ripple.x, 0.0, ripple.y) * worldFromView) * 0.09);
        vec3 mirrored = reflection(surfaceView, surface, range, 0.0);
        float mirror = weight * mix(0.12, 1.0, fresnel(surfaceView, surface, 0.02));
        fragColor = vec4(clamp(mix(scene.rgb, mirrored, mirror), 0.0, 1.0), scene.a);
        return;
    }

    if (amount <= 0.0 || depth >= 1.0) {
        fragColor = scene;
        return;
    }
    vec3 view = viewAt(texCoord, depth);
    float range = length(view);
    float floorFace = smoothstep(0.94, 0.99, dot(normalAt(DepthSampler, view, texCoord, texel), up));
    float reach = 1.0 - smoothstep(48.0, 96.0, range);
    if (floorFace * reach <= 0.0) {
        fragColor = scene;
        return;
    }
    vec3 world = worldFromView * view + vector(CAMERA);
    float coverage = value(COVERAGE);
    float pattern = noise(world.xz * 0.21) * 0.65 + noise(world.xz * 0.63 + 17.0) * 0.35;
    float threshold = mix(0.82, -0.1, coverage);
    float gloss = value(GLOSS);
    float puddle = max(gloss, smoothstep(threshold - 0.06, threshold + 0.06, pattern));
    float wetness = floorFace * reach * mix(0.35, 1.0, puddle) * amount;
    float roughness = mix(mix(0.07, 0.006, puddle), 0.0008, gloss);
    vec2 grain = vec2(noise(world.xz * 3.1), noise(world.xz * 3.1 + 41.0)) - 0.5;
    vec3 surface = normalize(up + (vec3(grain.x, 0.0, grain.y) * worldFromView) * roughness * 2.0);
    vec3 mirrored = reflection(view, surface, range, gloss);
    float mirror = wetness * mix(mix(0.3, 0.55, gloss), 1.0, fresnel(view, surface, 0.04));
    vec3 damp = scene.rgb * mix(1.0, mix(0.7, 0.45, gloss), wetness);
    fragColor = vec4(clamp(mix(damp, mirrored, mirror), 0.0, 1.0), scene.a);
}
