package com.cyberspectraa.spacesoul.flight;
import com.cyberspectraa.spacesoul.item.SoulItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SoulCoreFlight {
    private static final String DATA="spacesoul_core_native";
    public static boolean hasCore(Player p){
        for(ItemStack s:p.getInventory().items)if(s.is(SoulItems.SOUL_CORE.get()))return true;
        for(ItemStack s:p.getInventory().offhand)if(s.is(SoulItems.SOUL_CORE.get()))return true;
        return false;
    }
    /** A ship has its own propulsion; a Soul Core is for personal flight only. */
    public static boolean canEnter(ServerPlayer p){
        boolean pilot=p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity k&&k.modern()&&k.getFirstPassenger()==p&&k.ownedBy(p);
        return TravelAccess.permitted(hasCore(p),p.isCreative(),p.isSpectator(),pilot);
    }
    public static void update(ServerPlayer p){
        var a=p.getAbilities(); var root=p.getPersistentData();
        if(com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p))return;
        String mode=p.gameMode.getGameModeForPlayer().getName();
        if(root.contains("spacesoul_core_flight")){
            var legacy=root.getCompound("spacesoul_core_flight");
            if(mode.equals(legacy.getString("mode"))&&!p.isCreative()&&!p.isSpectator()){a.mayfly=legacy.getBoolean("mayfly");a.flying=false;p.onUpdateAbilities();}
            root.remove("spacesoul_core_flight");
        }
        CompoundTag d=root.getCompound(DATA);
        if(d.contains("mode")&&!mode.equals(d.getString("mode"))){a.setFlyingSpeed(.05f);root.remove(DATA);d=new CompoundTag();p.onUpdateAbilities();}
        if(hasCore(p)&&!p.isSpectator()){
            if(!d.contains("mode")){d.putString("mode",mode);d.putBoolean("mayfly",a.mayfly);d.putFloat("flySpeed",a.getFlyingSpeed());root.put(DATA,d);}
            boolean dirty=!a.mayfly||a.getFlyingSpeed()!=.085f;
            a.mayfly=true;a.setFlyingSpeed(.085f);if(dirty)p.onUpdateAbilities();
        }else if(d.contains("mode")){
            a.mayfly=p.isCreative()||p.isSpectator()||d.getBoolean("mayfly");
            if(!a.mayfly)a.flying=false;
            a.setFlyingSpeed(d.getFloat("flySpeed"));root.remove(DATA);p.onUpdateAbilities();
        }
    }
    public static void arriveInSpace(ServerPlayer p){
        update(p);if(com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p))return;
        if(p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity){p.getAbilities().flying=false;p.onUpdateAbilities();p.setDeltaMovement(Vec3.ZERO);return;}
        if(!p.isSpectator()&&canEnter(p)){p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();}
        p.setDeltaMovement(Vec3.ZERO);
    }
    public static void stopForTravel(ServerPlayer p){if(!p.isSpectator()){p.getAbilities().flying=false;p.onUpdateAbilities();}p.setDeltaMovement(Vec3.ZERO);}
}
