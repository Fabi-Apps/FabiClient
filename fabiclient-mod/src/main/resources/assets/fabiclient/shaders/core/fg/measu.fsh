#version 330

uniform sampler2D InSampler;

uniform sampler2D DepthSampler;

layout(std140) uniform UpscaleInfo {
    vec2 InputSize;
    vec2 OutputSize;

    vec2 JitterPix;

    vec2 EdgeAa;
} upscaleInfo;

layout(location = 0) out vec4 fragColor;

float luma(vec3 c) {
    return c.b * 0.5 + (c.r * 0.5 + c.g);
}

float depthAt(ivec2 coord, ivec2 maxCoord) {
    return texelFetch(DepthSampler, clamp(coord, ivec2(0), maxCoord), 0).r;
}

const float EQUAL_THRESHOLD = 0.04;
const float EDGE_CONTRAST_THRESHOLD = 0.06;

const float EDGE_HALF_WIDTH_MIN = 0.02;

const float CUBIC_MIN_RANGE = 3.0 / 255.0;

float axisHalfWidth(vec2 scale) {
    return max(EDGE_HALF_WIDTH_MIN, 0.5 * upscaleInfo.EdgeAa.x * 0.5 * (scale.x + scale.y));
}

float partitionWeight(float diff, float contrast) {
    float agree = 1.0 - smoothstep(EQUAL_THRESHOLD * 0.5, EQUAL_THRESHOLD, diff);
    float edge = smoothstep(EDGE_CONTRAST_THRESHOLD, EDGE_CONTRAST_THRESHOLD * 2.0, contrast);
    return agree * edge;
}

const float PARALLEL_EPSILON = 1.0e-7;

float edgeCentre(float d0, float d1, float d2, float d3) {
    float sA = d1 - d0;
    float sB = d3 - d2;
    float denom = sA - sB;
    if (abs(denom) < PARALLEL_EPSILON) {
        return 0.5;
    }

    float t = (d2 - sB - d1) / denom;

    if (t < 0.0 || t > 1.0) {
        return 0.5;
    }

    return t;
}

vec3 sampleCatmullRom(vec2 texPos1, vec2 frac, vec2 rcpSize) {
    vec2 w0 = frac * (-0.5 + frac * (1.0 - 0.5 * frac));
    vec2 w1 = 1.0 + frac * frac * (-2.5 + 1.5 * frac);
    vec2 w2 = frac * (0.5 + frac * (2.0 - 1.5 * frac));
    vec2 w3 = frac * frac * (-0.5 + 0.5 * frac);

    vec2 w12 = w1 + w2;
    vec2 offset12 = w2 / w12;

    vec2 texPos0 = (texPos1 - 1.0) * rcpSize;
    vec2 texPos3 = (texPos1 + 2.0) * rcpSize;
    vec2 texPos12 = (texPos1 + offset12) * rcpSize;

    float wA = w0.x  * w12.y;
    float wB = w12.x * w0.y;
    float wC = w12.x * w12.y;
    float wD = w3.x  * w12.y;
    float wE = w12.x * w3.y;

    vec3 result = vec3(0.0);
    result += texture(InSampler, vec2(texPos0.x,  texPos12.y)).rgb * wA;
    result += texture(InSampler, vec2(texPos12.x, texPos0.y )).rgb * wB;
    result += texture(InSampler, vec2(texPos12.x, texPos12.y)).rgb * wC;
    result += texture(InSampler, vec2(texPos3.x,  texPos12.y)).rgb * wD;
    result += texture(InSampler, vec2(texPos12.x, texPos3.y )).rgb * wE;
    return result / (wA + wB + wC + wD + wE);
}

void main() {
    vec2 scale = upscaleInfo.InputSize / upscaleInfo.OutputSize;

    vec2 pp = gl_FragCoord.xy * scale - 0.5 - upscaleInfo.JitterPix;
    vec2 fp = floor(pp);
    pp -= fp;
    ivec2 base = ivec2(fp);

    ivec2 maxCoord = ivec2(upscaleInfo.InputSize) - ivec2(1);
    vec3 f = texelFetch(InSampler, clamp(base + ivec2(0, 0), ivec2(0), maxCoord), 0).rgb;
    vec3 g = texelFetch(InSampler, clamp(base + ivec2(1, 0), ivec2(0), maxCoord), 0).rgb;
    vec3 j = texelFetch(InSampler, clamp(base + ivec2(0, 1), ivec2(0), maxCoord), 0).rgb;
    vec3 k = texelFetch(InSampler, clamp(base + ivec2(1, 1), ivec2(0), maxCoord), 0).rgb;

    float fL = luma(f);
    float gL = luma(g);
    float jL = luma(j);
    float kL = luma(k);

    vec3 top = mix(f, g, pp.x);
    vec3 bottom = mix(j, k, pp.x);
    vec3 bilinear = mix(top, bottom, pp.y);

    vec3 cmin = min(min(f, g), min(j, k));
    vec3 cmax = max(max(f, g), max(j, k));
    vec3 range = cmax - cmin;
    vec3 baseColour = bilinear;
    if (max(range.r, max(range.g, range.b)) > CUBIC_MIN_RANGE) {
        baseColour = clamp(sampleCatmullRom(fp + 0.5, pp, 1.0 / upscaleInfo.InputSize), cmin, cmax);
    }

    float halfAxis = axisHalfWidth(scale);
    float halfDiag = halfAxis * 1.41421356;
    bool hasDepth = upscaleInfo.EdgeAa.y > 0.5;

    vec3 sum = vec3(0.0);
    float wsum = 0.0;

    float diffH = abs(fL - gL) + abs(jL - kL);
    float contrastH = abs((fL + gL) - (jL + kL)) * 0.5;
    float wH = partitionWeight(diffH, contrastH);
    if (wH > 0.0) {

        float centreH = 0.5;
        if (hasDepth) {
            ivec2 col = base + ivec2(pp.x < 0.5 ? 0 : 1, 0);
            centreH = edgeCentre(
                depthAt(col + ivec2(0, -1), maxCoord),
                depthAt(col, maxCoord),
                depthAt(col + ivec2(0, 1), maxCoord),
                depthAt(col + ivec2(0, 2), maxCoord)
            );
        }

        sum += wH * mix(top, bottom, smoothstep(centreH - halfAxis, centreH + halfAxis, pp.y));
        wsum += wH;
    }

    float diffV = abs(fL - jL) + abs(gL - kL);
    float contrastV = abs((fL + jL) - (gL + kL)) * 0.5;
    float wV = partitionWeight(diffV, contrastV);
    if (wV > 0.0) {
        float centreV = 0.5;
        if (hasDepth) {
            ivec2 row = base + ivec2(0, pp.y < 0.5 ? 0 : 1);
            centreV = edgeCentre(
                depthAt(row + ivec2(-1, 0), maxCoord),
                depthAt(row, maxCoord),
                depthAt(row + ivec2(1, 0), maxCoord),
                depthAt(row + ivec2(2, 0), maxCoord)
            );
        }

        vec3 left = mix(f, j, pp.y);
        vec3 right = mix(g, k, pp.y);
        sum += wV * mix(left, right, smoothstep(centreV - halfAxis, centreV + halfAxis, pp.x));
        wsum += wV;
    }

    float diffD1 = abs(gL - jL);
    float contrastD1 = abs(fL - kL);
    float wD1 = partitionWeight(diffD1, contrastD1);
    if (wD1 > 0.0) {
        sum += wD1 * mix(f, k, smoothstep(-halfDiag, halfDiag, pp.x + pp.y - 1.0));
        wsum += wD1;
    }

    float diffD2 = abs(fL - kL);
    float contrastD2 = abs(gL - jL);
    float wD2 = partitionWeight(diffD2, contrastD2);
    if (wD2 > 0.0) {
        sum += wD2 * mix(j, g, smoothstep(-halfDiag, halfDiag, pp.x - pp.y));
        wsum += wD2;
    }

    vec3 result = (sum + max(0.0, 1.0 - wsum) * baseColour) / max(1.0, wsum);

    fragColor = vec4(result, 1.0);
}
