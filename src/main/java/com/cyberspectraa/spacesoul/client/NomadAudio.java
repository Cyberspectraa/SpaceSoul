package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Reuse vanilla recorded samples, no external/generated assets. Bounded audio and dust work. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class NomadAudio {
    private static final Map<KestrelEntity,Loop> loops=new HashMap<>();
    private static final Map<KestrelEntity,Sample> previous=new HashMap<>();
    private record Sample(float exhaust,float gear,float ramp,boolean parked){}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null){loops.values().forEach(l->l.fading=true);loops.clear();previous.clear();return;}
        if(mc.isPaused())return;
        var ships=mc.level.getEntitiesOfClass(KestrelEntity.class,mc.player.getBoundingBox().inflate(48),s->s.modern()&&(!s.space()||mc.player.getVehicle()==s||s.cabinMember(mc.player)));
        ships.sort(Comparator.comparingDouble(s->s.distanceToSqr(mc.player)));
        if(ships.size()>6)ships=ships.subList(0,6);
        Set<KestrelEntity> keep=new HashSet<>(ships);int budget=24;
        int quality=mc.options.particles().get().ordinal();
        for(var ship:ships){
            float power=ship.exhaust(1),gear=ship.gear(1),ramp=ship.ramp(1);
            Sample prior=previous.put(ship,new Sample(power,gear,ramp,ship.parked()));
            if(prior!=null){
                if(prior.exhaust()<.07f&&power>=.07f)one(ship,SoundEvents.FIREWORK_ROCKET_LAUNCH,.60f,.55f);
                if(prior.exhaust()>.07f&&power<=.07f)one(ship,SoundEvents.FIRE_EXTINGUISH,.30f,.65f);
                if(prior.ramp()<.06f&&ramp>=.06f||prior.ramp()>.94f&&ramp<=.94f)one(ship,SoundEvents.PISTON_EXTEND,.45f,.65f);
                if(prior.ramp()>.06f&&ramp<=.06f||prior.gear()<.94f&&gear>=.94f)one(ship,SoundEvents.IRON_DOOR_CLOSE,.45f,.65f);
                if(!prior.parked()&&ship.parked())one(ship,SoundEvents.ANVIL_LAND,.23f,.8f);
            }
            if(power>.035f&&!loops.containsKey(ship)){Loop loop=new Loop(ship);loops.put(ship,loop);mc.getSoundManager().play(loop);}
            if(budget>0)budget-=NomadEffects.tick(ship,quality,budget);
        }
        for(var it=loops.entrySet().iterator();it.hasNext();){var entry=it.next();if(!keep.contains(entry.getKey())||entry.getKey().exhaust(1)<.02f){entry.getValue().fading=true;it.remove();}}
        previous.keySet().retainAll(keep);
    }
    private static void one(KestrelEntity ship,net.minecraft.sounds.SoundEvent sound,float volume,float pitch){
        ship.level().playLocalSound(ship.getX(),ship.getY()+1,ship.getZ(),sound,SoundSource.NEUTRAL,volume,pitch,false);
    }
    private static final class Loop extends AbstractTickableSoundInstance {
        private final KestrelEntity ship;boolean fading;
        Loop(KestrelEntity ship){
            super(SoundEvents.ELYTRA_FLYING,SoundSource.NEUTRAL,RandomSource.create());this.ship=ship;
            looping=true;delay=0;relative=false;attenuation=Attenuation.LINEAR;volume=.02f;pitch=.7f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
        }
        @Override public void tick(){
            if(ship.isRemoved()||Minecraft.getInstance().level!=ship.level())fading=true;
            float power=ship.exhaust(1),target=fading?0:.08f+.50f*power;
            volume+=(target-volume)*.15f;pitch+=((ship.swift()?.72f:.50f)+.50f*power-pitch)*.14f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
            if(fading&&volume<.012f)stop();
        }
    }
}
