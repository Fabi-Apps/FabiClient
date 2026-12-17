#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D HandSampler;
uniform sampler2D BloomSampler;
uniform sampler2D DataSampler;
uniform sampler2D FocusSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

vec4 gradeRed;
vec4 gradeGreen;
vec4 gradeBlue;
float vignette;
float grain;
float chroma;
float bloom;
float toon;
float dof;
float farOnly;
float sharpen;
float rain;
float frost;
float heat;
float seconds;
float aspect;
float quality;
float near;
float zone;
vec2 outSize;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);
const float SKY = 0.99999;
const float HAND = 0.6;
const float FAR = 512.0;
const float WIDE = 65535.0;
const float GOLDEN = 2.39996323;

float value(int index) {
    uvec4 b = uvec4(texelFetch(DataSampler, ivec2(index, 0), 0) * 255.0 + 0.5);
    return uintBitsToFloat((b.a << 24u) | (b.r << 16u) | (b.g << 8u) | b.b);
}

vec4 row(int index) {
    return vec4(value(index), value(index + 1), value(index + 2), value(9 + index / 3));
}

void params() {
    gradeRed = row(0);
    gradeGreen = row(3);
    gradeBlue = row(6);
    vignette = value(12);
    grain = value(13);
    chroma = value(29);
    bloom = value(14);
    toon = value(16);
    dof = value(17);
    farOnly = value(18);
    sharpen = value(19);
    rain = value(20);
    frost = value(21);
    heat = value(22);
    seconds = value(23);
    aspect = value(24);
    quality = value(25);
    near = value(26);
    zone = value(27);
    outSize = OutSize;
}

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

vec2 hash2(vec2 p) {
    return fract(sin(vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float sum = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        sum += noise(p) * amp;
        p = p * 2.03 + vec2(17.0, 9.0);
        amp *= 0.5;
    }
    return sum;
}

float depthAt(vec2 uv) {
    return texture(DepthSampler, uv).r;
}

float linearDepth(float depth) {
    return near / max(1.0 - depth, 0.000001);
}

vec3 sharpened(vec2 uv) {
    vec2 px = 1.0 / outSize;
    vec3 a = texture(InSampler, uv + vec2(-px.x, px.y)).rgb;
    vec3 b = texture(InSampler, uv + vec2(0.0, px.y)).rgb;
    vec3 c = texture(InSampler, uv + vec2(px.x, px.y)).rgb;
    vec3 d = texture(InSampler, uv + vec2(-px.x, 0.0)).rgb;
    vec3 e = texture(InSampler, uv).rgb;
    vec3 f = texture(InSampler, uv + vec2(px.x, 0.0)).rgb;
    vec3 g = texture(InSampler, uv + vec2(-px.x, -px.y)).rgb;
    vec3 h = texture(InSampler, uv + vec2(0.0, -px.y)).rgb;
    vec3 i = texture(InSampler, uv + vec2(px.x, -px.y)).rgb;
    vec3 lo = min(min(min(d, e), min(f, b)), h);
    vec3 lo2 = min(lo, min(min(a, c), min(g, i)));
    lo += lo2;
    vec3 hi = max(max(max(d, e), max(f, b)), h);
    vec3 hi2 = max(hi, max(max(a, c), max(g, i)));
    hi += hi2;
    vec3 amp = sqrt(clamp(min(lo, 2.0 - hi) / max(hi, vec3(0.0001)), 0.0, 1.0));
    vec3 w = amp * (-1.0 / mix(8.0, 5.0, sharpen));
    return clamp((b * w + d * w + f * w + h * w + e) / (1.0 + 4.0 * w), 0.0, 1.0);
}

vec3 picture(vec2 uv) {
    return sharpen > 0.0 ? sharpened(uv) : texture(InSampler, uv).rgb;
}

bool handAt(vec2 uv) {
    return texture(HandSampler, uv).r < SKY;
}

float focusDepth() {
    vec4 stored = texelFetch(FocusSampler, ivec2(0, 0), 0);
    return max((floor(stored.r * 255.0 + 0.5) * 256.0 + floor(stored.g * 255.0 + 0.5)) / WIDE * FAR, 0.3);
}

float blurAmount(float distance, float focus) {
    if (farOnly > 0.5) {
        return smoothstep(10.0, 56.0, distance);
    }
    float off = abs(1.0 - focus / max(distance, 0.05));
    return clamp((off - zone) / 0.55, 0.0, 1.0);
}

float radiusFor(float amount) {
    return amount * dof * 16.0 * max(outSize.y / 1080.0, 0.5);
}

vec3 defocus(vec2 uv, vec3 base) {
    if (handAt(uv)) {
        return base;
    }
    float focus = focusDepth();
    float radius = radiusFor(blurAmount(linearDepth(depthAt(uv)), focus));
    if (radius < 0.5) {
        return base;
    }
    int taps = quality >= 3.0 ? 48 : quality >= 2.0 ? 32 : 20;
    vec2 px = 1.0 / outSize;
    float spin = hash(gl_FragCoord.xy) * 6.2831853;
    vec3 sum = vec3(0.0);
    float total = 0.0;
    for (int i = 0; i < 48; i++) {
        if (i >= taps) {
            break;
        }
        float r = sqrt((float(i) + 0.5) / float(taps)) * radius;
        float angle = float(i) * GOLDEN + spin;
        vec2 at = uv + vec2(cos(angle), sin(angle)) * r * px;
        if (handAt(at)) {
            continue;
        }
        float theirs = radiusFor(blurAmount(linearDepth(depthAt(at)), focus));
        float reach = clamp(min(theirs, radius) - r + 1.0, 0.0, 1.0);
        vec3 tap = texture(InSampler, at).rgb;
        float glow = 1.0 + 6.0 * smoothstep(0.65, 1.0, dot(tap, LUMA));
        sum += tap * reach * glow;
        total += reach * glow;
    }
    if (total <= 0.0) {
        return base;
    }
    return mix(base, sum / total, smoothstep(0.5, 2.0, radius));
}

vec3 cartoon(vec2 uv, vec3 color) {
    float centre = depthAt(uv);
    float here = linearDepth(centre);
    if (centre >= SKY || here < HAND || handAt(uv)) {
        return color;
    }
    float distant = smoothstep(4.0, 36.0, here);
    vec2 px = mix(max(outSize.y / 720.0, 1.0), 1.0, distant) / outSize;
    float limit = here * 4.0;
    float l = min(linearDepth(depthAt(uv - vec2(px.x, 0.0))), limit);
    float r = min(linearDepth(depthAt(uv + vec2(px.x, 0.0))), limit);
    float d = min(linearDepth(depthAt(uv - vec2(0.0, px.y))), limit);
    float u = min(linearDepth(depthAt(uv + vec2(0.0, px.y))), limit);
    float a = min(linearDepth(depthAt(uv + px)), limit);
    float b = min(linearDepth(depthAt(uv - px)), limit);
    float c = min(linearDepth(depthAt(uv + vec2(px.x, -px.y))), limit);
    float e = min(linearDepth(depthAt(uv + vec2(-px.x, px.y))), limit);
    vec4 bends = vec4(l + r, d + u, a + b, c + e) - 2.0 * here;
    vec4 sizes = abs(bends);
    vec4 fronts = max(bends, vec4(0.0));
    float both = max(max(sizes.x, sizes.y), max(sizes.z, sizes.w));
    float front = max(max(fronts.x, fronts.y), max(fronts.z, fronts.w));
    float crease = mix(both, front, distant) / here;
    float depthEdge = smoothstep(0.025, 0.07, crease);
    float ll = dot(texture(InSampler, uv - vec2(px.x, 0.0)).rgb, LUMA);
    float lr = dot(texture(InSampler, uv + vec2(px.x, 0.0)).rgb, LUMA);
    float ld = dot(texture(InSampler, uv - vec2(0.0, px.y)).rgb, LUMA);
    float lu = dot(texture(InSampler, uv + vec2(0.0, px.y)).rgb, LUMA);
    float colourEdge = smoothstep(0.2, 0.38, length(vec2(lr - ll, lu - ld))) * (1.0 - smoothstep(6.0, 32.0, here));
    float fadeOut = 1.0 - smoothstep(110.0, 260.0, here);
    float edge = clamp(max(depthEdge, colourEdge * 0.45) * fadeOut * toon, 0.0, 1.0);
    vec3 banded = mix(color, floor(color * 5.0 + 0.5) / 5.0, 0.45 * toon);
    return mix(banded, banded * mix(0.08, 0.4, distant), edge * mix(0.92, 0.55, distant));
}

vec3 hash3(float n) {
    return fract(sin(vec3(n, n + 1.7, n + 3.1) * vec3(127.1, 311.7, 74.7)) * 43758.5453);
}

float bead(vec2 p, float scale, float seed) {
    vec2 q = p * scale;
    vec2 id = floor(q);
    vec2 f = fract(q) - 0.5;
    vec3 n = hash3(id.x * 91.7 + id.y * 517.3 + seed);
    if (n.x > rain * 0.75) {
        return 0.0;
    }
    vec3 m = hash3(id.x * 13.1 + id.y * 71.9 + 5.0 + seed);
    vec2 centre = (n.yz - 0.5) * 0.5;
    float size = mix(0.1, 0.4, m.x * m.x);
    vec2 o = (f - centre) * vec2(mix(0.8, 1.15, m.y), mix(1.15, 0.8, m.y));
    float life = fract(seconds * mix(0.03, 0.08, m.z) + n.x * 13.0);
    float fade = smoothstep(0.0, 0.04, life) * (1.0 - smoothstep(0.55, 1.0, life));
    float d = length(o) / size;
    return sqrt(max(1.0 - d * d, 0.0)) * fade;
}

vec2 runner(vec2 p, float scale, float seed) {
    vec2 q = p * vec2(scale, scale * 0.35);
    float column = floor(q.x);
    q.y += hash3(column * 12.9 + seed).x * 11.0;
    vec2 id = floor(q);
    vec3 n = hash3(id.x * 37.1 + id.y * 911.3 + seed);
    if (n.x > rain * 0.85) {
        return vec2(0.0);
    }
    vec3 m = hash3(id.x * 5.3 + id.y * 61.7 + seed * 3.0);
    vec2 f = fract(q) - vec2(0.5, 0.0);
    float speed = mix(0.12, 0.45, m.x);
    float phase = fract(seconds * speed + n.y * 9.0);
    float travel = phase + 0.05 * sin(phase * 23.0 + m.y * 6.2831853) * (1.0 - phase);
    float y = mix(0.88, 0.1, clamp(travel, 0.0, 1.0));
    float wobble = (m.z - 0.5) * 0.16;
    float x = (n.z - 0.5) * 0.45 + sin(y * 9.0 + m.y * 6.2831853) * wobble;
    float size = mix(0.1, 0.24, m.y);
    vec2 o = vec2(f.x - x, (f.y - y) * 2.86);
    o.y *= o.y > 0.0 ? 0.62 : 1.0;
    float d = length(o) / size;
    float fade = smoothstep(0.0, 0.06, phase) * (1.0 - smoothstep(0.9, 1.0, phase));
    float body = sqrt(max(1.0 - d * d, 0.0)) * fade;
    float above = f.y - y;
    float trailX = (n.z - 0.5) * 0.45 + sin(f.y * 9.0 + m.y * 6.2831853) * wobble;
    float width = size * mix(0.45, 0.2, clamp(above / 0.8, 0.0, 1.0));
    float behind = step(0.0, above) * (1.0 - smoothstep(0.0, mix(0.35, 0.8, m.x), above)) * fade;
    float trail = (1.0 - smoothstep(width * 0.4, width, abs(f.x - trailX))) * behind;
    vec2 spot = vec2(f.x - trailX, (fract(f.y * mix(6.0, 11.0, m.z)) - 0.5) / mix(6.0, 11.0, m.z) * 2.86);
    float dots = (1.0 - smoothstep(size * 0.18, size * 0.32, length(spot))) * behind
            * step(0.45, hash(vec2(id.x, floor(f.y * mix(6.0, 11.0, m.z)) + id.y * 17.0)));
    return vec2(max(body, dots * 0.7), trail);
}

float wetness(vec2 uv) {
    vec2 p = vec2(uv.x * aspect, uv.y);
    vec2 large = runner(p, 4.0, 1.0);
    vec2 small = runner(p + vec2(0.37, 0.0), 7.5, 7.0);
    float beads = max(bead(p, 9.0, 0.0), bead(p + vec2(0.31, 0.17), 17.0, 3.0));
    return max(beads, max(large.x, small.x)) + max(large.y, small.y) * 0.25;
}

vec2 drops(vec2 uv, out float shine) {
    vec2 e = vec2(1.5 / outSize.y, 0.0);
    float h = wetness(uv);
    float hx = wetness(uv + e.xy);
    float hy = wetness(uv + e.yx);
    vec2 slope = vec2(hx - h, hy - h) / max(e.x * 400.0, 0.0001);
    shine = h * smoothstep(0.0, 0.5, -slope.x - slope.y) - 0.5 * h * smoothstep(0.0, 0.5, slope.x + slope.y);
    return (-slope * 0.05 - vec2(0.0, h * 0.012)) * vec2(1.0 / max(aspect, 0.1), 1.0);
}

float frostMask(vec2 uv) {
    vec2 centred = (uv - 0.5) * vec2(aspect, 1.0);
    float edge = length(centred) / length(vec2(aspect, 1.0) * 0.5);
    float pattern = fbm(uv * vec2(aspect, 1.0) * 9.0);
    return smoothstep(0.55, 1.0, edge + pattern * 0.45 - (1.0 - frost) * 0.5) * frost;
}

void main() {
    params();
    vec2 uv = texCoord;
    float shine = 0.0;
    if (rain > 0.0) {
        uv += drops(texCoord, shine);
    }
    if (heat > 0.0) {
        float wave = sin(texCoord.y * 60.0 + seconds * 3.5) + sin(texCoord.x * 37.0 - seconds * 2.3) * 0.5;
        uv.x += wave * 0.0011 * heat * (1.0 - texCoord.y);
    }
    float ice = 0.0;
    if (frost > 0.0) {
        ice = frostMask(texCoord);
        vec2 grain2 = vec2(fbm(texCoord * 40.0), fbm(texCoord * 40.0 + 5.2)) - 0.5;
        uv += grain2 * 0.012 * ice;
    }
    vec3 color = picture(uv);
    if (chroma > 0.0) {
        vec2 fringe = (uv - 0.5) * chroma * 0.012;
        color.r = picture(uv - fringe).r;
        color.b = picture(uv + fringe).b;
    }
    if (dof > 0.0) {
        color = defocus(uv, color);
    }
    if (toon > 0.0) {
        color = cartoon(uv, color);
    }
    if (bloom > 0.0) {
        vec3 glow = texture(BloomSampler, uv).rgb * bloom;
        color = color + glow * (1.0 - clamp(color, 0.0, 1.0));
    }
    color = vec3(dot(gradeRed.xyz, color), dot(gradeGreen.xyz, color), dot(gradeBlue.xyz, color))
            + vec3(gradeRed.w, gradeGreen.w, gradeBlue.w);
    if (vignette > 0.0) {
        vec2 centred = (texCoord - 0.5) * vec2(aspect, 1.0);
        float reach = length(centred) / length(vec2(aspect, 1.0) * 0.5);
        color *= 1.0 - vignette * smoothstep(0.45, 1.05, reach);
    }
    if (grain > 0.0) {
        color += (hash(gl_FragCoord.xy + fract(seconds * 7.0) * 113.0) - 0.5) * grain * 0.09;
    }
    if (ice > 0.0) {
        color = mix(color, vec3(0.86, 0.93, 1.0), ice * 0.6);
    }
    color += vec3(shine * 0.3);
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
