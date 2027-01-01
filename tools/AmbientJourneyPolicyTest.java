import com.cyberspectraa.spacesoul.ship.AmbientJourneyPolicy;
import java.util.*;
public final class AmbientJourneyPolicyTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] args){
        check(AmbientJourneyPolicy.atmosphere(320)==344,"Earth atmosphere");
        var worlds=List.of("earth","moon","mars","europa");
        for(int i=0;i<1000;i++){
            UUID id=new UUID(i,i*7L);
            String destination=AmbientJourneyPolicy.destination(id,i,"earth",worlds);
            check(destination!=null&&!destination.equals("earth")&&worlds.contains(destination),"other planet");
            check(destination.equals(AmbientJourneyPolicy.destination(id,i,"earth",List.of("europa","mars","earth","moon"))),"deterministic route");
            long duration=AmbientJourneyPolicy.travelTicks(id,i);
            check(duration>=1200&&duration<=3600,"bounded trip");
        }
        check(AmbientJourneyPolicy.destination(new UUID(0,0),1,"earth",List.of("earth"))==null,"no destination");
        check(AmbientJourneyPolicy.current("mars",2,"mars",2,false),"current vessel");
        check(!AmbientJourneyPolicy.current("earth",1,"mars",2,false)&&!AmbientJourneyPolicy.current("mars",2,"mars",2,true)&&!AmbientJourneyPolicy.current("mars",1,"mars",2,false),"stale and transit copies rejected");
        for(boolean swift:new boolean[]{false,true}){double left=280;int steps=0;while(left>.045&&steps++<1000){double speed=AmbientJourneyPolicy.descent(swift,left);check(speed>0&&speed<=left,"bounded descent");left-=speed;}check(left<=.045,"descent completed");}
        System.out.println("Ambient route selection, transit identity and descent policy passed.");
    }
}
