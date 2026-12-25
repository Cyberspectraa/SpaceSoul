package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.WorldHazards;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.Arrays;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Continuous cloud density sheets in world coordinates. Altitude and edges fade smoothly. */
final class AtmosphereClouds {
    private static final double CELL=24,SCALE=.1125;
    static void render(Matrix4f view,PlanetSurfaces surface,Vec3 camera,long time,float partial){
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        double strength=WorldHazards.sample(surface.id,time,partial).strength();
        double drift=(time+partial)*.009;
        long cx=(long)Math.floor(camera.x/CELL),cz=(long)Math.floor(camera.z/CELL);
        Integer[] order={0,1,2,3};
        Arrays.sort(order,(a,d)->Double.compare(Math.abs(65+d*64-camera.y),Math.abs(65+a*64-camera.y)));
        for(int l:order){
            double altitude=65+l*64,delta=altitude-camera.y;
            double fade=smooth(1,12,Math.abs(delta))*(1-smooth(175,255,Math.abs(delta)));
            if(fade<.005)continue;
            // Camera-relative only at final vertex translation: no altitude clamps or modulo jumps.
            double y=delta*SCALE;
            // Cache continuous samples shared by neighbouring quads.
            int grid=25;
            double[][] densities=new double[grid][grid];
            for(int x=0;x<grid;x++)for(int z=0;z<grid;z++){
                double wx=cx+x-12,wz=cz+z-12;
                Vec3 p=new Vec3(wx+drift*(1+l*.17),l*5,wz-drift*.28);
                densities[x][z]=.72*field(p,.23,482+surface.ordinal())+.28*field(p,.62,912+l);
            }
            for(int x=0;x<grid-1;x++)for(int z=0;z<grid-1;z++){
                for(int k=0;k<4;k++){
                    int ix=x+(k==1||k==2?1:0),iz=z+(k>=2?1:0);
                    double n=densities[ix][iz];
                    double px=((cx+ix-12)*CELL-camera.x)*SCALE,pz=((cz+iz-12)*CELL-camera.z)*SCALE;
                    double edge=1-smooth(19,30,Math.hypot(px,pz));
                    double opacity=fade*edge*smooth(.23,.73,n+strength*.12);
                    int c=mix(shade(surface.skyColor,.76-strength*.14),0xe8d8bc,.17+n*.48);
                    int a=channel(opacity*(100+strength*52));
                    b.vertex(view,(float)px,(float)y,(float)pz).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
                }
            }
        }
        var rendered=b.endOrDiscardIfEmpty();
        if(rendered!=null)BufferUploader.drawWithShader(rendered);
        RenderSystem.disableBlend();
    }
}
