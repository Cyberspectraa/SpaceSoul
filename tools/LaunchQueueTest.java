import com.cyberspectraa.spacesoul.flight.LaunchQueuePolicy;
public final class LaunchQueueTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(LaunchQueuePolicy.commit(100,-1000),"first transfer");
        check(!LaunchQueuePolicy.commit(100,100)&&!LaunchQueuePolicy.commit(109,100),"second pilot cannot commit same tick or burst");
        check(LaunchQueuePolicy.commit(110,100),"next launch allowed");
        check(LaunchQueuePolicy.request(100,-1000,-1000,false),"first cold frame");
        check(!LaunchQueuePolicy.request(100,100,-1000,false),"second cold request paced");
        check(LaunchQueuePolicy.request(110,100,-1000,false),"independent pilot progresses");
        check(!LaunchQueuePolicy.request(139,110,100,true)&&LaunchQueuePolicy.request(140,110,100,true),"ticket refresh paced");
        check(LaunchQueuePolicy.RENEW_INTERVAL<100&&LaunchQueuePolicy.TIMEOUT>LaunchQueuePolicy.RENEW_INTERVAL,"renew before ticket expiration, bounded wait");
        System.out.println("Launch queue spacing, independent pilot requests and bounded preparation passed.");
    }
}
