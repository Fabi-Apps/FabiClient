#version 330

uniform sampler2D InSampler;

#ifdef TEXEL_SNAP
#define DEPTH_EDGES
#endif

#ifdef DEPTH_EDGES
uniform sampler2D DepthSampler;
#endif
#ifdef TEXEL_SNAP
uniform sampler2D TexInfoSampler;
#endif

layout(std140) uniform ClassicInfo {
    mat4 InvViewProj;
    vec4 Sizes;
    vec4 Params;

    vec4 CamFrac;
} info;

layout(location = 0) out vec4 fragColor;

const float SIL_RATIO = 1.1;

float luma2(vec3 c) {
    return c.b * 0.5 + (c.r * 0.5 + c.g);
}

float depthToNdcZ(float raw) {
    return info.Params.y > 0.5 ? raw : raw * 2.0 - 1.0;
}

vec3 cubicSharp(vec2 uv, vec2 lowSize) {
    vec2 pos = uv * lowSize;
    vec2 tc = floor(pos - 0.5) + 0.5;
    vec2 f = pos - tc;
    ivec2 i0 = ivec2(tc - 0.5);
    ivec2 maxCoord = ivec2(lowSize) - 1;
    vec3 p00 = texelFetch(InSampler, clamp(i0, ivec2(0), maxCoord), 0).rgb;
    vec3 p10 = texelFetch(InSampler, clamp(i0 + ivec2(1, 0), ivec2(0), maxCoord), 0).rgb;
    vec3 p01 = texelFetch(InSampler, clamp(i0 + ivec2(0, 1), ivec2(0), maxCoord), 0).rgb;
    vec3 p11 = texelFetch(InSampler, clamp(i0 + ivec2(1, 1), ivec2(0), maxCoord), 0).rgb;
    vec3 bil = mix(mix(p00, p10, f.x), mix(p01, p11, f.x), f.y);

#ifdef DEPTH_EDGES

    vec4 raw = vec4(
        texelFetch(DepthSampler, clamp(i0, ivec2(0), maxCoord), 0).r,
        texelFetch(DepthSampler, clamp(i0 + ivec2(1, 0), ivec2(0), maxCoord), 0).r,
        texelFetch(DepthSampler, clamp(i0 + ivec2(0, 1), ivec2(0), maxCoord), 0).r,
        texelFetch(DepthSampler, clamp(i0 + ivec2(1, 1), ivec2(0), maxCoord), 0).r
    );
    vec4 ndcZ = info.Params.y > 0.5 ? raw : raw * 2.0 - 1.0;
    vec4 dist = 1.0 / max(abs(info.InvViewProj[2].w * ndcZ + info.InvViewProj[3].w), vec4(1.0e-12));
    float nearD = min(min(dist.x, dist.y), min(dist.z, dist.w));
    float farD = max(max(dist.x, dist.y), max(dist.z, dist.w));
    if (farD > nearD * SIL_RATIO) {
        return bil;
    }
#endif

    vec2 w0 = f * (-0.5 + f * (1.0 - 0.5 * f));
    vec2 w1 = 1.0 + f * f * (-2.5 + 1.5 * f);
    vec2 w2 = f * (0.5 + f * (2.0 - 1.5 * f));
    vec2 w3 = f * f * (-0.5 + 0.5 * f);
    vec2 w12 = w1 + w2;
    vec2 t12 = (tc + w2 / w12) / lowSize;
    vec2 t0 = (tc - 1.0) / lowSize;
    vec2 t3 = (tc + 2.0) / lowSize;
    float a0 = w12.x * w0.y;
    float a1 = w0.x * w12.y;
    float a2 = w12.x * w12.y;
    float a3 = w3.x * w12.y;
    float a4 = w12.x * w3.y;
    vec3 c = (textureLod(InSampler, vec2(t12.x, t0.y), 0.0).rgb * a0
            + textureLod(InSampler, vec2(t0.x, t12.y), 0.0).rgb * a1
            + textureLod(InSampler, t12, 0.0).rgb * a2
            + textureLod(InSampler, vec2(t3.x, t12.y), 0.0).rgb * a3
            + textureLod(InSampler, vec2(t12.x, t3.y), 0.0).rgb * a4) / (a0 + a1 + a2 + a3 + a4);

    vec3 lo = min(min(p00, p10), min(p01, p11));
    vec3 hi = max(max(p00, p10), max(p01, p11));
    float dead = info.CamFrac.w;
    float range = luma2(hi) - luma2(lo);
    float k = info.Params.w * (dead > 0.0 ? smoothstep(dead * 0.5, dead * 1.5, range) : 1.0);
    c += (c - bil) * k;
    return clamp(c, lo, hi);
}

void main() {
    vec2 lowSize = info.Sizes.xy;
    vec2 outSize = info.Sizes.zw;
    vec2 uv = gl_FragCoord.xy / outSize;

#ifdef TEXEL_SNAP

    vec2 scale = lowSize / outSize;
    vec2 anchor = gl_FragCoord.xy * scale - 0.5;
    vec2 fl = floor(anchor);
    ivec2 blockBase = ivec2(fl) - 1 + ivec2(step(vec2(0.5), anchor - fl));
    ivec2 maxCoord = ivec2(lowSize) - ivec2(1);
    ivec2 centre = clamp(blockBase + 1, ivec2(0), maxCoord);

    int tinfo = int(texelFetch(TexInfoSampler, centre, 0).r * 255.0 + 0.5);
    if ((tinfo & 3) != 0) {
        int ax = (tinfo & 3) - 1;
        vec3 nAx = vec3(equal(ivec3(ax), ivec3(0, 1, 2)));
        vec3 tA = ax == 0 ? vec3(0.0, 0.0, 1.0) : vec3(1.0, 0.0, 0.0);
        vec3 tB = ax == 1 ? vec3(0.0, 0.0, 1.0) : vec3(0.0, 1.0, 0.0);
        vec3 camFrac = info.CamFrac.xyz;
        mat4 inv = info.InvViewProj;
        float zN = depthToNdcZ(texelFetch(DepthSampler, centre, 0).r);
        vec4 hO = inv[3] + inv[2] * zN;
        float nearRaw = info.Params.x > 0.5 ? 1.0 : 0.0;
        vec4 dN = inv[2] * (depthToNdcZ(nearRaw) - zN);
        vec2 ndcStep = 2.0 / lowSize;
        vec2 ndcC = (vec2(centre) + 0.5) * ndcStep - 1.0;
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
            vec3 qX = q0 + rX * (2.0 / outSize.x);
            vec3 qY = q0 + rY * (2.0 / outSize.y);
            vec2 st0 = q0.xy / q0.z;
            vec2 e = 0.5 * (abs(qX.xy / qX.z - st0) + abs(qY.xy / qY.z - st0));

            vec2 eMax = min(vec2(0.5), 0.5 * scale / max(info.Params.z, 1.0e-3));
            if (e.x < eMax.x && e.y < eMax.y) {
                vec2 cellLo = floor(st0 - e);
                vec2 cov0 = clamp((cellLo + 1.0 - (st0 - e)) / max(2.0 * e, vec2(1.0e-6)), 0.0, 1.0);
                vec4 bin00 = vec4(0.0);
                vec4 bin10 = vec4(0.0);
                vec4 bin01 = vec4(0.0);
                vec4 bin11 = vec4(0.0);
                vec2 pLow = gl_FragCoord.xy * scale;
                for (int j = 0; j < 3; j++) {
                    int ty = clamp(blockBase.y + j, 0, maxCoord.y);
                    float wy = max(1.0 - abs(float(ty) + 0.5 - pLow.y) * (1.0 / 1.5), 0.0);
                    vec3 qRow = r0 - rX + rY * ((float(ty) + 0.5) * ndcStep.y - 1.0);
                    for (int i = 0; i < 3; i++) {
                        int tx = clamp(blockBase.x + i, 0, maxCoord.x);
                        float wx = max(1.0 - abs(float(tx) + 0.5 - pLow.x) * (1.0 / 1.5), 0.0);
                        vec3 qT = qRow + rX * ((float(tx) + 0.5) * ndcStep.x);

                        vec2 off = qT.xy - cellLo * qT.z;
                        vec2 in0 = vec2(greaterThanEqual(off, vec2(0.0))) * vec2(lessThan(off, vec2(qT.z)));
                        vec2 in1 = vec2(greaterThanEqual(off, vec2(qT.z))) * vec2(lessThan(off, vec2(2.0 * qT.z)));
                        vec4 c = vec4(texelFetch(InSampler, ivec2(tx, ty), 0).rgb, 1.0) * (wx * wy + 1.0e-3);
                        bin00 += c * (in0.x * in0.y);
                        bin10 += c * (in1.x * in0.y);
                        bin01 += c * (in0.x * in1.y);
                        bin11 += c * (in1.x * in1.y);
                    }
                }

                vec3 fallback = textureLod(InSampler, uv, 0.0).rgb;
                vec3 v00 = bin00.w > 0.0 ? bin00.rgb / bin00.w : fallback;
                vec3 v10 = bin10.w > 0.0 ? bin10.rgb / bin10.w : fallback;
                vec3 v01 = bin01.w > 0.0 ? bin01.rgb / bin01.w : fallback;
                vec3 v11 = bin11.w > 0.0 ? bin11.rgb / bin11.w : fallback;
                fragColor = vec4(mix(mix(v00, v10, 1.0 - cov0.x), mix(v01, v11, 1.0 - cov0.x), 1.0 - cov0.y), 1.0);
                return;
            }
        }
    }
#endif

    fragColor = vec4(cubicSharp(uv, lowSize), 1.0);
}
