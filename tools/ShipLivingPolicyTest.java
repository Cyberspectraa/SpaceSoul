import com.cyberspectraa.spacesoul.ship.BunkSpawnPolicy;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.Point;
public final class ShipLivingPolicyTest{
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        check(BunkSpawnPolicy.settled(0,0,0,0),"stationary");
        check(!BunkSpawnPolicy.settled(.05,0,0,0)&&!BunkSpawnPolicy.settled(0,.001,0,0)&&!BunkSpawnPolicy.settled(0,0,.05,0)&&!BunkSpawnPolicy.settled(0,0,0,.5),"moving or tilted");
        check(!BunkSpawnPolicy.settled(Double.NaN,0,0,0),"invalid motion");
        check(BunkSpawnPolicy.waiting(16,100,100)&&!BunkSpawnPolicy.waiting(16.1,100,100)&&!BunkSpawnPolicy.waiting(0,101,100),"bounded respawn wait");
        for(int a=0;a<64;a++){Point at=CompressedSolLayout.deepArrival(a);
            check(CompressedSolLayout.deepClear(at,at),"arrival bounds");
            for(int b=a+1;b<64;b++)check(at.subtract(CompressedSolLayout.deepArrival(b)).length()>=48,"lane spacing");
        }
        check(CompressedSolLayout.deepClear(new Point(-1000,256,0),new Point(1000,256,0)),"no invisible Sol body in deep space");
        check(!CompressedSolLayout.deepClear(new Point(0,256,0),new Point(0,1000,0)),"vertical boundary");
        System.out.println("Ship living: stationary respawn, bounded wait and 64 independent deep-space arrival lanes passed.");
    }
}
