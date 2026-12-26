import com.cyberspectraa.spacesoul.space.PlanetIdentity;
import com.cyberspectraa.spacesoul.space.OxygenReserve;
public class PlanetIdentityTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        String[] bodies={"earth","moon","sun","mercury","venus","mars","jupiter","saturn","uranus","neptune","phobos","deimos","io","europa","ganymede","callisto","titan","enceladus","triton","pluto"};
        for(String id:bodies){
            var p=PlanetIdentity.of(id);
            check(!p.type().equals("Deep space"),"known identity "+id);
            check(p.breathable()==id.equals("earth"),"breathability "+id);
            check(p.temperature(0)<=p.temperature(1),"thermal range "+id);
        }
        check(PlanetIdentity.of("venus").pressure()>PlanetIdentity.of("earth").pressure()*80,"Venus pressure");
        check(PlanetIdentity.of("mars").pressure()<.01,"Mars thin atmosphere");
        check(PlanetIdentity.of("titan").pressure()>1,"Titan dense atmosphere");
        int core=OxygenReserve.MAX,unprotected=core;
        for(int i=0;i<1200;i++){core=OxygenReserve.tick(core,false,true);unprotected=OxygenReserve.tick(unprotected,false,false);}
        check(core==22800&&unprotected==0,"one minute endurance");
        for(int i=0;i<22800;i++)core=OxygenReserve.tick(core,false,true);
        check(core==0&&OxygenReserve.tick(0,false,true)==0,"twenty minute endurance");
        check(OxygenReserve.refill(0)==6000&&OxygenReserve.refill(22000)==24000,"canister");
        for(int i=0;i<200;i++)core=OxygenReserve.tick(core,true,true);
        check(core==OxygenReserve.MAX,"ten second recharge");
        System.out.println("Planet profiles and life support balance passed.");
    }
}
