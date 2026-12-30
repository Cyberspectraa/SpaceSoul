package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.ship.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Local imported engine recordings with vanilla fallbacks. Bounded positional audio and dust work. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class NomadAudio {
    private static final Map<KestrelEntity,Loop> loops=new HashMap<>();
    private static final Map<KestrelEntity,Startup> startups=new HashMap<>();
    private static final Map<KestrelEntity,Sample> previous=new HashMap<>();
    private record Sample(float exhaust,float gear,float ramp,boolean parked,LaunchDynamics.Phase phase){}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null){loops.values().forEach(l->l.fading=true);loops.clear();startups.values().forEach(a->a.fading=true);startups.clear();previous.clear();return;}
        if(mc.isPaused())return;
        var ships=mc.level.getEntitiesOfClass(KestrelEntity.class,mc.player.getBoundingBox().inflate(144),s->s.modern()&&(!s.space()||mc.player.getVehicle()==s||s.cabinMember(mc.player)));
        ships.sort(Comparator.comparingDouble(s->s.distanceToSqr(mc.player)));
        if(ships.size()>6)ships=ships.subList(0,6);
        Set<KestrelEntity> keep=new HashSet<>(ships);int budget=24;
        int quality=mc.options.particles().get().ordinal();
        for(var ship:ships){
            float power=ship.exhaust(1),gear=ship.gear(1),ramp=ship.ramp(1);
            Sample prior=previous.put(ship,new Sample(power,gear,ramp,ship.parked(),ship.propulsionPhase()));
            if(ship.propulsionPhase()==LaunchDynamics.Phase.SPOOL&&(prior==null||prior.phase()!=LaunchDynamics.Phase.SPOOL)){
                if(mc.getResourceManager().getResource(new ResourceLocation(SpaceSoul.MOD_ID,"sounds/engine_startup.ogg")).isPresent()){
                    Startup old=startups.get(ship);if(old!=null)old.fading=true;
                    Startup start=new Startup(ship);startups.put(ship,start);mc.getSoundManager().play(start);
                }
            }
            if(prior!=null){
                if(prior.ramp()<.06f&&ramp>=.06f||prior.ramp()>.94f&&ramp<=.94f)one(ship,SoundEvents.PISTON_EXTEND,.45f,.65f);
                if(prior.ramp()>.06f&&ramp<=.06f||prior.gear()<.94f&&gear>=.94f)one(ship,SoundEvents.IRON_DOOR_CLOSE,.45f,.65f);
                if(!prior.parked()&&ship.parked())one(ship,SoundEvents.ANVIL_LAND,.23f,.8f);
            }
            if(power>.035f){Loop loop=loops.get(ship);if(loop==null||loop.isStopped()){loop=new Loop(ship);loops.put(ship,loop);mc.getSoundManager().play(loop);}else loop.fading=false;}
            if(budget>0&&ship.distanceToSqr(mc.player)<=48*48)budget-=NomadEffects.tick(ship,quality,budget);
        }
        for(var it=loops.entrySet().iterator();it.hasNext();){var entry=it.next();if(entry.getValue().isStopped()){it.remove();continue;}if(!keep.contains(entry.getKey())||entry.getKey().exhaust(1)<.02f)entry.getValue().fading=true;}
        startups.entrySet().removeIf(entry->{var sound=entry.getValue();if(!keep.contains(entry.getKey())||entry.getKey().propulsionPhase()!=LaunchDynamics.Phase.SPOOL)sound.fading=true;return sound.isStopped();});
        previous.keySet().retainAll(keep);
    }
    private static void one(KestrelEntity ship,net.minecraft.sounds.SoundEvent sound,float volume,float pitch){
        ship.level().playLocalSound(ship.getX(),ship.getY()+1,ship.getZ(),sound,SoundSource.NEUTRAL,volume,pitch,false);
    }
    private static final class Startup extends AbstractTickableSoundInstance {
        private final KestrelEntity ship;boolean fading;
        Startup(KestrelEntity ship){
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(SpaceSoul.MOD_ID,"engine_startup")),SoundSource.NEUTRAL,RandomSource.create());
            this.ship=ship;looping=false;relative=false;attenuation=Attenuation.LINEAR;pitch=ship.swift()?2f:1f;volume=.02f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
        }
        @Override public void tick(){
            if(ship.isRemoved()||Minecraft.getInstance().level!=ship.level()||ship.propulsionPhase()!=LaunchDynamics.Phase.SPOOL)fading=true;
            volume+=((fading?0:1.35f)-volume)*.22f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
            if(fading&&volume<.012f)stop();
        }
    }
    private static final class Loop extends AbstractTickableSoundInstance {
        private final KestrelEntity ship;boolean fading;
        Loop(KestrelEntity ship){
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(SpaceSoul.MOD_ID,ship.swift()?"swift_engine":"nomad_engine")),SoundSource.NEUTRAL,RandomSource.create());this.ship=ship;
            looping=true;delay=0;relative=false;attenuation=Attenuation.LINEAR;volume=.02f;pitch=.7f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
        }
        @Override public void tick(){
            if(ship.isRemoved()||Minecraft.getInstance().level!=ship.level())fading=true;
            boolean cabin=Minecraft.getInstance().player!=null&&(Minecraft.getInstance().player.getVehicle()==ship||ship.cabinMember(Minecraft.getInstance().player));
            if(ship.space()&&!cabin)fading=true;
            float power=ship.exhaust(1),target=fading?0:(cabin?1.05f:2.20f)*power*(ship.propulsionPhase()==LaunchDynamics.Phase.SPOOL?.45f:1f);
            volume+=(target-volume)*.12f;pitch+=((ship.swift()?.83f:.70f)+.30f*power-pitch)*.10f;
            x=ship.getX();y=ship.getY()+1;z=ship.getZ();
            if(fading&&volume<.012f)stop();
        }
    }
}
