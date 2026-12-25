package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;
/** Layered non-solid cloud bands at local flight altitudes. */
final class AtmosphereClouds {
    static void render(Matrix4f view,PlanetSurfaces surface,Vec3 camera,long time,float partial){
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int quads=0;
        double drift=(time+partial)*.018;
        for(int l=0;l<4;l++){
            double altitude=65+l*64,delta=altitude-camera.y;
            if(Math.abs(delta)<2)continue;
            double y=Math.max(-24,Math.min(24,delta*.16));
            for(int x=-8;x<8;x++)for(int z=-8;z<8;z++){
                double wx=Math.floor(camera.x/32)+x,wz=Math.floor(camera.z/32)+z;
                double n=field(new Vec3(wx+drift,l*3,wz),.26,482+surface.ordinal());
                if(n<.34)continue;
                int c=mix(surface.skyColor,0xf5e3c8,.22+n*.5);
                int a=channel(30+125*smooth(.34,.82,n));
                quads++;
                for(int k=0;k<4;k++){
                    float px=(float)((x+(k==1||k==2?1:0))*3.6-camera.x%32*.1125);
                    float pz=(float)((z+(k>=2?1:0))*3.6-camera.z%32*.1125);
                    b.vertex(view,px,(float)y,pz).color((c>>16)&255,(c>>8)&255,c&255,a).endVertex();
                }
            }
        }
        if(quads>0)BufferUploader.drawWithShader(b.end());else b.end().release();RenderSystem.disableBlend();
    }
}
