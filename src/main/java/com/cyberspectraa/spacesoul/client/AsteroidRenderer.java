package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.space.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.*;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Bounded deterministic visual encounters, no entities or chunk generation. */
final class AsteroidRenderer {
    private static final double CELL=1800000;
    record Rock(Vec3 center,double half,long seed){}
    static void render(Matrix4f view,Vec3 observer,long day,float partial,double speed){
        // Do not flicker through new encounter cells during faster-than-light flight.
        if(speed>20000000||!AsteroidBelt.contains(observer,day,partial))return;
        Vec3 sun=SolarSystem.sunCenter(day,partial),p=observer.subtract(sun);
        long cx=(long)Math.floor(p.x/CELL),cy=(long)Math.floor(p.y/CELL),cz=(long)Math.floor(p.z/CELL);
        List<Rock> rocks=new ArrayList<>();
        for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
            long x=cx+dx,y=cy+dy,z=cz+dz;
            long seed=x*73856093L^y*19349663L^z*83492791L^0x5a17c0deL;
            Random random=new Random(seed);
            if(random.nextDouble()>.42)continue;
            Vec3 center=sun.add((x+.15+.7*random.nextDouble())*CELL,(y+.15+.7*random.nextDouble())*CELL,(z+.15+.7*random.nextDouble())*CELL);
            double half=1800+random.nextDouble()*8500;
            double drift=Math.sin(SolarSystem.days(day,partial)*.16+random.nextDouble()*6.28)*12000;
            center=center.add(drift,0,-drift*.6);
            double d=center.distanceTo(observer);
            if(d>2.4e6||d<half*3)continue;
            rocks.add(new Rock(center,half,seed));
        }
        rocks.sort((a,b)->Double.compare(b.center().distanceToSqr(observer),a.center().distanceToSqr(observer)));
        if(rocks.isEmpty())return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(Rock rock:rocks){
            Vec3 rel=rock.center().subtract(observer),light=sun.subtract(rock.center()).normalize();
            double scale=22/(rel.length()+rock.half()*3);
            Random random=new Random(rock.seed());
            // Several offset cubes form a blocky irregular silhouette.
            for(int n=0;n<4;n++){
                double h=rock.half()*(n==0?1:.35+random.nextDouble()*.35);
                Vec3 off=n==0?Vec3.ZERO:new Vec3(random.nextDouble()*2-1,random.nextDouble()*2-1,random.nextDouble()*2-1).scale(rock.half());
                Vec3 center=rel.add(off);
                for(int f=0;f<6;f++){
                    Vec3 normal=face(f,0,0);
                    if(normal.dot(center)>=0)continue;
                    int color=shade(0x92877d,.28+.72*Math.max(0,normal.dot(light)));
                    for(Vec3 q:new Vec3[]{face(f,-1,-1),face(f,1,-1),face(f,1,1),face(f,-1,1)}){
                        Vec3 v=center.add(q.scale(h)).scale(scale);
                        b.vertex(view,(float)v.x,(float)v.y,(float)v.z).color((color>>16)&255,(color>>8)&255,color&255,255).endVertex();
                    }
                }
            }
        }
        BufferUploader.drawWithShader(b.end());
    }
}
