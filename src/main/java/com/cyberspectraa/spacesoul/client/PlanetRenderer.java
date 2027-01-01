package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.space.PlanetCatalog;
import com.cyberspectraa.spacesoul.space.SolarSystem;
import com.cyberspectraa.spacesoul.space.RingSystems;
import com.cyberspectraa.spacesoul.space.RingGeometry;
import com.cyberspectraa.spacesoul.space.CelestialDetail;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.EnumMap;
import java.util.function.UnaryOperator;
import static com.cyberspectraa.spacesoul.client.SpaceVisualMath.*;

/** Original cached planet materials; physical angular size except unresolved light points. */
final class PlanetRenderer {
    private static final int DETAIL=CelestialRenderer.DETAIL;
    private static final EnumMap<PlanetCatalog,int[][]> MATERIALS=new EnumMap<>(PlanetCatalog.class);
    private PlanetRenderer(){}

    static void render(Matrix4f view,PlanetCatalog planet,Vec3 center,Vec3 observer,Vec3 sun,
                       long day,float partial,UnaryOperator<Vec3> transform,boolean surface,float visibility){
        if(visibility<=.005f)return;
        Vec3 relative=center.subtract(observer);
        double distance=relative.length();
        if(distance<=planet.halfEdge)return;
        Vec3 light=sun.subtract(center).normalize();
        // A faint light point represents an unresolved distant disk, not an enlarged planet.
        if(CelestialDetail.unresolved(CloseBodyRenderer.pixels(planet.halfEdge,distance))){
            double phase=(1+light.dot(relative.normalize().scale(-1)))*.5;
            CloseBodyRenderer.point(view,transform.apply(relative),planet.tint,visibility*(.20+.80*Math.sqrt(Math.max(0,phase))));
            return;
        }
        SolarSystem.Frame frame=planet.frame(day,partial);
        UnaryOperator<Vec3> rotation=v->transform.apply(frame.toSpace(v));
        // Render ring before the planet so the opaque cube masks the far ring.
        rings(view,planet,relative,rotation,frame,visibility,false,1);
        CelestialRenderer.body(view,frame.toLocal(relative),planet.halfEdge,false,
                frame.toLocal(light),rotation,surface,visibility,
                MATERIALS.computeIfAbsent(planet,PlanetRenderer::material));
        rings(view,planet,relative,rotation,frame,visibility,true,1);
    }

    static void compressed(Matrix4f view,PlanetCatalog planet,Vec3 relative,double half,Vec3 light){
        if(relative.length()<=half)return;
        if(CelestialDetail.unresolved(CloseBodyRenderer.pixels(half,relative.length()))){
            CloseBodyRenderer.point(view,relative,planet.tint,.55);return;
        }
        var frame=new SolarSystem.Frame(new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));
        double scale=half/planet.halfEdge;
        rings(view,planet,relative,UnaryOperator.identity(),frame,1,false,scale);
        CelestialRenderer.body(view,relative,half,false,light,UnaryOperator.identity(),false,1,MATERIALS.computeIfAbsent(planet,PlanetRenderer::material));
        rings(view,planet,relative,UnaryOperator.identity(),frame,1,true,scale);
    }
    private static void rings(Matrix4f view,PlanetCatalog planet,Vec3 relative,UnaryOperator<Vec3> rotation,
                              SolarSystem.Frame frame,float visibility,boolean front,double scale){
        var bands=RingSystems.bands(planet.id());
        if(bands.isEmpty())return;
        Vec3 center=frame.toLocal(relative);
        // Project ring vertices by their true observer-relative direction, just like the
        // close-body renderer. A large ring never approaches the camera near clip plane.
        double opacity=RingGeometry.opacity(center.y/Math.max(1,center.length()));
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(var band:bands)for(int k=0;k<96;k++){
            double a=k/24.0,d=(k+1)/24.0;
            Vec3 mid=RingSystems.point((band.inner()+band.outer())*.5*scale,(a+d)*.5);
            if((mid.dot(center)<0)!=front)continue;
            int alpha=channel(band.alpha()*visibility*opacity*(.94+.06*Math.cos(k*1.05)));
            if(alpha==0)continue;
            put(b,view,rotation.apply(center.add(RingSystems.point(band.inner()*scale,a))).normalize().scale(24),band.color(),alpha);
            put(b,view,rotation.apply(center.add(RingSystems.point(band.outer()*scale,a))).normalize().scale(24),band.color(),alpha);
            put(b,view,rotation.apply(center.add(RingSystems.point(band.outer()*scale,d))).normalize().scale(24),band.color(),alpha);
            put(b,view,rotation.apply(center.add(RingSystems.point(band.inner()*scale,d))).normalize().scale(24),band.color(),alpha);
        }
        var mesh=b.endOrDiscardIfEmpty();if(mesh!=null)BufferUploader.drawWithShader(mesh);
        RenderSystem.disableBlend();
    }

    private static void put(BufferBuilder b,Matrix4f view,Vec3 p,int color,int alpha){
        b.vertex(view,(float)p.x,(float)p.y,(float)p.z)
                .color((color>>16)&255,(color>>8)&255,color&255,alpha).endVertex();
    }

    static int atlasColor(PlanetCatalog planet,int face,double u,double v){
        return CloseBodyRenderer.sample(MATERIALS.computeIfAbsent(planet,PlanetRenderer::material),DETAIL,face,u,v);
    }
    private static int[][] material(PlanetCatalog planet){
        int[][] result=new int[6][DETAIL*DETAIL];
        int seed=planet.ordinal()*201+93;
        for(int face=0;face<6;face++)for(int y=0;y<DETAIL;y++)for(int x=0;x<DETAIL;x++){
            Vec3 p=face(face,-1+2.0*(x+.5)/DETAIL,-1+2.0*(y+.5)/DETAIL).normalize();
            double field=fractal(p,8,seed), grain=fractal(p,55,seed+2);
            double bands=.5+.5*Math.sin(p.y*32+field*2.1+fractal(p,18,seed+8)*1.25);
            int color=switch(planet){
                case MERCURY->mix(0x54514e,0xc5bcb1,field*.75+grain*.25);
                case VENUS->mix(0xc09659,0xffe4aa,field*.55+bands*.45);
                case MARS->Math.abs(p.y)>.89+(field-.5)*.08?mix(0xc4b4a1,0xe4dfd5,grain):mix(mix(0x713f2a,0xb16d48,smooth(.25,.60,fractal(p,3,seed+9))),0xdca472,field*.55+grain*.18);
                case JUPITER->mix(0xa77958,0xf4e5cc,bands*.8+field*.2);
                case SATURN->mix(0xc0a37a,0xe5d4ac,bands*.65+field*.35);
                case URANUS->mix(0x78a9b7,0xb9e1df,bands*.35+field*.65);
                case NEPTUNE->mix(0x456ba9,0x98b6dc,bands*.55+field*.45);
                default->planet.tint;
            };
            if(planet==PlanetCatalog.JUPITER && p.distanceTo(new Vec3(.94,-.27,.18).normalize())<.14)
                color=mix(color,0xb86849,.8);
            result[face][y*DETAIL+x]=color;
        }
        return result;
    }
}
