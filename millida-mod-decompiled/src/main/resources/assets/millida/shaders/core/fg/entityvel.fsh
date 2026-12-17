#version 330

#ifdef VULKAN
#extension GL_ARB_separate_shader_objects : require
layout(location = 0) flat in vec4 vPacked;
#else
flat in vec4 vPacked;
#endif

layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = vPacked;
}
