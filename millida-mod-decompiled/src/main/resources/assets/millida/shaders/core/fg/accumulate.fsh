#version 330

uniform sampler2D HistorySampler;

uniform sampler2D DepthSampler;

uniform sampler2D LowResSampler;

uniform sampler2D GeomPrevSampler;

uniform sampler2D GeomCurrSampler;

uniform sampler2D EntityVelSampler;

#ifdef TEXEL_SNAP
uniform sampler2D TexInfoSampler;
#endif

layout(std140) uniform AccumInfo {
    vec4 Params;

    mat4 InvViewProjCurr;
    mat4 ReprojPrev;

    vec4 DeltaCam;
    vec4 Jitter;

    vec4 LowRes;

    vec4 Kernel;

    vec4 Clamp;

    vec4 Clamp2;

    vec4 Reject;

    vec4 Entity;

    vec4 Texel;

    vec4 JitterRot;

#ifdef VOXY_DEPTH

    mat4 VoxyReproj;

    vec4 VoxyInvW;
    vec4 VoxyInfo;

#endif
} accumInfo;

#ifdef VOXY_DEPTH

uniform sampler2D VoxyDepthSampler;
#endif

layout(location = 0) out vec4 fragColor;

const float PI = 3.14159265358979;

const float GAUSS_EDGE = 0.13533528;
const float GAUSS_NORM = 1.0 / (1.0 - GAUSS_EDGE);

const float WSUM_EPS = 1e-4;

const float BOX_TENT_RADIUS = 1.5;

const float BOX_RANGE_SIGMA = 2.0;

const float BOX_MIN_EXTENT = 2.0 / 255.0;

const float REACTIVE_START_SIGMA = 5.0;
const float REACTIVE_FULL_SIGMA = 15.0;

const float REACTIVE_MIN_SIGMA = 1.0 / 255.0;

const float HAND_ALPHA_FLOOR = 0.35;

const float DITHER_LSB_LO = 0.5;
const float DITHER_LSB_HI = 2.0;

const int WRITE_PLAIN = 0;
const int WRITE_DITHER = 1;
const int WRITE_FEEDBACK = 2;

const int WRITE_DITHER_10 = 3;

const vec3 LUMA_W = vec3(0.25, 0.5, 0.25);

const float DEPTH_LOG_RANGE = 20.0;

const float DISOCC_BASE = 0.010;

const float DISOCC_SLOPE = 2.0;

const float COVER_START_REL = 0.010;
const float COVER_SLOPE = 2.0;

const float COVER_FULL_MUL = 6.0;

const float COVER_TOL_MAX = 0.25;

const float SHADE_START_SIGMA = 4.0;
const float SHADE_FULL_SIGMA = 10.0;

const float SHADE_MIN_SIGMA = 2.0 / 255.0;

const float ENTITY_WIN_MARGIN = 0.8;

const float THIN_ALPHA = 0.35;

const float SNAP_MIN_CONTRAST = 0.02;

vec3 rgb2ycocg(vec3 c) {
    return vec3(
         0.25 * c.r + 0.5 * c.g + 0.25 * c.b,
         0.5  * c.r             - 0.5  * c.b,
        -0.25 * c.r + 0.5 * c.g - 0.25 * c.b
    );
}

vec3 ycocg2rgb(vec3 c) {
    float tmp = c.x - c.z;
    return vec3(tmp + c.y, c.x + c.z, tmp - c.y);
}

vec3 clipToAABB(vec3 histY, vec3 centre, vec3 extents) {
    vec3 v = histY - centre;
    vec3 unit = abs(v / (extents + 1e-5));
    float maxUnit = max(unit.x, max(unit.y, unit.z));
    return maxUnit > 1.0 ? centre + v / maxUnit : histY;
}

float lanczos2(float x) {
    x = abs(x);
    if (x < 1e-4) {
        return 1.0;
    }
    if (x >= 2.0) {
        return 0.0;
    }

    float pix = PI * x;
    return (sin(pix) / pix) * (sin(pix * 0.5) / (pix * 0.5));
}

float catmullRom(float x) {

    x = abs(x);
    float x2 = x * x;
    if (x < 1.0) {
        return (1.5 * x - 2.5) * x2 + 1.0;
    }

    return ((-0.5 * x + 2.5) * x - 4.0) * x + 2.0;
}

float kernelWeight(float t, float shape) {
    if (abs(t) >= 1.0) {
        return 0.0;
    }
    if (shape < 0.5) {

        return (exp(-2.0 * t * t) - GAUSS_EDGE) * GAUSS_NORM;
    }
    if (shape < 1.5) {

        return lanczos2(t * 2.0);
    }

    return catmullRom(t * 2.0);
}

vec3 wideReconstruction(ivec2 blockBase, ivec2 maxCoord, vec2 pLow, vec2 jitterPix, vec2 rcpScale, float fallbackWidth) {
    vec2 tStep = rcpScale / fallbackWidth;
    vec2 tBase = (vec2(blockBase) + 0.5 + jitterPix - pLow) * tStep;

    float wx[3];
    float wy[3];
    int cx[3];
    int cy[3];
    for (int k = 0; k < 3; k++) {
        wx[k] = kernelWeight(tBase.x + float(k) * tStep.x, 0.0);
        wy[k] = kernelWeight(tBase.y + float(k) * tStep.y, 0.0);
        cx[k] = clamp(blockBase.x + k, 0, maxCoord.x);
        cy[k] = clamp(blockBase.y + k, 0, maxCoord.y);
    }

    vec3 acc = vec3(0.0);
    float wsum = 0.0;
    for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
            vec3 c = texelFetch(LowResSampler, ivec2(cx[i], cy[j]), 0).rgb;
            float w = wx[i] * wy[j];
            acc += c * w;
            wsum += w;
        }
    }

    return acc / max(wsum, WSUM_EPS);
}

vec4 sampleHistoryCatmullRom(sampler2D tex, vec2 uv, vec2 texSize, vec2 rcpTexSize) {
    vec2 samplePos = uv * texSize;
    vec2 texPos1 = floor(samplePos - 0.5) + 0.5;
    vec2 f = samplePos - texPos1;

    if (all(lessThan(abs(f), vec2(1.0e-4)))) {
        return textureLod(tex, texPos1 * rcpTexSize, 0.0);
    }

    vec2 w0 = f * (-0.5 + f * (1.0 - 0.5 * f));
    vec2 w1 = 1.0 + f * f * (-2.5 + 1.5 * f);
    vec2 w2 = f * (0.5 + f * (2.0 - 1.5 * f));
    vec2 w3 = f * f * (-0.5 + 0.5 * f);

    vec2 w12 = w1 + w2;
    vec2 offset12 = w2 / w12;

    vec2 texPos0 = (texPos1 - 1.0) * rcpTexSize;
    vec2 texPos3 = (texPos1 + 2.0) * rcpTexSize;
    vec2 texPos12 = (texPos1 + offset12) * rcpTexSize;

    float wA = w0.x  * w12.y;
    float wB = w12.x * w0.y;
    float wC = w12.x * w12.y;
    float wD = w3.x  * w12.y;
    float wE = w12.x * w3.y;

    vec4 result = vec4(0.0);
    result += textureLod(tex, vec2(texPos0.x,  texPos12.y), 0.0) * wA;
    result += textureLod(tex, vec2(texPos12.x, texPos0.y ), 0.0) * wB;
    result += textureLod(tex, vec2(texPos12.x, texPos12.y), 0.0) * wC;
    result += textureLod(tex, vec2(texPos3.x,  texPos12.y), 0.0) * wD;
    result += textureLod(tex, vec2(texPos12.x, texPos3.y ), 0.0) * wE;
    return result / (wA + wB + wC + wD + wE);
}

float flipDepth(float d) {
    return accumInfo.Entity.w > 0.5 ? 1.0 - d : d;
}

float depthToNdcZ(float rawDepth) {
    return accumInfo.Jitter.w > 0.5 ? rawDepth : rawDepth * 2.0 - 1.0;
}

float ndcZToDepth(float ndcZ) {
    return accumInfo.Jitter.w > 0.5 ? ndcZ : ndcZ * 0.5 + 0.5;
}

float linearDepth(float d) {
    return 1.0 / (1.0 - min(d, 0.999999));
}

vec2 jitterAt(vec2 ndc, vec2 j) {
    vec2 m = accumInfo.JitterRot.xy;
    if (m.x <= 0.0) {
        return j;
    }

    vec2 t = ndc / m;
    return j + m * t * dot(j / m, t);
}

float unpackDepth16(vec2 p) {
    float v = floor(p.x * 255.0 + 0.5) * 256.0 + floor(p.y * 255.0 + 0.5);
    return exp2(v * (1.0 / 65535.0) * DEPTH_LOG_RANGE);
}

void unpackGeomCode(float a, out int code, out float slope) {
    int v = int(a * 255.0 + 0.5) / 2;
    code = v - (v / 10) * 10;
    float s = float(v / 10) * (1.0 / 11.0);
    slope = s * s;
}

bool geomThin(float a) {
    return (int(a * 255.0 + 0.5) & 1) != 0;
}

vec3 hash33(vec2 p, vec2 seed) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yxz + 33.33 + seed.x * 137.0 + seed.y * 271.0);
    return fract((p3.xxy + p3.yxx) * p3.zyx);
}

void main() {
    vec2 size = accumInfo.Params.xy;
    vec2 rcpSize = 1.0 / size;
    vec2 uv = gl_FragCoord.xy * rcpSize;

    vec2 lowSize = accumInfo.LowRes.xy;

    float handMax = accumInfo.Jitter.z;
    float centreDepth = flipDepth(textureLod(DepthSampler, uv, 0.0).r);
    bool isHand = centreDepth < handMax;

    vec2 jitterPix = isHand && accumInfo.Kernel.w > 0.5
        ? vec2(0.0)
        : (accumInfo.JitterRot.x > 0.0 ? jitterAt(uv * 2.0 - 1.0, accumInfo.Jitter.xy) * lowSize * 0.5 : accumInfo.LowRes.zw);
    vec2 scale = lowSize / size;

    vec2 pLow = gl_FragCoord.xy * scale;

    vec2 anchor = pLow - jitterPix - 0.5;
    ivec2 base = ivec2(floor(anchor)) - 1;
    vec2 frac = anchor - floor(anchor);

    float width = accumInfo.Kernel.y;
    float shape = accumInfo.Kernel.x;

    bool negativeLobes = shape >= 0.5;

    ivec2 lo3 = ivec2(step(vec2(0.5), frac));
    ivec2 maxCoord = ivec2(lowSize) - ivec2(1);

    float fallbackWidth = accumInfo.Clamp2.w;
    vec2 rcpScale = 1.0 / scale;

    vec3 acc = vec3(0.0);
    float wsum = 0.0;
    vec3 rgbLo = vec3(1e6);
    vec3 rgbHi = vec3(-1e6);
    vec3 moment1 = vec3(0.0);
    vec3 moment2 = vec3(0.0);
    float boxWsum = 0.0;

    ivec2 blockBase = base + lo3;

    vec2 dBase = vec2(blockBase) + 0.5 + jitterPix - pLow;

    vec2 tStep = rcpScale / width;
    vec2 tBase = dBase * tStep;

    float tentX[3];
    float tentY[3];
    int cx[3];
    int cy[3];
    for (int k = 0; k < 3; k++) {

        tentX[k] = max(0.0, 1.0 - abs((dBase.x + float(k)) * (1.0 / BOX_TENT_RADIUS)));
        tentY[k] = max(0.0, 1.0 - abs((dBase.y + float(k)) * (1.0 / BOX_TENT_RADIUS)));
        cx[k] = clamp(blockBase.x + k, 0, maxCoord.x);
        cy[k] = clamp(blockBase.y + k, 0, maxCoord.y);
    }

    float kx[3];
    float ky[3];
    for (int k = 0; k < 3; k++) {

        kx[k] = kernelWeight(tBase.x + float(k) * tStep.x, shape);
        ky[k] = kernelWeight(tBase.y + float(k) * tStep.y, shape);
    }

    vec3 tapCentre = vec3(0.0);

    vec3 lumaCross = vec3(0.0);

    for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
            vec3 c = texelFetch(LowResSampler, ivec2(cx[i], cy[j]), 0).rgb;

            bool centre = i == 1 && j == 1;
            bool axial = (i == 1) != (j == 1);
            lumaCross += c * (centre ? 2.0 : (axial ? 1.0 : 0.0));
            if (centre) {
                tapCentre = c;
            }

            float w = kx[i] * ky[j];
            acc += c * w;
            wsum += w;

            float wb = tentX[i] * tentY[j];

            vec3 y = rgb2ycocg(c);
            moment1 += y * wb;
            moment2 += y * y * wb;
            boxWsum += wb;

            if (negativeLobes) {
                rgbLo = min(rgbLo, c);
                rgbHi = max(rgbHi, c);
            }
        }
    }

    float lumaCurr = dot(lumaCross * (1.0 / 6.0), LUMA_W);

    float cover = wsum;
    if (negativeLobes) {
        float cx = 0.0;
        float cy = 0.0;
        for (int k = 0; k < 3; k++) {
            cx += kernelWeight(tBase.x + float(k) * tStep.x, 0.0);
            cy += kernelWeight(tBase.y + float(k) * tStep.y, 0.0);
        }

        cover = cx * cy;
    }

    vec3 fresh = abs(wsum) > WSUM_EPS ? acc / wsum : tapCentre;

    if (negativeLobes) {
        fresh = clamp(fresh, rgbLo, rgbHi);
    }

    bool noHistory = accumInfo.Params.w < 0.5;

    vec2 mv = vec2(0.0);
    bool cameraStatic = accumInfo.Params.z > 0.5;

    float expectedLin = 0.0;
    float depthSlope = 0.0;

    float dilatedCurrLin = 0.0;

    int texelFlags = int(accumInfo.Texel.w + 0.5);
#ifdef TEXEL_SNAP
    int tinfo = (texelFlags & 1) != 0 ? int(texelFetch(TexInfoSampler, ivec2(cx[1], cy[1]), 0).r * 255.0 + 0.5) : 0;
    if ((tinfo & 3) != 0 && !isHand && dot(rgbHi - rgbLo, LUMA_W) > SNAP_MIN_CONTRAST) {
        int ax = (tinfo & 3) - 1;

        vec3 nAx = vec3(equal(ivec3(ax), ivec3(0, 1, 2)));
        vec3 tA = ax == 0 ? vec3(0.0, 0.0, 1.0) : vec3(1.0, 0.0, 0.0);
        vec3 tB = ax == 1 ? vec3(0.0, 0.0, 1.0) : vec3(0.0, 1.0, 0.0);
        vec3 camFrac = accumInfo.Texel.xyz;
        float zN = depthToNdcZ(texelFetch(DepthSampler, ivec2(cx[1], cy[1]), 0).r);
        mat4 inv = accumInfo.InvViewProjCurr;
        vec4 hO = inv[3] + inv[2] * zN;
        vec4 dN = inv[2] * (depthToNdcZ(flipDepth(0.0)) - zN);
        vec2 ndcStep = 2.0 / lowSize;

        vec2 snapJitter = jitterAt((vec2(cx[1], cy[1]) + 0.5) * ndcStep - 1.0, accumInfo.Jitter.xy);
        vec2 ndcC = (vec2(cx[1], cy[1]) + 0.5) * ndcStep - 1.0 + snapJitter;
        vec4 hC = hO + inv[0] * ndcC.x + inv[1] * ndcC.y;
        float cF = dot(camFrac, nAx);
        float planeW = floor((dot(hC.xyz, nAx) / hC.w + cF) * 16.0 + 0.5) * (1.0 / 16.0) - cF;
        vec4 piV = vec4(nAx, -planeW);
        float k = dot(piV, dN);
        if (abs(k) > 1.0e-9) {
            vec4 dNk = dN * (1.0 / k);
            vec4 x0 = hO - dNk * dot(piV, hO);
            vec4 xX = inv[0] - dNk * dot(piV, inv[0]);
            vec4 xY = inv[1] - dNk * dot(piV, inv[1]);
            vec4 uS = vec4(tA, dot(camFrac, tA)) * 16.0;
            vec4 uT = vec4(tB, dot(camFrac, tB)) * 16.0;

            vec3 r0 = vec3(dot(uS, x0), dot(uT, x0), x0.w);
            vec3 rX = vec3(dot(uS, xX), dot(uT, xX), xX.w);
            vec3 rY = vec3(dot(uS, xY), dot(uT, xY), xY.w);
            vec2 ndcP = uv * 2.0 - 1.0;
            vec3 q0 = r0 + rX * ndcP.x + rY * ndcP.y;
            vec3 qX = q0 + rX * (2.0 * rcpSize.x);
            vec3 qY = q0 + rY * (2.0 * rcpSize.y);
            vec2 st0 = q0.xy / q0.z;
            vec2 e = 0.5 * (abs(qX.xy / qX.z - st0) + abs(qY.xy / qY.z - st0));
            if (e.x < 0.5 && e.y < 0.5) {
                vec2 cellLo = floor(st0 - e);

                vec2 cov0 = clamp((cellLo + 1.0 - (st0 - e)) / max(2.0 * e, vec2(1.0e-6)), 0.0, 1.0);
                vec4 bin00 = vec4(0.0);
                vec4 bin10 = vec4(0.0);
                vec4 bin01 = vec4(0.0);
                vec4 bin11 = vec4(0.0);
                vec3 qBase = r0 + rX * (snapJitter.x - 1.0) + rY * (snapJitter.y - 1.0);
                for (int j = 0; j < 3; j++) {
                    vec3 qRow = qBase + rY * ((float(cy[j]) + 0.5) * ndcStep.y);
                    for (int i = 0; i < 3; i++) {
                        vec3 qT = qRow + rX * ((float(cx[i]) + 0.5) * ndcStep.x);

                        vec2 off = qT.xy - cellLo * qT.z;
                        vec2 in0 = vec2(greaterThanEqual(off, vec2(0.0))) * vec2(lessThan(off, vec2(qT.z)));
                        vec2 in1 = vec2(greaterThanEqual(off, vec2(qT.z))) * vec2(lessThan(off, vec2(2.0 * qT.z)));
                        vec4 c = vec4(texelFetch(LowResSampler, ivec2(cx[i], cy[j]), 0).rgb, 1.0)
                               * (max(kx[i] * ky[j], 0.0) + 1.0e-3);
                        bin00 += c * (in0.x * in0.y);
                        bin10 += c * (in1.x * in0.y);
                        bin01 += c * (in0.x * in1.y);
                        bin11 += c * (in1.x * in1.y);
                    }
                }
                vec3 v00 = bin00.w > 0.0 ? bin00.rgb / bin00.w : fresh;
                vec3 v10 = bin10.w > 0.0 ? bin10.rgb / bin10.w : fresh;
                vec3 v01 = bin01.w > 0.0 ? bin01.rgb / bin01.w : fresh;
                vec3 v11 = bin11.w > 0.0 ? bin11.rgb / bin11.w : fresh;
                fresh = mix(mix(v00, v10, 1.0 - cov0.x), mix(v01, v11, 1.0 - cov0.x), 1.0 - cov0.y);
            }
        }
    }
#endif

    bool geomCurrValid = accumInfo.Entity.z > 0.5;
    vec4 geomCurr = geomCurrValid ? textureLod(GeomCurrSampler, uv, 0.0) : vec4(0.0);

    int currCode = 4 + 1;
    if (geomCurrValid) {
        unpackGeomCode(geomCurr.a, currCode, depthSlope);
    }
    bool reproject = !noHistory && !cameraStatic && accumInfo.DeltaCam.w >= 0.5 && !isHand;

    if (reproject) {
        vec2 rcpDepthSize = 1.0 / lowSize;
        float depth = centreDepth;
        vec2 depthOffset = vec2(0.0);

        if (geomCurrValid) {
            int winner = currCode > 0 ? currCode - 1 : 4;
            if (winner != 4) {
                depthOffset = vec2(float(winner - (winner / 3) * 3) - 1.0, float(winner / 3) - 1.0);
                depth = flipDepth(textureLod(DepthSampler, uv + depthOffset * rcpDepthSize, 0.0).r);
            }
        } else {
            float dLeft  = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2(-1,  0)).r);
            float dRight = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2( 1,  0)).r);
            float dUp    = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2( 0, -1)).r);
            float dDown  = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2( 0,  1)).r);
            float dS;
            dS = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2(-1, -1)).r); if (dS < depth && dS >= handMax) { depth = dS; depthOffset = vec2(-1.0, -1.0); }
            if (dUp    < depth && dUp    >= handMax) { depth = dUp;    depthOffset = vec2( 0.0, -1.0); }
            dS = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2( 1, -1)).r); if (dS < depth && dS >= handMax) { depth = dS; depthOffset = vec2( 1.0, -1.0); }
            if (dLeft  < depth && dLeft  >= handMax) { depth = dLeft;  depthOffset = vec2(-1.0,  0.0); }
            if (dRight < depth && dRight >= handMax) { depth = dRight; depthOffset = vec2( 1.0,  0.0); }
            dS = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2(-1,  1)).r); if (dS < depth && dS >= handMax) { depth = dS; depthOffset = vec2(-1.0,  1.0); }
            if (dDown  < depth && dDown  >= handMax) { depth = dDown;  depthOffset = vec2( 0.0,  1.0); }
            dS = flipDepth(textureLodOffset(DepthSampler, uv, 0.0, ivec2( 1,  1)).r); if (dS < depth && dS >= handMax) { depth = dS; depthOffset = vec2( 1.0,  1.0); }

            float linCentre = linearDepth(centreDepth);
            float gx = min(abs(linearDepth(dRight) - linCentre), abs(linCentre - linearDepth(dLeft)));
            float gy = min(abs(linearDepth(dDown) - linCentre), abs(linCentre - linearDepth(dUp)));
            depthSlope = max(gx, gy) / max(linCentre, 1.0e-4);
        }

        dilatedCurrLin = linearDepth(depth);

        vec2 dilatedUv = uv + depthOffset * rcpDepthSize;

#ifdef VOXY_DEPTH

        bool voxyHandled = false;
        if (accumInfo.VoxyInfo.y > 0.5 && depth > 0.9999995) {

            int bits = int(accumInfo.VoxyInfo.x + 0.5);
            bool vzo = (bits & 1) != 0;
            bool vrev = (bits & 2) != 0;
            vec2 vUv = uv;
            float vRaw = textureLod(VoxyDepthSampler, uv, 0.0).r;
            float vBest = vrev ? 1.0 - vRaw : vRaw;
            for (int k = 0; k < 4; k++) {
                vec2 o = vec2(k == 0 ? 1.0 : k == 1 ? -1.0 : 0.0, k == 2 ? 1.0 : k == 3 ? -1.0 : 0.0);
                vec2 u2 = uv + o * rcpDepthSize;
                float r2 = textureLod(VoxyDepthSampler, u2, 0.0).r;
                float c2 = vrev ? 1.0 - r2 : r2;
                if (c2 < vBest) {
                    vBest = c2;
                    vRaw = r2;
                    vUv = u2;
                }
            }

            if (vBest < 0.99999) {
                vec4 ndcH = vec4(vUv * 2.0 - 1.0, vzo ? vRaw : vRaw * 2.0 - 1.0, 1.0);
                vec4 prevClip = accumInfo.VoxyReproj * ndcH;
                float posW = dot(accumInfo.VoxyInvW, ndcH);
                if (prevClip.w * posW > 0.0) {
                    vec2 prevUnjittered = (prevClip.xy / prevClip.w) * 0.5 + 0.5;
                    vec2 currUnjittered = vUv + jitterAt(vUv * 2.0 - 1.0, accumInfo.VoxyInfo.zw) * 0.5;
                    mv = currUnjittered - prevUnjittered;
                }
                voxyHandled = true;
            }
        }

        if (!voxyHandled)
#endif
        {
            depth = min(depth, 0.999999);

            vec2 dilatedJitter = jitterAt(dilatedUv * 2.0 - 1.0, accumInfo.Jitter.xy);
            vec2 ndcXY = dilatedUv * 2.0 - 1.0 + dilatedJitter;

            float ndcZ = depthToNdcZ(flipDepth(depth));

            vec4 ndcH = vec4(ndcXY, ndcZ, 1.0);
            vec4 prevClip = accumInfo.ReprojPrev * ndcH;
            mat4 invCurr = accumInfo.InvViewProjCurr;
            float posW = invCurr[0].w * ndcH.x + invCurr[1].w * ndcH.y + invCurr[2].w * ndcH.z + invCurr[3].w;
            if (prevClip.w * posW > 0.0) {
                vec2 prevUnjittered = (prevClip.xy / prevClip.w) * 0.5 + 0.5;
                vec2 currUnjittered = dilatedUv + dilatedJitter * 0.5;
                mv = currUnjittered - prevUnjittered;

                expectedLin = linearDepth(flipDepth(ndcZToDepth(prevClip.z / prevClip.w)));
            }
        }
    }

    if (accumInfo.Entity.x > 0.5 && reproject) {
        vec4 ev = textureLod(EntityVelSampler, uv, 0.0);

        if (any(greaterThan(ev, vec4(0.0)))) {
            float range = accumInfo.Entity.y;
            vec2 unit = vec2(
                dot(ev.rg, vec2(255.0 * 256.0, 255.0)) * (1.0 / 65535.0),
                dot(ev.ba, vec2(255.0 * 256.0, 255.0)) * (1.0 / 65535.0)
            );
            vec2 mvEntity = (unit * 2.0 - 1.0) * range;

            float meanY = moment1.x / max(boxWsum, 1e-5);
            float errCam = abs(rgb2ycocg(textureLod(HistorySampler, uv - mv, 0.0).rgb).x - meanY);
            float errEnt = abs(rgb2ycocg(textureLod(HistorySampler, uv - mvEntity, 0.0).rgb).x - meanY);
            if (errEnt < errCam * ENTITY_WIN_MARGIN) {
                mv = mvEntity;
                expectedLin = 0.0;
            }
        }
    }

    vec2 prevUv = uv - mv;

    float disocclusion = 0.0;
    float coverFlicker = 0.0;
    float lumaPrev = -1.0;
    bool geomValid = accumInfo.Reject.z > 0.5 && !noHistory;

    bool prevThin = false;
    if (geomValid) {
        vec2 prevUvClamped = clamp(prevUv, vec2(0.0), vec2(1.0));
        vec4 geom = textureLod(GeomPrevSampler, prevUvClamped, 0.0);
        prevThin = geomThin(geom.a);

        int prevCode;
        float prevSlopeUnused;
        unpackGeomCode(geom.a, prevCode, prevSlopeUnused);
        bool prevWasHand = prevCode == 0;

        if (prevWasHand != isHand) {
            disocclusion = accumInfo.Reject.x;
        } else if (!prevWasHand) {
            lumaPrev = geom.b;

            float prevRawLin = unpackDepth16(geom.rg);
            if (accumInfo.Reject.x > 0.0 && expectedLin > 0.0) {

                float prevLin = prevRawLin;
                int prevWinner = prevCode - 1;
                if (prevWinner != 4) {
                    vec2 off = vec2(float(prevWinner - (prevWinner / 3) * 3) - 1.0, float(prevWinner / 3) - 1.0);
                    prevLin = unpackDepth16(textureLod(
                        GeomPrevSampler,
                        clamp(prevUvClamped + off / lowSize, vec2(0.0), vec2(1.0)),
                        0.0).rg);
                }
                float rel = (expectedLin - prevLin) / max(expectedLin, 1.0e-4);
                float tol = DISOCC_BASE + DISOCC_SLOPE * depthSlope;
                disocclusion = accumInfo.Reject.x * smoothstep(tol, tol * 3.0, rel);
            }

            if (accumInfo.Reject.w > 0.0) {

                float refRaw = linearDepth(centreDepth)
                             + (expectedLin > 0.0 ? expectedLin - dilatedCurrLin : 0.0);
                float rel = abs(refRaw - prevRawLin) / max(max(refRaw, prevRawLin), 1.0e-4);

                float tol = min(COVER_START_REL + COVER_SLOPE * depthSlope, COVER_TOL_MAX);
                coverFlicker = accumInfo.Reject.w * smoothstep(tol, tol * COVER_FULL_MUL, rel);
            }
        }
    }

    bool offScreen = any(lessThan(prevUv, vec2(0.0))) || any(greaterThan(prevUv, vec2(1.0)));

    bool noWeight = !(cover > WSUM_EPS);

    if (noHistory || offScreen || noWeight || disocclusion > 0.0) {
        vec3 wide = wideReconstruction(blockBase, maxCoord, pLow, jitterPix, rcpScale, fallbackWidth);
        if (noHistory || offScreen) {

            fragColor = vec4(wide, 0.5);
            return;
        }

        fresh = noWeight ? wide : mix(fresh, wide, disocclusion);
    }

    vec4 histSample = sampleHistoryCatmullRom(HistorySampler, prevUv, size, rcpSize);
    vec3 hist = histSample.rgb;

    float motionPx = length(mv * size);
    float motionFull = accumInfo.Clamp.z * max(accumInfo.Clamp2.y, 0.05);
    float motionRamp = smoothstep(0.0, motionFull, motionPx);
    float clipGamma = mix(accumInfo.Clamp.x, accumInfo.Clamp.y, motionRamp);

    float rcpBoxWsum = 1.0 / max(boxWsum, 1e-5);
    moment1 *= rcpBoxWsum;
    moment2 *= rcpBoxWsum;

    if ((texelFlags & 4) != 0 && lumaPrev >= 0.0) {
        float wPrev = tentX[1] * tentY[1];
        float f = wPrev / (boxWsum + wPrev);
        moment1.x = mix(moment1.x, lumaPrev, f);
        moment2.x = mix(moment2.x, lumaPrev * lumaPrev, f);
    }

    vec3 stddev = sqrt(max(moment2 - moment1 * moment1, vec3(0.0)));

    vec3 boxCentre = moment1;
    vec3 boxExtents = max(stddev * (BOX_RANGE_SIGMA + max(clipGamma - 1.0, 0.0)), vec3(BOX_MIN_EXTENT));
    vec3 histY = rgb2ycocg(hist);
    vec3 histClipped = ycocg2rgb(clipToAABB(histY, boxCentre, boxExtents));

    vec3 reactUnit = abs(histY - boxCentre) / max(stddev, vec3(REACTIVE_MIN_SIGMA));
    float reactive = smoothstep(REACTIVE_START_SIGMA, REACTIVE_FULL_SIGMA, max(reactUnit.x, max(reactUnit.y, reactUnit.z)));

    if (accumInfo.Reject.y > 0.0 && lumaPrev >= 0.0) {
        float shadeUnit = abs(lumaCurr - lumaPrev) / max(stddev.x, SHADE_MIN_SIGMA);
        float shadeReact = smoothstep(SHADE_START_SIGMA, SHADE_FULL_SIGMA, shadeUnit);
        reactive = max(reactive, accumInfo.Reject.y * shadeReact);
    }

    reactive = max(reactive, coverFlicker);

    float clampStrength = mix(accumInfo.Clamp2.x, 1.0, max(max(motionRamp, reactive), disocclusion));
    hist = mix(hist, histClipped, clampStrength);

    float strength = accumInfo.Kernel.z * mix(1.0, max(accumInfo.Clamp2.z, 0.05), motionRamp);

    float wsumPositive = max(wsum, 0.0);
    float alpha = wsumPositive / (wsumPositive + strength);

    float frameScale = accumInfo.Clamp2.y;
    float alphaRef = alpha;
    if (frameScale > 0.0) {
        alpha = 1.0 - pow(max(1.0 - alpha, 0.0), frameScale);
    }

    float stillScale = accumInfo.JitterRot.z;
    if (stillScale > 0.0 && frameScale > stillScale) {
        float alphaStill = 1.0 - pow(max(1.0 - alphaRef, 0.0), stillScale);
        alpha = mix(alphaStill, alpha, max(motionRamp, reactive));
    }

    if ((texelFlags & 2) != 0 && !isHand) {
        bool thin = prevThin || (geomCurrValid && geomThin(geomCurr.a));
        if (thin) {
            alpha *= mix(THIN_ALPHA, 1.0, max(motionRamp, reactive));
        }
    }

    alpha = mix(alpha, 1.0, disocclusion);

    if (isHand) {
        alpha = max(alpha, HAND_ALPHA_FLOOR);
    }

    vec3 result = mix(hist, fresh, alpha);

#ifdef DEBUG_HISTORY
    {

        float frameDelta = lumaPrev >= 0.0 ? min(abs(lumaCurr - lumaPrev) * 8.0, 1.0) : 0.0;
        fragColor = isHand ? vec4(1.0, 0.0, 1.0, 0.5) : vec4(min(alpha * 4.0, 1.0), reactive, frameDelta, 0.5);
        return;
    }
#endif

    int writeMode = int(accumInfo.Clamp.w + 0.5);
    float residual = 0.5;
    if (writeMode == WRITE_FEEDBACK) {

        float carry = clamp((histSample.a - 0.5) * (1.0 / 255.0), -1.0 / 255.0, 1.0 / 255.0);
        result += carry * (1.0 - disocclusion);

        vec3 clamped = clamp(result, 0.0, 1.0);
        vec3 stored = floor(clamped * 255.0 + 0.5) * (1.0 / 255.0);
        float e = dot(clamped, LUMA_W) - dot(stored, LUMA_W);
        residual = clamp(0.5 + e * 255.0, 0.0, 1.0);
    } else if (writeMode == WRITE_DITHER || writeMode == WRITE_DITHER_10) {

        float levels = writeMode == WRITE_DITHER_10 ? 1023.0 : 255.0;
        float incrementLsb = alpha * stddev.x * levels;
        float ditherGain = 1.0 - smoothstep(DITHER_LSB_LO, DITHER_LSB_HI, incrementLsb);
        if (ditherGain > 0.0) {
            vec3 tpdf = hash33(gl_FragCoord.xy, accumInfo.Jitter.xy)
                      - hash33(gl_FragCoord.xy + 71.3, accumInfo.Jitter.yx + 0.37);
            result += tpdf * (ditherGain / levels);
        }
    }

    fragColor = vec4(result, residual);
}
