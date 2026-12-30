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
    static boolean supports(KestrelEntity ship,ServerLevel level,double y){
        double[][] feet=ship.swift()?new double[][]{{0,-3.05},{-1.49,3.86},{1.49,3.86}}:
            new double[][]{{-1.44,-2.6},{1.44,-2.6},{-1.44,4.2},{1.44,4.2}};
        for(double[] foot:feet){
            Vec3 world=NomadInterior.world(ship,new Vec3(foot[0],0,foot[1]));
            BlockPos pos=BlockPos.containing(world.x,y-.05,world.z);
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
        ship.moveTo(x,y,z,heading,0);
        ship.setBoundingBox(swift?SwiftInterior.envelope(ship):NomadInterior.envelope(ship));
        double height=DeploymentPolicy.approachHeight(y,level.getMaxBuildHeight());
        AABB pad=pad(ship,y);
        AABB approach=pad.expandTowards(0,height,0);
        if(!ship.ready()||height<DeploymentPolicy.MIN_APPROACH||!loaded(level,approach)||!supports(ship,level,y)||!clear(ship,level,approach)){
            message(p,"Landing zone obstructed. Throw the flare onto open, level ground and stand clear.");return;
        }
        ship.assignOwner(p);
        ship.moveTo(x,y+height,z,heading,0);
        ship.beginDeployment(y);
        if(level.addFreshEntity(ship))message(p,"Landing flare acquired. Stand clear of the descending "+ship.shipName()+".");
    }
    private FlareDeployment(){}
}
