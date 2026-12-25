import com.cyberspectraa.spacesoul.space.BeltLayout;
import com.cyberspectraa.spacesoul.space.RegionAddress;
import com.cyberspectraa.spacesoul.flight.CruiseControl;
import com.cyberspectraa.spacesoul.flight.TravelIntent;
import java.util.HashSet;
public class TravelFoundationTest{
    static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
    static void close(double a,double b,String s){check(Math.abs(a-b)<1e-8,s+": "+a);}
    public static void main(String[] args){
        double inner=21,outer=33,height=1.5;
        close(BeltLayout.entry(0,0,0,60,0,0,inner,outer,height),21.0/60,"outward crossing");
        close(BeltLayout.entry(60,0,0,-120,0,0,inner,outer,height),27.0/120,"fast full crossing");
        close(BeltLayout.entry(-60,0,0,120,0,0,inner,outer,height),27.0/120,"opposite side");
        close(BeltLayout.entry(27,10,0,0,-20,0,inner,outer,height),8.5/20,"vertical crossing");
        close(BeltLayout.entry(0,10,0,60,0,0,inner,outer,height),-1,"above belt");
        close(BeltLayout.entry(27,0,0,0,0,0,inner,outer,height),0,"already inside");
        close(BeltLayout.entry(0,0,0,10,0,0,inner,outer,height),-1,"inner cavity");
        HashSet<String> keys=new HashSet<>();
        for(int i=0;i<BeltLayout.COUNT;i++){
            double a=BeltLayout.angle(i),r=BeltLayout.radius(i,inner,outer);
            check(BeltLayout.cell(r*Math.cos(a),r*Math.sin(a),inner,outer)==i,"cell round trip");
            check(keys.add(RegionAddress.belt(i).key()),"unique region address");
        }
        close(CruiseControl.limit(1e9,100000),125000,"approach brake");
        close(CruiseControl.limit(1000,0),1000,"never speed up");
        close(CruiseControl.limit(1e9,0),10000,"final approach");
        close(CruiseControl.limit(1e9,Double.POSITIVE_INFINITY),1e9,"clear space");
        check(TravelIntent.target(TravelIntent.Kind.GUIDE,"minor_belt").destination().equals("minor_belt"),"stable destination");
        System.out.println("Annular crossings, 72 stable addresses and adaptive cruise checks passed.");
    }
}
