#version 330

#ifdef VULKAN

#extension GL_ARB_separate_shader_objects : require
#define VERTEX_ID gl_VertexIndex
#define VARYING_LOCATION(n) layout(location = n)
#else
#define VERTEX_ID gl_VertexID
#define VARYING_LOCATION(n)
#endif

layout(std140) uniform EntityInfo {

    vec4 Params;

    vec4 Data[384];
} entityInfo;

VARYING_LOCATION(0) flat out vec4 vPacked;

vec2 pack16(float v) {
    float q = max(floor(clamp(v, 0.0, 1.0) * 65535.0 + 0.5), 1.0);
    float hi = floor(q * (1.0 / 256.0));
    return vec2(hi, q - hi * 256.0) * (1.0 / 255.0);
}

void main() {
    int quad = VERTEX_ID / 6;
    int corner = VERTEX_ID - quad * 6;

    vec4 rect = entityInfo.Data[quad * 2];
    vec2 mv = entityInfo.Data[quad * 2 + 1].xy;

    int lut[6] = int[6](0, 1, 2, 2, 1, 3);
    int idx = lut[corner];
    vec2 p = vec2(
        (idx & 1) == 0 ? rect.x : rect.z,
        (idx & 2) == 0 ? rect.y : rect.w
    );

    float range = max(entityInfo.Params.y, 1.0e-6);
    vec2 unit = mv * (0.5 / range) + 0.5;
    vPacked = vec4(pack16(unit.x), pack16(unit.y));

    gl_Position = vec4(p, 0.0, 1.0);
}
