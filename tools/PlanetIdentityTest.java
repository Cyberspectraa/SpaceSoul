import com.cyberspectraa.spacesoul.space.PlanetIdentity;
import com.cyberspectraa.spacesoul.space.FieldProtection;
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
        int exposure=0;
        for(int i=0;i<199;i++)exposure=FieldProtection.exposure(exposure,true,false,false);
        check(!FieldProtection.damage(exposure),"grace period");
        exposure=FieldProtection.exposure(exposure,true,false,false);
        check(FieldProtection.damage(exposure),"unprotected damage");
        check(FieldProtection.exposure(exposure,true,true,false)==0,"equipping disc immediately resets exposure");
        for(int i=0;i<50000;i++)exposure=FieldProtection.exposure(exposure,true,true,false);
        check(exposure==0,"field does not consume oxygen");
        check(FieldProtection.exposure(100,true,false,true)==0,"creative bypass");
        check(FieldProtection.exposure(100,false,false,false)==0,"safe environment");
        System.out.println("Planet profiles and wearable field protection passed.");
    }
}
