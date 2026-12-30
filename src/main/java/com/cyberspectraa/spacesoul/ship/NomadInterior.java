package com.cyberspectraa.spacesoul.ship;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;

/** Simplified physical shell, measured from the editable model. Not a solid cabin box.
 * Segmented surfaces keep arbitrary heading AABB approximations narrow.
 * Parked and level private-frame cabin collision; general moving-frame walking is unsupported. */
public final class NomadInterior {
    // Model-unit local bounds (16 per block, nose is negative Z).
    private static final double[][] FIXED={
        {-18.88,3.2,-111.68,18.88,14.4,-57.6},
        {-31.68,3.2,-57.6,31.68,14.4,89.92},
        {-18.88,14.4,-96,-17.6,25.92,-57.6},
        {17.6,14.4,-96,18.88,25.92,-57.6},
        {-18.88,25.92,-89.6,-16.96,50.88,-57.6},
        {16.96,25.92,-89.6,18.88,50.88,-57.6},
        {-14.88,50.56,-89.6,14.88,51.84,-57.6},
        {-31.68,14.4,-40.8,-29.76,51.2,76},
        {29.76,14.4,-40.8,31.68,51.2,76},
        {-31.68,14.4,76,-28.16,51.2,89.92},
        {28.16,14.4,76,31.68,51.2,89.92},
        {-25.6,53.76,-57.6,25.6,57.12,89.92},
        {-30.08,14.4,87.68,-14.4,52,89.92},
        {14.4,14.4,87.68,30.08,52,89.92},
        {-14.4,52,87.68,14.4,56,89.92},
        {-5.12,14.4,-76.16,5.12,23.52,-66.24},
        {-5.12,23.04,-68,5.12,43.2,-65.28},
        {-11.2,14.4,-85.12,-6.24,27.04,-67.84},
        {6.24,14.4,-85.12,11.2,27.04,-67.84},
        {-14.88,14.4,-92.32,14.88,35.68,-86.56},
        {-25.12,14.4,-28.48,-10.56,28.4,-14.48},
        {-25.12,14.4,-12.48,-10.56,28.4,1.52},
        {12,14.4,-4,28,23.4,28},
        {11.072,14.4,35.2,28,46.4,51.2},
        {-29.44,7.36,-46.08,-16.64,14.4,-37.12},
        {16.64,7.36,-46.08,29.44,14.4,-37.12},
        {-29.44,7.36,62.72,-16.64,14.4,71.68},
        {16.64,7.36,62.72,29.44,14.4,71.68},
        {-31.2,11.2,71.2,-14.4,36,102.272},
        {14.4,11.2,71.2,31.2,36,102.272},
        {-20.48,14.4,-57.6,-17.6,51.2,-54.24},
        {17.6,14.4,-57.6,20.48,51.2,-54.24},
        {-22.912,14.4,-54.24,-20.032,51.2,-50.88},
        {20.032,14.4,-54.24,22.912,51.2,-50.88},
        {-25.344,14.4,-50.88,-22.464,51.2,-47.52},
        {22.464,14.4,-50.88,25.344,51.2,-47.52},
        {-27.776,14.4,-47.52,-24.896,51.2,-44.16},
        {24.896,14.4,-47.52,27.776,51.2,-44.16},
        {-30.208,14.4,-44.16,-27.328,51.2,-40.8},
        {27.328,14.4,-44.16,30.208,51.2,-40.8},
        {-17.92,25.92,-96.64,17.92,29.04,-94.24},
        {-17.92,29.04,-95.84,17.92,32.16,-93.44},
        {-17.92,32.16,-95.04,17.92,35.28,-92.64},
        {-17.92,35.28,-94.24,17.92,38.4,-91.84},
        {-17.92,38.4,-93.44,17.92,41.52,-91.04},
        {-17.92,41.52,-92.64,17.92,44.64,-90.24},
        {-17.92,44.64,-91.84,17.92,47.76,-89.44},
        {-17.92,47.76,-91.04,17.92,50.88,-88.64},
        {-26.88,0,-46.24,-19.2,7.36,-36.96},
        {-26.88,0,62.56,-19.2,7.36,71.84},
        {19.2,0,-46.24,26.88,7.36,-36.96},
        {19.2,0,62.56,26.88,7.36,71.84}
    };
    public static Vec3 local(KestrelEntity ship,Vec3 world){
        return NomadEffects.rotateY(world.subtract(ship.position()),ship.getYRot()-180);
    }
    public static Vec3 world(KestrelEntity ship,Vec3 local){
        return ship.position().add(NomadEffects.rotateY(local,180-ship.getYRot()));
    }
    public static boolean inside(KestrelEntity ship,Entity e){
        Vec3 v=local(ship,e.position());
        return Math.abs(v.x)<(v.z< -3.6?1.08:1.78)&&v.z>-5.75&&v.z<5.55&&v.y>=.85&&v.y<3.36;
    }
    private static CabinInteraction.Point point(Vec3 v){return new CabinInteraction.Point(v.x,v.y,v.z);}
    public static CabinInteraction.Target target(KestrelEntity ship,Player p){
        if(p.level()!=ship.level()||!inside(ship,p))return CabinInteraction.Target.NONE;
        Vec3 eye=local(ship,p.getEyePosition());
        Vec3 direction=NomadEffects.rotateY(p.getLookAngle(),ship.getYRot()-180);
        return CabinInteraction.select(point(eye),point(direction));
    }
    public static boolean seatHit(KestrelEntity ship,Player p){
        return (ship.space()?ship.cabinMember(p)&&ship.cabinActive():ship.parked()||ship.onGround())
            &&target(ship,p)==CabinInteraction.Target.SEAT;
    }
    public static boolean nearLocker(KestrelEntity s,Player p,int i){
        return CabinInteraction.nearLocker(i,point(local(s,p.getEyePosition())));
    }
    public static boolean occupiedByOther(KestrelEntity ship,Entity pilot){
        return ship.level().getEntities(ship,ship.getBoundingBox(),e->e!=pilot&&e instanceof net.minecraft.world.entity.LivingEntity&&!e.isSpectator()&&(inside(ship,e)||onRamp(ship,e))).size()>0;
    }
    private static boolean onRamp(KestrelEntity ship,Entity e){
        Vec3 v=local(ship,e.position());
        return Math.abs(v.x)<.91&&v.z>=NomadRamp.START/16&&v.z<NomadRamp.END/16+.20&&v.y>=-.1&&v.y<1.3;
    }
    public static AABB envelope(KestrelEntity ship){
        double a=Math.toRadians(ship.getYRot()),c=Math.abs(Math.cos(a)),s=Math.abs(Math.sin(a));
        double length=ship.space()?NomadFit.HALF_LENGTH:Math.max(NomadFit.HALF_LENGTH,NomadRamp.SWEEP_END/16),minY=0,maxY=NomadFit.HEIGHT;
        float pitch=ship.hullPitch();
        if(ship.space()&&Math.abs(pitch)>.001){
            for(double y:new double[]{0,NomadFit.HEIGHT})for(double z:new double[]{-NomadFit.HALF_LENGTH,NomadFit.HALF_LENGTH}){
                double py=NomadHelm.pitchY(y,z,pitch),pz=NomadHelm.pitchZ(y,z,pitch);
                minY=Math.min(minY,py);maxY=Math.max(maxY,py);length=Math.max(length,Math.abs(pz));
            }
        }
        double width=NomadFit.HALF_WIDTH;
        if(!ship.space()&&!ship.onGround()){
            var bounds=DirectionalFlight.bounds(width,length,maxY,NomadHelm.EYE_Y,NomadHelm.EYE_Z,pitch,ship.cabinBank());
            width=bounds[0];length=bounds[1];minY=bounds[2];maxY=bounds[3];
        }
        double x=c*width+s*length,z=s*width+c*length;
        return new AABB(ship.getX()-x,ship.getY()+minY,ship.getZ()-z,ship.getX()+x,ship.getY()+maxY,ship.getZ()+z);
    }
    public static List<AABB> boxes(KestrelEntity ship){
        List<AABB> result=new ArrayList<>();
        for(double[] box:FIXED)append(ship,result,box);
        for(var jet:NomadFit.LIFT_JETS)append(ship,result,new double[]{jet[0]-6.88,7.28,jet[1]-6.88,jet[0]+6.88,20.8,jet[1]+6.88});
        // Ramp stair collision matches the deployed slope. During transition keep rear door blocked
        // until it is nearly open; only open/close while parked.
        if(!ship.space()&&ship.rampState()>=NomadRamp.OPEN){
            // Full-height, adjoining low risers: walking up cannot catch beneath a thin tread.
            for(int i=0;i<NomadRamp.STEPS;i++){
                append(ship,result,new double[]{-NomadRamp.WIDTH/2,0,NomadRamp.start(i),NomadRamp.WIDTH/2,NomadRamp.top(i),NomadRamp.start(i+1)+.02});
            }
        }else append(ship,result,new double[]{-14.32,14.4,89.92,14.32,52,91.52});
        return result;
    }
    // Slice thin/long rotated features before enclosing them, rather than filling the aisle
    // with the AABB of an entire diagonal wall. Cardinal placements need no segmentation.
    static void append(KestrelEntity ship,List<AABB> out,double[] b){
        double angle=Math.toRadians(ship.getYRot());
        boolean cardinal=Math.abs(Math.sin(angle)*Math.cos(angle))<.00001;
        int nx=cardinal?1:Math.max(1,(int)Math.ceil((b[3]-b[0])/6));
        int nz=cardinal?1:Math.max(1,(int)Math.ceil((b[5]-b[2])/6));
        for(int i=0;i<nx;i++)for(int j=0;j<nz;j++){
            double x=b[0]+(b[3]-b[0])*i/nx,X=b[0]+(b[3]-b[0])*(i+1)/nx;
            double z=b[2]+(b[5]-b[2])*j/nz,Z=b[2]+(b[5]-b[2])*(j+1)/nz;
            double minX=Double.MAX_VALUE,maxX=-Double.MAX_VALUE,minZ=Double.MAX_VALUE,maxZ=-Double.MAX_VALUE;
            for(double a:new double[]{x,X})for(double c:new double[]{z,Z}){
                Vec3 v=world(ship,new Vec3(a/16,0,c/16));
                minX=Math.min(minX,v.x);maxX=Math.max(maxX,v.x);minZ=Math.min(minZ,v.z);maxZ=Math.max(maxZ,v.z);
            }
            out.add(new AABB(minX,ship.getY()+b[1]/16,minZ,maxX,ship.getY()+b[4]/16,maxZ));
        }
    }
    public static List<VoxelShape> collisions(Entity mover,AABB query,List<VoxelShape> original){
        // Vanilla reuses this list when testing a step-up move. Include the full step envelope.
        AABB stepQuery=query.inflate(.06,0,.06).expandTowards(0,Math.max(.6,mover.maxUpStep()),0);
        // Entity section lookup indexes the ship by its origin, not its full length.
        // At the rear of an eleven-metre hull the origin can be in a different
        // chunk section, outside vanilla's small entity-search margin.
        // Only widen candidate discovery; never widen the physical collision.
        double reach=Math.hypot(3.2,8.1)+.5;
        var ships=mover.level().getEntitiesOfClass(KestrelEntity.class,stepQuery.inflate(reach,0,reach),
                s->s!=mover&&s.modern()&&(s.parked()||s.cabinActive())&&!s.hasPassenger(mover)&&s.getBoundingBox().intersects(stepQuery));
        if(ships.isEmpty())return original;
        List<VoxelShape> result=new ArrayList<>(original);
        for(var ship:ships)for(AABB box:ship.interiorBoxes())if(box.intersects(stepQuery))result.add(Shapes.create(box));
        return result;
    }
    private NomadInterior(){}
}
