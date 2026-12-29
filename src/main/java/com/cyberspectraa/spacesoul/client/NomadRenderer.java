package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.ShipStyle;
import com.cyberspectraa.spacesoul.ship.NomadFit;
import com.cyberspectraa.spacesoul.ship.NomadRamp;
import com.cyberspectraa.spacesoul.ship.NomadPanel;
import com.cyberspectraa.spacesoul.ship.SwiftFit;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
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

/** Approved Blockline R2 mesh, cached faces, animated group pivots and three real screens. */
public final class NomadRenderer extends EntityRenderer<KestrelEntity> {
    private static final ResourceLocation ATLAS=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/nomad_textured.png");
    private static final ResourceLocation WHITE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/kestrel_white.png");
    private static final int FULL=LightTexture.FULL_BRIGHT;
    private record Group(float x,float y,float z,int kind,int index,List<NomadMesh.Face> faces){}
    private static final class Mesh {
        static final List<Group> GROUPS=load();
        static final List<NomadMesh.Face> GLASS=GROUPS.stream().flatMap(g->g.faces().stream()).filter(NomadMesh.Face::glass).toList();
        static NomadMesh.V vec(JsonArray a){return new NomadMesh.V(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
        static List<Group> load(){
            try(var in=NomadRenderer.class.getResourceAsStream("/assets/spacesoul/ships/nomad_textured.json")){
                if(in==null)throw new IllegalStateException("Nomad Blockline resource missing");
                var arr=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();
                List<Group> result=new ArrayList<>();
                for(var entry:arr){
                    var g=entry.getAsJsonObject();var p=vec(g.getAsJsonArray("pivot"));
                    List<NomadMesh.Face> faces=new ArrayList<>();
                    for(var element:g.getAsJsonArray("faces")){
                        var a=element.getAsJsonArray();List<NomadMesh.V> points=new ArrayList<>();
                        for(var q:a.get(4).getAsJsonArray())points.add(vec(q.getAsJsonArray()));
                        List<NomadMesh.V> uv=new ArrayList<>();for(var q:a.get(5).getAsJsonArray()){var t=q.getAsJsonArray();uv.add(new NomadMesh.V(t.get(0).getAsDouble(),t.get(1).getAsDouble(),0));}
                        faces.add(new NomadMesh.Face(result.size(),a.get(0).getAsInt(),a.get(1).getAsBoolean(),a.get(2).getAsBoolean(),vec(a.get(3).getAsJsonArray()),List.copyOf(points),List.copyOf(uv)));
                    }
                    result.add(new Group((float)p.x(),(float)p.y(),(float)p.z(),g.get("kind").getAsInt(),g.get("index").getAsInt(),List.copyOf(faces)));
                }
                return List.copyOf(result);
            }catch(IOException e){throw new IllegalStateException("Nomad Blockline mesh load",e);}
        }
    }
    public NomadRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=2f;}
    @Override public ResourceLocation getTextureLocation(KestrelEntity ship){return ATLAS;}
    @Override public void render(KestrelEntity ship,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();
        boolean pilot=mc.player!=null&&(mc.player.getVehicle()==ship||ship.cabinMember(mc.player));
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
        for(var group:Mesh.GROUPS){
            pose.pushPose();animate(pose,group,ship,partial);
            VertexConsumer opaque=buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
            for(var face:group.faces())if(!face.glass())draw(pose,opaque,face,face.emissive()?FULL:light,1);
            if(group.kind()==1){
                ShipVisuals.fire(pose,buffers,group.x(),(float)NomadFit.NOZZLE_Y,group.z(),4.16f,length(ship,group,partial,bank),false);
            }
            if(group.kind()==4)mainPlumes(ship,pose,buffers,partial,bank);
            pose.popPose();
        }
        servicePanel(pose,buffers,ship);
        if(pilot&&!mc.options.hideGui)dashboard(pose,buffers,ship,partial);
        // Glass is queued for a late colour-only pass after all opaque entities, including passengers.
        NomadGlazing.queue(ship,pose.last().pose(),inside?.10f:.35f);
        ShipVisuals.speed(pose,buffers,ship,partial);
        pose.popPose();
        if(ship.parked()&&mc.getEntityRenderDispatcher().shouldRenderHitBoxes()&&mc.player!=null&&mc.player.distanceToSqr(ship)<24*24){
            var lines=buffers.getBuffer(RenderType.lines());int n=0;
            for(var box:ship.interiorBoxes()){if(n++>=768)break;net.minecraft.client.renderer.LevelRenderer.renderLineBox(pose,lines,box.move(-ship.getX(),-ship.getY(),-ship.getZ()),.1f,.8f,.95f,.8f);}
        }
        super.render(ship,yaw,partial,pose,buffers,light);
    }
    static List<NomadMesh.Face> glazing(){return Mesh.GLASS;}
    private static void animate(PoseStack p,Group g,KestrelEntity ship,float partial){
        p.translate(g.x(),g.y(),g.z());
        if(g.kind()==1)p.mulPose(Axis.XP.rotationDegrees(-ship.tilt(partial)));
        else if(g.kind()==2)p.scale(1,(float)SwiftFit.gearScale(ship.gear(partial)),1);
        else if(g.kind()==5)p.mulPose(Axis.ZP.rotationDegrees(65*ship.lockerOpen(g.index(),partial)));
        else if(g.kind()==3)p.mulPose(Axis.XP.rotationDegrees((float)NomadRamp.ANGLE*ship.ramp(partial)));
        p.translate(-g.x(),-g.y(),-g.z());
    }
    static void draw(PoseStack p,VertexConsumer v,NomadMesh.Face face,int light,float alpha){
        var vertices=face.vertices();var n=face.normal();int c=face.color();
        boolean textured=face.uv().size()==vertices.size();
        float r=textured?1:((c>>16)&255)/255f,g=textured?1:((c>>8)&255)/255f,b=textured?1:(c&255)/255f;
        // The vanilla entity render layer consumes quads. Triangulate convex clipped
        // polygons as degenerate quads (last two corners identical).
        for(int i=1;i+1<vertices.size();i++){
            vertex(p,v,vertices.get(0),n,r,g,b,alpha,light,textured?face.uv().get(0):new NomadMesh.V(.5,.5,0));
            vertex(p,v,vertices.get(i),n,r,g,b,alpha,light,textured?face.uv().get(i):new NomadMesh.V(.5,.5,0));
            vertex(p,v,vertices.get(i+1),n,r,g,b,alpha,light,textured?face.uv().get(i+1):new NomadMesh.V(.5,.5,0));
            vertex(p,v,vertices.get(i+1),n,r,g,b,alpha,light,textured?face.uv().get(i+1):new NomadMesh.V(.5,.5,0));
        }
    }
    private static void vertex(PoseStack p,VertexConsumer v,NomadMesh.V q,NomadMesh.V n,float r,float g,float b,float a,int light,NomadMesh.V uv){
        v.vertex(p.last().pose(),(float)q.x(),(float)q.y(),(float)q.z()).color(r,g,b,a).uv((float)uv.x(),(float)uv.y())
         .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.last().normal(),(float)n.x(),(float)n.y(),(float)n.z()).endVertex();
    }
    private static float length(KestrelEntity ship,Group g,float partial,float bank){
        float power=(float)SwiftFit.liftPower(ship.exhaust(partial),ship.tilt(partial),ship.space());if(power<.03f)return 0;
        double desired=(ship.space()?32:23)*power*(.94+.06*Math.sin((ship.tickCount+partial)*.83+g.z()));
        var at=NomadEffects.world(ship,g.x(),NomadFit.NOZZLE_Y,g.z(),g.x(),g.z(),ship.tilt(partial),bank);
        var direction=NomadEffects.direction(ship,ship.tilt(partial),bank);
        return (float)(16*NomadEffects.clearLength(ship,at,direction,desired/16));
    }
    private static void mainPlumes(KestrelEntity ship,PoseStack p,MultiBufferSource b,float partial,float bank){
        double power=SwiftFit.mainPower(ship.exhaust(partial),ship.tilt(partial));
        if(power<.03)return;
        for(int side:new int[]{-1,1}){
            float x=(float)(side*NomadFit.MAIN_X),y=(float)NomadFit.MAIN_Y,z=(float)NomadFit.MAIN_Z;
            var at=NomadEffects.world(ship,x,y,z,x,z,0,bank);
            float length=(float)(16*NomadEffects.clearLength(ship,at,NomadEffects.mainDirection(ship,bank),(ship.space()?3.2:1.7)*power));
            ShipVisuals.fire(p,b,x,y,z,6.5f,length,true);
        }
    }
    private static void servicePanel(PoseStack p,MultiBufferSource buffers,KestrelEntity ship){
        p.pushPose();
        // Aisle-facing screen, normal toward negative X; text runs toward aft.
        p.translate(10.80,34.55,44.95);p.mulPose(Axis.YP.rotationDegrees(-90));
        ShipVisuals.screen(p,buffers,0,11.3f,-7f,.30f,0,false);
        p.translate(.15,0,.07);p.scale(.135f,-.135f,.135f);
        Font font=Minecraft.getInstance().font;
        String[] lines={"LIFE SUPPORT",ship.cabinField()?"FIELD ACTIVE":"FIELD STANDBY",ship.rampState()>.01?"RAMP OPEN":"RAMP SEALED","RMB STATUS"};
        for(int i=0;i<lines.length;i++)font.drawInBatch(font.plainSubstrByWidth(lines[i],82),0,i*12,i==0?0xffe9bd77:0xffa9f1fa,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);
        p.popPose();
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
        var hot=NomadCockpit.holding(ship)?NomadCockpit.target(ship,partial):NomadPanel.Panel.NONE;
        for(int i=0;i<NomadPanel.X.length;i++){
            float x=(float)NomadPanel.X[i][0],X=(float)NomadPanel.X[i][1];
            ShipVisuals.screen(p,buffers,x,X,(float)NomadPanel.BOTTOM,(float)NomadPanel.TOP,(float)NomadPanel.FACE_Z,hot.ordinal()==i+1);
            // The original portrait and readout helpers are also used by Swift.
            // Map their canonical screen coordinates to this model's recessed display.
            float[] oldLeft={-18.4f,-6.4f,8.6f},oldWidth={9.8f,12.8f,9.8f};
            p.pushPose();p.translate(x,NomadPanel.BOTTOM,NomadPanel.FACE_Z+.03);
            p.scale((X-x)/oldWidth[i],(float)((NomadPanel.TOP-NomadPanel.BOTTOM)/7.26),1);
            p.translate(-oldLeft[i],-27.82,55.48);
            if(i==0)commsPanel(p,buffers);
            else if(i==1)panel(p,buffers,-6.2f,12.4f,"NAV / "+mode,nav,dist,ship.space()?"RMB ATLAS":"LAUNCH FIRST");
            else panel(p,buffers,8.8f,9.4f,speed,"LEVEL "+ship.speedLevel()+"/5",gear,ramp);
            p.popPose();
        }
    }
    private static void flat(PoseStack p,VertexConsumer v,float x,float y,float X,float Y,float z,int color,float alpha,float u,float t,float U,float T){
        float r=((color>>16)&255)/255f,g=((color>>8)&255)/255f,b=(color&255)/255f;
        float[][] q={{x,y,u,T},{X,y,U,T},{X,Y,U,t},{x,Y,u,t}};
        for(float[] a:q)v.vertex(p.last().pose(),a[0],a[1],z).color(r,g,b,alpha).uv(a[2],a[3]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(p.last().normal(),0,0,1).endVertex();
    }
    private static void screen(PoseStack p,MultiBufferSource buffers,float x,float X,boolean hot){
        ShipVisuals.screen(p,buffers,x,X,27.82f,35.08f,-55.48f,hot);
    }
    static void commsPanel(PoseStack p,MultiBufferSource buffers){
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
            font.drawInBatch(line,0,i*9,i==0?(0xff000000|ShipStyle.ACCENT):(0xff000000|ShipStyle.TEXT),false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);
        }
        p.popPose();
    }
}
