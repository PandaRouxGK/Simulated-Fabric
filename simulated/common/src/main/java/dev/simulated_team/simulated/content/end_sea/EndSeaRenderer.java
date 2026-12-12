package dev.simulated_team.simulated.content.end_sea;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.fabric.client.render.NativeEndSeaLayers;
import dev.simulated_team.simulated.fabric.registry.NativeVertexSnapshot;
import foundry.veil.api.event.VeilRenderLevelStageEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Original 48-layer End Sea effect, submitted as level geometry inside the 26.4 world pass. */
public final class EndSeaRenderer {
    private static final int LAYER_COUNT=48;
    private static final Vec3[] LAYER_COLORS = new Vec3[]{
            new Vec3(0.022087, 0.098399, 0.110818),
            new Vec3(0.011892, 0.095924, 0.089485),
            new Vec3(0.027636, 0.101689, 0.100326),
            new Vec3(0.046564, 0.109883, 0.114838),
            new Vec3(0.064901, 0.117696, 0.097189),
            new Vec3(0.063761, 0.086895, 0.123646),
            new Vec3(0.084817, 0.111994, 0.166380),
            new Vec3(0.097489, 0.154120, 0.091064),
            new Vec3(0.106152, 0.131144, 0.195191),
            new Vec3(0.097721, 0.110188, 0.187229),
            new Vec3(0.133516, 0.138278, 0.148582),
            new Vec3(0.070006, 0.243332, 0.235792),
            new Vec3(0.196766, 0.142899, 0.214696),
            new Vec3(0.047281, 0.315338, 0.321970),
            new Vec3(0.204675, 0.390010, 0.302066),
            new Vec3(0.080955, 0.314821, 0.661491)
    };

    public static void tick() {}

    public static void render(VeilRenderLevelStageEvent.Stage stage,VeilRenderLevelStageEvent.Context context) {
        // COLLECT_SUBMITS is inside the world pass, so the layers ride the level's own draw list.
        if(stage!=VeilRenderLevelStageEvent.Stage.COLLECT_SUBMITS)return;
        if(!EndSeaShadowRenderer.isEnabled())return;
        var minecraft=Minecraft.getInstance();
        var physics=minecraft.level==null?null:EndSeaPhysicsData.of(minecraft.level);
        var shadowBuffer=EndSeaShadowRenderer.getShadowsFramebuffer();
        if(physics==null||minecraft.player==null||shadowBuffer==null)return;
        var camera=context.camera();
        var renderOrigin=EndSeaShadowRenderer.getLastRenderOrigin();
        final float radius=EndSeaShadowRenderer.SHADOW_VOLUME_RADIUS;
        final float offsetX=(float)(renderOrigin.x()-camera.pos.x);
        final float offsetZ=(float)(renderOrigin.z()-camera.pos.z);
        final float originY=(float)(physics.startY()-camera.pos.y);
        final float renderTime=minecraft.player.tickCount+camera.cameraEntityPartialTicks;
        final var vertices=new NativeVertexSnapshot.Capture();
        final var pose=new PoseStack().last();
        for (int i = 0; i < LAYER_COUNT; i++) {
            final Vec3 layer = LAYER_COLORS[i % LAYER_COLORS.length].normalize();
            final float yCoord = originY - i / 2f;
            final float uvScale = radius * 2.0f / 25.0f;
            final float uvShift = (float) Mth.frac(renderTime / 2000.0) + (float) (renderOrigin.z() / radius * uvScale / 2f);
            final float parallelUVShift = (float) ((float) (layer.x + layer.y) + (renderOrigin.x() / radius * uvScale / 2f));
            final int color = 0xff000000
                    | (channel(layer.x) << 16) | (channel(layer.y) << 8) | channel(layer.z);

            vertices.addVertex(pose, offsetX - radius, yCoord, offsetZ - radius)
                    .setColor(color).setUv(0.0f + parallelUVShift, 0.0f + uvShift).setUv2(0, 0);
            vertices.addVertex(pose, offsetX + radius, yCoord, offsetZ - radius)
                    .setColor(color).setUv(uvScale + parallelUVShift, 0.0f + uvShift).setUv2(LIGHTMAP_ONE, 0);
            vertices.addVertex(pose, offsetX + radius, yCoord, offsetZ + radius)
                    .setColor(color).setUv(uvScale + parallelUVShift, uvScale + uvShift).setUv2(LIGHTMAP_ONE, LIGHTMAP_ONE);
            vertices.addVertex(pose, offsetX - radius, yCoord, offsetZ + radius)
                    .setColor(color).setUv(0.0f + parallelUVShift, uvScale + uvShift).setUv2(0, LIGHTMAP_ONE);
        }
        context.submitNodeCollector().submitCustomGeometry(new PoseStack(),NativeEndSeaLayers.type(),vertices.finish());
    }

    /** UV2 is a lightmap attribute: 16-bit integers, so the shadow UV is stored scaled. */
    private static final int LIGHTMAP_ONE = 65535;

    private static int channel(double value){return (int)(value*255.0<0?0:Math.min(value*255.0,255.0));}
    private EndSeaRenderer(){}
}
