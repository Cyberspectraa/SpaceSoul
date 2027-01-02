package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Shared renderer of the exact approved R2 geometry. Real players are rendered separately. */
final class RebuildShipRenderer {
    private record Group(float x,float y,float z,int kind,int index,List<NomadMesh.Face> solid,List<NomadMesh.Face> glass,List<NomadMesh.Face> primary,List<NomadMesh.Face> accent){}
    private record Model(ResourceLocation atlas,List<Group> groups,List<NomadMesh.Face> paintFaces){}
    private static final class Models{static final Model SWIFT=load("swift"),NOMAD=load("nomad");}
    static ResourceLocation atlas(boolean swift){return new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/"+(swift?"swift":"nomad")+"_rebuild.png");}
    private static NomadMesh.V vec(JsonArray a){return new NomadMesh.V(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private static JsonObject surfaceRepairs(String name) throws IOException {
        try(var in=RebuildShipRenderer.class.getResourceAsStream("/assets/spacesoul/ships/"+name+"_surface_repairs.json")){
            if(in==null)throw new IllegalStateException("Missing surface repair map "+name);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    private static Model load(String name){
        try(var in=RebuildShipRenderer.class.getResourceAsStream("/assets/spacesoul/ships/"+name+"_rebuild.json")){
            if(in==null)throw new IllegalStateException("Missing rebuild hull "+name);
            var arr=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();var groups=new ArrayList<Group>();var repairs=surfaceRepairs(name);var patches=repairs.getAsJsonObject("patches");
            JsonObject masks;
            try(var paint=RebuildShipRenderer.class.getResourceAsStream("/assets/spacesoul/ships/"+name+"_paint.json")){
                if(paint==null)throw new IllegalStateException("Missing paint map "+name);
                masks=JsonParser.parseReader(new InputStreamReader(paint,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("groups");
            }
            var paintFaces=new ArrayList<NomadMesh.Face>();
            for(var e:arr){var g=e.getAsJsonObject();var pivot=vec(g.getAsJsonArray("pivot"));var solid=new ArrayList<NomadMesh.Face>();var glass=new ArrayList<NomadMesh.Face>();var primary=new ArrayList<NomadMesh.Face>();var accent=new ArrayList<NomadMesh.Face>();
                String group=g.get("name").getAsString();var sourceFaces=g.getAsJsonArray("faces");
                if(repairs.getAsJsonObject("groups").get(group).getAsInt()!=sourceFaces.size())throw new IllegalStateException("Stale repair map: "+name+"/"+group);
                var fixes=new HashMap<Integer,Double>();if(patches.has(group))for(var item:patches.getAsJsonArray(group)){var pair=item.getAsJsonArray();fixes.put(pair.get(0).getAsInt(),pair.get(1).getAsDouble());}
                String mask=masks.get(group).getAsString();if(mask.length()!=sourceFaces.size())throw new IllegalStateException("Stale paint map "+name+"/"+group);
                int faceIndex=0;
                for(var element:sourceFaces){char channel=mask.charAt(faceIndex);Double offset=fixes.get(faceIndex++);if(offset!=null&&offset==0)continue;var a=element.getAsJsonArray();var points=new ArrayList<NomadMesh.V>();var uv=new ArrayList<NomadMesh.V>();
                    var normal=vec(a.get(3).getAsJsonArray());
                    for(var q:a.get(4).getAsJsonArray()){var v=vec(q.getAsJsonArray());double d=offset==null?0:offset;points.add(new NomadMesh.V(v.x()+d*normal.x(),v.y()+d*normal.y(),v.z()+d*normal.z()));}
                    for(var q:a.get(5).getAsJsonArray()){var t=q.getAsJsonArray();uv.add(new NomadMesh.V(t.get(0).getAsDouble(),t.get(1).getAsDouble(),0));}
                    var face=new NomadMesh.Face(groups.size(),a.get(0).getAsInt(),a.get(1).getAsBoolean(),a.get(2).getAsBoolean(),vec(a.get(3).getAsJsonArray()),List.copyOf(points),List.copyOf(uv));if(channel!='0'&&(face.glass()||face.emissive()))throw new IllegalStateException("Invalid paint face");
                    switch(channel){case '1'->{primary.add(face);paintFaces.add(face);}case '2'->{accent.add(face);paintFaces.add(face);}case '0'->(face.glass()?glass:solid).add(face);default->throw new IllegalStateException("Invalid paint channel");}
                }
                groups.add(new Group((float)pivot.x(),(float)pivot.y(),(float)pivot.z(),g.get("kind").getAsInt(),g.get("index").getAsInt(),List.copyOf(solid),List.copyOf(glass),List.copyOf(primary),List.copyOf(accent)));
            }
            return new Model(atlas(name.equals("swift")),List.copyOf(groups),List.copyOf(paintFaces));
        }catch(IOException e){throw new IllegalStateException("Rebuild model "+name,e);}
    }
    private static void drawGroup(PoseStack p,MultiBufferSource buffers,Model model,Group group,int scheme,int light){
        var original=buffers.getBuffer(RenderType.entityCutoutNoCull(model.atlas()));
        for(var face:group.solid())NomadRenderer.draw(p,original,face,face.emissive()?LightTexture.FULL_BRIGHT:light,1);
        ResourceLocation paint=scheme==0?null:VesselPaintAtlas.get(model.atlas(),model.paintFaces());
        drawChannel(p,buffers,model,group.primary(),paint,VesselPaint.primary(scheme),false,light);
        drawChannel(p,buffers,model,group.accent(),paint,VesselPaint.accent(scheme),true,light);
    }
    private static void drawChannel(PoseStack p,MultiBufferSource buffers,Model model,List<NomadMesh.Face> faces,ResourceLocation paint,int index,boolean secondary,int light){
        if(faces.isEmpty())return;
        boolean custom=paint!=null&&index!=0;
        var consumer=buffers.getBuffer(RenderType.entityCutoutNoCull(custom?paint:model.atlas()));
        for(var face:faces)NomadRenderer.drawTinted(p,consumer,face,light,1,custom?VesselPaint.rgb(secondary,index):0xffffff);
    }
    static void render(KestrelEntity ship,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
        boolean swift=ship.swift();Model model=swift?Models.SWIFT:Models.NOMAD;var mc=Minecraft.getInstance();
        boolean pilot=mc.player!=null&&mc.player.getVehicle()==ship;
        boolean inside=mc.player!=null&&(pilot||ship.cabinMember(mc.player))&&mc.options.getCameraType().isFirstPerson();
        float bank=inside?0:ship.bank(partial);
        p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));p.scale(1/16f,1/16f,1/16f);
        ShipRenderTransform.tilt(p,ship,partial,bank,16);
        for(Group g:model.groups()){
            p.pushPose();p.translate(g.x(),g.y(),g.z());
            switch(g.kind()){
                case 1->p.mulPose(Axis.XP.rotationDegrees(-ship.tilt(partial)));
                case 2->p.scale(1,(float)SwiftFit.gearScale(ship.gear(partial)),1);
                case 3->p.mulPose(Axis.XP.rotationDegrees((float)(swift?SwiftFit.CANOPY_ANGLE:NomadRamp.ANGLE)*ship.ramp(partial)));
                case 5->p.mulPose(Axis.ZP.rotationDegrees(65*ship.lockerOpen(g.index(),partial)));
                case 6->p.mulPose(Axis.XP.rotationDegrees(-22*ship.exhaust(partial)));
                case 8->p.mulPose(Axis.ZP.rotationDegrees(-65*ship.lockerOpen(0,partial)));
                case 7->{p.mulPose(Axis.ZP.rotationDegrees(bank*1.5f));p.mulPose(Axis.XP.rotationDegrees(Math.max(-18,Math.min(18,ship.hullPitch(partial)*.3f))));}
                default->{}
            }
            p.translate(-g.x(),-g.y(),-g.z());drawGroup(p,buffers,model,g,ship.paintScheme(),light);
            if(!g.glass().isEmpty())NomadGlazing.queue(ship,p.last().pose(),inside?.10f:.40f,g.glass());
            if(g.kind()==1){float y=(float)(swift?SwiftFit.NOZZLE_Y:NomadFit.NOZZLE_Y);
                double power=SwiftFit.liftPower(ship.exhaust(partial),ship.tilt(partial),ship.space());
                var at=NomadEffects.world(ship,g.x(),y,g.z(),g.x(),g.z(),ship.tilt(partial),bank);
                float length=(float)(16*NomadEffects.clearLength(ship,at,NomadEffects.direction(ship,ship.tilt(partial),bank),power*(swift?1.35:1.9)));
                ShipVisuals.fire(p,buffers,g.x(),y,g.z(),swift?3.2f:4.2f,length,false);
            }
            p.popPose();
        }
        double power=SwiftFit.mainPower(ship.exhaust(partial),ship.tilt(partial)+(ship.space()?0:ship.hullPitch(partial)));
        if(power>.03)for(int side:new int[]{-1,1}){
            float x=(float)(side*(swift?SwiftFit.MAIN_X:NomadFit.MAIN_X)),y=(float)(swift?SwiftFit.MAIN_Y:NomadFit.MAIN_Y),z=(float)(swift?SwiftFit.MAIN_Z:NomadFit.MAIN_Z);
            var at=NomadEffects.world(ship,x,y,z,x,z,0,bank);float length=(float)(16*NomadEffects.clearLength(ship,at,NomadEffects.mainDirection(ship,bank),power*(swift?2.5:3.2)));
            ShipVisuals.fire(p,buffers,x,y,z,swift?4.6f:5.6f,length,true);
        }
        VesselPlate.render(ship,p,buffers,light);
        dashboard(ship,p,buffers,pilot,partial);
        if(!swift){VanillaCabinFurniture.render(ship,partial,p,buffers,light);service(ship,p,buffers);}
        ShipVisuals.speed(p,buffers,ship,partial);p.popPose();
    }
    /** Distant cross-frame contact, using approved geometry without fake entities. */
    static void projection(com.cyberspectraa.spacesoul.flight.CosmicTraffic.Contact c,PoseStack p,MultiBufferSource b){
        boolean swift=c.swift();Model model=swift?Models.SWIFT:Models.NOMAD;
        p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-c.yaw()));p.scale(1/16f,1/16f,1/16f);
        double ey=(swift?SwiftFit.EYE_Y:NomadHelm.EYE_Y)*16,ez=(swift?SwiftFit.EYE_Z:NomadHelm.EYE_Z)*16;
        p.translate(0,ey,ez);p.mulPose(Axis.XP.rotationDegrees(-c.pitch()));p.translate(0,-ey,-ez);
        p.translate(0,21,0);p.mulPose(Axis.ZP.rotationDegrees(c.bank()));p.translate(0,-21,0);
        for(Group g:model.groups()){
            p.pushPose();p.translate(g.x(),g.y(),g.z());
            if(g.kind()==1)p.mulPose(Axis.XP.rotationDegrees(-c.tilt()));
            if(g.kind()==2)p.scale(1,.15f,1);
            p.translate(-g.x(),-g.y(),-g.z());
            drawGroup(p,b,model,g,c.paint(),LightTexture.FULL_BRIGHT);
            var glass=b.getBuffer(RenderType.entityTranslucent(model.atlas()));
            for(var face:g.glass())NomadRenderer.draw(p,glass,face,LightTexture.FULL_BRIGHT,.40f);
            p.popPose();
        }
        p.popPose();
    }
    private static void plane(PoseStack p,double[][] q){
        double[] a=q[0],b=q[1],c=q[2];float x=(float)(b[0]-a[0])/10,y=(float)(b[1]-a[1])/10,z=(float)(b[2]-a[2])/10;
        float X=(float)(c[0]-a[0])/6,Y=(float)(c[1]-a[1])/6,Z=(float)(c[2]-a[2])/6;
        p.translate(a[0],a[1],a[2]);p.mulPoseMatrix(new Matrix4f().m00(x).m01(y).m02(z).m10(X).m11(Y).m12(Z).m20(0).m21(0).m22(1));
    }
    private static void dashboard(KestrelEntity ship,PoseStack p,MultiBufferSource b,boolean pilot,float partial){
        var mc=Minecraft.getInstance();var state=AstroNetwork.client();
        String mode=ship.deploying()?ship.deploymentLabel():ship.space()?(pilot?state.automatic()?"GUIDED":state.enabled()?"CRUISE":ship.actualSpeed()>.5?"LOCAL":"HOLD":"FLIGHT"):switch(ship.propulsionPhase()){case ARMING->"INTERLOCK";case SPOOL->"SPOOL "+Math.round(ship.exhaust(partial)*100)+"%";case WARM->"IDLE";case FLIGHT->"VTOL";default->"PARKED";};
        String target=pilot&&ship.space()?SolarNavigationHud.title(com.cyberspectraa.spacesoul.flight.AstroFlight.BODIES.get(Math.max(0,Math.min(com.cyberspectraa.spacesoul.flight.AstroFlight.BODIES.size()-1,state.target())))):"LOCAL";
        String[][] lines={{"COMMS",ship.registration(),ship.vesselName()},{"FLIGHT",SolarNavigationHud.speed(ship.actualSpeed()),mode},{"NAV",target,ship.space()?"RMB ATLAS":"ALT "+Math.round(ship.getY())+" m"}};
        var hot=pilot&&NomadCockpit.holding(ship)?NomadCockpit.target(ship,partial):NomadPanel.Panel.NONE;
        for(int i=0;i<3;i++){
            p.pushPose();plane(p,RebuildPanels.corners(ship.swift(),i));
            ShipVisuals.screen(p,b,0,10,0,6,0,hot==RebuildPanels.panel(i));
            if(i==0&&pilot&&AstroNetwork.comms().mode()!=0){p.pushPose();p.scale(10/9.8f,6/7.26f,1);p.translate(18.4,-27.82,55.48);NomadRenderer.commsPanel(p,b);p.popPose();}
            else if(i==0&&pilot)text(p,b,new String[]{ship.registration(),ship.vesselName(),AstroNetwork.comms().discoverable()?"RMB / ONLINE":"RMB COMMS"});
            else text(p,b,lines[i]);
            p.popPose();
        }
    }
    private static void text(PoseStack p,MultiBufferSource b,String[] lines){
        Font font=Minecraft.getInstance().font;p.pushPose();p.translate(.25,5.55,.08);p.scale(.17f,-.17f,.17f);
        for(int i=0;i<lines.length;i++)font.drawInBatch(font.plainSubstrByWidth(lines[i],55),0,i*10,0xff000000|ShipStyle.TEXT,false,p.last().pose(),b,Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);
        p.popPose();
    }
    private static void service(KestrelEntity ship,PoseStack p,MultiBufferSource b){
        p.pushPose();p.translate(.687*16,2.30*16,2.34*16);p.mulPose(Axis.YP.rotationDegrees(-90));p.scale(.72f*16/10,.37f*16/6,1);
        ShipVisuals.screen(p,b,0,10,0,6,0,false);text(p,b,new String[]{"LIFE SUPPORT",ship.cabinField()?"FIELD ACTIVE":"STANDBY",ship.rampState()>.01?"RAMP OPEN":"RAMP SEALED"});p.popPose();
    }
    private RebuildShipRenderer(){}
}
