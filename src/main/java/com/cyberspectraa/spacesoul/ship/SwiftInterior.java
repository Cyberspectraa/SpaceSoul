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
        if(!s.space()&&s.onGround()&&s.rampState()>.01)maxY=4.62;
        double x=c*SwiftFit.HALF_WIDTH+n*halfZ,z=n*SwiftFit.HALF_WIDTH+c*halfZ;
        return new AABB(s.getX()-x,s.getY()+minY,s.getZ()-z,s.getX()+x,s.getY()+maxY,s.getZ()+z);
    }
    // Approximate actual hull surfaces, not a filled cockpit or a huge vehicle cube.
    private static final double[][] FIXED={
        {-.34,.67,-4.25,.34,1,-4.08},{-.65,.46,-4.08,.65,1.41,-2.75},
        {-.82,.33,-3.8,.82,.895,3.82},
        {-.95,.79,-2.75,-.51,1.42,.67},{.51,.79,-2.75,.95,1.42,.67},
        {-1.13,.46,.72,1.13,1.94,3.76},
        {-.56,.99,-2.23,.56,1.61,-1.91},
        {-.245,.955,-1.05,.245,1.095,-.53},{-.25,1.02,-.57,.25,1.60,-.23},
        {-1.15,.53,-1.61,-.89,.67,-1.07},{.89,.53,-1.61,1.15,.67,-1.07},
        {-2.94,.80,-.05,-.79,1.14,2.47},{.79,.80,-.05,2.94,1.14,2.47},
        {-2.18,.85,.24,-.78,2.01,3.5},{.78,.85,.24,2.18,2.01,3.5},
        {-2.256,.644,3.45,-.704,2.196,4.25},{.704,.644,3.45,2.256,2.196,4.25},
        {-1.545,1.92,1.46,-1.355,2.88,3.19},{1.355,1.92,1.46,1.545,2.88,3.19},
        {-.19,0,-3.25,.19,.65,-2.87},{-1.04,0,2.44,-.66,.65,2.82},{.66,0,2.44,1.04,.65,2.82}
    };
    private static void box(KestrelEntity s,List<AABB> out,double... coords){
        for(int i=0;i<coords.length;i++)coords[i]*=16;NomadInterior.append(s,out,coords);
    }
    static List<AABB> boxes(KestrelEntity s){
        List<AABB> out=new ArrayList<>();
        for(var b:FIXED)box(s,out,b.clone());
        for(var jet:SwiftFit.LIFT_JETS)box(s,out,jet[0]/16-.268,.115,jet[1]/16-.268,jet[0]/16+.268,.92,jet[1]/16+.268);
        // Closed/transitioning canopy stays a collision barrier; fully open is boardable.
        if(s.rampState()<.95){
            box(s,out,-.84,1.42,-1.68,-.55,2.31,.24);
            box(s,out,.55,1.42,-1.68,.84,2.31,.24);
            box(s,out,-.55,2.28,-1.68,.55,2.342,.24);
            for(int i=0;i<5;i++){
                double z=-2.6+i*.184,y=1.42+i*.178;
                box(s,out,-.66,y,z,.66,y+.19,z+.19);
            }
            box(s,out,-.69,1.42,.24,.69,2.31,.68);
        }
        return out;
    }
    /** Test only the canopy's swept region for ceiling blocks before opening. */
    static boolean canOpen(KestrelEntity s){
        List<AABB> sweep=new ArrayList<>();
        box(s,sweep,-.88,1.36,-2.65,.88,4.62,1.42);
        for(AABB bounds:sweep)if(s.level().getBlockCollisions(s,bounds).iterator().hasNext())return false;
        return true;
    }
    public static boolean seatHit(KestrelEntity s,Player p){
        if(!SwiftFit.canBoard(s.rampState(),s.onGround(),s.space(),s.isVehicle()))return false;
        Vec3 feet=NomadInterior.local(s,p.position()),eye=NomadInterior.local(s,p.getEyePosition());
        if(Math.abs(feet.x)<.98||Math.abs(feet.x)>1.60||feet.z<-1.85||feet.z>-.85||feet.y<.58||feet.y>1.65)return false;
        Vec3 end=NomadInterior.local(s,p.getEyePosition().add(p.getLookAngle().scale(2.8)));
        return new AABB(-.30,.95,-1.08,.30,1.79,-.18).clip(eye,end).isPresent();
    }
    public static Vec3 exit(KestrelEntity s,net.minecraft.world.entity.LivingEntity p){
        for(int side:new int[]{1,-1}){
            Vec3 at=NomadInterior.world(s,new Vec3(side*1.27,.69,-1.34));
            if(s.level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))return at;
        }
        return null;
    }
    private SwiftInterior(){}
}
