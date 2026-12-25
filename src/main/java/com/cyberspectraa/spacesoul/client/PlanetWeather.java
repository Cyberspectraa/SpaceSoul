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
        if(level==null||p==null||mc.isPaused()||p.tickCount%2!=0)return;
        var surface=PlanetSurfaces.of(level.dimension());
        boolean space=SpaceTravel.SPACE.equals(level.dimension());
        if(surface==null&&!space)return;
        var event=WorldHazards.active(space?"space":surface.id,level.getGameTime());
        if(event==WorldHazards.Event.NONE)return;
        if(!space&&!level.canSeeSky(p.blockPosition()))return;
        if(space&&com.cyberspectraa.spacesoul.flight.AstroNetwork.client().speed()>20000000)return;
        var random=p.getRandom();
        boolean storm=event==WorldHazards.Event.DUST||event==WorldHazards.Event.GIANT_STORM;
        int count=storm?18:6;
        if(mc.options.particles().get()==net.minecraft.client.ParticleStatus.MINIMAL)count=Math.min(count,3);
        double wind=(level.getGameTime()/1800.0)%6.28;
        int color=event==WorldHazards.Event.GIANT_STORM&&surface!=null?surface.skyColor:event.color;
        for(int i=0;i<count;i++){
            double x=p.getX()+(random.nextDouble()-.5)*24,z=p.getZ()+(random.nextDouble()-.5)*24;
            double y=p.getY()+random.nextDouble()*9;
            if(!space&&!level.canSeeSky(BlockPos.containing(x,y,z)))continue;
            ParticleOptions particle=switch(event){
                case DUST,HAZE,FROST,GIANT_STORM -> new DustParticleOptions(new Vector3f(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f),1.3f);
                case VOLCANIC -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
                case ICE,NITROGEN -> ParticleTypes.SNOWFLAKE;
                case METHANE -> ParticleTypes.FALLING_DRIPSTONE_WATER;
                case SOLAR -> ParticleTypes.ELECTRIC_SPARK;
                case IMPACTS -> ParticleTypes.SMOKE;
                default -> ParticleTypes.ASH;
            };
            double vx=storm?Math.cos(wind)*.48:(random.nextDouble()-.5)*.04;
            double vy=event==WorldHazards.Event.METHANE?-.25:event==WorldHazards.Event.VOLCANIC||event==WorldHazards.Event.ICE||event==WorldHazards.Event.NITROGEN?.14:-.015;
            level.addParticle(particle,x,y,z,vx,vy,storm?Math.sin(wind)*.48:.015);
            if(storm&&i%4==0)level.addParticle(ParticleTypes.ASH,x,y,z,vx*.5,.01,Math.sin(wind)*.2);
        }
    }
}
