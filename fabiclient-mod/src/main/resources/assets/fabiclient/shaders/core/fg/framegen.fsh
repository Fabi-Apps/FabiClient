#version 330

uniform sampler2D WorldPrevSampler;
uniform sampler2D WorldCurrSampler;
uniform sampler2D FullSampler;

uniform sampler2D DepthSampler;

uniform sampler2D UiMaskSampler;

uniform sampler2D UiNearbySampler;

uniform sampler2D HandCurrSampler;
uniform sampler2D HandPrevSampler;

uniform sampler2D RejectSampler;

uniform sampler2D EntityVelSampler;

uniform sampler2D PrevDepthSampler;
#ifdef VOXY_DEPTH

uniform sampler2D VoxyDepthSampler;
uniform sampler2D VoxyPrevDepthSampler;
#endif

uniform sampler2D VignetteSampler;

layout(std140) uniform FrameGenInfo {
    vec4 Params;
    mat4 InvViewProjCurr;
    mat4 ViewProjPrev;
    vec4 DeltaCam;

    vec4 Jitter;

    vec4 Flags;

    mat4 HandDelta;
    vec4 HandParams;

    mat4 ViewProjMid;

    mat4 InvViewProjPrev;
    mat4 ViewProjCurr;
    vec4 PrevInfo;

    mat4 MidFromCurr;
    mat4 MidFromPrev;

    vec4 VigColor;
    vec4 VigMap;

    mat4 CurrFromMid;
    mat4 PrevFromMid;

    vec4 VoxyMap;
    vec4 JitterRot;

} fgInfo;

layout(location = 0) out vec4 fragColor;

vec3 vignetteAt(vec2 uv) {
    if (fgInfo.VigColor.w < 0.5) {
        return vec3(1.0);
    }

    vec2 p = uv * fgInfo.Params.xy;
    vec2 t = vec2(p.x * fgInfo.VigMap.x, (fgInfo.VigMap.z - p.y) * fgInfo.VigMap.y);
    return 1.0 - texture(VignetteSampler, t).rgb * fgInfo.VigColor.rgb;
}

float flipDepth(float d) {
    return fgInfo.Flags.x > 0.5 ? 1.0 - d : d;
}

float depthToNdcZ(float rawDepth) {
    return fgInfo.Flags.y > 0.5 ? rawDepth : rawDepth * 2.0 - 1.0;
}

float skyClamp() {
#ifdef VOXY_DEPTH
    return fgInfo.VoxyMap.z;
#else
    return 0.999999;
#endif
}

float sceneDepth(bool prevSide, vec2 p) {
    float d = flipDepth(prevSide ? texture(PrevDepthSampler, p).r : texture(DepthSampler, p).r);
#ifdef VOXY_DEPTH
    if (d >= 0.9999995) {
        int bits = int(fgInfo.VoxyMap.w + 0.5);
        d = fgInfo.VoxyMap.z;
        if (!prevSide || (bits & 2) != 0) {
            float v = prevSide ? texture(VoxyPrevDepthSampler, p).r : texture(VoxyDepthSampler, p).r;
            v = (bits & 1) != 0 ? 1.0 - v : v;
            if (v > 0.0 && v < 0.99999) {
                d = min(fgInfo.VoxyMap.x + fgInfo.VoxyMap.y * v, fgInfo.VoxyMap.z);
            }
        }
    }
#endif
    return d;
}

const float MAX_MOTION = 1.0;

const float MOTION_FADE_START = 0.75;

const float EDGE_FEATHER_PX = 2.0;

const float MV_DILATE_RADIUS = 2.0;

const float MV_DILATE_CURVATURE = 0.25;

const int MV_SOLVE_STEPS = 2;

const int MV_REFINE_STEPS = 2;
const float MAX_MOTION_LINEAR = 0.25;

const float DISAGREEMENT_BLUR_RADIUS = 3.0;

const float ENTITY_WIN_MARGIN = 0.8;

vec2 fgJitter(bool prevSide, vec2 uv) {
    vec2 j = prevSide ? fgInfo.PrevInfo.xy : fgInfo.Jitter.xy;
    vec2 m = prevSide ? fgInfo.JitterRot.zw : fgInfo.JitterRot.xy;
    if (m.x <= 0.0) {
        return j;
    }

    vec2 t = (uv * 2.0 - 1.0) / m;
    return j + m * t * dot(j / m, t);
}

vec2 motionAt(vec2 p, float depth) {
    if (fgInfo.DeltaCam.w < 0.5) {
        return vec2(0.0);
    }

    depth = min(depth, skyClamp());

    vec2 ndcXY = p * 2.0 - 1.0 + fgJitter(false, p);

    float ndcZ = depthToNdcZ(flipDepth(depth));

    vec4 posH = fgInfo.InvViewProjCurr * vec4(ndcXY, ndcZ, 1.0);
    vec3 camRelPos = posH.xyz / posH.w;

    vec3 prevRelPos = camRelPos + fgInfo.DeltaCam.xyz;
    vec4 prevClip = fgInfo.ViewProjPrev * vec4(prevRelPos, 1.0);
    if (prevClip.w <= 0.0) {
        return vec2(0.0);
    }
    vec2 prevUv = (prevClip.xy / prevClip.w) * 0.5 + 0.5;
    vec2 currUnjittered = p + fgJitter(false, p) * 0.5;
    return currUnjittered - prevUv;
}

vec3 unprojectCurr(vec2 p, float depth) {
    vec2 ndcXY = p * 2.0 - 1.0 + fgJitter(false, p);
    float ndcZ = depthToNdcZ(flipDepth(min(depth, skyClamp())));
    vec4 posH = fgInfo.InvViewProjCurr * vec4(ndcXY, ndcZ, 1.0);
    return posH.xyz / posH.w;
}

mat2 midJacobian(bool prevSide, vec2 q, float depth) {
    mat4 H = prevSide ? fgInfo.MidFromPrev : fgInfo.MidFromCurr;
    vec2 jitter = fgJitter(prevSide, q);
    vec4 c = H * vec4(q * 2.0 - 1.0 + jitter, depthToNdcZ(flipDepth(min(depth, skyClamp()))), 1.0);
    float w2 = c.w * c.w;
    return mat2((H[0].xy * c.w - c.xy * H[0].w) / w2, (H[1].xy * c.w - c.xy * H[1].w) / w2);
}

bool projectMid(vec3 rel, out vec2 p) {
    vec4 clip = fgInfo.ViewProjMid * vec4(rel + (1.0 - fgInfo.Jitter.z) * fgInfo.DeltaCam.xyz, 1.0);
    p = (clip.xy / max(clip.w, 1e-6)) * 0.5 + 0.5;
    return clip.w > 0.0;
}

int edgeBits() {
    return int(fgInfo.PrevInfo.w + 0.5);
}

bool edgeSolve() {
    return (edgeBits() & 1) != 0;
}

bool fastPath() {
    return (edgeBits() & 4) != 0;
}

bool inpaintOn() {
    return (edgeBits() & 3) == 3;
}

bool onScreen(vec2 q) {
    return all(greaterThanEqual(q, vec2(0.0))) && all(lessThanEqual(q, vec2(1.0)));
}

bool seedFromMid(bool prevSide, vec2 uv, float depth, out vec2 q) {
    mat4 H = prevSide ? fgInfo.PrevFromMid : fgInfo.CurrFromMid;
    vec4 c = H * vec4(uv * 2.0 - 1.0, depthToNdcZ(flipDepth(min(depth, skyClamp()))), 1.0);
    vec2 n = c.xy / max(c.w, 1e-6);

    q = (n - fgJitter(prevSide, n * 0.5 + 0.5)) * 0.5 + 0.5;
    return c.w > 0.0;
}

void solveCamera(vec2 uv, vec2 mv0, float handCutoff, vec2 texel, float seedDepth, out vec2 uvPrev, out vec2 uvCurr) {
    float phase = fgInfo.Jitter.z;
    uvPrev = uv - mv0 * phase;
    uvCurr = uv + mv0 * (1.0 - phase);
    if (fgInfo.DeltaCam.w < 0.5) {
        return;
    }

    if (fgInfo.DeltaCam.w < 1.5) {
        vec2 mv = mv0;
        for (int i = 0; i < MV_REFINE_STEPS; i++) {
            vec2 q = uv + mv * (1.0 - phase);
            float zq = sceneDepth(false, q);
            if (zq < handCutoff) {
                break;
            }
            mv = motionAt(q, zq);
        }
        uvPrev = uv - mv * phase;
        uvCurr = uv + mv * (1.0 - phase);
        return;
    }

    vec2 q = uvCurr;

    vec2 seed;
    if (edgeSolve() && seedFromMid(false, uv, seedDepth, seed)) {
        q = seed;
    }
    vec2 qWorld = q;
    float zWorld = -1.0;
    for (int i = 0; i <= MV_SOLVE_STEPS; i++) {
        float zq = sceneDepth(false, q);
        if (zq < handCutoff) {
            break;
        }
        qWorld = q;
        zWorld = zq;
        if (i == MV_SOLVE_STEPS) {
            break;
        }

        vec2 pm;
        if (!projectMid(unprojectCurr(q, zq), pm)) {
            break;
        }
        vec2 step = uv - pm;
        mat2 jac = midJacobian(false, q, zq);
        if (determinant(jac) > 0.05) {
            step = inverse(jac) * step;
        }
        q += step;
    }

    if (zWorld < 0.0) {
        return;
    }

    vec4 prevClip = fgInfo.ViewProjPrev * vec4(unprojectCurr(qWorld, zWorld) + fgInfo.DeltaCam.xyz, 1.0);
    uvCurr = qWorld + fgJitter(false, qWorld) * 0.5;
    uvPrev = prevClip.w > 0.0 ? (prevClip.xy / prevClip.w) * 0.5 + 0.5 : uvCurr;
}

const float VIS_REL = 0.02;
const float VIS_ABS = 0.05;

const float SOLVE_TOL_PX = 1.0;

float depthOn(bool prevSide, vec2 p) {
    return sceneDepth(prevSide, p);
}

vec3 unprojectOn(bool prevSide, vec2 p, float depth) {
    if (!prevSide) {
        return unprojectCurr(p, depth);
    }
    vec2 ndcXY = p * 2.0 - 1.0 + fgJitter(true, p);
    float ndcZ = depthToNdcZ(flipDepth(min(depth, skyClamp())));
    vec4 posH = fgInfo.InvViewProjPrev * vec4(ndcXY, ndcZ, 1.0);
    return posH.xyz / posH.w - fgInfo.DeltaCam.xyz;
}

float midDistance(vec3 rel) {
    return (fgInfo.ViewProjMid * vec4(rel + (1.0 - fgInfo.Jitter.z) * fgInfo.DeltaCam.xyz, 1.0)).w;
}

bool solveOn(bool prevSide, vec2 uv, vec2 start, float handCutoff, vec2 texel, out vec2 q, out vec3 x) {
    q = start;
    x = vec3(0.0);
    for (int i = 0; i < MV_SOLVE_STEPS; i++) {
        float z = depthOn(prevSide, q);
        vec2 pm;
        if (z < handCutoff || !projectMid(unprojectOn(prevSide, q, z), pm)) {
            return false;
        }
        vec2 step = uv - pm;
        mat2 jac = midJacobian(prevSide, q, z);
        if (determinant(jac) > 0.05) {
            step = inverse(jac) * step;
        }
        q += step;
    }

    float z = depthOn(prevSide, q);
    x = unprojectOn(prevSide, q, z);
    vec2 pm;

    return z >= handCutoff && projectMid(x, pm) && length((pm - uv) / texel) < SOLVE_TOL_PX
        && (!edgeSolve() || onScreen(q));
}

bool visibleIn(bool prevSide, vec3 x, out vec2 at) {
    vec4 clip = prevSide ? fgInfo.ViewProjPrev * vec4(x + fgInfo.DeltaCam.xyz, 1.0) : fgInfo.ViewProjCurr * vec4(x, 1.0);
    at = (clip.xy / max(clip.w, 1e-6)) * 0.5 + 0.5;
    if (clip.w <= 0.0 || any(lessThan(at, vec2(0.0))) || any(greaterThan(at, vec2(1.0)))) {
        return false;
    }

    vec2 p = at - fgJitter(prevSide, at) * 0.5;
    vec3 xb = unprojectOn(prevSide, p, depthOn(prevSide, p));
    float wb = prevSide ? (fgInfo.ViewProjPrev * vec4(xb + fgInfo.DeltaCam.xyz, 1.0)).w : (fgInfo.ViewProjCurr * vec4(xb, 1.0)).w;
    return wb >= clip.w * (1.0 - VIS_REL) - VIS_ABS;
}

float seedDepthAt(vec2 uv, float handCutoff) {
    float d = sceneDepth(false, uv);
    return d < handCutoff ? skyClamp() : d;
}

void solveVisibility(vec2 uv, vec2 mv0, float handCutoff, vec2 texel, out vec2 uvPrev, out vec2 uvCurr, out vec2 sides, out float simple) {
    float seedDepth = seedDepthAt(uv, handCutoff);
    simple = 0.0;
    solveCamera(uv, mv0, handCutoff, texel, seedDepth, uvPrev, uvCurr);
    sides = vec2(1.0);
    if (fgInfo.DeltaCam.w < 1.5 || fgInfo.PrevInfo.z < 0.5) {
        return;
    }

    vec2 qc = uvCurr - fgJitter(false, uvCurr) * 0.5;
    float zc0 = depthOn(false, qc);
    vec3 xc = unprojectCurr(qc, zc0);
    vec2 pmc;
    bool okC = zc0 >= handCutoff && projectMid(xc, pmc) && length((pmc - uv) / texel) < SOLVE_TOL_PX
        && (!edgeSolve() || onScreen(qc));

    vec2 qp;
    vec3 xp;

    vec2 startP = uvPrev - fgJitter(true, uvPrev) * 0.5;
    vec2 seedP;
    if (edgeSolve() && !okC && seedFromMid(true, uv, seedDepth, seedP)) {
        startP = seedP;
    }
    bool okP = solveOn(true, uv, startP, handCutoff, texel, qp, xp);
    if (!okC && !okP) {
        return;
    }

    if (okC && okP) {
        float dc = midDistance(xc);
        float dp = midDistance(xp);
        if (abs(dc - dp) <= VIS_REL * min(dc, dp) + VIS_ABS) {
            uvPrev = qp + fgJitter(true, qp) * 0.5;
            simple = 1.0;
            return;
        }
        okC = dc < dp;
        okP = !okC;
    }

    vec2 other;
    if (okC) {
        if (visibleIn(true, xc, other)) {
            uvPrev = other;
        } else {
            uvPrev = uvCurr;
            sides = vec2(0.0, 1.0);
        }
    } else {
        uvPrev = qp + fgJitter(true, qp) * 0.5;
        if (visibleIn(false, xp, other)) {
            uvCurr = other;
        } else {
            uvCurr = uvPrev;
            sides = vec2(1.0, 0.0);
        }
    }
}

float edgeWeight(vec2 p, vec2 feather) {
    vec2 d = min(p, vec2(1.0) - p);
    vec2 w = clamp(d / feather + 1.0, 0.0, 1.0);
    return w.x * w.y;
}

vec3 inpaintEdge(vec2 uv, vec2 size) {
    float depth = sceneDepth(false, uv);
    if (depth < fgInfo.Jitter.w) {
        depth = skyClamp();
    }

    float best = 1e30;
    vec2 at = uv;
    bool prevSide = false;
    for (int side = 0; side < 2; side++) {
        vec2 q;
        if (!seedFromMid(side == 1, uv, depth, q)) {
            continue;
        }

        vec2 p = q + fgJitter(side == 1, q) * 0.5;
        float d = length(max(max(-p, p - 1.0), vec2(0.0)) * size);
        if (d < best) {
            best = d;
            at = p;
            prevSide = side == 1;
        }
    }

    vec2 lo = 0.5 / size;
    vec2 c = clamp(at, lo, 1.0 - lo);
    float r = best < 1e29 ? 0.5 * best : 0.0;
    vec3 sum = prevSide ? texture(WorldPrevSampler, c).rgb : texture(WorldCurrSampler, c).rgb;
    for (int t = 0; t < 8; t++) {
        float a = float(t) * 0.78539816;
        vec2 p = clamp(c + vec2(cos(a), sin(a)) * r / size, lo, 1.0 - lo);
        sum += prevSide ? texture(WorldPrevSampler, p).rgb : texture(WorldCurrSampler, p).rgb;
    }

    return sum / 9.0 * vignetteAt(uv);
}

vec3 blurAt(sampler2D s, vec2 p, vec2 bl) {
    return (texture(s, p + vec2( bl.x,  bl.y)).rgb
          + texture(s, p + vec2(-bl.x,  bl.y)).rgb
          + texture(s, p + vec2( bl.x, -bl.y)).rgb
          + texture(s, p + vec2(-bl.x, -bl.y)).rgb) * 0.25;
}

bool entityVectorAt(vec2 p, out vec2 mvEnt) {
    vec4 ev = textureLod(EntityVelSampler, p, 0.0);
    if (!any(greaterThan(ev, vec4(0.0)))) {
        mvEnt = vec2(0.0);
        return false;
    }
    vec2 unit = vec2(
        dot(ev.rg, vec2(255.0 * 256.0, 255.0)) * (1.0 / 65535.0),
        dot(ev.ba, vec2(255.0 * 256.0, 255.0)) * (1.0 / 65535.0)
    );
    mvEnt = (unit * 2.0 - 1.0) * fgInfo.Flags.w;
    return true;
}

void chooseEntityGathers(vec2 uv, float phase, vec2 bl, inout vec2 uvPrev, inout vec2 uvCurr) {
    if (fgInfo.Flags.z < 0.5) {
        return;
    }
    vec2 mvEnt;
    if (!entityVectorAt(uv, mvEnt)) {
        return;
    }
    vec2 refined;
    if (entityVectorAt(uv + mvEnt * (1.0 - phase), refined)) {
        mvEnt = refined;
    }
    vec2 entPrev = uv - mvEnt * phase;
    vec2 entCurr = uv + mvEnt * (1.0 - phase);
    vec3 dCam = abs(blurAt(WorldPrevSampler, uvPrev, bl) - blurAt(WorldCurrSampler, uvCurr, bl));
    vec3 dEnt = abs(blurAt(WorldPrevSampler, entPrev, bl) - blurAt(WorldCurrSampler, entCurr, bl));
    if (dot(dEnt, vec3(1.0)) < dot(dCam, vec3(1.0)) * ENTITY_WIN_MARGIN) {
        uvPrev = entPrev;
        uvCurr = entCurr;
    }
}

bool simpleRegion(vec2 uv) {
    vec2 h = 1.0 / fgInfo.Params.zw;
    float s = min(
        min(texture(RejectSampler, uv + vec2(h.x, h.y)).g, texture(RejectSampler, uv + vec2(-h.x, h.y)).g),
        min(texture(RejectSampler, uv + vec2(h.x, -h.y)).g, texture(RejectSampler, uv + vec2(-h.x, -h.y)).g)
    );
    return s > 0.999;
}

vec3 synthWorld(vec2 uv, vec2 size, vec3 full, float uiWeight) {

    vec2 md = MV_DILATE_RADIUS / size;
    vec2 c1 = uv + vec2(-md.x, -md.y);
    vec2 c2 = uv + vec2( md.x, -md.y);
    vec2 c3 = uv + vec2(-md.x,  md.y);
    vec2 c4 = uv + vec2( md.x,  md.y);

    float dc = sceneDepth(false, uv);
    float z1 = sceneDepth(false, c1);
    float z2 = sceneDepth(false, c2);
    float z3 = sceneDepth(false, c3);
    float z4 = sceneDepth(false, c4);

    float deviation = max(abs(dc - (z1 + z4) * 0.5), abs(dc - (z2 + z3) * 0.5));
    float spread = max(abs(z1 - z4), abs(z2 - z3));

    float handCutoff = fgInfo.Jitter.w;
    vec2 bestPos = uv;
    float bestDepth = dc;
    if (deviation > MV_DILATE_CURVATURE * spread + 1e-6) {
        if (z1 < bestDepth && z1 >= handCutoff) { bestDepth = z1; bestPos = c1; }
        if (z2 < bestDepth && z2 >= handCutoff) { bestDepth = z2; bestPos = c2; }
        if (z3 < bestDepth && z3 >= handCutoff) { bestDepth = z3; bestPos = c3; }
        if (z4 < bestDepth && z4 >= handCutoff) { bestDepth = z4; bestPos = c4; }
    }

    vec2 mv = motionAt(bestPos, bestDepth);
    float phase = fgInfo.Jitter.z;

    vec2 uvPrev;
    vec2 uvCurr;
    vec2 sides;
    if (fastPath() && simpleRegion(uv)) {
        solveCamera(uv, mv, handCutoff, 1.0 / size, seedDepthAt(uv, handCutoff), uvPrev, uvCurr);
        sides = vec2(1.0);
    } else {
        float simple;
        solveVisibility(uv, mv, handCutoff, 1.0 / size, uvPrev, uvCurr, sides, simple);
    }

    if (sides.x * sides.y > 0.5) {
        chooseEntityGathers(uv, phase, DISAGREEMENT_BLUR_RADIUS / size, uvPrev, uvCurr);
    }

    float maxMotion = fgInfo.DeltaCam.w > 1.5 ? MAX_MOTION : MAX_MOTION_LINEAR;
    float motionFade = smoothstep(maxMotion * MOTION_FADE_START, maxMotion, length(uvCurr - uvPrev));
    if (motionFade >= 1.0) {
        return full;
    }

    float handPrev = 0.0;
    float handCurr = 0.0;
    if (handCutoff > 0.0) {
        handPrev = texture(HandPrevSampler, uvPrev).r;
        handCurr = texture(HandCurrSampler, uvCurr).r;
    }

    vec2 feather = EDGE_FEATHER_PX / size;
    float wPrev = edgeWeight(uvPrev, feather) * (1.0 - phase) * (1.0 - handPrev) * sides.x;
    float wCurr = edgeWeight(uvCurr, feather) * phase * (1.0 - handCurr) * sides.y;
    float wTotal = wPrev + wCurr;

    float eitherEdge = max(edgeWeight(uvPrev, feather) * sides.x, edgeWeight(uvCurr, feather) * sides.y);
    bool fill = inpaintOn() && eitherEdge < 1.0;

    if (wTotal <= 0.0) {
        return fill && eitherEdge <= 0.0 ? inpaintEdge(uv, size) : full;
    }

    vec3 a = texture(WorldPrevSampler, uvPrev).rgb;
    vec3 b = texture(WorldCurrSampler, uvCurr).rgb;

    vec3 warped = (a * wPrev + b * wCurr) / wTotal * vignetteAt(uv);

    float rejected = max(max(texture(RejectSampler, uv).r, motionFade), uiWeight);
    vec3 result = mix(warped, full, rejected);

    if (fill) {
        result = mix(inpaintEdge(uv, size), result, eitherEdge);
    }
    return result;
}

vec2 handMotion(vec2 uv) {
    float t = fgInfo.HandParams.y;
    float aspect = fgInfo.HandParams.z;
    float dist = fgInfo.HandParams.w;
    vec2 ndc = uv * 2.0 - 1.0;
    vec4 v = vec4(ndc.x * t * aspect * dist, ndc.y * t * dist, -dist, 1.0);
    vec4 p = fgInfo.HandDelta * v;
    float w = max(-p.z, 1e-3);
    vec2 ndcPrev = vec2(p.x / (w * t * aspect), p.y / (w * t));
    return (ndcPrev - ndc) * 0.5;
}

void main() {
    vec2 size = fgInfo.Params.xy;
    vec2 uv = gl_FragCoord.xy / size;

    vec3 full = texture(FullSampler, uv).rgb;
    vec4 uiHere = texture(UiMaskSampler, uv);
    vec4 uiNear = texture(UiNearbySampler, uv);

    if (fgInfo.HandParams.x < 0.5) {

        float uiWeight = max(max(uiHere.r, uiNear.r), uiNear.b);
        if (uiWeight >= 0.999) {
            fragColor = vec4(full, 1.0);
            return;
        }

        fragColor = vec4(synthWorld(uv, size, full, uiWeight), 1.0);
        return;
    }

    float hud = max(uiHere.g, uiNear.g);
    if (hud >= 0.999) {
        fragColor = vec4(full, 1.0);
        return;
    }

    float phase = fgInfo.Jitter.z;

    vec2 uvHand = clamp(uv - (1.0 - phase) * handMotion(uv), 0.5 / size, 1.0 - 0.5 / size);

    float cover = texture(HandCurrSampler, uvHand).r;
    vec3 handColour = texture(FullSampler, uvHand).rgb;

    if (fgInfo.VigColor.w > 0.5) {
        handColour *= vignetteAt(uv) / max(vignetteAt(uvHand), vec3(0.05));
    }

    cover = max(cover, texture(UiNearbySampler, uvHand).b);

    vec3 fallback = full;
    float handHere = texture(HandCurrSampler, uv).r;
    if (handHere > 0.01) {
        bool pack = fgInfo.Jitter.w > 0.0;

        vec3 behind = (pack ? texture(WorldPrevSampler, uv).rgb : texture(WorldCurrSampler, uv).rgb) * vignetteAt(uv);
        float clean = pack ? 1.0 - texture(HandPrevSampler, uv).r : 1.0;
        fallback = mix(full, behind, handHere * clean);
    }

    vec3 world = cover >= 0.999 ? handColour : synthWorld(uv, size, fallback, 0.0);
    vec3 composed = mix(world, handColour, cover);
    fragColor = vec4(mix(composed, full, hud), 1.0);
}
