import com.cyberspectraa.spacesoul.ship.*;
public final class SwiftFitTest {
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args){
        check(SwiftFit.fits(.6,1.8),"normal player fit");
        check(!SwiftFit.fits(1.4,1.8),"oversize player rejected");
        check(SwiftFit.CARGO==9,"compact scout cargo");
        for(int i=1;i<=5;i++){
            check(SwiftFit.localLimit(i)>KestrelPhysics.localLimit(i),"faster local");
            check(SwiftFit.cruiseLimit(i)>KestrelPhysics.cruiseLimit(i),"faster cruise");
        }
        check(SwiftFit.yawStep(0,90)==14&&SwiftFit.pitchStep(0,90)==12,"responsive scout helm");
        check(!SwiftFit.canBoard(0,true,false,false)&&SwiftFit.canBoard(1,true,false,false),"open canopy boarding");
        check(!SwiftFit.canBoard(1,true,true,false)&&!SwiftFit.canBoard(1,true,false,true),"no vacuum or occupied boarding");
        double v=1;for(int i=0;i<20;i++)v=SwiftFit.canopy(v,false,true,true);
        check(SwiftFit.canLift(v),"close before thrust");
        check(!SwiftFit.canLift(1),"no open canopy lift");
        check(SwiftFit.pitchY(SwiftFit.EYE_Y,SwiftFit.EYE_Z,75)==SwiftFit.EYE_Y,"eye pivot Y");
        check(SwiftFit.pitchZ(SwiftFit.EYE_Y,SwiftFit.EYE_Z,75)==SwiftFit.EYE_Z,"eye pivot Z");
        // A direct ray towards the centre screen, in heading 180 (model=world).
        check(SwiftPanel.hit(0,SwiftFit.EYE_Y,SwiftFit.EYE_Z,0,-.74,-.67,180,0)==NomadPanel.Panel.NAVIGATION,"navigation panel ray");
        System.out.println("Swift fit, flight roles and canopy interlocks verified.");
    }
}
