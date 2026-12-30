package com.cyberspectraa.spacesoul.ship;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Blockline parked shell, foothold and seat. Model coords in metres, nose -Z. */
public final class SwiftInterior {
    public static AABB envelope(KestrelEntity s){
        double a=Math.toRadians(s.getYRot()),c=Math.abs(Math.cos(a)),n=Math.abs(Math.sin(a));
        double halfZ=SwiftFit.HALF_LENGTH,minY=0,maxY=SwiftFit.HEIGHT;
        if(s.space()&&Math.abs(s.hullPitch())>.001){
            for(double y:new double[]{0,SwiftFit.HEIGHT})for(double z:new double[]{-SwiftFit.HALF_LENGTH,SwiftFit.HALF_LENGTH}){
                minY=Math.min(minY,SwiftFit.pitchY(y,z,s.hullPitch()));maxY=Math.max(maxY,SwiftFit.pitchY(y,z,s.hullPitch()));
                halfZ=Math.max(halfZ,Math.abs(SwiftFit.pitchZ(y,z,s.hullPitch())));
            }
        }
        if(!s.space()&&s.onGround()&&s.rampState()>.01)maxY=6.3;
        double width=SwiftFit.HALF_WIDTH;
        if(!s.space()&&!s.onGround()){
            var bounds=DirectionalFlight.bounds(width,halfZ,maxY,SwiftFit.EYE_Y,SwiftFit.EYE_Z,s.hullPitch(),s.cabinBank());
            width=bounds[0];halfZ=bounds[1];minY=bounds[2];maxY=bounds[3];
        }
        double x=c*width+n*halfZ,z=n*width+c*halfZ;
        return new AABB(s.getX()-x,s.getY()+minY,s.getZ()-z,s.getX()+x,s.getY()+maxY,s.getZ()+z);
    }
    // Approximate actual hull surfaces, not a filled cockpit or a huge vehicle cube.
    private static final double[][] FIXED={
        {-0.34,0.79,-4.492,0.34,1.22,-4.04},
        {-0.88,0.57,-4.04,0.88,1.57,-2.22},
        {-1.105,0.49,-2.22,1.105,1.11,0.867},
        {-1.21,0.51,0.867,1.21,2.27,3.18},
        {-1.12,0.61,3.18,1.12,2.14,4.68},
        {-1.03,1.11,-2.17,-0.91,1.87,0.84},
        {0.91,1.11,-2.17,1.03,1.87,0.84},
        {-0.91,1.11,-2.21,0.91,1.73,-1.995},
        {-0.32,1.11,-0.31,0.32,1.56,0.31},
        {-0.32,1.53,0.2,0.32,2.79,0.37},
        {-0.7,1.11,-0.87,-0.39,1.78,0.21},
        {0.39,1.11,-0.87,0.7,1.78,0.21},
        {-0.76,1.98,-1.5,0.76,2.39,-1.14},
        {-1.03,1.11,0.73,1.03,3.223,0.867},
        {-2.95,1.7,0.68,-1.01,1.97,3.91},
        {1.01,1.7,0.68,2.95,1.97,3.91},
        {-2.22,1.7,-2.13,-1.045,1.89,-0.78},
        {1.045,1.7,-2.13,2.22,1.89,-0.78},
        {-1.5,0.97,-0.48,-1.08,1.05,0.1},
        {1.08,0.97,-0.48,1.5,1.05,0.1},
        {-0.2,0,-3.29,0.2,0.87,-2.81},
        {-1.69,0,3.62,-1.29,1.17,4.1},
        {1.29,0,3.62,1.69,1.17,4.1},
        {-1.86,1.1,3.9,-1.05,2.1,5},
        {1.05,1.1,3.9,1.86,2.1,5}
    };
    private static void box(KestrelEntity s,List<AABB> out,double... coords){
        for(int i=0;i<coords.length;i++)coords[i]*=16;NomadInterior.append(s,out,coords);
    }
    static List<AABB> boxes(KestrelEntity s){
        List<AABB> out=new ArrayList<>();
        for(var b:FIXED)box(s,out,b.clone());
        for(var jet:SwiftFit.LIFT_JETS)box(s,out,jet[0]/16-.35,.71,jet[1]/16-.35,jet[0]/16+.35,1.65,jet[1]/16+.35);
        if(s.rampState()<.95){
            for(int k=0;k<8;k++){
                double y=1.73+k*1.493/8,Y=y+1.493/8,z=-2.1075+(y-1.73)*1.2125/1.493;
                box(s,out,-.97,y,z-.04,.97,Y,z+.20);
            }
            box(s,out,-1.065,1.70,-2.11,-.62,3.25,.68);
            box(s,out,.62,1.70,-2.11,1.065,3.25,.68);
            box(s,out,-.63,3.20,-.90,.63,3.25,.68);
        }
        return out;
    }
    /** Test only the canopy's swept region for ceiling blocks before opening. */
    static boolean canOpen(KestrelEntity s){
        List<AABB> sweep=new ArrayList<>();
        box(s,sweep,-1.10,1.65,-2.20,1.10,6.30,2.40);
        for(AABB bounds:sweep)if(s.level().getBlockCollisions(s,bounds).iterator().hasNext())return false;
        return true;
    }
    public static boolean seatHit(KestrelEntity s,Player p){
        if(!SwiftFit.canBoard(s.rampState(),s.onGround(),s.space(),s.isVehicle()))return false;
        Vec3 feet=NomadInterior.local(s,p.position()),eye=NomadInterior.local(s,p.getEyePosition());
        if(Math.abs(feet.x)>1.80||feet.z<-.95||feet.z>.60||feet.y<.94||feet.y>2.05)return false;
        Vec3 end=NomadInterior.local(s,p.getEyePosition().add(p.getLookAngle().scale(2.8)));
        return new AABB(-.32,1.44,-.31,.32,2.79,.37).clip(eye,end).isPresent();
    }
    private static final AABB CARGO=new AABB(.9,2.18,1.65,1.22,2.38,3.20);
    public static boolean nearCargo(KestrelEntity s,Player p){
        if(p.level()!=s.level()||p.isPassenger())return false;
        Vec3 feet=NomadInterior.local(s,p.position()),eye=NomadInterior.local(s,p.getEyePosition());
        return feet.x>.9&&feet.x<3.4&&feet.z>1.1&&feet.z<3.8&&eye.distanceTo(new Vec3(1.08,2.28,2.42))<3;
    }
    public static boolean cargoHit(KestrelEntity s,Player p){return nearCargo(s,p)&&CARGO.clip(NomadInterior.local(s,p.getEyePosition()),NomadInterior.local(s,p.getEyePosition().add(p.getLookAngle().scale(3)))).isPresent();}
    public static Vec3 exit(KestrelEntity s,net.minecraft.world.entity.LivingEntity p){
        for(int side:new int[]{1,-1}){
            Vec3 at=NomadInterior.world(s,new Vec3(side*1.44,1.05,-.19));
            if(s.level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))return at;
        }
        return null;
    }
    private SwiftInterior(){}
}
