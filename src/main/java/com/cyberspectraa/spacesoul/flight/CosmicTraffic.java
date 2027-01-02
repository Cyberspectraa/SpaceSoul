package com.cyberspectraa.spacesoul.flight;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Read-only cross-frame traffic. Physical local ships remain ordinary tracked
 * entities; remote hulls are render-only contacts, never fake collidable entities. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class CosmicTraffic {
    public record Contact(UUID id,boolean swift,String registration,int paint,Vec3 relative,float yaw,float pitch,float bank,float tilt){}
    public record Frame(long tick,List<Contact> contacts){}
    private static TrafficPolicy.Point point(Vec3 v){return new TrafficPolicy.Point(v.x,v.y,v.z);}
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        var server=event.getServer();if(server.getTickCount()%2!=0)return;
        var index=new TrafficPolicy.Index();Map<UUID,AstroFlight.TrafficSample> samples=new HashMap<>();
        for(ServerPlayer p:server.getPlayerList().getPlayers()){
            var s=AstroFlight.trafficSample(p);if(s==null)continue;
            samples.put(s.id(),s);index.add(new TrafficPolicy.Entry(s.id(),point(s.absolute()),point(s.offset())));
        }
        for(ServerPlayer p:server.getPlayerList().getPlayers()){
            if(!p.level().dimension().equals(SpaceTravel.SPACE))continue;
            Vec3 offset=AstroFlight.offset(p),origin=p.position().add(offset);
            if(!point(origin).finite()||!point(offset).finite())continue;
            var self=AstroFlight.trafficSample(p);
            List<Contact> contacts=new ArrayList<>();
            for(var e:index.near(self==null?p.getUUID():self.id(),point(origin),point(offset))){
                var s=samples.get(e.id());contacts.add(new Contact(s.id(),s.swift(),s.registration(),s.paint(),s.absolute().subtract(origin),s.yaw(),s.pitch(),s.bank(),s.tilt()));
            }
            AstroNetwork.traffic(p,new Frame(server.getTickCount(),List.copyOf(contacts)));
        }
    }
    private CosmicTraffic(){}
}
