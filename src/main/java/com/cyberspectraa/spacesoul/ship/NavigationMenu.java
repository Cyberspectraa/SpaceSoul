package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.*;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraftforge.registries.*;
/** Server-issued, seat-bound NAV console. No inventory slots or persistent session. */
public final class NavigationMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> TYPES=DeferredRegister.create(ForgeRegistries.MENU_TYPES,SpaceSoul.MOD_ID);
    public static final RegistryObject<MenuType<NavigationMenu>> TYPE=TYPES.register("navigation",()->new MenuType<>(NavigationMenu::new,FeatureFlags.DEFAULT_FLAGS));
    private final KestrelEntity vessel;
    private int last=-100;
    public NavigationMenu(int id,Inventory inv){super(TYPE.get(),id);vessel=inv.player.getVehicle() instanceof KestrelEntity k?k:null;}
    private static boolean eligible(Player p,KestrelEntity k){
        return k!=null&&k.modern()&&!k.isRemoved()&&!k.deploying()&&k.space()&&p.isAlive()&&!p.isSpectator()&&p.level()==k.level()&&p.getVehicle()==k&&k.getFirstPassenger()==p&&
            !DeepSpace.is(p.level())&&(p.level().isClientSide||k.ownedBy(p));
    }
    public static void open(ServerPlayer p){
        if(p.containerMenu!=p.inventoryMenu||!(p.getVehicle() instanceof KestrelEntity k)||!eligible(p,k)||ShipArrival.active(p)||NaturalTravel.busy(p))return;
        var eye=p.getEyePosition().subtract(k.position());var look=p.getLookAngle();
        if(RebuildPanels.hit(k.swift(),eye.x,eye.y,eye.z,look.x,look.y,look.z,k.getYRot(),k.hullPitch())!=NomadPanel.Panel.NAVIGATION){
            p.displayClientMessage(Component.literal("Look directly at the NAV screen and retry."),true);return;
        }
        p.openMenu(new SimpleMenuProvider((id,inv,player)->new NavigationMenu(id,inv),Component.literal("NAV / SOL")));
    }
    @Override public boolean stillValid(Player p){return eligible(p,vessel);}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player player,int button){
        if(!(player instanceof ServerPlayer p)||p.containerMenu!=this||!stillValid(p)||ShipArrival.active(p)||NaturalTravel.busy(p))return false;
        if(button==NavPolicy.CANCEL){AstroFlight.stopCabinRoute(p);return true;}
        if(p.tickCount-last<4)return false;
        int i=NavPolicy.index(button);if(i<0||i>=AstroFlight.BODIES.size())return false;
        String id=AstroFlight.BODIES.get(i);
        boolean solid=NaturalTravel.landable(id)&&!PlanetSurfaces.atmosphereOnly(id);
        double gap=CompressedSol.is(p.level())?CompressedSol.gap(id,p.position()):AstroFlight.surfaceDistance(id,AstroFlight.position(p),p.level().getDayTime(),0);
        boolean settled=Math.abs(vessel.actualSpeed())<.5&&vessel.getDeltaMovement().length()<.025&&vessel.localSpaceInput(p)==0;
        if(!NavPolicy.allowed(button,AstroFlight.navigationBusy(p),settled,solid,gap<=(CompressedSol.is(p.level())?CompressedSolLayout.ENTRY:NaturalTravel.entryRange(id)))){
            p.displayClientMessage(Component.literal("Navigation command unavailable. Hold position and check destination range."),true);return false;
        }
        last=p.tickCount;
        var kind=switch(NavPolicy.action(button)){case NavPolicy.TARGET->TravelIntent.Kind.TARGET;case NavPolicy.GUIDE->TravelIntent.Kind.GUIDE;case NavPolicy.LAND->TravelIntent.Kind.ENTER;default->throw new IllegalStateException();};
        // Close only before actual landing, which can replace the vessel and world.
        if(kind==TravelIntent.Kind.ENTER)p.closeContainer();
        AstroFlight.input(p,TravelIntent.target(kind,id));return true;
    }
}
