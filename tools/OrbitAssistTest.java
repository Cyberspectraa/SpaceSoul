import com.cyberspectraa.spacesoul.flight.OrbitAssist;
public class OrbitAssistTest{
    private static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    public static void main(String[] args){
        for(double half:new double[]{6200,1737400,6371000,69911000}){
            double capture=OrbitAssist.captureRange(half),release=OrbitAssist.releaseRange(half);
            check(capture>=600000&&capture<=20000000,"bounded capture");
            check(OrbitAssist.canCapture(165000,half),"guided parking remains within capture");
            check(OrbitAssist.canCapture(capture,half),"capture boundary");
            check(!OrbitAssist.canCapture(capture+1,half),"no distant capture");
            check(!OrbitAssist.shouldRelease(capture+1,half),"hysteresis");
            check(OrbitAssist.shouldRelease(release+1,half),"outward escape");
        }
        check(!OrbitAssist.canCapture(Double.NaN,1),"invalid input");
        check(OrbitAssist.shouldRelease(Double.NaN,1),"invalid release");
        System.out.println("Orbit assist capture and release checks passed.");
    }
}
