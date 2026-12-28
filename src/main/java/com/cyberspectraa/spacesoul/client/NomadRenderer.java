package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.NomadEffects;
import com.cyberspectraa.spacesoul.space.NaturalTravel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Approved N-01 exterior and interior, baked occlusion, animated group pivots and three real screens. */
public final class NomadRenderer extends EntityRenderer<KestrelEntity> {
    private static final ResourceLocation WHITE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/kestrel_white.png");
    private static final int FULL=LightTexture.FULL_BRIGHT;
    private static final class Mesh {
        static final List<List<NomadMesh.Face>> GROUPS=build();
        static List<List<NomadMesh.Face>> build(){
            List<List<NomadMesh.Face>> result=new ArrayList<>();
            for(var ignored:NomadGeometry.GROUPS)result.add(new ArrayList<>());
            for(var face:NomadMesh.bake(NomadGeometry.GROUPS))result.get(face.group()).add(face);
            return result;
        }
    }
    public NomadRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=2f;}
    @Override public ResourceLocation getTextureLocation(KestrelEntity ship){return WHITE;}
    @Override public void render(KestrelEntity ship,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();
        boolean pilot=mc.player!=null&&mc.player.getVehicle()==ship;
        boolean inside=pilot&&mc.options.getCameraType().isFirstPerson();
        float bank=inside?0:ship.bank(partial);
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        pose.scale(1/16f,1/16f,1/16f);
        pose.translate(0,21,0);pose.mulPose(Axis.ZP.rotationDegrees(bank));pose.translate(0,-21,0);
        float[] lengths=new float[NomadGeometry.GROUPS.length];
        VertexConsumer opaque=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(int i=0;i<NomadGeometry.GROUPS.length;i++){
            var group=NomadGeometry.GROUPS[i];
            pose.pushPose();animate(pose,group,ship,partial);
            for(var face:Mesh.GROUPS.get(i))if(!face.glass())draw(pose,opaque,face,face.emissive()?FULL:light,1);
            if(group.kind()==1){
                lengths[i]=length(ship,group,partial,bank);
                plume(pose,opaque,group.x(),group.z(),lengths[i],false);
            }
            pose.popPose();
        }
        if(pilot&&!mc.options.hideGui)dashboard(pose,buffers,ship);
        VertexConsumer transparent=buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        for(int i=0;i<NomadGeometry.GROUPS.length;i++){
            var group=NomadGeometry.GROUPS[i];pose.pushPose();animate(pose,group,ship,partial);
            for(var face:Mesh.GROUPS.get(i))if(face.glass())draw(pose,transparent,face,light,inside?.10f:.35f);
            if(group.kind()==1)plume(pose,transparent,group.x(),group.z(),lengths[i],true);
            pose.popPose();
        }
        pose.popPose();super.render(ship,yaw,partial,pose,buffers,light);
    }
    private static void animate(PoseStack p,NomadGeometry.Group g,KestrelEntity ship,float partial){
        float angle=switch(g.kind()){
            case 1->-ship.tilt(partial);
            case 2->-88*(1-ship.gear(partial));
            case 3->88*(1-ship.gear(partial));
            case 5->122*ship.ramp(partial);
            default->0;
        };
        if(angle==0)return;
        p.translate(g.x(),g.y(),g.z());p.mulPose(Axis.XP.rotationDegrees(angle));p.translate(-g.x(),-g.y(),-g.z());
    }
    private static void draw(PoseStack p,VertexConsumer v,NomadMesh.Face face,int light,float alpha){
        var vertices=face.vertices();var n=face.normal();int c=face.color();
        float r=((c>>16)&255)/255f,g=((c>>8)&255)/255f,b=(c&255)/255f;
        // The vanilla entity render layer consumes quads. Triangulate convex clipped
        // polygons as degenerate quads (last two corners identical).
        for(int i=1;i+1<vertices.size();i++){
            vertex(p,v,vertices.get(0),n,r,g,b,alpha,light);
            vertex(p,v,vertices.get(i),n,r,g,b,alpha,light);
            vertex(p,v,vertices.get(i+1),n,r,g,b,alpha,light);
            vertex(p,v,vertices.get(i+1),n,r,g,b,alpha,light);
        }
    }
    private static void vertex(PoseStack p,VertexConsumer v,NomadMesh.V q,NomadMesh.V n,float r,float g,float b,float a,int light){
        v.vertex(p.last().pose(),(float)q.x(),(float)q.y(),(float)q.z()).color(r,g,b,a).uv(.5f,.5f)
         .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.last().normal(),(float)n.x(),(float)n.y(),(float)n.z()).endVertex();
    }
    private static float length(KestrelEntity ship,NomadGeometry.Group g,float partial,float bank){
        float power=ship.exhaust(partial);if(power<.03f)return 0;
        double desired=(ship.space()?32:23)*power*(.94+.06*Math.sin((ship.tickCount+partial)*.83+g.z()));
        var at=NomadEffects.world(ship,g.x(),12.5,g.z(),g.x(),g.z(),ship.tilt(partial),bank);
        var direction=NomadEffects.direction(ship,ship.tilt(partial),bank);
        return (float)(16*NomadEffects.clearLength(ship,at,direction,desired/16));
    }
    private static void plume(PoseStack p,VertexConsumer v,float x,float z,float length,boolean aura){
        if(length<.25f)return;
        int[] colors={0xe4ffff,0x9ceeff,0x5cccf5,0x318ddd,0x2264b7};
        for(int i=0;i<5;i++){
            float f=1-i*.16f,w=(aura?5.8f:4.2f)*f,d=(aura?8.1f:6f)*f,y=12.55f-i*length/5;
            var cube=new KestrelGeometry.Cube(x-w,y-length/5,z-d,x+w,y,z+d,x,y,z,0,0,0,aura?0x34b8fc:colors[i]);
            KestrelRenderer.box(p,v,cube,FULL,aura?.13f*(1-i*.16f):1);
        }
    }
    private static void dashboard(PoseStack p,MultiBufferSource buffers,KestrelEntity ship){
        var mc=Minecraft.getInstance();var state=AstroNetwork.client();String mode;
        String nav,dist;
        if(ship.space()){
            String id=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target())));
            var sample=AstroNetwork.sample(ship.level().getDayTime(),0);
            nav=SolarNavigationHud.title(id);
            dist=SolarNavigationHud.distance(AstroFlight.surfaceDistance(id,mc.player.position().add(sample.offset()),sample.day(),sample.partial()));
            mode=state.automatic()?"GUIDED":state.enabled()?"CRUISE":"HOLD";
        }else{
            nav=String.format(Locale.ROOT,"ALT %.0f m",ship.getY());
            dist="EXIT Y "+NaturalTravel.launchAltitude(ship.level());
            mode=ship.onGround()?"PARKED":"VTOL";
        }
        String speed=SolarNavigationHud.speed(ship.space()?state.speed():ship.actualSpeed());
        String gear=ship.gear(1)>.9?"GEAR DOWN":ship.gear(1)<.1?"GEAR UP":"GEAR MOV";
        String ramp=ship.ramp(1)>.9?"RAMP OPEN":ship.ramp(1)>.04?"RAMP MOV":"RAMP SHUT";
        p.pushPose();p.translate(0,27,-58);p.mulPose(Axis.XP.rotationDegrees(-12));p.translate(0,-27,58);
        panel(p,buffers,-18.2f,9.4f,"SYSTEMS",mode,gear,ramp);
        panel(p,buffers,-6.2f,12.4f,"NAVIGATION",nav,dist,"[B] ATLAS");
        panel(p,buffers,8.8f,9.4f,"SPEED",speed,"LEVEL "+ship.speedLevel()+"/5","WHEEL");
        p.popPose();
    }
    private static void panel(PoseStack p,MultiBufferSource buffers,float x,float width,String... lines){
        Font font=Minecraft.getInstance().font;
        p.pushPose();p.translate(x,34.8,-55.42);p.scale(.172f,-.172f,.172f);
        int limit=(int)(width/.172)-1;
        for(int i=0;i<lines.length;i++){
            String line=font.plainSubstrByWidth(lines[i],limit);
            font.drawInBatch(line,0,i*9,i==0?0xffe9bd77:0xffa9f1fa,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);
        }
        p.popPose();
    }
}
