package com.cyberspectraa.spacesoul.ship;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import org.joml.Vector3f;

/** Sparse client-only exhaust motes. The main plume remains a model-attached effect. */
public final class NomadEffects {
    private static final DustParticleOptions ION=new DustParticleOptions(new Vector3f(.25f,.76f,1f),.65f);
    private static final int[][] ENGINES={{-39,2},{39,2},{39,63},{-39,63}};
    public static Vec3 rotateX(Vec3 v,double degrees){
        double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
        return new Vec3(v.x,v.y*c-v.z*s,v.y*s+v.z*c);
    }
    private static Vec3 rotateZ(Vec3 v,double degrees){
        double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
        return new Vec3(v.x*c-v.y*s,v.x*s+v.y*c,v.z);
    }
    private static Vec3 rotateY(Vec3 v,double degrees){
        double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
        return new Vec3(v.x*c+v.z*s,v.y,-v.x*s+v.z*c);
    }
    public static Vec3 world(KestrelEntity ship,double x,double y,double z,double px,double pz,float tilt,float bank){
        Vec3 v=rotateX(new Vec3(x-px,y-31,z-pz),-tilt).add(px,31,pz);
        v=rotateZ(v.subtract(0,21,0),bank).add(0,21,0);
        return ship.position().add(rotateY(v.scale(1.0/16),180-ship.getYRot()));
    }
    public static Vec3 direction(KestrelEntity ship,float tilt,float bank){
        return rotateY(rotateZ(rotateX(new Vec3(0,-1,0),-tilt),bank),180-ship.getYRot());
    }
    public static double clearLength(KestrelEntity ship,Vec3 start,Vec3 direction,double metres){
        if(ship.space())return metres;
        var hit=ship.level().clip(new ClipContext(start,start.add(direction.scale(metres)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,ship));
        return hit.getType()==HitResult.Type.MISS?metres:Math.max(0,start.distanceTo(hit.getLocation())-.04);
    }
    public static void tick(KestrelEntity ship){
        if(!ship.level().isClientSide||ship.exhaust(1)<.12f||ship.onGround()||ship.tickCount%2!=0)return;
        if(ship.level().players().stream().noneMatch(p->p.distanceToSqr(ship)<48*48))return;
        float tilt=ship.tilt(1),bank=ship.bank(1);
        // Alternate diagonally; at most one mote per engine every four ticks.
        for(int i=ship.tickCount%4==0?0:1;i<4;i+=2){
            int x=ENGINES[i][0],z=ENGINES[i][1];
            Vec3 start=world(ship,x,12.5,z,x,z,tilt,bank),dir=direction(ship,tilt,bank);
            double clear=clearLength(ship,start,dir,1.6);
            if(clear<.12)continue;
            Vec3 at=start.add(dir.scale(Math.min(.4,clear*.4)));
            Vec3 motion=dir.scale(.08+.12*ship.exhaust(1));
            ship.level().addParticle(ION,at.x,at.y,at.z,motion.x,motion.y,motion.z);
            if(!ship.space()&&clear<1.2&&ship.tickCount%8==0){
                Vec3 dust=start.add(dir.scale(Math.max(.05,clear-.04)));
                ship.level().addParticle(ParticleTypes.POOF,dust.x,dust.y+.04,dust.z,dir.x*.04,.025,dir.z*.04);
            }
        }
    }
    private NomadEffects(){}
}
