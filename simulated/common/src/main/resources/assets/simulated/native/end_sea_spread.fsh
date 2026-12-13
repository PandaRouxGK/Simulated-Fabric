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

    vec4 near1 = texture(DiffuseSampler0, texCoord - vec2(halfpixel.x, 0.0) * offset);
    vec4 near2 = texture(DiffuseSampler0, texCoord + vec2(halfpixel.x, 0.0) * offset);
    vec4 near3 = texture(DiffuseSampler0, texCoord + vec2(0.0, halfpixel.y) * offset);
    vec4 near4 = texture(DiffuseSampler0, texCoord - vec2(0.0, halfpixel.y) * offset);

    float averageStrength = 0.0;
    float components = 0.0;
    if (near1.a > 0.0) { averageStrength += near1.a; components += 1.0; }
    if (near2.a > 0.0) { averageStrength += near2.a; components += 1.0; }
    if (near3.a > 0.0) { averageStrength += near3.a; components += 1.0; }
    if (near4.a > 0.0) { averageStrength += near4.a; components += 1.0; }

    if (components == 0.0) {
        fragColor = vec4(0.0);
    } else {
        // The halo keeps the depth of the strongest neighbour, not the empty centre.
        float best = max(max(near1.a, near2.a), max(near3.a, near4.a));
        vec3 depth = near1.a >= best ? near1.rgb : near2.a >= best ? near2.rgb : near3.a >= best ? near3.rgb : near4.rgb;
        fragColor = vec4(depth, averageStrength / components * 0.85);
    }
}
