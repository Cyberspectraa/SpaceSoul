package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.Direction;

public final class KestrelItem extends Item {
    private final boolean wayfarer;
    public KestrelItem(Properties p){this(p,false);}
    public KestrelItem(Properties p,boolean wayfarer){super(p);this.wayfarer=wayfarer;}
    @Override public InteractionResult useOn(UseOnContext ctx){
        var level=ctx.getLevel();var p=ctx.getPlayer();
        if(p==null||!p.isCreative()||ctx.getClickedFace()!=Direction.UP||!KestrelEntity.supported(level)||com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE.equals(level.dimension()))return InteractionResult.FAIL;
        if(!level.isClientSide){
            var ship=(wayfarer?SoulEntities.WAYFARER: SoulEntities.KESTREL).get().create(level);
            if(ship==null)return InteractionResult.FAIL;
            var pos=ctx.getClickedPos();
            ship.moveTo(pos.getX()+.5,pos.getY()+1.01,pos.getZ()+.5,p.getYRot(),0);
            if(!ship.ready()||!level.noCollision(ship)||ship.getBoundingBox().intersects(p.getBoundingBox())){
                p.displayClientMessage(Component.literal("Ship needs a clear 10 x 10 block landing area. Place from above in creative."),true);return InteractionResult.FAIL;
            }
            ship.assignOwner(p);level.addFreshEntity(ship);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
