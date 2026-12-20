#version 330

uniform sampler2D ColorSampler;

uniform sampler2D DepthSampler;

#ifdef VOXY_DEPTH

uniform sampler2D VoxyDepthSampler;
#endif

layout(std140) uniform DenoiseInfo {

    vec4 Params;

    vec4 Params2;
} denoiseInfo;

float flipDepth(float d) {
    return denoiseInfo.Params2.y > 0.5 ? 1.0 - d : d;
}

layout(location = 0) out vec4 fragColor;

const float COLOUR_FLOOR = 0.002;
const float COLOUR_SLOPE = 0.05;

const float SKY_COLOUR_FLOOR = 0.020;
const float SKY_COLOUR_SLOPE = 0.30;

const float SKY_COHERENCE_RAMP = 0.62;
const float SKY_COHERENCE_NOISE = 0.92;

const float SKY_DEPTH = 0.999999;

const float DEPTH_TOLERANCE = 3.0;

const float DEPTH_FLOOR = 0.02;

const ivec2 REMAINING_TAPS[4] = ivec2[4](
    ivec2(-1, -1), ivec2( 1, -1), ivec2(-1,  1), ivec2( 1,  1)
);

float linearDepth(float d) {
    return 1.0 / max(1.0 - d, 1.0e-6);
}

#ifdef VOXY_DEPTH

const float VOXY_FAR = 0.99999;

const float LOD_LZ_MAX = 5.0e5;
#endif

float lzFrom(float d, ivec2 p) {
#ifdef VOXY_DEPTH
    if (d >= SKY_DEPTH) {
        float v = texelFetch(VoxyDepthSampler, p, 0).r;
        v = denoiseInfo.Params2.x > 0.5 ? 1.0 - v : v;
        if (v > 0.0 && v < VOXY_FAR) {
            return min(max(denoiseInfo.Params2.w, 1.0e-3) / max(1.0 - v, 1.0e-7), LOD_LZ_MAX);
        }
    }
#endif
    return linearDepth(d);
}

float lzAt(ivec2 p) {
    return lzFrom(flipDepth(texelFetch(DepthSampler, p, 0).r), p);
}

void addTap(vec3 ct, float lzt, ivec2 offset, float ringWeight, vec3 c0, float lz0, vec2 grad, float rcpColour, inout vec3 acc, inout float wsum) {

    float predicted = abs(grad.x * float(offset.x)) + abs(grad.y * float(offset.y)) + DEPTH_FLOOR * lz0;
    float depthUnit = abs(lzt - lz0) / (DEPTH_TOLERANCE * predicted);

    vec3 diff = abs(ct - c0);
    float colourUnit = max(max(diff.r, diff.g), diff.b) * rcpColour;

    float w = ringWeight * exp(-depthUnit * depthUnit - colourUnit * colourUnit);
    acc += ct * w;
    wsum += w;
}

void main() {
    vec2 size = denoiseInfo.Params.xy;
    ivec2 centre = ivec2(gl_FragCoord.xy);
    ivec2 maxCoord = ivec2(size) - ivec2(1);

    vec3 c0 = texelFetch(ColorSampler, centre, 0).rgb;
    float d0 = flipDepth(texelFetch(DepthSampler, centre, 0).r);
    float lz0 = lzFrom(d0, centre);

    bool sky = d0 >= SKY_DEPTH;
#ifdef VOXY_DEPTH

    sky = sky && lz0 > LOD_LZ_MAX;
#endif
    float strength = sky ? denoiseInfo.Params.w : denoiseInfo.Params.z;

    if (strength <= 0.0) {
        fragColor = vec4(c0, 1.0);
        return;
    }

    ivec2 left  = ivec2(max(centre.x - 1, 0), centre.y);
    ivec2 right = ivec2(min(centre.x + 1, maxCoord.x), centre.y);
    ivec2 down  = ivec2(centre.x, max(centre.y - 1, 0));
    ivec2 up    = ivec2(centre.x, min(centre.y + 1, maxCoord.y));

    float lzL = lzAt(left);
    float lzR = lzAt(right);
    float lzD = lzAt(down);
    float lzU = lzAt(up);
    vec2 grad = vec2(lzR - lzL, lzU - lzD) * 0.5;

    float level = dot(c0, vec3(0.25, 0.5, 0.25));

    vec3 cL = texelFetch(ColorSampler, left,  0).rgb;
    vec3 cR = texelFetch(ColorSampler, right, 0).rgb;
    vec3 cD = texelFetch(ColorSampler, down,  0).rgb;
    vec3 cU = texelFetch(ColorSampler, up,    0).rgb;

    ivec2 left2  = ivec2(max(centre.x - 2, 0), centre.y);
    ivec2 right2 = ivec2(min(centre.x + 2, maxCoord.x), centre.y);
    ivec2 down2  = ivec2(centre.x, max(centre.y - 2, 0));
    ivec2 up2    = ivec2(centre.x, min(centre.y + 2, maxCoord.y));
    vec3 c2L = texelFetch(ColorSampler, left2,  0).rgb;
    vec3 c2R = texelFetch(ColorSampler, right2, 0).rgb;
    vec3 c2D = texelFetch(ColorSampler, down2,  0).rgb;
    vec3 c2U = texelFetch(ColorSampler, up2,    0).rgb;

    float skySigma = SKY_COLOUR_FLOOR + SKY_COLOUR_SLOPE * level;
    float geoSigma = COLOUR_FLOOR + COLOUR_SLOPE * level;
    float baseSigma = geoSigma;
    if (sky) {
        float guard = denoiseInfo.Params2.z;
        if (guard <= 0.0) {
            baseSigma = skySigma;
        } else {

            float lumaL = dot(cL, vec3(0.25, 0.5, 0.25));
            float lumaR = dot(cR, vec3(0.25, 0.5, 0.25));
            float lumaD = dot(cD, vec3(0.25, 0.5, 0.25));
            float lumaU = dot(cU, vec3(0.25, 0.5, 0.25));
            float lo1 = min(min(lumaL, lumaR), min(min(lumaD, lumaU), level));
            float hi1 = max(max(lumaL, lumaR), max(max(lumaD, lumaU), level));

            float luma2L = dot(c2L, vec3(0.25, 0.5, 0.25));
            float luma2R = dot(c2R, vec3(0.25, 0.5, 0.25));
            float luma2D = dot(c2D, vec3(0.25, 0.5, 0.25));
            float luma2U = dot(c2U, vec3(0.25, 0.5, 0.25));

            float lo2 = min(lo1, min(min(luma2L, luma2R), min(luma2D, luma2U)));
            float hi2 = max(hi1, max(max(luma2L, luma2R), max(luma2D, luma2U)));

            float range1 = hi1 - lo1;
            float range2 = hi2 - lo2;

            float coherence = range2 > (1.0 / 255.0) ? range1 / range2 : 1.0;

            float structure = guard * (1.0 - smoothstep(SKY_COHERENCE_RAMP, SKY_COHERENCE_NOISE, coherence));
            baseSigma = mix(skySigma, geoSigma, structure);
        }
    }

    float colourSigma = strength * baseSigma;
    float rcpColour = 1.0 / max(colourSigma, 1.0e-5);

    vec3 acc = c0;
    float wsum = 1.0;

    addTap(cL, lzL, ivec2(-1,  0), 1.0, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(cR, lzR, ivec2( 1,  0), 1.0, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(cD, lzD, ivec2( 0, -1), 1.0, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(cU, lzU, ivec2( 0,  1), 1.0, c0, lz0, grad, rcpColour, acc, wsum);

    for (int k = 0; k < 4; k++) {
        ivec2 offset = REMAINING_TAPS[k];
        ivec2 tap = clamp(centre + offset, ivec2(0), maxCoord);
        vec3 ct = texelFetch(ColorSampler, tap, 0).rgb;
        float lzt = lzAt(tap);
        addTap(ct, lzt, offset, 1.0, c0, lz0, grad, rcpColour, acc, wsum);
    }

    addTap(c2L, lzAt(left2),  ivec2(-2,  0), 0.5, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(c2R, lzAt(right2), ivec2( 2,  0), 0.5, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(c2D, lzAt(down2),  ivec2( 0, -2), 0.5, c0, lz0, grad, rcpColour, acc, wsum);
    addTap(c2U, lzAt(up2),    ivec2( 0,  2), 0.5, c0, lz0, grad, rcpColour, acc, wsum);

    vec3 filtered = acc / wsum;

    fragColor = vec4(filtered, 1.0);
}
