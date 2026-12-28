package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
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
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

/** Wayfarer model with group-local animations and actual world-space dashboard text.
 * All geometry shares the approved editable source; no screen-space cockpit imitation. */
public final class WayfarerRenderer extends EntityRenderer<KestrelEntity> {
    private static final ResourceLocation WHITE=new ResourceLocation(SpaceSoul.MOD_ID,"textures/entity/kestrel_white.png");
    private static final int FULL=LightTexture.FULL_BRIGHT;
    public WayfarerRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=1.4f;}
    @Override public ResourceLocation getTextureLocation(KestrelEntity entity){return WHITE;}
    @Override public void render(KestrelEntity ship,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();
        boolean pilot=mc.player!=null&&mc.player.getVehicle()==ship;
        boolean inside=pilot&&mc.options.getCameraType().isFirstPerson();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180-yaw));
        if(!inside){
            pose.translate(0,1.4,0);
            pose.mulPose(Axis.ZP.rotationDegrees(ship.bank(partial)));
            pose.translate(0,-1.4,0);
        }
        pose.scale(1/16f,1/16f,1/16f);
        // First opaque hull, including screen housing; then transparent glazing and exhaust.
        VertexConsumer solid=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        for(var group:WayfarerGeometry.GROUPS){
            if(group.kind()==4)continue;
            pose.pushPose();animateGroup(pose,group,ship,partial);
            for(var cube:group.cubes()){
                pose.pushPose();rotateCube(pose,cube);
                int packed=cube.color()==0x8ce6ed||cube.color()==0xdca14f?FULL:light;
                KestrelRenderer.box(pose,solid,cube,packed,1f);
                pose.popPose();
            }
            if(group.kind()==1)plume(pose,solid,group.x(),ship,partial);
            pose.popPose();
        }
        // Draw emissive instrument text on the actual angled screen face. It is depth tested,
        // follows the ship, and disappears from view when the pilot looks away.
        if(pilot&&!mc.options.hideGui)dashboard(pose,buffers,ship);
        VertexConsumer transparent=buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        for(var group:WayfarerGeometry.GROUPS){
            if(group.kind()==4){
                for(var cube:group.cubes()){
                    pose.pushPose();rotateCube(pose,cube);
                    KestrelRenderer.box(pose,transparent,cube,light,inside?.08f:.28f);
                    pose.popPose();
                }
            }else if(group.kind()==1){
                pose.pushPose();animateGroup(pose,group,ship,partial);
                aura(pose,transparent,group.x(),ship,partial);
                pose.popPose();
            }
        }
        pose.popPose();
        super.render(ship,yaw,partial,pose,buffers,light);
    }
    private static void animateGroup(PoseStack p,WayfarerGeometry.Group group,KestrelEntity ship,float partial){
        float angle=switch(group.kind()){
            case 1 -> -ship.tilt(partial);
            case 2 -> -82*(1-ship.gear(partial));
            case 3 -> 82*(1-ship.gear(partial));
            default -> 0;
        };
        if(angle==0)return;
        p.translate(group.x(),group.y(),group.z());p.mulPose(Axis.XP.rotationDegrees(angle));
        p.translate(-group.x(),-group.y(),-group.z());
    }
    private static void rotateCube(PoseStack p,KestrelGeometry.Cube c){
        if(c.rx()==0&&c.ry()==0&&c.rz()==0)return;
        p.translate(c.px(),c.py(),c.pz());
        p.mulPose(Axis.ZP.rotationDegrees(c.rz()));p.mulPose(Axis.YP.rotationDegrees(c.ry()));p.mulPose(Axis.XP.rotationDegrees(c.rx()));
        p.translate(-c.px(),-c.py(),-c.pz());
    }
    private static KestrelGeometry.Cube prism(float x,float y,float z,float rx,float height,float rz,int color){
        return new KestrelGeometry.Cube(x-rx,y-height,z-rz,x+rx,y,z+rz,x,y,z,0,0,0,color);
    }
    private static float flameLength(KestrelEntity ship,float partial){
        float intensity=ship.exhaust(partial);
        if(intensity<.025f)return 0;
        double phase=(ship.tickCount+partial)*.79;
        // Keep hover plume short near the terrain; no exhaust on parked ships.
        float max=ship.onGround()?6:ship.space()?34:22;
        return (float)(max*intensity*(.91+.07*Math.sin(phase)+.035*Math.sin(phase*2.7)));
    }
    private static void plume(PoseStack p,VertexConsumer v,float x,KestrelEntity ship,float partial){
        float length=flameLength(ship,partial);
        if(length<=0)return;
        int[] colors={0xe0ffff,0x99f2ff,0x52caef,0x2695db,0x1765b8};
        for(int i=0;i<5;i++){
            float taper=1-i*.15f;
            KestrelRenderer.box(p,v,prism(x,7.6f-i*length/5,11,3.1f*taper,length/5,6.6f*taper,colors[i]),FULL,1);
        }
    }
    private static void aura(PoseStack p,VertexConsumer v,float x,KestrelEntity ship,float partial){
        float length=flameLength(ship,partial);
        if(length<=0)return;
        for(int i=0;i<4;i++){
            float taper=1-i*.20f;
            KestrelRenderer.box(p,v,prism(x,7.5f-i*length*.30f,11,4.3f*taper,length*.30f,8.2f*taper,0x31b9ff),FULL,.16f*(1-i*.18f));
        }
    }
    private static void dashboard(PoseStack p,MultiBufferSource buffers,KestrelEntity ship){
        var mc=Minecraft.getInstance();Font font=mc.font;
        var state=AstroNetwork.client();
        String speed=SolarNavigationHud.speed(ship.space()?state.speed():ship.actualSpeed());
        String status=ship.space()?(state.automatic()?"GUIDED":state.enabled()?"CRUISE":"HOLD"):ship.onGround()?"PARKED":"VTOL";
        String nav;
        if(ship.space()){
            String id=AstroFlight.BODIES.get(Math.max(0,Math.min(AstroFlight.BODIES.size()-1,state.target())));
            var sample=AstroNetwork.sample(ship.level().getDayTime(),0);
            double d=AstroFlight.surfaceDistance(id,mc.player.position().add(sample.offset()),sample.day(),sample.partial());
            nav=SolarNavigationHud.title(id)+" "+SolarNavigationHud.distance(d);
        }else nav=String.format(Locale.ROOT,"ALT %.0f / %d",ship.getY(),com.cyberspectraa.spacesoul.space.NaturalTravel.launchAltitude(ship.level()));
        p.pushPose();
        // Match screen face's original -15-degree rotation around (0,24,-41).
        p.translate(0,24,-41);p.mulPose(Axis.XP.rotationDegrees(-15));p.translate(0,-24,41);
        p.translate(-9.5,29.85,-39.48);
        p.scale(.155f,-.155f,.155f);
        line(font,buffers,p,"SPD "+speed+"  L"+ship.speedLevel(),0,0xffaef5ff);
        line(font,buffers,p,nav,10,0xff9edce6);
        line(font,buffers,p,status+"  "+(ship.gear(1)>.8?"GEAR DN":ship.gear(1)<.2?"GEAR UP":"GEAR MOV"),20,0xffe9bf7a);
        p.popPose();
    }
    private static void line(Font font,MultiBufferSource buffers,PoseStack p,String value,int y,int color){
        // The panel is 20 model units wide, about 122 font pixels at this scale.
        String text=font.plainSubstrByWidth(value,120);
        font.drawInBatch(text,0,y,color,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,FULL);
    }
}
