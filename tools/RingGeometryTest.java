import com.cyberspectraa.spacesoul.space.RingGeometry;
public class RingGeometryTest {
    static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    static void test(double half,double inner,double outer,double orbit,double eccentricity,double moonHalf){
        double a=RingGeometry.squareEdge(inner,inner,outer,half);
        double b=RingGeometry.squareEdge(outer,inner,outer,half);
        check(a>half && b>a,"ring clears planet");
        check(Math.abs(RingGeometry.cornerRadius(b)-outer)<.001,"outer radial extent");
        if(orbit>0)check(RingGeometry.moonClearance(b,orbit,eccentricity,moonHalf)>0,"ring clears nearest moon");
        double old=a;
        for(int i=1;i<=100;i++){
            double next=RingGeometry.squareEdge(inner+(outer-inner)*i/100,inner,outer,half);
            check(next>old,"monotonic ring bands");old=next;
        }
    }
    public static void main(String[] args){
        test(69911000,92000000,226000000,421800000*.75,.004,1821490);
        test(58232000,74500000,140220000,238400000*.75,.005,252100);
        test(25362000,38000000,98000000,0,0,0); // no Uranian moons implemented
        test(24622000,41900000,63200000,354800000*.75,0,1352600);
        check(RingGeometry.opacity(0)<RingGeometry.opacity(.3),"edge-on dimming");
        check(RingGeometry.opacity(1)==1 && RingGeometry.opacity(-1)==1,"two-sided ring");
        System.out.println("Ring corner bounds, moon clearance and opacity passed.");
    }
}
