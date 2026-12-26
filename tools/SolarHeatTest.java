import com.cyberspectraa.spacesoul.space.SolarHeat;
public class SolarHeatTest{
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    public static void main(String[] args){
        check(SolarHeat.intensity(SolarHeat.GUIDED_GAP)==0,"guided arrival safe");
        check(SolarHeat.intensity(6000000000.0)==0,"outer boundary safe");
        check(SolarHeat.intensity(5000000000.0)>0,"distant warning");
        check(SolarHeat.intensity(1000000000)>SolarHeat.intensity(4000000000.0),"inverse square rise");
        check(SolarHeat.intensity(-10)==1,"inside");
        check(SolarHeat.damage(-10,true)>0,"disc not absolute immunity");
        check(SolarHeat.damage(-10,true)<SolarHeat.damage(-10,false),"disc mitigates");
        check(SolarHeat.damage(2000000000.0,true)==0,"ordinary shield protection");
        check(SolarHeat.cruiseLimit(0)==20000000,"allow escape/traversal without extreme cruise");
        System.out.println("Long-range solar heat and shield safety tests passed.");
    }
}
