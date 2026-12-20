#version 330

uniform sampler2D InSampler;

uniform sampler2D CompareSampler;

layout(std140) uniform McasInfo {
    vec4 Sharpness;

    vec4 EdgeParams;
    vec4 NoiseParams;
    vec4 GradeParams;
    vec4 GradeTint;
    vec4 GradeShadowTint;
    vec4 GradeHighlightTint;
    vec4 Compare;

} mcasInfo;

layout(location = 0) out vec4 fragColor;

const float FSR_RCAS_LIMIT = 0.25 - (1.0 / 16.0);

void main() {

    vec2 uv = gl_FragCoord.xy * mcasInfo.Sharpness.yz;

    vec3 e  = textureLod(InSampler, uv, 0.0).rgb;
    vec3 b  = textureLodOffset(InSampler, uv, 0.0, ivec2( 0, -1)).rgb;
    vec3 d  = textureLodOffset(InSampler, uv, 0.0, ivec2(-1,  0)).rgb;
    vec3 f  = textureLodOffset(InSampler, uv, 0.0, ivec2( 1,  0)).rgb;
    vec3 h  = textureLodOffset(InSampler, uv, 0.0, ivec2( 0,  1)).rgb;
    vec3 tl = textureLodOffset(InSampler, uv, 0.0, ivec2(-1, -1)).rgb;
    vec3 tr = textureLodOffset(InSampler, uv, 0.0, ivec2( 1, -1)).rgb;
    vec3 bl = textureLodOffset(InSampler, uv, 0.0, ivec2(-1,  1)).rgb;
    vec3 br = textureLodOffset(InSampler, uv, 0.0, ivec2( 1,  1)).rgb;

    float bL  = b.b  * 0.5 + (b.r  * 0.5 + b.g);
    float dL  = d.b  * 0.5 + (d.r  * 0.5 + d.g);
    float eL  = e.b  * 0.5 + (e.r  * 0.5 + e.g);
    float fL  = f.b  * 0.5 + (f.r  * 0.5 + f.g);
    float hL  = h.b  * 0.5 + (h.r  * 0.5 + h.g);
    float tlL = tl.b * 0.5 + (tl.r * 0.5 + tl.g);
    float trL = tr.b * 0.5 + (tr.r * 0.5 + tr.g);
    float blL = bl.b * 0.5 + (bl.r * 0.5 + bl.g);
    float brL = br.b * 0.5 + (br.r * 0.5 + br.g);

    float gx = abs(dL - fL);
    float gy = abs(bL - hL);
    float gd1 = abs(tlL - brL);
    float gd2 = abs(trL - blL);
    float edgeMag = max(max(gx, gy), max(gd1, gd2));

    float meanL = (bL + dL + fL + hL + tlL + trL + blL + brL) * 0.125;
    float variance =
          (bL - meanL) * (bL - meanL)
        + (dL - meanL) * (dL - meanL)
        + (fL - meanL) * (fL - meanL)
        + (hL - meanL) * (hL - meanL)
        + (tlL - meanL) * (tlL - meanL)
        + (trL - meanL) * (trL - meanL)
        + (blL - meanL) * (blL - meanL)
        + (brL - meanL) * (brL - meanL);
    variance *= 0.125;

    float edgeGain = 1.0 - mcasInfo.EdgeParams.z * smoothstep(mcasInfo.EdgeParams.x, mcasInfo.EdgeParams.y, edgeMag);
    float noiseGain = 1.0 - mcasInfo.NoiseParams.z * smoothstep(mcasInfo.NoiseParams.x, mcasInfo.NoiseParams.y, variance);

    float lumaMin = min(min(min(bL, dL), min(fL, hL)), min(min(tlL, trL), min(blL, brL)));
    float lumaMax = max(max(max(bL, dL), max(fL, hL)), max(max(tlL, trL), max(blL, brL)));
    float localRange = max(lumaMax, eL) - min(lumaMin, eL);
    float dead = mcasInfo.NoiseParams.w;
    float floorGain = dead <= 0.0 ? 1.0 : smoothstep(dead * 0.5, dead * 1.5, localRange);

    float gain = clamp(edgeGain * noiseGain * floorGain, 0.0, 1.0);

    vec3 mn4 = min(min(b, d), min(f, h));
    vec3 mx4 = max(max(b, d), max(f, h));

    vec3 hitMin = min(mn4, e) / max(4.0 * mx4, vec3(1e-8));

    vec3 hitMax = (vec3(1.0) - max(mx4, e)) / min(4.0 * mn4 - 4.0, vec3(-1e-8));
    vec3 lobeRGB = max(-hitMin, hitMax);

    float lobe = max(-FSR_RCAS_LIMIT, min(max(lobeRGB.r, max(lobeRGB.g, lobeRGB.b)), 0.0));
    lobe *= mcasInfo.Sharpness.x * gain;

    lobe = max(lobe, -FSR_RCAS_LIMIT);

    float rcpL = 1.0 / (4.0 * lobe + 1.0);
    vec3 result = (lobe * (b + d + f + h) + e) * rcpL;

    if (mcasInfo.GradeTint.w > 0.5) {
        result = clamp(result, min(mn4, e), max(mx4, e));
    }

    if (gl_FragCoord.x < mcasInfo.Compare.x) {
        result = textureLod(CompareSampler, uv + mcasInfo.Compare.yz, 0.0).rgb;
    }

    if (mcasInfo.GradeParams.w > 0.5) {
        result = (result - 0.5) * mcasInfo.GradeParams.y + 0.5;
        if (mcasInfo.GradeShadowTint.a > 0.0) {

            result = mix(result, smoothstep(vec3(0.0), vec3(1.0), result), mcasInfo.GradeShadowTint.a);
        }

        float zoneLuma = dot(result, vec3(0.2126, 0.7152, 0.0722));
        float shadowWeight = 1.0 - smoothstep(0.0, 0.5, zoneLuma);
        float highlightWeight = smoothstep(0.35, 1.0, zoneLuma);
        result += mcasInfo.GradeShadowTint.rgb * shadowWeight + mcasInfo.GradeHighlightTint.rgb * highlightWeight;

        result += mcasInfo.GradeParams.z;
        float gradeLuma = dot(result, vec3(0.2126, 0.7152, 0.0722));
        result = mix(vec3(gradeLuma), result, mcasInfo.GradeParams.x);
        result *= mcasInfo.GradeTint.rgb;

        if (mcasInfo.Sharpness.w > 0.0) {

            vec3 neighAvg = (b + d + f + h + tl + tr + bl + br) * 0.125;
            float neighLuma = dot(neighAvg, vec3(0.2126, 0.7152, 0.0722));
            result += neighAvg * (mcasInfo.Sharpness.w * max(neighLuma - mcasInfo.EdgeParams.w, 0.0));
        }

        if (mcasInfo.GradeHighlightTint.a > 0.0) {

            vec3 aces = clamp((result * (2.51 * result + 0.03)) / (result * (2.43 * result + 0.59) + 0.14), 0.0, 1.0);
            result = mix(result, aces, mcasInfo.GradeHighlightTint.a);
        }
    }

    if (mcasInfo.Compare.x > 0.0 && abs(gl_FragCoord.x - mcasInfo.Compare.x) < mcasInfo.Compare.w) {
        result = mix(clamp(result, 0.0, 1.0), vec3(1.0), 0.85);
    }

    fragColor = vec4(clamp(result, 0.0, 1.0), 1.0);
}
