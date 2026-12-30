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
        check(SwiftPanel.hit(0,SwiftFit.EYE_Y,SwiftFit.EYE_Z,0,-.1,-1,180,0)!=NomadPanel.Panel.COMMS,"centre ray does not hit left panel");
        check(SwiftFit.RIDER_Y+1.8<3.12&&SwiftFit.EYE_Y<3.20,"pilot below canopy");
        check(SwiftFit.HALF_LENGTH==5&&SwiftFit.HALF_WIDTH*2==5.9,"real scale");
        check(SwiftFit.LIFT_JETS.length==4&&SwiftFit.CANOPY_ANGLE==70,"approved pivots");
        check(Math.abs(SwiftFit.gearScale(0)-.14)<1e-9&&SwiftFit.gearScale(1)==1,"gear compression endpoints");
        check(SwiftFit.mainPower(1,0)==0&&SwiftFit.mainPower(1,60)==1&&SwiftFit.mainPower(1,-60)==0,"main propulsion only forward");
        check(SwiftFit.liftPower(1,60,true)==0&&SwiftFit.liftPower(1,60,false)==1,"separate atmospheric lift and space drive effects");
        for(int i=0;i<3;i++){
            double[][] q=RebuildPanels.corners(true,i);
            double x=(q[1][0]+q[2][0])/32,y=(q[1][1]+q[2][1])/32-SwiftFit.EYE_Y,z=(q[1][2]+q[2][2])/32-SwiftFit.EYE_Z;
            double len=Math.sqrt(x*x+y*y+z*z);
            check(SwiftPanel.hit(0,SwiftFit.EYE_Y,SwiftFit.EYE_Z,x/len,y/len,z/len,180,0)==RebuildPanels.panel(i),"real display "+i);
        }
        System.out.println("Blockline fit, display rays, flight roles, canopy interlock and animation policy verified.");
    }
}
