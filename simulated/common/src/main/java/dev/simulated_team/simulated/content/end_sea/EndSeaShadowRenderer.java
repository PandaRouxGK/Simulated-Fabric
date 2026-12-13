package dev.simulated_team.simulated.content.end_sea;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.mixinterface.PlotTerrainRenderStateExtension;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.void_anchor.VoidAnchorBlockEntity;
import dev.simulated_team.simulated.fabric.client.render.EndSeaShadowPass;
import dev.simulated_team.simulated.fabric.client.render.NativeEndSeaPass;
import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import foundry.veil.api.client.render.gpu.GpuFramebuffer;
import foundry.veil.api.client.render.gpu.GpuShaderSource;
import foundry.veil.api.client.render.vertex.VertexArray;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.server.packs.PackType;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import java.lang.Math;
import java.util.ArrayList;
import java.util.List;

public final class EndSeaShadowRenderer {
    public static final float SHADOW_VOLUME_RADIUS=128;
    private static final Vector3d SHADOW_CAMERA_POSITION=new Vector3d();
    private static boolean rendering,registered;
    private static final List<Vector3d> voidAnchors=new ArrayList<>();
    private static GpuFramebuffer target,swap;
    private static NativeEndSeaPass pass;
    private static EndSeaShadowPass shadowPass;
    private static GpuShaderSource shadowSources;
    /** Layers are drawn as level geometry; the shadow map runs before the level pass opens. */
    public static boolean isEnabled(){return true;}
    public static boolean shadowEnabled(){return true;}
    public static void register(){
        if(registered)return;registered=true;
        ClientLifecycleEvents.CLIENT_STOPPING.register(client->close());
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Simulated.path("end_sea"),
                (state,workers,barrier,game)->barrier.wait(null).thenRunAsync(EndSeaShadowRenderer::close,game));
    }
    /**
     * 26.4 opens its level pass around the whole in-world frame, so the shadow map runs at
     * {@code LevelRenderer.render} HEAD. It draws the extracted plot terrain itself instead of
     * {@code NativeFeatureScene}, whose {@code RenderBuffers.endFrame} fence is refused inside a pass.
     */
    public static void renderShadowMap(LevelRenderState state){
        var level=Minecraft.getInstance().level;
        var physics=level==null?null:EndSeaPhysicsData.of(level);
        if(physics==null||state.cameraRenderState==null){voidAnchors.clear();return;}
        var camera=state.cameraRenderState;
        var device=RenderSystem.getDevice();
        if(target==null){
            target=GpuFramebuffer.builder("End Sea shadows",1024,1024).color(GpuFormat.RGBA8_UNORM).depth(GpuFormat.D32_FLOAT).build(device);
            swap=GpuFramebuffer.builder("End Sea spread",1024,1024).color(GpuFormat.RGBA8_UNORM).depth(GpuFormat.D32_FLOAT).build(device);
        }
        if(shadowPass==null){
            shadowSources=new GpuShaderSource(Minecraft.getInstance().getResourceManager());
            shadowPass=new EndSeaShadowPass(device,shadowSources);
        }
        // 26.3 convention: the eye sits at the bottom of the slab and looks up, so depth 0 is the sea surface.
        SHADOW_CAMERA_POSITION.set(Math.floor(camera.pos.x),physics.startY()-SHADOW_VOLUME_RADIUS,Math.floor(camera.pos.z));
        var origin=SHADOW_CAMERA_POSITION;
        var offset=new Vector3f((float)(origin.x-camera.pos.x),(float)(origin.y-camera.pos.y),(float)(origin.z-camera.pos.z));
        // Near plane at the slab bottom maps to depth 1, the sea surface to 0, as the sea shader expects.
        var projection=new Matrix4f().setOrtho(-SHADOW_VOLUME_RADIUS,SHADOW_VOLUME_RADIUS,-SHADOW_VOLUME_RADIUS,SHADOW_VOLUME_RADIUS,
                SHADOW_VOLUME_RADIUS,.5f,true);
        var view=new Matrix4f().rotationX(-(float)(Math.PI/2)).translate(-offset.x,-offset.y,-offset.z);
        var encoder=device.createCommandEncoder();
        var owners=new ArrayList<VertexArray>();
        var meshes=new ArrayList<VertexArray.Draw>();
        var inputs=new ArrayList<EndSeaShadowPass.Input>();
        rendering=true;
        try{
            for(var section:((PlotTerrainRenderStateExtension)state).sable$getPlotTerrain()){
                var modelView=new Matrix4f(view)
                        .translate((float)section.cameraRelativeOrigin().x,(float)section.cameraRelativeOrigin().y,(float)section.cameraRelativeOrigin().z)
                        .rotate(section.orientation()).scale(section.scale());
                for(var layer:section.mesh().layers().entrySet()){
                    if(layer.getKey()==ChunkSectionLayer.TRANSLUCENT||layer.getValue().isEmpty())continue;
                    var mesh=VertexArray.create(device,"End Sea shadow section");
                    owners.add(mesh);
                    try(var memory=new ByteBufferBuilder(Math.max(1024,
                            layer.getValue().size()*DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize()))){
                        var vertices=new BufferBuilder(memory,PrimitiveTopology.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                        for(var vertex:layer.getValue())
                            vertices.addVertex(vertex.x(),vertex.y(),vertex.z()).setUv(vertex.u(),vertex.v()).setColor(vertex.color());
                        mesh.upload(encoder,vertices.buildOrThrow(),DefaultVertexFormat.POSITION_TEX_COLOR,VertexArray.DrawUsage.STATIC);
                    }
                    var draw=mesh.retain();
                    meshes.add(draw);
                    inputs.add(new EndSeaShadowPass.Input(draw,modelView));
                }
            }
            var atlas=Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
            try(var lease=shadowPass.render(encoder,target,projection,SHADOW_VOLUME_RADIUS,inputs,atlas.textureView(),atlas.sampler())){
                encoder.submit();
            }
        }finally{
            rendering=false;
            meshes.forEach(VertexArray.Draw::close);
            owners.forEach(VertexArray::close);
        }
        if(!Boolean.getBoolean("endsea.nospread"))nativePass().spread(target,swap);
    }
    public static NativeEndSeaPass nativePass(){if(pass==null)pass=new NativeEndSeaPass();return pass;}
    public static void renderVoidAnchors(net.minecraft.client.renderer.state.level.CameraRenderState camera){
        if(voidAnchors.isEmpty())return;
        var device=RenderSystem.getDevice();
        try(var target=foundry.veil.api.client.render.VeilRenderSystem.getMainFramebuffer();
            var mesh=VertexArray.create(device,"End Sea cracks");
            var memory=new ByteBufferBuilder(Math.max(1024,voidAnchors.size()*4*DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize()))){
            var vertices=new BufferBuilder(memory,PrimitiveTopology.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            for(var position:List.copyOf(voidAnchors)){
                var pose=new Matrix4f().translation((float)(position.x-camera.pos.x),(float)(position.y-camera.pos.y),(float)(position.z-camera.pos.z));
                vertices.addVertex(pose,-60,0,-60).setUv(0,0).setColor(.5f,0,0,1);
                vertices.addVertex(pose,60,0,-60).setUv(1,0).setColor(.5f,0,0,1);
                vertices.addVertex(pose,60,0,60).setUv(1,1).setColor(.5f,0,0,1);
                vertices.addVertex(pose,-60,0,60).setUv(0,1).setColor(.5f,0,0,1);
            }
            var encoder=RenderSystem.getDevice().createCommandEncoder();mesh.upload(encoder,vertices.buildOrThrow(),DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,VertexArray.DrawUsage.STATIC);encoder.submit();
            try(var draw=mesh.retain()){nativePass().cracks(target,camera.projectionMatrix,camera.viewRotationMatrix,draw);}
        }finally{voidAnchors.clear();}
    }
    public static @Nullable GpuFramebuffer getShadowsFramebuffer(){return target;}
    public static boolean renderingShadowMap(){return rendering;}
    public static Vector3dc getLastRenderOrigin(){return new Vector3d(SHADOW_CAMERA_POSITION);}
    public static void addVoidAnchor(VoidAnchorBlockEntity anchor){
        if(rendering||SimpleSubLevelGroupRenderer.isRendering())return;
        addVoidAnchor(Sable.HELPER.projectOutOfSubLevel(anchor.getLevel(),JOMLConversion.atCenterOf(anchor.getBlockPos())));
    }
    public static void addVoidAnchor(Vector3dc position){
        if(rendering||SimpleSubLevelGroupRenderer.isRendering())return;
        var copy=new Vector3d(position);if(!voidAnchors.contains(copy))voidAnchors.add(copy);
    }
    public static void close(){
        if(target!=null){target.close();target=null;}if(swap!=null){swap.close();swap=null;}
        if(pass!=null){pass.close();pass=null;}
        if(shadowPass!=null){shadowPass.close();shadowPass=null;}
        if(shadowSources!=null){shadowSources.close();shadowSources=null;}
        voidAnchors.clear();
    }
    private EndSeaShadowRenderer(){}
}
