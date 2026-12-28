import com.cyberspectraa.spacesoul.ship.WayfarerFit;
import com.cyberspectraa.spacesoul.ship.KestrelPhysics;
public final class WayfarerFitTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(WayfarerFit.fits(.6,1.8),"standard player envelope");
        check(!WayfarerFit.fits(1.6,1.8)&&!WayfarerFit.fits(.6,2.4),"oversize rejected");
        check(WayfarerFit.RIDER_Y*16+12==22,"seated hip aligns with cushion");
        check((WayfarerFit.RIDER_Y+1.62)*16<WayfarerFit.ROOF,"eye below roof");
        check(WayfarerFit.gearTarget(false,true,0,0)==1,"parked gear");
        check(WayfarerFit.gearTarget(false,false,20,1)==0,"airborne gear");
        check(WayfarerFit.gearTarget(false,false,10,-1)==1,"approach gear");
        check(WayfarerFit.gearTarget(true,false,0,-1)==0,"space gear");
        check(WayfarerFit.exhaustTarget(false,true,true,false,0,1)==0,"parked engine");
        check(WayfarerFit.exhaustTarget(true,false,true,false,0,0)==0,"space hold");
        check(WayfarerFit.exhaustTarget(true,false,true,true,0,0)>.5,"space cruise");
        check(WayfarerFit.exhaustTarget(false,false,true,true,1,1)>WayfarerFit.exhaustTarget(false,false,true,false,0,1),"lift plume stronger");
        double state=0;for(int i=0;i<20;i++)state=KestrelPhysics.approach(state,1,.09);
        check(state==1,"gear interpolation bounded");
        System.out.println("Wayfarer fit and animation policy passed.");
    }
}
