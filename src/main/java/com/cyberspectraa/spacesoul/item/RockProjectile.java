package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraftforge.network.NetworkHooks;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import com.cyberspectraa.spacesoul.space.SpaceTravel;

/** Server-authoritative shallow-angle water skips with velocity loss and finite bounce count. */
public final class RockProjectile extends ThrowableItemProjectile {
    private int skips;
    public RockProjectile(EntityType<? extends RockProjectile> type,Level level){super(type,level);}
    public RockProjectile(Level level,LivingEntity owner){super(SoulEntities.ROCK.get(),owner,level);}
    @Override protected Item getDefaultItem(){return SoulItems.ROCK.get();}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
    private RockPhysics.Kind kind(){return getItem().getItem() instanceof SkippingRock stone?stone.kind():RockPhysics.Kind.SKIPPING;}
    private double relativeGravity(){
        return com.cyberspectraa.spacesoul.space.EntityGravity.factor(level());
    }
    @Override protected float getGravity(){return (float)RockPhysics.gravity(relativeGravity());}
    @Override public void tick(){
        Vec3 start=position(),v=getDeltaMovement();
        if(level() instanceof ServerLevel level&&v.y<0&&skips<kind().skips){
            BlockHitResult hit=level.clip(new ClipContext(start,start.add(v),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,this));
            double h=Math.hypot(v.x,v.z);
            if(hit.getType()==HitResult.Type.BLOCK&&hit.getDirection()==Direction.UP&&level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)
                    &&level.getBlockState(hit.getBlockPos()).getCollisionShape(level,hit.getBlockPos()).isEmpty()
                    &&h>.40&&-v.y/h<.47){
                Vec3 q=hit.getLocation();skips++;
                setPos(q.x,q.y+.06,q.z);
                setDeltaMovement(v.x*.79,RockPhysics.rebound(-v.y,relativeGravity()),v.z*.79);
                hasImpulse=true;hurtMarked=true;
                level.sendParticles(ParticleTypes.SPLASH,q.x,q.y+.04,q.z,8,.16,.035,.16,.08);
                level.playSound(null,q.x,q.y,q.z,SoundEvents.GENERIC_SPLASH,SoundSource.PLAYERS,.4f,1.3f);
                return;
            }
        }
        super.tick();
        if(!level().isClientSide&&(tickCount> (relativeGravity()<.05?600:240)||isInWater()&&getDeltaMovement().lengthSqr()<.02))discard();
    }
    @Override protected void onHitEntity(EntityHitResult hit){
        super.onHitEntity(hit);
        if(!level().isClientSide&&kind().damage>0&&hit.getEntity() instanceof LivingEntity target&&target!=getOwner())
            target.hurt(damageSources().thrown(this,getOwner()),kind().damage);
    }
    @Override protected void onHit(HitResult hit){
        super.onHit(hit);
        if(!level().isClientSide){
            if(hit instanceof BlockHitResult block&&!isInWater()&&level().getFluidState(block.getBlockPos()).isEmpty()){
                ItemStack recovered=getItem().copy();recovered.setCount(1);spawnAtLocation(recovered);
            }
            discard();
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("Skips",skips);}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);skips=tag.getInt("Skips");}
}
