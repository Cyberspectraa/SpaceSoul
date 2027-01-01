package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.ship.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
/** Shared empty transit staging, not yet a route to another star system. */
public final class DeepSpace {
    public static final ResourceKey<Level> DIMENSION=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(SpaceSoul.MOD_ID,"deep_space"));
    private static final String RETURN="spacesoul_deep_return";
    // This is a ship-specific, deliberate transit return record, not a rescue.
    public static void copyReturn(net.minecraft.world.entity.player.Player from,net.minecraft.world.entity.player.Player to){
        CompoundTag record=from.getPersistentData().getCompound(RETURN);
        if(record.hasUUID("Vessel"))to.getPersistentData().put(RETURN,record.copy());
    }
    public static boolean is(Level level){return level!=null&&DIMENSION.equals(level.dimension());}
    public static boolean clear(Vec3 from,Vec3 to){return CompressedSolLayout.deepClear(CompressedSol.point(from),CompressedSol.point(to));}
    public static int travel(CommandSourceStack source,boolean returning)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        ServerPlayer p=source.getPlayerOrException();
        if(returning?!is(p.level()):!CompressedSol.is(p.level()))return 0;
        if(!(p.getVehicle() instanceof KestrelEntity k)||!k.modern()||!k.ownedBy(p)||k.getFirstPassenger()!=p||ShipArrival.active(p)||!p.isAlive()||p.isSpectator()||!SoulCoreFlight.canEnter(p)||k.deploying()||k.actualSpeed()>.05||k.localSpaceInput(p)!=0||Math.abs(k.hullPitch())>.05||Math.abs(k.cabinBank())>.5){
            source.sendFailure(Component.literal("Board your stationary spacecraft and release controls before transit."));return 0;
        }
        ServerLevel target=p.getServer().getLevel(returning?CompressedSol.DIMENSION:DIMENSION);if(target==null)return 0;
        var data=p.getPersistentData();CompoundTag saved=data.getCompound(RETURN);
        Vec3 at;float yaw;
        if(returning){
            if(!saved.hasUUID("Vessel")||!saved.getUUID("Vessel").equals(k.getUUID())){source.sendFailure(Component.literal("No saved Sol arrival for this spacecraft."));return 0;}
            at=new Vec3(saved.getDouble("X"),saved.getDouble("Y"),saved.getDouble("Z"));yaw=saved.getFloat("Yaw");
            if(!Float.isFinite(yaw)||!CompressedSol.clear(at,at)){source.sendFailure(Component.literal("Saved Sol position is unsafe."));return 0;}
        }else{
            int lane=Math.floorMod(k.getUUID().hashCode(),64);
            at=CompressedSol.vec(CompressedSolLayout.deepArrival(lane));yaw=k.getYRot();
        }
        if(!LaunchChunks.ready(p,target,at)||!LaunchChunks.commitAllowed(p.getServer())){source.sendFailure(Component.literal("Preparing transit arrival chunks. Retry shortly."));return 0;}
        AABB box=new AABB(at.x-14,at.y-8,at.z-14,at.x+14,at.y+8,at.z+14);
        if(!target.getWorldBorder().isWithinBounds(box)||target.getBlockCollisions(p,box).iterator().hasNext()||!target.getEntities(p,box,e->!e.isSpectator()&&(e instanceof KestrelEntity||e instanceof net.minecraft.world.entity.LivingEntity)).isEmpty()){
            source.sendFailure(Component.literal("Transit arrival is obstructed. Wait for clearance."));return 0;
        }
        CompoundTag origin=new CompoundTag();Vec3 seat=k.seatPosition();
        origin.putUUID("Vessel",k.getUUID());origin.putDouble("X",seat.x);origin.putDouble("Y",seat.y);origin.putDouble("Z",seat.z);origin.putFloat("Yaw",k.getYRot());
        if(!k.transferPilot(p,target,at.x,at.y,at.z,yaw,0)){source.sendFailure(Component.literal("Transit failed; original ship retained."));return 0;}
        if(returning)data.remove(RETURN);else data.put(RETURN,origin);
        AstroFlight.clear(p);LaunchChunks.committed(p.getServer());SoulCoreFlight.arriveInSpace(p);
        source.sendSuccess(()->Component.literal(returning?"Returned to Sol.":"Deep Space staging. /spacesoul solreturn returns to your saved Sol position."),false);return 1;
    }
    private DeepSpace(){}
}
