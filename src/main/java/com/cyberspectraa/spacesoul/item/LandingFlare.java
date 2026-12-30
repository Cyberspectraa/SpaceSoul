package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.ship.FlareDeployment;
import com.cyberspectraa.spacesoul.ship.DeploymentPolicy;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.particles.ParticleTypes;

/** Non-damaging throwable signal. Only a valid top-face hit requests deployment. */
public final class LandingFlare extends ThrowableItemProjectile {
    private boolean swift;
    private float heading;
    private int age;
    public LandingFlare(EntityType<? extends LandingFlare> type,Level level){super(type,level);}
    public LandingFlare(Level level,LivingEntity owner,boolean swift){
        super(SoulEntities.LANDING_FLARE.get(),owner,level);
        this.swift=swift;heading=Math.round(owner.getYRot()/90f)*90f;
        setItem(new ItemStack(swift?SoulItems.SWIFT.get():SoulItems.NOMAD.get()));
    }
    @Override protected Item getDefaultItem(){return Items.FIREWORK_ROCKET;}
    @Override protected float getGravity(){return (float)Math.max(.025,.05*com.cyberspectraa.spacesoul.space.EntityGravity.factor(level()));}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
    @Override public void tick(){
        if(level().isClientSide){
            if(tickCount%2==0)level().addParticle(ParticleTypes.FLAME,getX(),getY(),getZ(),0,.015,0);
        }else if(++age>160||!(getOwner() instanceof ServerPlayer p)||!FlareDeployment.allowed(p)||p.level()!=level()||distanceToSqr(p)>DeploymentPolicy.MAX_RANGE*DeploymentPolicy.MAX_RANGE){discard();return;}
        super.tick();
    }
    @Override protected void onHit(HitResult hit){
        super.onHit(hit);
        if(level().isClientSide||isRemoved())return;
        var owner=getOwner();discard();
        if(owner instanceof ServerPlayer p&&p.level()==level()){
            if(hit instanceof BlockHitResult block&&block.getDirection()==Direction.UP&&level().getFluidState(block.getBlockPos()).isEmpty())
                FlareDeployment.request(p,block.getBlockPos(),swift,heading);
            else p.displayClientMessage(net.minecraft.network.chat.Component.literal("Flare needs a solid, open landing surface."),true);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putBoolean("Swift",swift);n.putFloat("Heading",heading);n.putInt("Age",age);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);swift=n.getBoolean("Swift");heading=n.getFloat("Heading");age=n.getInt("Age");}
}
