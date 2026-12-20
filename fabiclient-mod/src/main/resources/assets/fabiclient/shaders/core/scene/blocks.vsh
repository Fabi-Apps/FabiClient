#version 330

layout(std140) uniform SceneInfo {
    mat4 ViewProj;
    vec4 Camera;
    vec4 FogColor;
    vec4 Params;
    vec4 SkyTop;
    vec4 SkyHorizon;
    vec4 Sun;
    vec4 Forward;
    vec4 Right;
    vec4 Up;
    vec4 Extra;
};

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;

out vec4 vertexColor;
out vec2 texCoord0;
out vec3 worldPos;
out vec2 lightLevel;

void main() {
    vec3 pos = Position;
    int code = UV2.y / 256;
    float sway = float(code) / 50.0 * Extra.z;
    if (sway > 0.0) {
        float time = Camera.w;
        pos.x += sin(time * 1.3 + pos.y * 0.45 + pos.z * 0.3) * 0.32 * sway;
        pos.z += cos(time * 1.05 + pos.y * 0.4 + pos.x * 0.3) * 0.22 * sway;
    }
    gl_Position = ViewProj * vec4(pos, 1.0);
    vertexColor = Color;
    texCoord0 = UV0;
    worldPos = pos;
    lightLevel = vec2(clamp(float(UV2.x) / 240.0, 0.0, 1.0), clamp(float(UV2.y - code * 256) / 240.0, 0.0, 1.0));
}
