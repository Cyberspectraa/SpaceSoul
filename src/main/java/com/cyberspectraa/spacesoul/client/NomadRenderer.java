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
        static final List<NomadMesh.Face> GLASS=GROUPS.stream().flatMap(List::stream).filter(NomadMesh.Face::glass).toList();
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
        float pitch=ship.hullPitch(partial);
        if(Math.abs(pitch)>.001f){
            double py=com.cyberspectraa.spacesoul.ship.NomadHelm.EYE_Y*16,pz=com.cyberspectraa.spacesoul.ship.NomadHelm.EYE_Z*16;
            pose.translate(0,py,pz);pose.mulPose(Axis.XP.rotationDegrees(-pitch));pose.translate(0,-py,-pz);
        }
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
        if(pilot&&!mc.options.hideGui)dashboard(pose,buffers,ship,partial);
        // Glass is queued for a late colour-only pass after all opaque entities, including passengers.
        NomadGlazing.queue(ship,pose.last().pose(),inside?.10f:.35f);
        VertexConsumer transparent=buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        for(int i=0;i<NomadGeometry.GROUPS.length;i++){
            var group=NomadGeometry.GROUPS[i];pose.pushPose();animate(pose,group,ship,partial);
            if(group.kind()==1)plume(pose,transparent,group.x(),group.z(),lengths[i],true);
            pose.popPose();
        }
        pose.popPose();
        if(ship.parked()&&mc.getEntityRenderDispatcher().shouldRenderHitBoxes()&&mc.player!=null&&mc.player.distanceToSqr(ship)<24*24){
            var lines=buffers.getBuffer(RenderType.lines());int n=0;
            for(var box:ship.interiorBoxes()){if(n++>=768)break;net.minecraft.client.renderer.LevelRenderer.renderLineBox(pose,lines,box.move(-ship.getX(),-ship.getY(),-ship.getZ()),.1f,.8f,.95f,.8f);}
        }
        super.render(ship,yaw,partial,pose,buffers,light);
    }
    static List<NomadMesh.Face> glazing(){return Mesh.GLASS;}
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
    private static void dashboard(PoseStack p,MultiBufferSource buffers,KestrelEntity ship,float partial){
        var mc=Minecraft.getInstance();var state=AstroNetwork.client();String mode;
        String nav,dist;
        if(ship.space()){
            String id=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target())));
            var sample=AstroNetwork.sample(ship.level().getDayTime(),0);
            nav=SolarNavigationHud.title(id);
            dist=SolarNavigationHud.distance(AstroFlight.surfaceDistance(id,mc.player.position().add(sample.offset()),sample.day(),sample.partial()));
            mode=state.automatic()?"GUIDED":state.enabled()?(KestrelControls.mouseSteering()?"MOUSE":"CRUISE"):"HOLD";
        }else{
            nav=String.format(Locale.ROOT,"ALT %.0f m",ship.getY());
            dist="EXIT Y "+NaturalTravel.launchAltitude(ship.level());
            mode=ship.onGround()?"PARKED":"VTOL";
        }
        String speed=SolarNavigationHud.speed(ship.space()?state.speed():ship.actualSpeed());
        String gear=ship.gear(1)>.9?"GEAR DOWN":ship.gear(1)<.1?"GEAR UP":"GEAR MOV";
        String ramp=ship.ramp(1)>.9?"RAMP OPEN":ship.ramp(1)>.04?"RAMP MOV":"RAMP SHUT";
        p.pushPose();p.translate(0,27,-58);p.mulPose(Axis.XP.rotationDegrees(-12));p.translate(0,-27,58);
        var hot=NomadCockpit.holding(ship)?NomadCockpit.target(ship,partial):com.cyberspectraa.spacesoul.ship.NomadPanel.Panel.NONE;
        var ranges=com.cyberspectraa.spacesoul.ship.NomadPanel.X;
        for(int i=0;i<ranges.length;i++)screen(p,buffers,(float)ranges[i][0],(float)ranges[i][1],hot.ordinal()==i+1);
        commsPanel(p,buffers);
        panel(p,buffers,-6.2f,12.4f,"NAV / "+mode,nav,dist,ship.space()?"RMB ATLAS":"LAUNCH FIRST");
        panel(p,buffers,8.8f,9.4f,speed,"LEVEL "+ship.speedLevel()+"/5",gear,ramp);
        p.popPose();
    }
    private static void flat(PoseStack p,VertexConsumer v,float x,float y,float X,float Y,float z,int color,float alpha,float u,float t,float U,float T){
        float r=((color>>16)&255)/255f,g=((color>>8)&255)/255f,b=(color&255)/255f;
        float[][] q={{x,y,u,T},{X,y,U,T},{X,Y,U,t},{x,Y,u,t}};
        for(float[] a:q)v.vertex(p.last().pose(),a[0],a[1],z).color(r,g,b,alpha).uv(a[2],a[3]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(p.last().normal(),0,0,1).endVertex();
    }
    private static void screen(PoseStack p,MultiBufferSource buffers,float x,float X,boolean hot){
        var v=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        flat(p,v,x,27.82f,X,35.08f,-55.48f,0x102d35,1,0,0,1,1);
        for(int i=0;i<18;i++){
            float y=27.9f+i*.39f;
            flat(p,v,x+.08f,y,X-.08f,y+.075f,-55.46f,0x0b222a,1,0,0,1,1);
        }
        flat(p,v,x+.12f,34.88f,X-.12f,35.02f,-55.45f,hot?0x9cf2df:0x3a6570,1,0,0,1,1);
    }
    private static void commsPanel(PoseStack p,MultiBufferSource buffers){
        var state=AstroNetwork.comms();
        if(state.mode()!=3){
            panel(p,buffers,-18.2f,9.4f,"COMMS",state.mode()==1?"CALLING":state.mode()==2?"INCOMING":state.discoverable()?"AVAILABLE":"OFFLINE",state.mode()!=0?state.name():state.audio()?"RADIO READY":"VOICE OFF","RMB COMMS");
            return;
        }
        var mc=Minecraft.getInstance();
        var info=mc.getConnection()==null?null:mc.getConnection().getPlayerInfo(state.peer());
        var skin=state.npc()?new ResourceLocation("minecraft","textures/entity/villager/villager.png"):info==null?net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin(state.peer()):info.getSkinLocation();
        var v=buffers.getBuffer(RenderType.entityCutoutNoCull(skin));
        // A live low-rate pixel portrait: actual skin, quantized head direction and audio meter.
        float center=-13.5f+state.yaw()/65f*.6f,half=1.5f-.35f*Math.abs(state.yaw()/65f);
        float top=33.4f-state.pitch()/40f*.35f;
        if(state.npc()){
            // Vanilla villager texture, same world-space portrait and 5Hz head pose as player calls.
            flat(p,v,center-2.05f,29.35f,center+2.05f,top-2.7f,-55.43f,0xb0e3df,1,22/64f,26/64f,30/64f,38/64f);
            flat(p,v,center-half,top-3.4f,center+half,top,-55.42f,0xbce9e0,1,8/64f,8/64f,16/64f,18/64f);
            var nose=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
            flat(p,nose,center-.31f,top-3.18f,center+.31f,top-2.05f,-55.40f,0x8f7561,1,0,0,1,1);
        }else{
            flat(p,v,center-2.05f,29.5f,center+2.05f,top-2.2f,-55.43f,0xb0e3df,1,20/64f,20/64f,28/64f,32/64f);
            flat(p,v,center-half,top-3,center+half,top,-55.42f,0xbce9e0,1,8/64f,8/64f,16/64f,16/64f);
            var overlay=buffers.getBuffer(RenderType.entityTranslucent(skin));
            flat(p,overlay,center-half,top-3,center+half,top,-55.40f,0xbce9e0,1,40/64f,8/64f,48/64f,16/64f);
        }
        var meter=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(int i=0;i<10;i++)flat(p,meter,-18.1f+i*.9f,28.05f,-17.4f+i*.9f,28.28f,-55.39f,i<state.activity()/10?0x78e7bf:0x214a51,1,0,0,1,1);
        Font font=mc.font;p.pushPose();p.translate(-18.1f,34.85f,-55.38f);p.scale(.15f,-.15f,.15f);
        font.drawInBatch(font.plainSubstrByWidth(state.name(),60),0,0,0xffc1f4ed,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);
        font.drawInBatch(state.npc()?"TEST / 5 FPS":state.audio()?"LIVE / 5 FPS":"VOICE OFF",0,35,0xffa0d8d4,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);p.popPose();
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
