import com.cyberspectraa.spacesoul.space.SolarHeat;
public class SolarHeatTest{
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    public static void main(String[] args){
        check(SolarHeat.intensity(3000000)==0,"guided arrival safe");
        check(SolarHeat.intensity(2000000)==0,"outer boundary safe");
        check(SolarHeat.intensity(1000000)==.5,"mid zone");
        check(SolarHeat.intensity(-10)==1,"inside");
        check(SolarHeat.damage(-10,true)>0,"Core not absolute immunity");
        check(SolarHeat.damage(-10,true)<SolarHeat.damage(-10,false),"Core mitigates");
        System.out.println("Solar heat safety and shield tests passed.");
    }
}
