#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 texCoord;
layout(location = 1) in vec4 vertexColor;
layout(location = 2) in float depth01;
layout(location = 0) out vec4 fragColor;
void main() {
    vec4 sampled = texture(Sampler0, texCoord);
    float strength = sampled.a;
    if (strength < 0.05) discard;
    fragColor = vec4(depth01, 0.0, 0.0, strength);
}
