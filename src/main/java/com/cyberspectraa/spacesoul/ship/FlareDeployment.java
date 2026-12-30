package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Creative-only deployment of a NEW empty hull; existing ships are never recalled or cloned. */
public final class FlareDeployment {
    static void message(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);}
    public static boolean allowed(ServerPlayer p){return p.isCreative()&&p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&KestrelEntity.supported(p.level())&&!p.level().dimension().equals(com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE);}
    static boolean loaded(ServerLevel level,AABB box){
        int x0=((int)Math.floor(box.minX))>>4,x1=((int)Math.floor(box.maxX))>>4,z0=((int)Math.floor(box.minZ))>>4,z1=((int)Math.floor(box.maxZ))>>4;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(level.getChunkSource().getChunkNow(x,z)==null)return false;
        return level.getWorldBorder().isWithinBounds(box);
    }
    /** Conservative full hull plus ramp footprint, with clearance from nearby living entities. */
    static AABB pad(KestrelEntity ship,double y){
        AABB b=ship.getBoundingBox();
        return new AABB(b.minX-.25,y,b.minZ-.25,b.maxX+.25,y+(ship.swift()?6.4:4.2),b.maxZ+.25);
    }
    static AABB targetPad(KestrelEntity ship,double x,double y,double z){return pad(ship,y).move(x-ship.getX(),0,z-ship.getZ());}
    static boolean supports(KestrelEntity ship,ServerLevel level,double y){return supports(ship,level,ship.getX(),y,ship.getZ());}
    static boolean supports(KestrelEntity ship,ServerLevel level,double x,double y,double z){
        double[][] feet=ship.swift()?new double[][]{{0,-3.05},{-1.49,3.86},{1.49,3.86}}:
            new double[][]{{-1.44,-2.6},{1.44,-2.6},{-1.44,4.2},{1.44,4.2}};
        for(double[] foot:feet){
            Vec3 world=NomadInterior.world(ship,new Vec3(foot[0],0,foot[1]));
            BlockPos pos=BlockPos.containing(world.x+x-ship.getX(),y-.05,world.z+z-ship.getZ());
            var state=level.getBlockState(pos);
            if(!state.isFaceSturdy(level,pos,Direction.UP)||!level.getFluidState(pos).isEmpty())return false;
        }
        return true;
    }
    static boolean clear(KestrelEntity ship,ServerLevel level,AABB box){
        if(!loaded(level,box)||!level.noCollision(ship,box)||level.containsAnyLiquid(box))return false;
        return level.getEntities(ship,box,e->e instanceof LivingEntity&&!e.isSpectator()||e instanceof KestrelEntity).isEmpty();
    }
    public static void request(ServerPlayer p,BlockPos hit,boolean swift,float heading){
        if(!allowed(p))return;
        ServerLevel level=p.serverLevel();
        double x=hit.getX()+.5,y=hit.getY()+1,z=hit.getZ()+.5;
        if(p.distanceToSqr(x,y,z)>DeploymentPolicy.MAX_RANGE*DeploymentPolicy.MAX_RANGE){message(p,"Landing flare is out of range.");return;}
        KestrelEntity ship=(swift?SoulEntities.SWIFT: SoulEntities.NOMAD).get().create(level);
        if(ship==null)return;
        double available=DeploymentPolicy.approachHeight(y,level.getMaxBuildHeight());
        if(!ship.ready()||available<DeploymentPolicy.MIN_APPROACH){message(p,"No safe approach altitude.");return;}
        double height=DeploymentPolicy.approachAltitude(swift,available);
        // Cardinal corridors keep the actual hull and conservative sweep aligned.
        // Try the thrower's heading first, then both sides and the opposite.
        for(int turn:new int[]{0,90,-90,180}){
            float yaw=heading+turn;
            ship.moveTo(x,y,z,yaw,0);
            ship.setBoundingBox(swift?SwiftInterior.envelope(ship):NomadInterior.envelope(ship));
            AABB pad=pad(ship,y);
            if(!loaded(level,pad)||!supports(ship,level,y)||!clear(ship,level,pad.expandTowards(0,height,0)))continue;
            double a=Math.toRadians(yaw),dx=-Math.sin(a),dz=Math.cos(a);
            for(int distance:swift?new int[]{64,48,32}:new int[]{80,64,48,32}){
                double sx=x-dx*distance,sz=z-dz*distance;
                if(p.distanceToSqr(sx,y+height,sz)>112*112)continue;
                ship.moveTo(sx,y+height,sz,yaw,0);
                ship.setBoundingBox(swift?SwiftInterior.envelope(ship):NomadInterior.envelope(ship));
                AABB corridor=ship.getBoundingBox().inflate(.5,.25,.5).expandTowards(x-sx,0,z-sz);
                if(!clear(ship,level,corridor))continue;
                ship.assignOwner(p);ship.beginDeployment(x,y,z,height,true);
                if(level.addFreshEntity(ship))message(p,"Flare acquired. "+ship.shipName()+" inbound. Stand clear.");
                return;
            }
        }
        // Retain a safe vertical fallback if no loaded horizontal corridor exists.
        ship.moveTo(x,y,z,heading,0);
        ship.setBoundingBox(swift?SwiftInterior.envelope(ship):NomadInterior.envelope(ship));
        AABB pad=pad(ship,y);
        if(!loaded(level,pad)||!supports(ship,level,y)||!clear(ship,level,pad.expandTowards(0,available,0))){
            message(p,"Landing zone obstructed. Throw the flare onto open, level ground and stand clear.");return;
        }
        ship.assignOwner(p);ship.moveTo(x,y+available,z,heading,0);ship.beginDeployment(x,y,z,available,false);
        if(level.addFreshEntity(ship))message(p,"Horizontal approach unavailable. "+ship.shipName()+" descending vertically.");
    }
    private FlareDeployment(){}
}
