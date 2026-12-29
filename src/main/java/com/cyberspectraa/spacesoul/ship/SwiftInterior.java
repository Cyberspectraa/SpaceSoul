package com.cyberspectraa.spacesoul.ship;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Conservative stationary collision shapes and side entry ray from approved model.
 * Broad movement envelope is separate from these walkable footholds. */
public final class SwiftInterior {
    public static AABB envelope(KestrelEntity s){
        double a=Math.toRadians(s.getYRot()),c=Math.abs(Math.cos(a)),n=Math.abs(Math.sin(a));
        double halfZ=4.95,minY=0,maxY=3.5;
        if(s.space()&&Math.abs(s.hullPitch())>.001){
            for(double y:new double[]{0,3.5})for(double z:new double[]{-4.95,4.95}){
                minY=Math.min(minY,SwiftFit.pitchY(y,z,s.hullPitch()));maxY=Math.max(maxY,SwiftFit.pitchY(y,z,s.hullPitch()));
                halfZ=Math.max(halfZ,Math.abs(SwiftFit.pitchZ(y,z,s.hullPitch())));
            }
        }
        // Open canopy lifts above the normal tail-fin height.
        if(!s.space()&&s.onGround()&&s.rampState()>.01)maxY=5.9;
        double x=c*3.12+n*halfZ,z=n*3.12+c*halfZ;
        return new AABB(s.getX()-x,s.getY()+minY,s.getZ()-z,s.getX()+x,s.getY()+maxY,s.getZ()+z);
    }
    private static final double[][] FIXED={
        {-13,7,-77,13,16,-42},{-15,7,-42,15,14,45},{-13,9,-65,13,22,-53},
        {-13,14,-53,-10.4,22,-8},{10.4,14,-53,13,22,-8},
        {-15,13,-8,15,29,45},{-13,29,-8,13,46,14},
        {-6,14,-28,6,19,-17},{-6,19,-18,6,37,-15},{-9,14,-49,9,24,-40.5},
        {-17,0,-38,-12.8,10,-27},{-17,10,-36,-12.8,17.5,-29},
        {12.8,0,-38,17,10,-27},{12.8,10,-36,17,17.5,-29},
        {-49,16,-13,-12,20,17},{12,16,-13,49,20,17},
        {-46,8,26,-22,33,54},{22,8,26,46,33,54},
        {-16,0,24,-6,8,36},{6,0,24,16,8,36},{-5,0,-50,5,9,-38}
    };
    static List<AABB> boxes(KestrelEntity s){
        List<AABB> out=new ArrayList<>();
        for(var b:FIXED)NomadInterior.append(s,out,b);
        if(s.rampState()<.95){
            NomadInterior.append(s,out,new double[]{-11.9,22,-53,-10.4,46,-8});
            NomadInterior.append(s,out,new double[]{10.4,22,-53,11.9,46,-8});
            NomadInterior.append(s,out,new double[]{-12,45,-28,12,47,-8});
            // Stepped sloping windscreen.
            for(int y=22;y<46;y+=4){double z=-53+(y-22)*25./24;NomadInterior.append(s,out,new double[]{-11,y,z-1,11,y+4,z+5.2});}
        }
        return out;
    }
    public static boolean seatHit(KestrelEntity s,Player p){
        if(!SwiftFit.canBoard(s.rampState(),s.onGround(),s.space(),s.isVehicle()))return false;
        Vec3 feet=NomadInterior.local(s,p.position()),eye=NomadInterior.local(s,p.getEyePosition());
        // Side footholds, not remote clicking through the front glass or tail.
        if(Math.abs(feet.x)<.65||Math.abs(feet.x)>1.85||feet.z<-2.85||feet.z>-.65||feet.y<.5||feet.y>2.2)return false;
        Vec3 end=NomadInterior.local(s,p.getEyePosition().add(p.getLookAngle().scale(2.8)));
        return new AABB(-6/16.,14/16.,-29/16.,6/16.,37/16.,-15/16.).clip(eye,end).isPresent();
    }
    public static Vec3 exit(KestrelEntity s,net.minecraft.world.entity.LivingEntity p){
        for(int side:new int[]{1,-1}){
            Vec3 at=NomadInterior.world(s,new Vec3(side*1.38,17.6/16.,-32/16.));
            if(s.level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))return at;
        }
        return null;
    }
    private SwiftInterior(){}
}
