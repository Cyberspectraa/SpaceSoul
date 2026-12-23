package com.cyberspectraa.spacesoul.flight;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.SoulItems;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Inventory entitlement and speed tuning. The bundled library owns movement and animation. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class SoulCoreFlight {
    private static final String DATA="spacesoul_core_flight";
    private static final float ATMOSPHERE_SPEED=9f;
    private static final float SPACE_SPEED=18f;
    private static boolean previousTakeoffDamage;
    private static boolean configured;
    private SoulCoreFlight(){}

    @SubscribeEvent public static void starting(ServerStartingEvent event){
        previousTakeoffDamage=ViltrumiteBridge.takeoffDamage(false);
        configured=true;
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){
        if(configured)ViltrumiteBridge.takeoffDamage(previousTakeoffDamage);
        configured=false;
    }
    public static boolean hasCore(ServerPlayer player){
        for(ItemStack stack:player.getInventory().items)if(stack.is(SoulItems.SOUL_CORE.get()))return true;
        for(ItemStack stack:player.getInventory().offhand)if(stack.is(SoulItems.SOUL_CORE.get()))return true;
        return false;
    }
    public static boolean canEnter(ServerPlayer player){
        return hasCore(player)||player.isCreative()||player.isSpectator();
    }
    public static void update(ServerPlayer player){
        Abilities abilities=player.getAbilities();
        CompoundTag persistent=player.getPersistentData();
        CompoundTag data=persistent.getCompound(DATA);
        boolean core=hasCore(player);
        boolean creative=player.isCreative()||player.isSpectator();
        String mode=player.gameMode.getGameModeForPlayer().getName();
        if(data.contains("mode")&&!mode.equals(data.getString("mode"))){
            // Game mode itself owns its new ability state.
            ViltrumiteBridge.speed(player,data.getFloat("speed"));
            persistent.remove(DATA);
            data=new CompoundTag();
        }
        if(core&&!player.isSpectator()){
            if(!data.contains("mode")){
                data.putString("mode",mode);
                data.putBoolean("mayfly",abilities.mayfly);
                data.putFloat("speed",ViltrumiteBridge.speed(player));
                persistent.put(DATA,data);
            }
            if(!abilities.mayfly){abilities.mayfly=true;player.onUpdateAbilities();}
            ViltrumiteBridge.speed(player,player.level().dimension().equals(SpaceTravel.SPACE)?SPACE_SPEED:ATMOSPHERE_SPEED);
            return;
        }
        if(data.contains("mode")){
            ViltrumiteBridge.stop(player);
            abilities.mayfly=creative||data.getBoolean("mayfly");
            abilities.flying=false;
            ViltrumiteBridge.speed(player,data.getFloat("speed"));
            persistent.remove(DATA);
            player.setDeltaMovement(Vec3.ZERO);
            player.onUpdateAbilities();
        }
        // Survival flight in this project is earned by holding the Core. Creative and
        // spectator keep their normal privileges. Don't revoke another mod's mayfly.
        if(!creative&&!core&&ViltrumiteBridge.active(player)){
            ViltrumiteBridge.stop(player);
            player.setDeltaMovement(Vec3.ZERO);
        }
    }
    public static void arriveInSpace(ServerPlayer player){
        update(player);
        if(!player.isSpectator()&&canEnter(player))ViltrumiteBridge.hover(player);
    }
    public static void stopForTravel(ServerPlayer player){
        if(!player.isSpectator())ViltrumiteBridge.stop(player);
        player.setDeltaMovement(Vec3.ZERO);
    }
}
