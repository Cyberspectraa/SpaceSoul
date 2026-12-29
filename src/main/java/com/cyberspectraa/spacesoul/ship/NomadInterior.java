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
        {-24.48,14.4,-72.32,24.48,15.36,76.48},
        {-23,8,-93.6,23,30,-72.32},
        {-28.16,13.28,-71.2,-24.32,32.96,74.4},{24.32,13.28,-71.2,28.16,32.96,74.4},
        {-28.16,32.96,-39.2,-24.32,53.44,74.4},{24.32,32.96,-39.2,28.16,53.44,74.4},
        {-21.76,53.44,-53.92,21.76,56.96,74.4},
        {-28.16,15.04,72.8,-13.44,53.28,77.28},{13.44,15.04,72.8,28.16,53.28,77.28},
        {-13.44,49.6,73.44,13.44,54.4,77.28},
        {-6.88,15.36,-49.92,6.88,22.88,-38.24},
        {-6.08,20.8,-40,6.08,41.76,-35.2},
        {-8.48,21.76,-49.6,-5.28,30.4,-38.72},{5.28,21.76,-49.6,8.48,30.4,-38.72},
        {-22.08,15.36,-68.64,22.08,28.32,-59.84},
        {-24.32,15.36,-9.36,-11.04,31.36,10.4},
        {-24.32,15.36,16.08,-11.04,31.36,35.84},
        {-24.32,15.36,41.52,-11.04,31.36,61.28},
        {-24.32,42.72,-8.8,-14.56,49.92,60.64},
        {10.4,15.36,2.56,24.16,28.1,36.8},{15.1,44,2.56,24.16,46.6,36.8},{10.86,15.36,41.76,24.16,38.08,63.04},
        {-46.56,18,4,-28,46,78},{28,18,4,46.56,46,78},
        {-46.56,13,56,-28,45,94.4},{28,13,56,46.56,45,94.4},
        {-22.88,0,-60.64,-16.32,11.52,-52.96},{16.32,0,-60.64,22.88,11.52,-52.96},
        {-22.88,0,55.68,-16.32,11.52,63.36},{16.32,0,55.68,22.88,11.52,63.36}
    };
    private static final AABB SEAT=new AABB(-.53,.96,-3.16,.53,2.61,-2.20);
    public static Vec3 local(KestrelEntity ship,Vec3 world){
        return NomadEffects.rotateY(world.subtract(ship.position()),ship.getYRot()-180);
    }
    public static Vec3 world(KestrelEntity ship,Vec3 local){
        return ship.position().add(NomadEffects.rotateY(local,180-ship.getYRot()));
    }
    public static boolean inside(KestrelEntity ship,Entity e){
        Vec3 v=local(ship,e.position());
        return Math.abs(v.x)<1.52&&v.z>-4.5&&v.z<4.78&&v.y>=.88&&v.y<3.34;
    }
    public static boolean seatHit(KestrelEntity ship,Player p){
        if(!(ship.parked()||ship.cabinMember(p)&&ship.cabinActive())||!inside(ship,p))return false;
        Vec3 a=local(ship,p.getEyePosition()),b=local(ship,p.getEyePosition().add(p.getLookAngle().scale(2.5)));
        return SEAT.clip(a,b).isPresent()||SEAT.contains(a);
    }
    private static boolean fixtureHit(KestrelEntity s,Player p,AABB bounds){
        if(!inside(s,p))return false;
        Vec3 a=local(s,p.getEyePosition()),b=local(s,p.getEyePosition().add(p.getLookAngle().scale(2.5)));
        return bounds.clip(a,b).isPresent();
    }
    public static boolean bunkHit(KestrelEntity s,Player p){return fixtureHit(s,p,new AABB(10.4/16,.96,2.56/16,24.16/16,28.1/16,36.8/16));}
    public static boolean serviceHit(KestrelEntity s,Player p){return fixtureHit(s,p,new AABB(10.86/16,.96,41.76/16,24.16/16,38.08/16,63.04/16));}
    public static boolean nearLocker(KestrelEntity s,Player p,int i){
        if(!CabinPolicy.locker(i))return false;
        Vec3 local=local(s,p.getEyePosition());
        return local.distanceToSqr(new Vec3(-.75,1.55,.03+i*1.59))<9;
    }
    public static int lockerHit(KestrelEntity s,Player p){
        if(!inside(s,p))return -1;
        Vec3 a=local(s,p.getEyePosition()),b=local(s,p.getEyePosition().add(p.getLookAngle().scale(2.5)));
        int best=-1;double nearest=Double.MAX_VALUE;
        for(int i=0;i<CabinPolicy.LOCKERS;i++){
            double z=-.585+i*1.59;
            var hit=new AABB(-1.52,.96,z,-.69,1.96,z+1.235).clip(a,b);
            if(hit.isPresent()&&hit.get().distanceToSqr(a)<nearest){best=i;nearest=hit.get().distanceToSqr(a);}
        }
        return best;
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
        double x=c*NomadFit.HALF_WIDTH+s*length,z=s*NomadFit.HALF_WIDTH+c*length;
        return new AABB(ship.getX()-x,ship.getY()+minY,ship.getZ()-z,ship.getX()+x,ship.getY()+maxY,ship.getZ()+z);
    }
    public static List<AABB> boxes(KestrelEntity ship){
        List<AABB> result=new ArrayList<>();
        for(double[] box:FIXED)append(ship,result,box);
        for(var jet:NomadFit.LIFT_JETS)append(ship,result,new double[]{jet[0]-5.76,4.56,jet[1]-5.76,jet[0]+5.76,20,jet[1]+5.76});
        // Stepped windscreen and cockpit sides follow the approved faceted shell.
        for(int y=30;y<56;y+=3){
            double z=-71.68+(y-30)*18.32/26;
            append(ship,result,new double[]{-25,y,z-1,25,Math.min(56,y+3),z+3.3});
        }
        for(int z=-71;z<-39;z+=4){
            double top=Math.min(56,32+(z+71)*24.0/32);
            append(ship,result,new double[]{-28,32,z,-24,top+1,Math.min(-39,z+4)});
            append(ship,result,new double[]{24,32,z,28,top+1,Math.min(-39,z+4)});
        }
        // Ramp stair collision matches the deployed slope. During transition keep rear door blocked
        // until it is nearly open; only open/close while parked.
        if(!ship.space()&&ship.rampState()>=NomadRamp.OPEN){
            // Full-height, adjoining low risers: walking up cannot catch beneath a thin tread.
            for(int i=0;i<NomadRamp.STEPS;i++){
                append(ship,result,new double[]{-NomadRamp.WIDTH/2,0,NomadRamp.start(i),NomadRamp.WIDTH/2,NomadRamp.top(i),NomadRamp.start(i+1)+.02});
            }
        }else append(ship,result,new double[]{-13.12,14.72,75.52,13.12,49.6,78.4});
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
        double reach=Math.hypot(3.15,7.5)+.5;
        var ships=mover.level().getEntitiesOfClass(KestrelEntity.class,stepQuery.inflate(reach,0,reach),
                s->s!=mover&&s.modern()&&(s.parked()||s.cabinActive())&&!s.hasPassenger(mover)&&s.getBoundingBox().intersects(stepQuery));
        if(ships.isEmpty())return original;
        List<VoxelShape> result=new ArrayList<>(original);
        for(var ship:ships)for(AABB box:ship.interiorBoxes())if(box.intersects(stepQuery))result.add(Shapes.create(box));
        return result;
    }
    private NomadInterior(){}
}
