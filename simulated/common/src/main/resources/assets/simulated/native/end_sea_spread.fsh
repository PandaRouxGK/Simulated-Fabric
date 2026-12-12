#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D DiffuseSampler0;
uniform sampler2D DiffuseDepthSampler;
#define OutSize vec2(textureSize(DiffuseSampler0, 0))

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

const float offset = 2;

void main() {
    vec2 halfpixel = 0.5 / OutSize;

    vec4 centre = texture(DiffuseSampler0, texCoord);

    // The shadow pass carries the depth in red, the strength in alpha.
    if (centre.a > 0.0) {
        fragColor = centre;
        return;
    }

    float strength1 = texture(DiffuseSampler0, texCoord - vec2(halfpixel.x, 0.0) * offset).a;
    float strength2 = texture(DiffuseSampler0, texCoord + vec2(halfpixel.x, 0.0) * offset).a;
    float strength3 = texture(DiffuseSampler0, texCoord + vec2(0.0, halfpixel.y) * offset).a;
    float strength4 = texture(DiffuseSampler0, texCoord - vec2(0.0, halfpixel.y) * offset).a;

    float averageStrength = 0.0;
    float components = 0.0;
    if (strength1 > 0.0) { averageStrength += strength1; components += 1.0; }
    if (strength2 > 0.0) { averageStrength += strength2; components += 1.0; }
    if (strength3 > 0.0) { averageStrength += strength3; components += 1.0; }
    if (strength4 > 0.0) { averageStrength += strength4; components += 1.0; }

    if (components == 0.0) {
        fragColor = vec4(0.0);
    } else {
        // Every pixel we go out, 0.85 the strength; the depth stays with its own column.
        fragColor = vec4(centre.rgb, averageStrength / components * 0.85);
    }
}
