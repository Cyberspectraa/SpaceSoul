import com.cyberspectraa.spacesoul.ship.NomadRamp;
public final class NomadRampTest {
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    public static void main(String[] args){
        check(NomadRamp.WIDTH/16>1.4,"wide boarding lane");
        check(NomadRamp.start(0)<=90.72&&NomadRamp.start(NomadRamp.STEPS)>=126,"continuous deck to ramp tip");
        check(NomadRamp.SWEEP_END>NomadRamp.END&&NomadRamp.SWEEP_END/16<8.1,"sweep envelope includes mid-animation tip");
        double previous=NomadRamp.DECK;
        for(int i=0;i<NomadRamp.STEPS;i++){
            double top=NomadRamp.top(i);
            check(Math.abs(top-previous)/16<.30,"riser below vanilla step height");
            check(NomadRamp.start(i+1)>NomadRamp.start(i),"positive tread");
            check(Math.abs(top-Math.min(NomadRamp.DECK,NomadRamp.surface(NomadRamp.start(i))))/16<.20,"matches visible incline");
            if(i>0)check(top<previous,"descending away from ship");
            previous=top;
        }
        check(previous/16<.35&&previous>0,"ground entry riser");
        System.out.println("Nomad ramp tread geometry, continuity and player step limits passed.");
    }
}
