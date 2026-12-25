package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
/** Local weather visuals, bounded particle count, no permanent changes to builds. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,value=Dist.CLIENT)
public final class PlanetWeather {
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();var level=mc.level;var p=mc.player;
        if(level==null||p==null||mc.isPaused()||p.tickCount%3!=0)return;
        var surface=PlanetSurfaces.of(level.dimension());
        boolean space=SpaceTravel.SPACE.equals(level.dimension());
        if(surface==null&&!space)return;
        var event=WorldHazards.active(space?"space":surface.id,level.getGameTime());
        if(event==WorldHazards.Event.NONE)return;
        if(!space&&!level.canSeeSky(p.blockPosition()))return;
        if(space&&com.cyberspectraa.spacesoul.flight.AstroNetwork.client().speed()>20000000)return;
        var random=p.getRandom();
        for(int i=0;i<(event==WorldHazards.Event.DUST?10:4);i++){
            double x=p.getX()+(random.nextDouble()-.5)*24,z=p.getZ()+(random.nextDouble()-.5)*24;
            double y=p.getY()+random.nextDouble()*9;
            if(!space&&!level.canSeeSky(BlockPos.containing(x,y,z)))continue;
            ParticleOptions particle=switch(event){
                case DUST,HAZE,FROST -> new DustParticleOptions(new Vector3f(((event.color>>16)&255)/255f,((event.color>>8)&255)/255f,(event.color&255)/255f),1.3f);
                case VOLCANIC -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
                case ICE,NITROGEN -> ParticleTypes.SNOWFLAKE;
                case METHANE -> ParticleTypes.FALLING_DRIPSTONE_WATER;
                case SOLAR -> ParticleTypes.ELECTRIC_SPARK;
                case IMPACTS -> ParticleTypes.SMOKE;
                default -> ParticleTypes.ASH;
            };
            double vx=event==WorldHazards.Event.DUST?.20:(random.nextDouble()-.5)*.04;
            double vy=event==WorldHazards.Event.METHANE?-.25:event==WorldHazards.Event.VOLCANIC||event==WorldHazards.Event.ICE||event==WorldHazards.Event.NITROGEN?.14:-.015;
            level.addParticle(particle,x,y,z,vx,vy,.015);
        }
    }
}
