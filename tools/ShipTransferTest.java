import com.cyberspectraa.spacesoul.ship.ShipTransferPolicy;
import java.util.UUID;
public final class ShipTransferTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        UUID a=new UUID(1,2),b=new UUID(3,4);
        check(ShipTransferPolicy.matches(a,a)&&ShipTransferPolicy.matches(b,b),"two independent launch identities");
        check(!ShipTransferPolicy.matches(a,b)&&!ShipTransferPolicy.matches(b,a),"never exchange pilots' ships");
        check(!ShipTransferPolicy.matches(a,null),"lost mounted seat cannot become personal launch");
        check(!ShipTransferPolicy.matches(null,a)&&ShipTransferPolicy.matches(null,null),"personal launch mode remains explicit");
        check(ShipTransferPolicy.recover(true,true,true,true,100),"recover expected empty seat");
        check(!ShipTransferPolicy.recover(true,true,false,true,100),"never displace another pilot");
        check(!ShipTransferPolicy.recover(true,false,true,true,100),"no cross-dimension automatic mount");
        check(!ShipTransferPolicy.recover(true,true,true,false,100),"never override other mount");
        check(!ShipTransferPolicy.recover(false,true,true,true,100),"dead pilot not recovered");
        check(!ShipTransferPolicy.recover(true,true,true,true,4097),"distance bound");
        check(!ShipTransferPolicy.recover(true,true,true,true,Double.NaN),"invalid distance");
        int sends=0;for(int i=0;i<=60;i++)if(ShipTransferPolicy.resend(i))sends++;
        check(sends==6&&ShipTransferPolicy.resend(60),"bounded passenger resync");
        check(!ShipTransferPolicy.expired(60)&&ShipTransferPolicy.expired(61),"bounded confirmation window");
        System.out.println("Ship transfer identity, seat recovery and bounded passenger resync passed.");
    }
}
