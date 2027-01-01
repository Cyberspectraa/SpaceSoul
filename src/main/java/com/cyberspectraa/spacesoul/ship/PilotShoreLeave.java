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
    private static Vec3 aim(KestrelEntity ship,HumanPilot pilot,ServerLevel level,Vec3 eye){
        if(!level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD))return null;
        double start=level.random.nextDouble()*Math.PI*2;
        for(int i=0;i<12;i++){
            double yaw=start+i*Math.PI/6;
            Vec3 direction=new Vec3(Math.cos(yaw),-.09,Math.sin(yaw));
            Vec3 v=direction.normalize().scale(1.8),at=eye;
            for(int step=0;step<12;step++){
                Vec3 next=at.add(v);AABB sweep=new AABB(at,next).inflate(.35);
                if(!FlareDeployment.loaded(level,sweep)||sweep.intersects(ship.getBoundingBox())||
                    !level.getEntities(pilot,sweep,e->e instanceof net.minecraft.world.entity.LivingEntity&&!e.isSpectator()).isEmpty())break;
                var hit=level.clip(new net.minecraft.world.level.ClipContext(at,next,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.ANY,pilot));
                if(hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK){
                    if(hit.getDirection()==Direction.UP&&level.getFluidState(hit.getBlockPos()).is(net.minecraft.tags.FluidTags.WATER)&&
                        level.getBlockState(hit.getBlockPos()).getCollisionShape(level,hit.getBlockPos()).isEmpty()&&step>=2&&-v.y/v.horizontalDistance()<.47)return direction;
                    break;
                }
                at=next;v=v.scale(.99).add(0,-.045,0);
            }
        }
        return null;
    }
    /** Find a walkable shore with a viable throw, only within loaded nearby ground. */
    static boolean seekWater(KestrelEntity ship,HumanPilot pilot,ServerLevel level,Vec3 exit){
        if(!level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)||!pilot.getNavigation().isDone())return false;
        double rotation=level.random.nextDouble()*Math.PI*2;
        for(int i=0;i<8;i++){
            double a=rotation+i*Math.PI/4,d=8+level.random.nextDouble()*18;
            Vec3 at=AmbientTraffic.ground(level,exit.x+Math.cos(a)*d,exit.z+Math.sin(a)*d);
            if(at==null||Math.abs(at.y-exit.y)>5||ship.getBoundingBox().inflate(2).contains(at)||!safe(pilot,level,at))continue;
            if(aim(ship,pilot,level,at.add(0,pilot.getEyeHeight()-.1,0))!=null&&pilot.getNavigation().moveTo(at.x,at.y,at.z,1.0))return true;
        }
        return false;
    }
    static boolean prepareRock(KestrelEntity ship,HumanPilot pilot,ServerLevel level){
        if(!pilot.onGround()||!pilot.getNavigation().isDone())return false;
        Vec3 eye=pilot.getEyePosition().add(0,-.1,0),direction=aim(ship,pilot,level,eye);
        if(direction==null)return false;
        pilot.getNavigation().stop();
        pilot.getLookControl().setLookAt(eye.add(direction.scale(8)));
        pilot.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(com.cyberspectraa.spacesoul.item.SoulItems.ROCK.get()));
        return true;
    }
    /** Recheck immediately before throwing; a new obstacle or player can cancel the activity. */
    static boolean skipStone(KestrelEntity ship,HumanPilot pilot,ServerLevel level){
        pilot.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
        if(!pilot.onGround()||!pilot.getNavigation().isDone())return false;
        Vec3 eye=pilot.getEyePosition().add(0,-.1,0),direction=aim(ship,pilot,level,eye);
        if(direction==null)return false;
        var rock=new com.cyberspectraa.spacesoul.item.RockProjectile(level,pilot);
        rock.setItem(new net.minecraft.world.item.ItemStack(com.cyberspectraa.spacesoul.item.SoulItems.ROCK.get()));
        rock.shoot(direction.x,direction.y,direction.z,1.8f,0);
        if(!level.addFreshEntity(rock))return false;
        pilot.getLookControl().setLookAt(eye.add(direction.scale(8)));
        pilot.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level.playSound(null,pilot.getX(),pilot.getY(),pilot.getZ(),net.minecraft.sounds.SoundEvents.SNOWBALL_THROW,net.minecraft.sounds.SoundSource.NEUTRAL,.45f,.8f);
        return true;
    }
    private PilotShoreLeave(){}
}
