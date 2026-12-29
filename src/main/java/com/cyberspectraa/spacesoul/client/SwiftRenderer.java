package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Exact approved R2 polygon geometry; no independent redrawing of the hull. */
public final class SwiftRenderer extends EntityRenderer<KestrelEntity>{
    private static final ResourceLocation WHITE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/kestrel_white.png");
    private record Group(float x,float y,float z,int kind,List<NomadMesh.Face> solid,List<NomadMesh.Face> glass){}
    private static final class Model{static final List<Group> GROUPS=load();}
    private static NomadMesh.V vec(JsonArray a){return new NomadMesh.V(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private static List<Group> load(){
        try(var in=SwiftRenderer.class.getResourceAsStream("/assets/spacesoul/ships/swift_r2.json")){
            if(in==null)throw new IllegalStateException("Swift R2 resource missing");
            var arr=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();
            List<Group> groups=new ArrayList<>();
            for(var entry:arr){
                var g=entry.getAsJsonObject();var p=vec(g.getAsJsonArray("pivot"));
                List<NomadMesh.Face> solid=new ArrayList<>(),glass=new ArrayList<>();
                for(var element:g.getAsJsonArray("faces")){
                    var a=element.getAsJsonArray();List<NomadMesh.V> points=new ArrayList<>();
                    for(var q:a.get(4).getAsJsonArray())points.add(vec(q.getAsJsonArray()));
                    var face=new NomadMesh.Face(groups.size(),a.get(0).getAsInt(),a.get(1).getAsBoolean(),a.get(2).getAsBoolean(),vec(a.get(3).getAsJsonArray()),List.copyOf(points));
                    (face.glass()?glass:solid).add(face);
                }
                groups.add(new Group((float)p.x(),(float)p.y(),(float)p.z(),g.get("kind").getAsInt(),List.copyOf(solid),List.copyOf(glass)));
            }
            return List.copyOf(groups);
        }catch(IOException e){throw new IllegalStateException("Swift mesh load",e);}
    }
    public SwiftRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.2f;}
    @Override public ResourceLocation getTextureLocation(KestrelEntity ship){return WHITE;}
    @Override public void render(KestrelEntity ship,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();boolean pilot=mc.player!=null&&mc.player.getVehicle()==ship,inside=pilot&&mc.options.getCameraType().isFirstPerson();
        p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));p.scale(1/16f,1/16f,1/16f);
        p.translate(0,SwiftFit.EYE_Y*16,SwiftFit.EYE_Z*16);p.mulPose(Axis.XP.rotationDegrees(-ship.hullPitch(partial)));p.translate(0,-SwiftFit.EYE_Y*16,-SwiftFit.EYE_Z*16);
        float bank=inside?0:ship.bank(partial);
        p.translate(0,21,0);p.mulPose(Axis.ZP.rotationDegrees(bank));p.translate(0,-21,0);
        var opaque=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(var g:Model.GROUPS){
            p.pushPose();float angle=switch(g.kind()){case 1->-ship.tilt(partial);case 2->(g.z()<0?-88:88)*(1-ship.gear(partial));case 3->90*ship.ramp(partial);default->0;};
            p.translate(g.x(),g.y(),g.z());p.mulPose(Axis.XP.rotationDegrees(angle));p.translate(-g.x(),-g.y(),-g.z());
            for(var face:g.solid())NomadRenderer.draw(p,opaque,face,face.emissive()?LightTexture.FULL_BRIGHT:light,1);
            if(!g.glass().isEmpty())NomadGlazing.queue(ship,p.last().pose(),inside?.10f:.35f,g.glass());
            if(g.kind()==1)plume(ship,p,opaque,g,partial,bank);
            p.popPose();
        }
        if(pilot&&!mc.options.hideGui)dashboard(ship,p,buffers);
        p.popPose();super.render(ship,yaw,partial,p,buffers,light);
    }
    private static void plume(KestrelEntity ship,PoseStack p,VertexConsumer v,Group g,float partial,float bank){
        double wanted=(ship.space()?35:24)*ship.exhaust(partial)/16;
        if(wanted<.03)return;
        var at=NomadEffects.world(ship,g.x(),7.7,g.z(),g.x(),g.z(),ship.tilt(partial),bank);
        float length=(float)(16*NomadEffects.clearLength(ship,at,NomadEffects.direction(ship,ship.tilt(partial),bank),wanted));
        for(int i=0;i<5;i++){
            float w=5-i*.8f,z=7-i,y=7.7f-i*length/5;
            KestrelRenderer.box(p,v,new KestrelGeometry.Cube(g.x()-w,y-length/5,g.z()-z,g.x()+w,y,g.z()+z,g.x(),y,g.z(),0,0,0,new int[]{0xe4ffff,0x9ceeff,0x5cccf5,0x318ddd,0x2264b7}[i]),LightTexture.FULL_BRIGHT,1);
        }
    }
    private static void dashboard(KestrelEntity ship,PoseStack p,MultiBufferSource b){
        var mc=Minecraft.getInstance();var state=AstroNetwork.client();var call=AstroNetwork.comms();
        String[][] data={{"COMMS",call.mode()==3?"LINKED":call.mode()==2?"INCOMING":call.mode()==1?"CALLING":"READY","C / RMB"},{"NAV",ship.space()?state.automatic()?"GUIDE":"HOLD":"LOCAL","B / RMB"},{"FLIGHT",SolarNavigationHud.speed(ship.space()?state.speed():ship.actualSpeed()),"L"+ship.speedLevel()+" / RMB"}};
        for(int i=0;i<3;i++){
            p.pushPose();p.translate(-7.7+i*5.5,23.65,-40.47);p.scale(.078f,-.078f,.078f);
            for(int row=0;row<3;row++)mc.font.drawInBatch(mc.font.plainSubstrByWidth(data[i][row],57),0,row*13,row==0?0xff163340:0xff092734,false,p.last().pose(),b,Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);
            p.popPose();
        }
    }
}
