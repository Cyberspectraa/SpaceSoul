package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.item.LandingFlare;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import java.util.List;

public final class KestrelItem extends Item {
    private final int variant;
    public KestrelItem(Properties p){this(p,false);}
    public KestrelItem(Properties p,boolean wayfarer){this(p,wayfarer?1:0);}
    public KestrelItem(Properties p,int variant){super(p);this.variant=variant;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        ItemStack stack=p.getItemInHand(hand);
        if(variant!=2&&variant!=3){if(!level.isClientSide)p.displayClientMessage(Component.literal("Retired prototype. Use a Nomad deployment flare."),true);return InteractionResultHolder.fail(stack);}
        if(!p.isCreative()||p.isPassenger()||!KestrelEntity.supported(level)||com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE.equals(level.dimension()))return InteractionResultHolder.fail(stack);
        if(p instanceof ServerPlayer server){
            if(!FlareDeployment.allowed(server))return InteractionResultHolder.fail(stack);
            var area=p.getBoundingBox().inflate(DeploymentPolicy.MAX_RANGE+112);
            if(!level.getEntitiesOfClass(LandingFlare.class,area,f->f.getOwner()==p).isEmpty()||
                !level.getEntitiesOfClass(KestrelEntity.class,area,s->s.deploying()&&s.ownedBy(p)).isEmpty()){
                p.displayClientMessage(Component.literal("A deployment is already in progress nearby."),true);return InteractionResultHolder.fail(stack);
            }
            var flare=new LandingFlare(level,p,variant==3);
            flare.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.05f,0);
            if(!level.addFreshEntity(flare))return InteractionResultHolder.fail(stack);
            level.playSound(null,p.getX(),p.getY(),p.getZ(),SoundEvents.SNOWBALL_THROW,SoundSource.PLAYERS,.5f,.9f);
        }
        p.getCooldowns().addCooldown(this,30);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        if(variant==2||variant==3){tooltip.add(Component.literal("Right-click to throw a landing flare."));tooltip.add(Component.literal("Creative test deployment: new empty ship, not recall."));}
    }
}
