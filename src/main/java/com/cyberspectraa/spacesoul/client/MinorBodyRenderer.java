package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.space.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Distant small-body cues and a comet tail, based on the same positions as the atlas. */
final class MinorBodyRenderer {
    static void render(Matrix4f view,Vec3 observer,Vec3 localEye,long day,float partial){
        Vec3 sun=SolarSystem.sunCenter(day,partial);
        for(var body:MinorBodies.values()){
            if(body==MinorBodies.BELT)continue;
            Vec3 center=body.center(day,partial),rel=center.subtract(observer);
            double distance=rel.length();
            // Real chunks are visible at docked asteroid sites. Do not double-render them.
            if(body.mineable()&&localEye.distanceTo(AsteroidSites.anchor(body))<600)continue;
            if(distance>12000000)continue;
            double scale=Math.min(1,20/(distance+body.half*3));
            Vec3 light=sun.subtract(center).normalize();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            BufferBuilder b=Tesselator.getInstance().getBuilder();
            b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            if(body==MinorBodies.COMET){
                Vec3 away=center.subtract(sun).normalize();
                Vec3 side=away.cross(rel.normalize()).normalize();
                if(side.lengthSqr()<.1)side=away.cross(new Vec3(0,1,0)).normalize();
                double length=Math.min(24000,6000*PlanetCatalog.AU_METRES*SolarSystem.PLANET_ORBIT_SCALE/center.distanceTo(sun));
                for(int i=0;i<24;i++){
                    double a=i/24.0,d=(i+1)/24.0;
                    Vec3 c=rel.add(away.scale(length*a)),e=rel.add(away.scale(length*d));
                    double w=body.half+length*.055*a,v=body.half+length*.055*d;
                    int alpha=channel(85*(1-a)*(1-a)),end=channel(85*(1-d)*(1-d));
                    put(b,view,c.subtract(side.scale(w)).normalize().scale(24),0x96d4e6,alpha);
                    put(b,view,c.add(side.scale(w)).normalize().scale(24),0x96d4e6,alpha);
                    put(b,view,e.add(side.scale(v)).normalize().scale(24),0xa7c8d8,end);
                    put(b,view,e.subtract(side.scale(v)).normalize().scale(24),0xa7c8d8,end);
                }
            }
            double half=body.half;
            if(body==MinorBodies.BELT){
                // A small group of silhouettes identifies the field, not a fictional planet cube.
                for(int k=0;k<9;k++){
                    double angle=k*2.39996323;Vec3 rock=rel.add(Math.cos(angle)*half*.8,Math.sin(k*3.3)*22,Math.sin(angle)*half*.8);
                    double h=5+k%5;
                    for(int f=0;f<6;f++){
                        Vec3 normal=face(f,0,0);if(normal.dot(rock)>=0)continue;
                        int color=shade(body.tint,.28+.72*Math.max(0,normal.dot(light)));
                        for(Vec3 v:new Vec3[]{face(f,-1,-1),face(f,1,-1),face(f,1,1),face(f,-1,1)})put(b,view,rock.add(v.scale(h)).scale(scale),color,255);
                    }
                }
                var mesh=b.endOrDiscardIfEmpty();if(mesh!=null)BufferUploader.drawWithShader(mesh);
                RenderSystem.disableBlend();continue;
            }
            for(int face=0;face<6;face++){
                Vec3 normal=face(face,0,0);if(normal.dot(rel)>=0)continue;
                int color=shade(body.tint,.28+.72*Math.max(0,normal.dot(light)));
                for(Vec3 v:new Vec3[]{face(face,-1,-1),face(face,1,-1),face(face,1,1),face(face,-1,1)})
                    put(b,view,rel.add(v.scale(half)).scale(scale),color,255);
            }
            var mesh=b.endOrDiscardIfEmpty();if(mesh!=null)BufferUploader.drawWithShader(mesh);
            RenderSystem.disableBlend();
        }
    }
    private static void put(BufferBuilder b,Matrix4f view,Vec3 p,int c,int a){
        b.vertex(view,(float)p.x,(float)p.y,(float)p.z).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
    }
}
