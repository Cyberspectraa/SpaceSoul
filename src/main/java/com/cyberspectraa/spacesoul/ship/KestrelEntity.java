package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.item.SoulItems;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;

/** Server-owned local vehicle. No player astronomical offsets or dimension transfers. */
public final class KestrelEntity extends Entity {
    private static final EntityDataAccessor<Float> TILT=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private int input,lastInput=-100;
    private UUID owner;
    private float oldTilt;
    private int lerpTicks;
    private double tx,ty,tz,tyaw;
    public KestrelEntity(EntityType<? extends KestrelEntity> type,Level level){super(type,level);}
    public static boolean supported(Level level){
        var s=PlanetSurfaces.of(level.dimension());
        return Level.OVERWORLD.equals(level.dimension())||(s!=null&&!s.atmosphereOnly());
    }
    public void assignOwner(Player p){owner=p.getUUID();}
    @Override protected void defineSynchedData(){entityData.define(TILT,0f);}
    public float tilt(float partial){return Mth.lerp(partial,oldTilt,entityData.get(TILT));}
    public double gravityFactor(){return EntityGravity.factor(level());}
    public boolean ready(){return supported(level())&&KestrelPhysics.ready(gravityFactor());}
    public void controls(ServerPlayer p,int mask){
        if(p==getFirstPassenger()&&p.isAlive()&&!p.isSpectator()&&KestrelPhysics.valid(mask)){
            input=mask;lastInput=tickCount;
        }
    }
    @Override public void tick(){
        super.tick();oldTilt=entityData.get(TILT);
        if(level().isClientSide){
            if(lerpTicks>0){
                setPos(getX()+(tx-getX())/lerpTicks,getY()+(ty-getY())/lerpTicks,getZ()+(tz-getZ())/lerpTicks);
                setYRot(getYRot()+Mth.wrapDegrees((float)tyaw-getYRot())/lerpTicks);
                lerpTicks--;
            }
            return;
        }
        if(!supported(level())){ejectPassengers();setDeltaMovement(Vec3.ZERO);return;}
        Player pilot=getFirstPassenger() instanceof Player p&&p.isAlive()&&!p.isSpectator()?p:null;
        int mask=pilot!=null&&tickCount-lastInput<=8?input:0;
        if(pilot==null){input=0;lastInput=-100;}
        int forward=KestrelPhysics.axis(mask,KestrelPhysics.FORWARD,KestrelPhysics.BACK);
        int strafe=KestrelPhysics.axis(mask,KestrelPhysics.RIGHT,KestrelPhysics.LEFT);
        int vertical=KestrelPhysics.axis(mask,KestrelPhysics.UP,KestrelPhysics.DOWN);
        double g=gravityFactor();
        boolean launch=ready()&&(!onGround()||vertical>0);
        // No taxi acceleration while parked: lift first.
        if(!launch){forward=0;strafe=0;if(vertical>0)vertical=0;}
        if(pilot!=null&&launch){
            float change=Mth.wrapDegrees(pilot.getYRot()-getYRot());
            setYRot(getYRot()+Mth.clamp(change,-8,8));
        }
        double targetY=pilot==null?-.14:vertical>0?.30:vertical<0?-.20:0;
        if(getY()>=level().getMaxBuildHeight()+8)targetY=Math.min(targetY,-.05);
        if(onGround()&&targetY<=0){
            setDeltaMovement(Vec3.ZERO);
            entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,0,g,true));
            if(pilot!=null&&tickCount%20==0)pilot.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,"Kestrel | Parked | Lift %.2fx | Space to lift",KestrelPhysics.liftMargin(g))),true);
            return;
        }
        double angle=KestrelPhysics.tilt(oldTilt,forward,g,vertical!=0||pilot==null);
        entityData.set(TILT,(float)angle);
        Vec3 old=getDeltaMovement();
        double yaw=Math.toRadians(getYRot());
        Vec3 dir=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
        Vec3 side=new Vec3(-Math.cos(yaw),0,-Math.sin(yaw));
        double thrustFraction=Math.abs(Math.sin(Math.toRadians(angle)))/Math.sin(Math.toRadians(60));
        Vec3 desired=dir.scale(forward*.58*Math.min(1,thrustFraction)).add(side.scale(strafe*.28));
        if(desired.length()>.58)desired=desired.normalize().scale(.58);
        Vec3 h=new Vec3(old.x,0,old.z);
        Vec3 diff=desired.subtract(h);
        double maxStep=KestrelPhysics.horizontalStep(angle);
        if(diff.length()>maxStep)diff=diff.normalize().scale(maxStep);
        Vec3 velocity=h.add(diff).add(0,KestrelPhysics.vertical(old.y,targetY,angle,g),0);
        // Limit altitude during this local-only prototype; no automatic planet transfer.
        if(getY()+velocity.y>level().getMaxBuildHeight()+9)velocity=new Vec3(velocity.x,Math.min(0,velocity.y),velocity.z);
        setDeltaMovement(velocity);
        move(MoverType.SELF,velocity);
        if(horizontalCollision)setDeltaMovement(0,getDeltaMovement().y,0);
        if(verticalCollision)setDeltaMovement(getDeltaMovement().x,0,getDeltaMovement().z);
        fallDistance=0;
        if(pilot!=null){
            pilot.fallDistance=0;
            if(tickCount%20==0)pilot.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT,"Kestrel | %s | %.1f m/s | lift %.2fx",onGround()?"Parked":vertical<0?"Landing":forward!=0?"Flight":"Hover",getDeltaMovement().length()*20,KestrelPhysics.liftMargin(g))),true);
        }
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
        tx=x;ty=y;tz=z;tyaw=yaw;lerpTicks=Math.max(1,steps);
    }
    @Override protected boolean canAddPassenger(Entity p){return getPassengers().isEmpty()&&p instanceof Player;}
    @Override public double getPassengersRidingOffset(){return .88;}
    @Override protected void positionRider(Entity p,MoveFunction move){
        if(!hasPassenger(p))return;
        double yaw=Math.toRadians(getYRot());
        move.accept(p,getX()-Math.sin(yaw)*1.25,getY()+getPassengersRidingOffset()+p.getMyRidingOffset(),getZ()+Math.cos(yaw)*1.25);
    }
    @Override public InteractionResult interact(Player p,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        if(!level().isClientSide){
            if(!supported(level()))return InteractionResult.FAIL;
            if(owner!=null&&!owner.equals(p.getUUID())&&!p.isCreative()){
                p.displayClientMessage(Component.literal("This test ship belongs to another player."),true);return InteractionResult.FAIL;
            }
            if(p.isShiftKeyDown()){
                if(!isVehicle()&&onGround()){
                    if(!p.isCreative())spawnAtLocation(SoulItems.KESTREL.get());
                    discard();
                }
            }else if(!isVehicle()&&ready()){
                if(owner==null)assignOwner(p);
                p.startRiding(this);
                p.displayClientMessage(Component.literal("Space: lift | WASD: fly | Sprint: descend | Sneak: exit (land first)"),true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){
        if(onGround()){
            for(int[] offset:new int[][]{{5,0},{-5,0},{0,5},{0,-5}}){
                Vec3 at=position().add(offset[0],.05,offset[1]);
                if(level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position())))&&level().getBlockState(net.minecraft.core.BlockPos.containing(at.subtract(0,.2,0))).isSolidRender(level(),net.minecraft.core.BlockPos.containing(at.subtract(0,.2,0))))return at;
            }
        }
        return super.getDismountLocationForPassenger(p);
    }
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return !isRemoved();}
    @Override public boolean isPushable(){return false;}
    @Override public boolean hurt(DamageSource source,float amount){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag tag){owner=tag.hasUUID("Owner")?tag.getUUID("Owner"):null;input=0;lastInput=-100;}
    @Override protected void addAdditionalSaveData(CompoundTag tag){if(owner!=null)tag.putUUID("Owner",owner);}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
