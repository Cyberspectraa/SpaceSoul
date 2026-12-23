package com.cyberspectraa.spacesoul.client;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Non-diegetic Core ambience, not sound propagating through vacuum. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class SpaceAmbience {
    private static Loop current;
    private static int mode;
    private static int retry;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        int next=0;
        if(mc.level!=null&&mc.player!=null){
            if(SpaceTravel.MOON.equals(mc.level.dimension()))next=2;
            else if(SpaceTravel.SPACE.equals(mc.level.dimension()))next=AstroNetwork.client().enabled()&&AstroNetwork.client().speed()>10000?3:1;
        }
        if(next!=mode){
            if(current!=null)mc.getSoundManager().stop(current);
            current=null;mode=next;retry=0;
        }
        if(retry>0)retry--;
        if(next!=0&&retry==0&&(current==null||!mc.getSoundManager().isActive(current))){
            current=new Loop(next);mc.getSoundManager().play(current);retry=40;
        }
    }
    private static final class Loop extends AbstractTickableSoundInstance {
        Loop(int m){
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(SpaceSoul.MOD_ID,m==1?"space_ambience":m==2?"moon_ambience":"cosmic_ambience")),SoundSource.AMBIENT,RandomSource.create());
            looping=true;delay=0;relative=true;attenuation=Attenuation.NONE;volume=m==3?.22f:.14f;pitch=m==3?.85f:.65f;
        }
        @Override public void tick(){}
    }
}
