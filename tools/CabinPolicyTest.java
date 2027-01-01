import com.cyberspectraa.spacesoul.ship.CabinPolicy;
import com.cyberspectraa.spacesoul.ship.ShipStyle;
public final class CabinPolicyTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        check(CabinPolicy.canWalk(false,true,false,false,0,0),"HOLD walk");
        check(!CabinPolicy.canWalk(false,true,true,true,0,0),"guided dismount now blocked");
        check(CabinPolicy.stationary(0,0,0,12),"settled hold");
        check(!CabinPolicy.stationary(0,0,0,11)&&!CabinPolicy.stationary(.1,0,0,12)&&!CabinPolicy.stationary(0,.01,0,12)&&!CabinPolicy.stationary(0,0,.01,12),"moving or not yet settled");
        check(!CabinPolicy.canWalk(false,true,true,false,0,0),"manual thrust cannot be unattended");
        check(!CabinPolicy.canWalk(true,true,true,true,0,0),"arrival or transfer blocks dismount");
        check(!CabinPolicy.canWalk(false,false,false,false,0,0),"uninitialized frame blocked");
        check(!CabinPolicy.canWalk(false,true,true,true,10,0)&&!CabinPolicy.canWalk(false,true,true,true,0,4),"level deck only");
        check(!CabinPolicy.canWalk(false,true,true,true,Double.NaN,0),"invalid attitude");
        check(CabinPolicy.allowControl(true,true,true)&&!CabinPolicy.allowControl(false,false,true)&&!CabinPolicy.allowControl(true,true,false),"only cancel guide while walking");
        check(CabinPolicy.within(0,.98,-1.70),"safe aisle exit");
        check(CabinPolicy.within(0, .96,4.2)&&!CabinPolicy.within(0, .96,6),"rear cabin sealed");
        check(!CabinPolicy.within(2, .96,0)&&!CabinPolicy.within(0,0,0),"outside deck recovery");
        check(CabinPolicy.LOCKERS*CabinPolicy.SLOTS==54&&CabinPolicy.LOCKERS==2&&CabinPolicy.SLOTS==27&&CabinPolicy.locker(1)&&!CabinPolicy.locker(2),"distinct inventory banks");
        check(ShipStyle.streaks(0,true)==0&&ShipStyle.streaks(1e6,true)==0&&ShipStyle.streaks(30e6,true)==1,"space threshold");
        check(ShipStyle.streaks(24,false)==0&&ShipStyle.streaks(60,false)==1,"surface threshold");
        check(ShipStyle.streaks(1e7,true)>0&&ShipStyle.streaks(1e7,true)<1&&ShipStyle.streaks(Double.NaN,true)==0,"smooth bounded streaks");
        System.out.println("Cabin interlocks, local bounds, cargo bank count and shared speed-streak policy passed.");
    }
}
