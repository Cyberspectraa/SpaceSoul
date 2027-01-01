package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.registries.*;
import net.minecraft.world.flag.FeatureFlags;
public final class AtmosphereMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> TYPES=DeferredRegister.create(ForgeRegistries.MENU_TYPES,SpaceSoul.MOD_ID);
    public static final RegistryObject<MenuType<AtmosphereMenu>> TYPE=TYPES.register("atmosphere",()->new MenuType<>(AtmosphereMenu::new,FeatureFlags.DEFAULT_FLAGS));
    public AtmosphereMenu(int id,Inventory inv){
        super(TYPE.get(),id);
        addSlot(new SlotItemHandler(inv.player.level().isClientSide?new AtmosphereEquipment.Slot():AtmosphereEquipment.slot(inv.player),0,80,23));
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,8+col*18,91+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,149));
    }
    @Override public boolean stillValid(Player p){return p.isAlive()&&!p.isSpectator();}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot s=slots.get(index);if(!s.hasItem())return ItemStack.EMPTY;ItemStack item=s.getItem(),copy=item.copy();
        if(index==0){if(!moveItemStackTo(item,1,37,true))return ItemStack.EMPTY;}
        else if(!item.is(SoulItems.ATMOSPHERE_DISC.get())||!moveItemStackTo(item,0,1,false))return ItemStack.EMPTY;
        if(item.isEmpty())s.set(ItemStack.EMPTY);else s.setChanged();s.onTake(p,item);return copy;
    }
    @Override public boolean clickMenuButton(Player p,int id){
        ItemStack i=getSlot(0).getItem();if(!stillValid(p)||!i.is(SoulItems.ATMOSPHERE_DISC.get()))return false;
        if(id<0||id>=16)return false;
        i.getOrCreateTag().putInt(id<8?"SuitPrimary":"SuitAccent",id%8);getSlot(0).setChanged();broadcastChanges();return true;
    }
}
