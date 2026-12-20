#version 330

uniform sampler2D DepthSampler;

layout(std140) uniform TexelInfo {
    mat4 InvViewProj;
    vec4 Params;
    vec4 Jitter;

    vec4 CamFrac;
} texelInfo;

vec2 jitterAt(vec2 ndc) {
    vec2 j = texelInfo.Jitter.xy;
    vec2 m = vec2(texelInfo.Jitter.w, texelInfo.CamFrac.w);
    if (m.x <= 0.0) {
        return j;
    }

    vec2 t = ndc / m;
    return j + m * t * dot(j / m, t);
}

layout(location = 0) out vec4 fragColor;

float canon(float raw) {
    return texelInfo.Params.w > 0.5 ? 1.0 - raw : raw;
}

void main() {
    ivec2 q = ivec2(gl_FragCoord.xy);
    ivec2 maxCoord = ivec2(texelInfo.Params.xy) - ivec2(1);
    float handMax = texelInfo.Params.z;

    float raw[9];
    for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
            raw[j * 3 + i] = texelFetch(DepthSampler, clamp(q + ivec2(i - 1, j - 1), ivec2(0), maxCoord), 0).r;
        }
    }
    float centre = canon(raw[4]);
    if (centre < handMax || centre >= 0.999999) {
        fragColor = vec4(0.0);
        return;
    }

    mat4 inv = texelInfo.InvViewProj;
    vec2 ndcStep = 2.0 / texelInfo.Params.xy;
    bool zeroToOne = texelInfo.Jitter.z > 0.5;
    vec3 lo = vec3(1e9);
    vec3 hi = vec3(-1e9);
    vec3 pc = vec3(0.0);
    bool valid = true;
    for (int k = 0; k < 9; k++) {
        float c = canon(raw[k]);
        valid = valid && c >= handMax && c < 0.999999;
        ivec2 p = clamp(q + ivec2(k - (k / 3) * 3 - 1, k / 3 - 1), ivec2(0), maxCoord);
        vec2 ndc = (vec2(p) + 0.5) * ndcStep - 1.0;
        ndc += jitterAt(ndc);
        vec4 h = inv[3] + inv[0] * ndc.x + inv[1] * ndc.y + inv[2] * (zeroToOne ? raw[k] : raw[k] * 2.0 - 1.0);
        vec3 pos = h.xyz / h.w;
        lo = min(lo, pos);
        hi = max(hi, pos);
        if (k == 4) {
            pc = pos;
        }
    }
    float tol = 1.0e-3 + 1.0e-3 * length(pc);
    vec3 spread = hi - lo;
    int axis = 0;
    if (valid) {
        if (spread.x < tol) {
            axis = 1;
        } else if (spread.y < tol) {
            axis = 2;
        } else if (spread.z < tol) {
            axis = 3;
        }
    }
    if (axis != 0) {

        vec3 nAx = vec3(equal(ivec3(axis - 1), ivec3(0, 1, 2)));
        float w = dot(pc + texelInfo.CamFrac.xyz, nAx);
        if (abs(w * 16.0 - floor(w * 16.0 + 0.5)) > max(tol * 16.0, 0.02)) {
            axis = 0;
        }
    }

    fragColor = vec4(float(axis) * (1.0 / 255.0), 0.0, 0.0, 1.0);
}
