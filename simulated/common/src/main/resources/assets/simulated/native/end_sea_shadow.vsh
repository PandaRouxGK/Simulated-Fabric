#version 330
#extension GL_ARB_separate_shader_objects : require
layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(std140) uniform EndSeaShadowTransforms {
    mat4 ProjMat;
    mat4 ModelViewMat;
    float Range;
};
layout(location = 0) out vec2 texCoord;
layout(location = 1) out vec4 vertexColor;
layout(location = 2) out float depth01;
void main() {
    vec4 viewPosition = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * viewPosition;
    texCoord = UV0;
    vertexColor = Color;
    // Slab bottom is 0, the sea surface is 1; independent of the projection mapping.
    depth01 = clamp(-viewPosition.z / Range, 0.0, 1.0);
}
