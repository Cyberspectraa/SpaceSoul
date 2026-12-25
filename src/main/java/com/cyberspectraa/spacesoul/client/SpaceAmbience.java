package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Recorded audio, not literal sound travelling through vacuum. Crossfade on environment changes. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class SpaceAmbience {
    private static Loop current;
    private static int mode,retry;
    private static boolean guided;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        int next=0;boolean nowGuided=false;
        if(mc.level!=null&&mc.player!=null){
            var surface=PlanetSurfaces.of(mc.level.dimension());
            if(surface!=null)next=switch(surface){case MOON->2;case MERCURY->4;case VENUS->5;case MARS->6;case TITAN,JUPITER,SATURN,URANUS,NEPTUNE->5;case SUN->3;default->2;};
            else if(SpaceTravel.SPACE.equals(mc.level.dimension())){
                var state=AstroNetwork.client();nowGuided=state.automatic();
                next=state.enabled()&&state.speed()>10000?3:1;
            }
            if(nowGuided&&!guided)mc.player.playSound(SoundEvents.BEACON_ACTIVATE,.20f,1.15f);
            if(!nowGuided&&guided&&next==1)mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP,.20f,.85f);
        }
        guided=nowGuided;
        if(next!=mode){
            if(current!=null)current.fading=true;
            current=null;mode=next;retry=0;
        }
        if(retry>0)retry--;
        if(next!=0&&retry==0&&(current==null||!mc.getSoundManager().isActive(current))){
            current=new Loop(next);mc.getSoundManager().play(current);retry=40;
        }
    }
    private static final class Loop extends AbstractTickableSoundInstance {
        private final float target;
        boolean fading;
        Loop(int m){
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(SpaceSoul.MOD_ID,switch(m){
                case 2->"moon_ambience";case 3->"cosmic_ambience";case 4->"mercury_ambience";case 5->"venus_ambience";case 6->"mars_ambience";default->"space_ambience";
            })),SoundSource.AMBIENT,RandomSource.create());
            looping=true;delay=0;relative=true;attenuation=Attenuation.NONE;
            target=m==3?.18f:m==6?.23f:.12f;volume=.01f;pitch=1;
        }
        @Override public void tick(){
            if(fading){volume=Math.max(0,volume-.01f);if(volume<=.001f)stop();}
            else volume=Math.min(target,volume+.006f);
        }
    }
}
