import com.cyberspectraa.spacesoul.space.AltitudeLaunchPolicy;
public final class AltitudeLaunchTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(int height:new int[]{256,320,384}){
            int launch=height+24;
            check(AltitudeLaunchPolicy.altitude(height)==launch,"height offset");
            check(!AltitudeLaunchPolicy.reached(launch-.001,height),"below launch");
            check(AltitudeLaunchPolicy.reached(launch,height)&&AltitudeLaunchPolicy.reached(launch+10,height),"exact and above");
            check(AltitudeLaunchPolicy.retained(launch-16,height),"retain ready sector briefly");
            check(!AltitudeLaunchPolicy.retained(launch-16.001,height),"cancel below grace");
            check(!AltitudeLaunchPolicy.reached(Double.NaN,height)&&!AltitudeLaunchPolicy.retained(Double.POSITIVE_INFINITY,height),"invalid coordinates");
        }
        System.out.println("Altitude launch threshold and reservation hysteresis passed.");
    }
}
