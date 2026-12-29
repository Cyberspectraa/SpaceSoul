package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.item.SoulEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.Direction;

public final class KestrelItem extends Item {
    private final int variant;
    public KestrelItem(Properties p){this(p,false);}
    public KestrelItem(Properties p,boolean wayfarer){this(p,wayfarer?1:0);}
    public KestrelItem(Properties p,int variant){super(p);this.variant=variant;}
    @Override public InteractionResult useOn(UseOnContext ctx){
        var level=ctx.getLevel();var p=ctx.getPlayer();
        if(variant!=2&&variant!=3){if(p!=null&&!level.isClientSide)p.displayClientMessage(Component.literal("Retired prototype. Use the Nomad N-01."),true);return InteractionResult.FAIL;}
        if(p==null||!p.isCreative()||ctx.getClickedFace()!=Direction.UP||!KestrelEntity.supported(level)||com.cyberspectraa.spacesoul.space.SpaceTravel.SPACE.equals(level.dimension()))return InteractionResult.FAIL;
        if(!level.isClientSide){
            var ship=(variant==3?SoulEntities.SWIFT:variant==2?SoulEntities.NOMAD:variant==1?SoulEntities.WAYFARER: SoulEntities.KESTREL).get().create(level);
            if(ship==null)return InteractionResult.FAIL;
            var pos=ctx.getClickedPos();
            ship.moveTo(pos.getX()+.5,pos.getY()+1.01,pos.getZ()+.5,Math.round(p.getYRot()/90f)*90f,0);
            ship.setBoundingBox(ship.swift()?SwiftInterior.envelope(ship):NomadInterior.envelope(ship));
            if(!ship.ready()||!level.noCollision(ship)||ship.getBoundingBox().intersects(p.getBoundingBox())||!level.getEntitiesOfClass(KestrelEntity.class,ship.getBoundingBox()).isEmpty()){
                p.displayClientMessage(Component.literal("Ship needs a clear "+(variant==2?"7 x 15 (plus clearance)":"7 x 10 (plus clearance)")+" block landing area. Place from above in creative."),true);return InteractionResult.FAIL;
            }
            ship.assignOwner(p);if(!level.addFreshEntity(ship))return InteractionResult.FAIL;
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
