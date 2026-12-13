#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform EndSeaLayerParams {
    float CameraY;
    float ShadowVolumeSize;
    float StartY;
};

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

layout(location = 0) in vec2 texCoord;
layout(location = 1) in vec2 shadowTexCoord;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in float planeY;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 shadow = texture(Sampler2, shadowTexCoord);
    vec4 color = texture(Sampler0, texCoord);
    float depth = shadow.r;
    float shadowStrength = shadow.a;
    // depth is 0 at the slab bottom and 1 at the sea surface.
    float fragY = (StartY - ShadowVolumeSize) + depth * ShadowVolumeSize;

    if (depth > 0.0) {
        vec4 col = (vertexColor * color + vertexColor * 0.025);

        if (fragY < planeY) {
            col.a = 0.0;
        } else {
            float strength = 1.0 - (fragY - planeY) / 10.0;
            strength = clamp(strength, 0.0, 1.0);
            strength = pow(strength, 3.0);
            col.a = max(0.0, col.a * strength) * shadowStrength;
        }

        fragColor = col;
    } else {
        discard;
    }
}
