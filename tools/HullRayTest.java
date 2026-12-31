import com.cyberspectraa.spacesoul.ship.HullRay;
public class HullRayTest {
    static HullRay.V p(double x,double y,double z){return new HullRay.V(x,y,z);}
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        var a=p(0,0,0);var b=p(1,0,0);var c=p(0,1,0);
        check(Math.abs(HullRay.triangle(p(.2,.2,-1),p(.2,.2,1),a,b,c)-.5)<1e-9,"front hit");
        check(Math.abs(HullRay.triangle(p(.2,.2,1),p(.2,.2,-1),a,b,c)-.5)<1e-9,"back hit");
        check(Double.isInfinite(HullRay.triangle(p(.9,.9,-1),p(.9,.9,1),a,b,c)),"empty corner");
        check(Double.isInfinite(HullRay.triangle(p(.2,.2,1),p(.2,.2,2),a,b,c)),"behind ray");
        check(Double.isInfinite(HullRay.triangle(p(.2,.2,-2),p(.2,.2,-1),a,b,c)),"out of reach");
        check(Double.isInfinite(HullRay.triangle(p(.2,.2,1),p(1,.2,1),a,b,c)),"parallel");
        System.out.println("Hull picking: front/back, empty corner, range and parallel tests passed.");
    }
}
