package com.cyberspectraa.spacesoul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Overworld sky only: preserve vanilla fog, lightmap, weather and cloud hooks. */
public final class EarthSkyEffects extends DimensionSpecialEffects.OverworldEffects {
    @Override
    public boolean renderSky(ClientLevel level,int ticks,float partial,PoseStack poses,
                             Camera camera,Matrix4f projection,boolean foggy,Runnable setupFog){
        if(!Level.OVERWORLD.equals(level.dimension()) || foggy || camera.getFluidInCamera()!=FogType.NONE)
            return false;
        setupFog.run();
        float oldStart=RenderSystem.getShaderFogStart(),oldEnd=RenderSystem.getShaderFogEnd();
        try{
            RenderSystem.setShaderFogStart(10000f);
            RenderSystem.setShaderFogEnd(20000f);
            RenderSystem.setShaderColor(1,1,1,1);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            Matrix4f view=poses.last().pose();
            CloseBodyRenderer.configure(projection);
            
            Vec3 sun=SolarSystem.surfaceSun(level.getDayTime(),partial);
            float rain=level.getRainLevel(partial);
            Vec3 sky=level.getSkyColor(camera.getPosition(),partial);
            drawAtmosphere(view,sky,sun,rain);
            float stars=level.getStarBrightness(partial)*(1-rain);
            if(stars>.005f){
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                // Same inertial galactic background as space, transformed to the local Earth face.
                var frame=SolarSystem.earthFrame(level.getDayTime(),partial);
                Vec3 east=frame.z().scale(-1),up=frame.x(),south=frame.y().scale(-1);
                Matrix4f local=new Matrix4f().m00((float)east.x).m10((float)east.y).m20((float)east.z)
                    .m01((float)up.x).m11((float)up.y).m21((float)up.z)
                    .m02((float)south.x).m12((float)south.y).m22((float)south.z);
                Matrix4f skyView=new Matrix4f(view).mul(local);
                RenderSystem.setShaderColor(1,1,1,stars*.65f);
                SpaceSkyRenderer.renderBackground(skyView,projection);
                RenderSystem.setShaderColor(1,1,1,stars);
                SpaceSkyRenderer.renderStars(skyView,projection);
                RenderSystem.setShaderColor(1,1,1,1);
            }
            CelestialRenderer.surface(view,level.getDayTime(),partial,1-rain);
        }finally{
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderColor(1,1,1,1);
            RenderSystem.setShaderFogStart(oldStart);
            RenderSystem.setShaderFogEnd(oldEnd);
        }
        return true;
    }

    private static void drawAtmosphere(Matrix4f view,Vec3 sky,Vec3 sun,float rain){
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int grid=20;
        for(int face=0;face<6;face++)for(int y=0;y<grid;y++)for(int x=0;x<grid;x++){
            double step=2.0/grid,u=-1+x*step,v=-1+y*step;
            vertex(b,view,face(face,u,v).normalize(),sky,sun,rain);
            vertex(b,view,face(face,u+step,v).normalize(),sky,sun,rain);
            vertex(b,view,face(face,u+step,v+step).normalize(),sky,sun,rain);
            vertex(b,view,face(face,u,v+step).normalize(),sky,sun,rain);
        }
        BufferUploader.drawWithShader(b.end());
    }

    private static void vertex(BufferBuilder b,Matrix4f view,Vec3 p,Vec3 sky,Vec3 sun,float rain){
        int base=rgb(sky.x*255,sky.y*255,sky.z*255);
        double day=smooth(-.18,.24,sun.y);
        double horizon=Math.exp(-Math.abs(p.y)*4);
        int color=mix(base,rgb(184*day+5,195*day+7,215*day+11),horizon*.55);
        double dusk=(1-smooth(.03,.32,Math.abs(sun.y)))*Math.pow(Math.max(0,p.dot(sun)),5)*horizon*(1-rain);
        color=mix(color,0xf5a166,dusk*.8);
        if(p.y<0)color=shade(color,1-.55*smooth(0,.65,-p.y));
        Vec3 pos=p.scale(32);
        b.vertex(view,(float)pos.x,(float)pos.y,(float)pos.z)
            .color((color>>16)&255,(color>>8)&255,color&255,255).endVertex();
    }
}
