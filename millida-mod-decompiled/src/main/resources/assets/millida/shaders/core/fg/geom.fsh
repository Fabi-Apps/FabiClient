#version 330

uniform sampler2D DepthSampler;
uniform sampler2D ColorSampler;

layout(std140) uniform GeomInfo {
    vec4 Params;

} geomInfo;

layout(location = 0) out vec4 fragColor;

const vec3 LUMA_W = vec3(0.25, 0.5, 0.25);

const float DEPTH_LOG_RANGE = 20.0;

const float THIN_TOL = 0.04;

bool nearer(float c, float a) {
    return c * (1.0 - THIN_TOL) > a;
}

bool farther(float c, float a) {
    return c * (1.0 + THIN_TOL) < a;
}

bool run1(float a, float c, float b) {
    return (nearer(c, a) && nearer(c, b)) || (farther(c, a) && farther(c, b));
}

bool run2(float a, float c, float d, float b) {

    float far = min(c, d);
    float nearest = max(c, d);
    return (nearer(far, a) && nearer(far, b)) || (farther(nearest, a) && farther(nearest, b));
}

bool thinLine(float m2, float m1, float c, float p1, float p2) {
    return run1(m1, c, p1) || run1(m2, m1, c) || run1(c, p1, p2) || run2(m2, m1, c, p1) || run2(m1, c, p1, p2);
}

float linearDepth(float d) {
    return 1.0 / (1.0 - min(d, 0.999999));
}

float depthAt(ivec2 p) {
    float raw = texelFetch(DepthSampler, p, 0).r;
    return geomInfo.Params.w > 0.5 ? 1.0 - raw : raw;
}

vec2 packDepth16(float d) {
    float lin = linearDepth(d);
    float t = clamp(log2(max(lin, 1.0)) * (1.0 / DEPTH_LOG_RANGE), 0.0, 1.0);

    float v = floor(t * 65535.0 + 0.5);
    float hi = floor(v * (1.0 / 256.0));
    return vec2(hi, v - hi * 256.0) * (1.0 / 255.0);
}

void main() {
    ivec2 q = ivec2(gl_FragCoord.xy);
    ivec2 maxCoord = ivec2(geomInfo.Params.xy) - ivec2(1);
    float handMax = geomInfo.Params.z;

    float centre = depthAt(q);
    bool isHand = centre < handMax;

    float depth = centre;

    int winner = 4;
    float slope = 0.0;
    bool thin = false;
    if (!isHand) {
        float dNW = depthAt(clamp(q + ivec2(-1, -1), ivec2(0), maxCoord));
        float dN  = depthAt(clamp(q + ivec2( 0, -1), ivec2(0), maxCoord));
        float dNE = depthAt(clamp(q + ivec2( 1, -1), ivec2(0), maxCoord));
        float dW  = depthAt(clamp(q + ivec2(-1,  0), ivec2(0), maxCoord));
        float dE  = depthAt(clamp(q + ivec2( 1,  0), ivec2(0), maxCoord));
        float dSW = depthAt(clamp(q + ivec2(-1,  1), ivec2(0), maxCoord));
        float dS  = depthAt(clamp(q + ivec2( 0,  1), ivec2(0), maxCoord));
        float dSE = depthAt(clamp(q + ivec2( 1,  1), ivec2(0), maxCoord));

        if (dNW < depth && dNW >= handMax) { depth = dNW; winner = 0; }
        if (dN  < depth && dN  >= handMax) { depth = dN;  winner = 1; }
        if (dNE < depth && dNE >= handMax) { depth = dNE; winner = 2; }
        if (dW  < depth && dW  >= handMax) { depth = dW;  winner = 3; }
        if (dE  < depth && dE  >= handMax) { depth = dE;  winner = 5; }
        if (dSW < depth && dSW >= handMax) { depth = dSW; winner = 6; }
        if (dS  < depth && dS  >= handMax) { depth = dS;  winner = 7; }
        if (dSE < depth && dSE >= handMax) { depth = dSE; winner = 8; }

        float linC = linearDepth(centre);
        float gx = min(abs(linearDepth(dE) - linC), abs(linC - linearDepth(dW)));
        float gy = min(abs(linearDepth(dS) - linC), abs(linC - linearDepth(dN)));
        slope = max(gx, gy) / max(linC, 1.0e-4);

        float uWW = 1.0 - depthAt(clamp(q + ivec2(-2, 0), ivec2(0), maxCoord));
        float uEE = 1.0 - depthAt(clamp(q + ivec2(2, 0), ivec2(0), maxCoord));
        float uNN = 1.0 - depthAt(clamp(q + ivec2(0, -2), ivec2(0), maxCoord));
        float uSS = 1.0 - depthAt(clamp(q + ivec2(0, 2), ivec2(0), maxCoord));
        float uC = 1.0 - centre;
        thin = thinLine(uWW, 1.0 - dW, uC, 1.0 - dE, uEE)
            || thinLine(uNN, 1.0 - dN, uC, 1.0 - dS, uSS);
    }

    vec3 sum = texelFetch(ColorSampler, q, 0).rgb * 2.0;
    sum += texelFetch(ColorSampler, clamp(q + ivec2(-1, 0), ivec2(0), maxCoord), 0).rgb;
    sum += texelFetch(ColorSampler, clamp(q + ivec2( 1, 0), ivec2(0), maxCoord), 0).rgb;
    sum += texelFetch(ColorSampler, clamp(q + ivec2( 0, -1), ivec2(0), maxCoord), 0).rgb;
    sum += texelFetch(ColorSampler, clamp(q + ivec2( 0,  1), ivec2(0), maxCoord), 0).rgb;

    float code = isHand ? 0.0 : float(winner + 1);
    float slopeQ = floor(sqrt(clamp(slope, 0.0, 1.0)) * 11.0 + 0.5);

    fragColor = vec4(
        packDepth16(centre),
        dot(sum * (1.0 / 6.0), LUMA_W),
        ((slopeQ * 10.0 + code) * 2.0 + (thin ? 1.0 : 0.0)) * (1.0 / 255.0)
    );
}
