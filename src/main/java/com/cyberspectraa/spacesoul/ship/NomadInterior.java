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
 * The parked interior is stationary; moving-frame walking is intentionally unsupported. */
public final class NomadInterior {
    // Model-unit local bounds (16 per block, nose is negative Z).
    private static final double[][] FIXED={
        {-27,12,-70,27,19,87}, {-22,8,-91,22,29,-70},
        {-29,12,-51,-22,54,84},{22,12,-51,29,54,84},
        {-26,18,-70,-22,34,-51},{22,18,-70,26,34,-51},
        {-26,54,-44,26,60,84}, {-27,19,83,-15,55,89},{15,19,83,27,55,89},
        {-15,53.5,83,15,59,88},
        {-7,19,-45,7,25,-27},{-7,25,-30,7,46,-27},
        {-12,19,-46,-8,29,-30},{8,19,-46,12,29,-30},
        {-20,19,-64,20,33,-55},
        {-21,19,3,-11,40,19},{-21,19,29,-11,40,45},{-21,19,55,-11,40,71},
        {11,19,6,21,29,41},{11,19,51,21,45,76},
        {-49,13,-10,-26,46,14},{26,13,-10,49,46,14},
        {-49,13,51,-26,46,75},{26,13,51,49,46,75},
        {-6,0,-67,6,12,-55},{-24,0,59,-12,12,71},{12,0,59,24,12,71}
    };
    private static final AABB SEAT=new AABB(-7.5/16,19/16.,-45/16.,7.5/16,46/16.,-26/16.);
    public static Vec3 local(KestrelEntity ship,Vec3 world){
        return NomadEffects.rotateY(world.subtract(ship.position()),ship.getYRot()-180);
    }
    public static Vec3 world(KestrelEntity ship,Vec3 local){
        return ship.position().add(NomadEffects.rotateY(local,180-ship.getYRot()));
    }
    public static boolean inside(KestrelEntity ship,Entity e){
        Vec3 v=local(ship,e.position());
        return Math.abs(v.x)<21.8/16&&v.z>-65/16.&&v.z<85/16.&&v.y>=18/16.&&v.y<54/16.;
    }
    public static boolean seatHit(KestrelEntity ship,Player p){
        if(!(ship.parked()||ship.cabinMember(p)&&ship.cabinActive())||!inside(ship,p))return false;
        Vec3 a=local(ship,p.getEyePosition()),b=local(ship,p.getEyePosition().add(p.getLookAngle().scale(2.5)));
        return SEAT.clip(a,b).isPresent()||SEAT.contains(a);
    }
    public static boolean nearLocker(KestrelEntity s,Player p,int i){
        if(!CabinPolicy.locker(i))return false;
        Vec3 local=local(s,p.getEyePosition());
        return local.distanceToSqr(new Vec3(-10.4/16,30/16.,(11+i*26)/16.))<9;
    }
    public static int lockerHit(KestrelEntity s,Player p){
        if(!inside(s,p))return -1;
        Vec3 a=local(s,p.getEyePosition()),b=local(s,p.getEyePosition().add(p.getLookAngle().scale(2.5)));
        int best=-1;double nearest=Double.MAX_VALUE;
        for(int i=0;i<CabinPolicy.LOCKERS;i++){
            int z=3+i*26;
            var hit=new AABB(-21/16.,19/16.,z/16.,-10/16.,40/16.,(z+16)/16.).clip(a,b);
            if(hit.isPresent()&&hit.get().distanceToSqr(a)<nearest){best=i;nearest=hit.get().distanceToSqr(a);}
        }
        return best;
    }
    public static boolean occupiedByOther(KestrelEntity ship,Entity pilot){
        return ship.level().getEntities(ship,ship.getBoundingBox(),e->e!=pilot&&e instanceof net.minecraft.world.entity.LivingEntity&&!e.isSpectator()&&(inside(ship,e)||onRamp(ship,e))).size()>0;
    }
    private static boolean onRamp(KestrelEntity ship,Entity e){
        Vec3 v=local(ship,e.position());
        return Math.abs(v.x)<1.12&&v.z>=84/16.&&v.z<119/16.&&v.y>=-.1&&v.y<1.6;
    }
    public static AABB envelope(KestrelEntity ship){
        double a=Math.toRadians(ship.getYRot()),c=Math.abs(Math.cos(a)),s=Math.abs(Math.sin(a));
        double length=7.5,minY=0,maxY=4.2;
        float pitch=ship.hullPitch();
        if(ship.space()&&Math.abs(pitch)>.001){
            for(double y:new double[]{0,4.2})for(double z:new double[]{-7.5,7.5}){
                double py=NomadHelm.pitchY(y,z,pitch),pz=NomadHelm.pitchZ(y,z,pitch);
                minY=Math.min(minY,py);maxY=Math.max(maxY,py);length=Math.max(length,Math.abs(pz));
            }
        }
        double x=c*3.15+s*length,z=s*3.15+c*length;
        return new AABB(ship.getX()-x,ship.getY()+minY,ship.getZ()-z,ship.getX()+x,ship.getY()+maxY,ship.getZ()+z);
    }
    public static List<AABB> boxes(KestrelEntity ship){
        List<AABB> result=new ArrayList<>();
        for(double[] box:FIXED)append(ship,result,box);
        // Stepped windshield, matching sloping canopy; solid glazing.
        for(int y=32;y<54;y+=3){
            double z=-69+(y-32)*24.0/22;
            append(ship,result,new double[]{-22,y,z-1,22,Math.min(54,y+3),z+3.7});
        }
        // Missing forward side window segment, separate from the solid nose.
        for(int z=-70;z<-51;z+=4){
            double top=Math.min(54,34+(z+70)*20.0/26);
            append(ship,result,new double[]{-26,34,z,-22,top+1,Math.min(-51,z+4)});
            append(ship,result,new double[]{22,34,z,26,top+1,Math.min(-51,z+4)});
        }
        // Ramp stair collision matches the deployed slope. During transition keep rear door blocked
        // until it is nearly open; only open/close while parked.
        if(ship.rampState()>=NomadRamp.OPEN){
            // Full-height, adjoining low risers: walking up cannot catch beneath a thin tread.
            for(int i=0;i<NomadRamp.STEPS;i++){
                append(ship,result,new double[]{-NomadRamp.WIDTH/2,0,NomadRamp.start(i),NomadRamp.WIDTH/2,NomadRamp.top(i),NomadRamp.start(i+1)+.02});
            }
        }else append(ship,result,new double[]{-15,19,84,15,54,88});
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
