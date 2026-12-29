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
    // Shared with parked interior world/local coordinate transforms.
    static Vec3 rotateY(Vec3 v,double degrees){
        double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
        return new Vec3(v.x*c+v.z*s,v.y,-v.x*s+v.z*c);
    }
    public static Vec3 world(KestrelEntity ship,double x,double y,double z,double px,double pz,float tilt,float bank){
        double pivot=ship.swift()?SwiftFit.JET_Y:31;
        Vec3 v=rotateX(new Vec3(x-px,y-pivot,z-pz),-tilt).add(px,pivot,pz);
        v=rotateZ(v.subtract(0,21,0),bank).add(0,21,0);
        v=v.scale(1.0/16);
        float pitch=ship.hullPitch(1);
        v=new Vec3(v.x,ship.swift()?SwiftFit.pitchY(v.y,v.z,pitch):NomadHelm.pitchY(v.y,v.z,pitch),ship.swift()?SwiftFit.pitchZ(v.y,v.z,pitch):NomadHelm.pitchZ(v.y,v.z,pitch));
        return ship.position().add(rotateY(v,180-ship.getYRot()));
    }
    public static Vec3 direction(KestrelEntity ship,float tilt,float bank){
        return rotateY(rotateX(rotateZ(rotateX(new Vec3(0,-1,0),-tilt),bank),-ship.hullPitch(1)),180-ship.getYRot());
    }
    public static Vec3 mainDirection(KestrelEntity ship,float bank){
        return rotateY(rotateX(rotateZ(new Vec3(0,0,1),bank),-ship.hullPitch(1)),180-ship.getYRot());
    }
    public static double clearLength(KestrelEntity ship,Vec3 start,Vec3 direction,double metres){
        if(ship.space())return metres;
        var hit=ship.level().clip(new ClipContext(start,start.add(direction.scale(metres)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,ship));
        return hit.getType()==HitResult.Type.MISS?metres:Math.max(0,start.distanceTo(hit.getLocation())-.04);
    }
    public static int tick(KestrelEntity ship,int quality,int budget){
        if(!ship.level().isClientSide||ship.exhaust(1)<.09f||ship.tickCount%2!=0||budget<=0)return 0;
        float tilt=ship.tilt(1),bank=ship.bank(1);
        int used=0;
        int countEngines=ship.swift()?SwiftFit.LIFT_JETS.length:ENGINES.length;
        double lift=ship.swift()?SwiftFit.liftPower(ship.exhaust(1),tilt,ship.space()):ship.exhaust(1);
        if(lift<.09)return 0;
        for(int i=0;i<countEngines&&used<budget;i++){
            double x=ship.swift()?SwiftFit.LIFT_JETS[i][0]:ENGINES[i][0],z=ship.swift()?SwiftFit.LIFT_JETS[i][1]:ENGINES[i][1];
            Vec3 start=world(ship,x,ship.swift()?SwiftFit.NOZZLE_Y:12.5,z,x,z,tilt,bank),dir=direction(ship,tilt,bank);
            double clear=clearLength(ship,start,dir,3.2);
            if(clear>.10&&quality<2&&i%2==ship.tickCount/2%2){
                Vec3 at=start.add(dir.scale(Math.min(.35,clear*.4))),motion=dir.scale(.12+.16*ship.exhaust(1));
                ship.level().addParticle(ION,at.x,at.y,at.z,motion.x,motion.y,motion.z);used++;
            }
            if(!ship.space()&&dir.y<-.3&&clear<3.15){
                Vec3 dust=start.add(dir.scale(Math.max(.02,clear-.03)));
                int count=quality==0?3:quality==1?1:ship.tickCount%8==0?1:0;
                var random=ship.level().random;
                var block=ship.level().getBlockState(net.minecraft.core.BlockPos.containing(dust.add(0,-.12,0)));
                for(int j=0;j<count&&used<budget;j++){
                    double angle=random.nextDouble()*Math.PI*2,spread=.15+random.nextDouble()*.35;
                    double dx=Math.cos(angle),dz=Math.sin(angle);
                    var particle=block.isAir()?ParticleTypes.POOF:new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,block);
                    ship.level().addParticle(particle,dust.x+dx*.16,dust.y+.06,dust.z+dz*.16,dx*spread,.035+random.nextDouble()*.055,dz*spread);used++;
                }
                if(quality==0&&used<budget&&ship.tickCount%6==0){
                    ship.level().addParticle(ParticleTypes.POOF,dust.x,dust.y+.08,dust.z,dir.x*.06,.025,dir.z*.06);used++;
                }
            }
        }
        return used;
    }
    private NomadEffects(){}
}
