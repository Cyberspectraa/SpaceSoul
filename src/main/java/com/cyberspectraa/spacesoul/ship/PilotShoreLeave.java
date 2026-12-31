package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.npc.HumanPilot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Vanilla mob navigation outside the parked hull. No chunk loading or replacement riders. */
final class PilotShoreLeave {
    static boolean safe(HumanPilot pilot,ServerLevel level,Vec3 at){
        AABB box=pilot.getBoundingBox().move(at.subtract(pilot.position())).inflate(.08,0,.08);
        if(!FlareDeployment.loaded(level,box)||level.getBlockCollisions(pilot,box).iterator().hasNext()||level.containsAnyLiquid(box))return false;
        BlockPos below=BlockPos.containing(at.add(0,-.05,0));
        return level.getBlockState(below).isFaceSturdy(level,below,Direction.UP)
            &&level.getEntities(pilot,box,e->e instanceof net.minecraft.world.entity.LivingEntity&&!e.isSpectator()).isEmpty();
    }
    static Vec3 exit(KestrelEntity ship,HumanPilot pilot,ServerLevel level){
        // Use a safe ground point at the deployed ramp foot / side of the Swift,
        // rather than asking vanilla's block-only pathfinder to navigate a mesh interior.
        double[][] sites=ship.swift()?new double[][]{{3.8,-.3},{-3.8,-.3},{4.5,1},{-4.5,1}}:new double[][]{{0,8.6},{1.3,9},{-1.3,9},{0,9.5}};
        for(double[] site:sites){
            Vec3 w=NomadInterior.world(ship,new Vec3(site[0],0,site[1]));
            Vec3 at=AmbientTraffic.ground(level,w.x,w.z);
            if(at!=null&&Math.abs(at.y-ship.getY())<=1&&safe(pilot,level,at)&&!ship.getBoundingBox().intersects(pilot.getBoundingBox().move(at.subtract(pilot.position()))))return at;
        }
        return null;
    }
    static void wander(KestrelEntity ship,HumanPilot pilot,ServerLevel level,Vec3 exit){
        if(!pilot.getNavigation().isDone())return;
        for(int i=0;i<6;i++){
            double a=level.random.nextDouble()*Math.PI*2,d=8+level.random.nextDouble()*12;
            Vec3 at=AmbientTraffic.ground(level,exit.x+Math.cos(a)*d,exit.z+Math.sin(a)*d);
            if(at!=null&&Math.abs(at.y-exit.y)<=5&&safe(pilot,level,at)&&!ship.getBoundingBox().inflate(2).contains(at)
                &&pilot.getNavigation().moveTo(at.x,at.y,at.z,1.0))return;
        }
    }
    private PilotShoreLeave(){}
}
