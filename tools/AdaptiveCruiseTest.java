import com.cyberspectraa.spacesoul.flight.AdaptiveCruise;
import com.cyberspectraa.spacesoul.flight.CruiseControl;
public class AdaptiveCruiseTest{
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    // Straight-line model, no moving ephemeris, world loading or multiplayer.
    static double journey(double distance,int mask){
        double remaining=distance,speed=0;int ticks=0;
        while(remaining>0&&ticks<10000){
            double cap=CruiseControl.limit(AdaptiveCruise.maximum(mask),remaining);
            speed=AdaptiveCruise.accelerate(speed,cap);
            remaining-=Math.min(remaining,speed/20);
            ticks++;
        }
        check(remaining<=0,"journey completes");
        return ticks/20.0;
    }
    public static void main(String[] args){
        int w=AdaptiveCruise.FORWARD,b=AdaptiveCruise.BACK,s=AdaptiveCruise.BOOST;
        check(!AdaptiveCruise.valid(-1)&&!AdaptiveCruise.valid(256)&&AdaptiveCruise.valid(255),"bounded input");
        check(!AdaptiveCruise.moving(w|b|s)&&!AdaptiveCruise.moving(s),"opposed input and boost alone stop");
        check(AdaptiveCruise.moving(AdaptiveCruise.UP|AdaptiveCruise.LEFT),"six-axis movement");
        check(AdaptiveCruise.forwardOnly(w|s)&&!AdaptiveCruise.forwardOnly(w|AdaptiveCruise.LEFT),"assist is forward-only");
        check(AdaptiveCruise.assistWeight(.98)==0&&AdaptiveCruise.assistWeight(1)>.8,"bounded aim cone");
        check(AdaptiveCruise.maximum(w|s)>AdaptiveCruise.maximum(w),"boost");
        check(AdaptiveCruise.accelerate(1e9,10000)==10000,"instant approach braking");
        check(AdaptiveCruise.accelerate(0,1e9)==25000,"ramp starts gently");
        check(AdaptiveCruise.accelerate(1000,0)==0,"zero cap");
        check(AdaptiveCruise.orbitLimit(200000)==400000,"near-body speed cap");
        check(AdaptiveCruise.leadTicks(1e12,10000)==12,"prediction bound");
        double inner=journey(8e7,w),outer=journey(4.5e11,w),boosted=journey(4.5e11,w|s);
        check(inner<20&&outer<100&&boosted<outer,"comfortable nominal travel");
        System.out.printf("Adaptive cruise checks passed: inner %.1fs, outer %.1fs, boost %.1fs (idealized straight-line model).%n",inner,outer,boosted);
    }
}
