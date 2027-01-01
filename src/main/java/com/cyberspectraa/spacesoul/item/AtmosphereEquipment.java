package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Direction;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class AtmosphereEquipment {
    public static final Capability<Slot> CAP=CapabilityManager.get(new CapabilityToken<>(){});
    public static final class Slot extends ItemStackHandler {
        private int last=-1,syncDelay;
        public Slot(){super(1);}
        @Override public int getSlotLimit(int slot){return 1;}
        @Override public boolean isItemValid(int slot,ItemStack stack){return stack.is(SoulItems.ATMOSPHERE_DISC.get());}
        @Override protected void onContentsChanged(int slot){}
        @Override public void deserializeNBT(CompoundTag tag){super.deserializeNBT(tag);if(getSlots()!=1)setSize(1);if(!isItemValid(0,getStackInSlot(0)))setStackInSlot(0,ItemStack.EMPTY);else getStackInSlot(0).setCount(1);}
    }
    private static final class Provider implements ICapabilitySerializable<CompoundTag>{
        // The player is reused during Forge dimension transfers. Forge revives
        // the outer capability dispatcher, but an invalidated LazyOptional
        // never becomes valid again. Renew the handle, NOT the stored item.
        final Slot slot=new Slot();
        private LazyOptional<Slot> optional=LazyOptional.of(()->slot);
        void invalidate(){optional.invalidate();}
        @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap,@Nullable Direction side){
            if(cap!=CAP)return LazyOptional.empty();
            if(!optional.isPresent())optional=LazyOptional.of(()->slot);
            return optional.cast();
        }
        @Override public CompoundTag serializeNBT(){return slot.serializeNBT();}
        @Override public void deserializeNBT(CompoundTag tag){slot.deserializeNBT(tag);}
    }
    @Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration{
        @SubscribeEvent public static void register(RegisterCapabilitiesEvent e){e.register(Slot.class);}
    }
    @SubscribeEvent public static void attach(AttachCapabilitiesEvent<Entity> e){
        if(e.getObject() instanceof Player){Provider provider=new Provider();e.addCapability(new ResourceLocation(SpaceSoul.MOD_ID,"atmosphere"),provider);e.addListener(provider::invalidate);}
    }
    public static Slot slot(Player p){return p.getCapability(CAP).orElseThrow(()->new IllegalStateException("Missing atmosphere equipment"));}
    public static ItemStack stack(Player p){return p.getCapability(CAP).map(s->s.getStackInSlot(0)).orElse(ItemStack.EMPTY);}
    public static boolean equipped(Player p){return p.level().isClientSide?AstroNetwork.suit(p.getUUID()).active():stack(p).is(SoulItems.ATMOSPHERE_DISC.get());}
    private static void migrate(ServerPlayer p,Slot s){
        ItemStack old=p.getItemBySlot(EquipmentSlot.CHEST);
        if(old.is(SoulItems.ATMOSPHERE_DISC.get())&&s.getStackInSlot(0).isEmpty()){
            s.setStackInSlot(0,old.copyWithCount(1));p.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);
        }
    }
    public static void sync(ServerPlayer p,boolean animate){
        ItemStack item=stack(p);AstroNetwork.suitSync(p,item.is(SoulItems.ATMOSPHERE_DISC.get()),SuitColours.primary(item),SuitColours.accent(item),animate);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!p.isAlive())return;
        var capability=p.getCapability(CAP).resolve();
        if(capability.isEmpty())return; // player capabilities can be temporarily unavailable during lifecycle changes
        Slot s=capability.get();migrate(p,s);
        if(s.syncDelay>0){s.syncDelay--;return;}
        ItemStack i=s.getStackInSlot(0);
        int value=i.isEmpty()?0:1+SuitColours.primary(i)*16+SuitColours.accent(i);
        if(s.last!=value){boolean activation=s.last==0&&value!=0;s.last=value;sync(p,activation);}
        else if(p.tickCount%100==0)sync(p,false);
    }
    @SubscribeEvent public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent e){
        if(e.getEntity() instanceof ServerPlayer p)p.getCapability(CAP).ifPresent(s->{s.last=-1;s.syncDelay=3;});
    }
    @SubscribeEvent public static void track(PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer observer&&e.getTarget() instanceof ServerPlayer target){
            ItemStack i=stack(target);AstroNetwork.suitTo(observer,target.getUUID(),!i.isEmpty(),SuitColours.primary(i),SuitColours.accent(i));
        }
    }
    @SubscribeEvent public static void clone(PlayerEvent.Clone e){
        Player old=e.getOriginal();old.reviveCaps();
        try{if(!stack(old).isEmpty()){
            // Normal drops already emptied the slot; preserve any remaining item if drops were prevented.
            slot(e.getEntity()).setStackInSlot(0,stack(old).copy());
        }}finally{old.invalidateCaps();}
    }
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)||e.isCanceled())return;
        ItemStack item=p.getCapability(CAP).map(s->s.extractItem(0,1,false)).orElse(ItemStack.EMPTY);
        if(!item.isEmpty())e.getDrops().add(new ItemEntity(p.level(),p.getX(),p.getY()+.5,p.getZ(),item));
    }
    private AtmosphereEquipment(){}
}
