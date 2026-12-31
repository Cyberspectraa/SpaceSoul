import com.cyberspectraa.spacesoul.flight.SharedSpacePolicy;
import com.cyberspectraa.spacesoul.flight.SpaceFramePolicy;
import java.util.Random;
public final class SharedSpacePolicyTest {
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    private static void close(double a,double b){check(Math.abs(a-b)<.032,"coordinate reconstruction: "+a+" vs "+b);}
    public static void main(String[] args){
        var a=SharedSpacePolicy.key("earth",120,30,-300);
        var b=SharedSpacePolicy.key("earth",144,30,-300);
        check(a.equals(b),"same cell");
        check(!a.equals(SharedSpacePolicy.key("mars",120,30,-300)),"different body");
        check(SharedSpacePolicy.key("",-.001,-.001,-.001).x()==-1,"negative cell");
        check(SharedSpacePolicy.key("",1024,256,1024).equals(new SharedSpacePolicy.Key("",1,1,1)),"exact seam");
        var index=new SharedSpacePolicy.Index();
        for(int i=0;i<10000;i++)index.restore(new SharedSpacePolicy.Key("",i,0,-i),i);
        var restored=new SharedSpacePolicy.Index();index.entries().forEach(restored::restore);
        check(restored.size()==10000&&restored.get(new SharedSpacePolicy.Key("",9999,0,-9999))==9999,"reconstruction");
        try{restored.restore(a,0);throw new AssertionError("duplicate slot accepted");}catch(IllegalArgumentException expected){}
        try{restored.restore(new SharedSpacePolicy.Key("",0,0,0),10001);throw new AssertionError("duplicate key accepted");}catch(IllegalArgumentException expected){}
        Random random=new Random(20261231);
        for(int i=0;i<20000;i++){
            double reference=(random.nextDouble()-.5)*1e14,coordinate=(random.nextDouble()-.5)*1e13;
            var key=SharedSpacePolicy.key("earth",coordinate,0,0);int slot=random.nextInt(SpaceFramePolicy.COUNT);
            double anchor=SpaceFramePolicy.x(slot),offset=SharedSpacePolicy.offset(reference,key.centerX(),anchor);
            double absolute=reference+coordinate,local=SharedSpacePolicy.local(absolute,offset);
            check(Math.abs(local-anchor)<=512.02,"bounded physical coordinate");
            close(local+offset,absolute);
            double shifted=SharedSpacePolicy.offset(reference+3000,key.centerX(),anchor);
            close((local+shifted)-(local+offset),3000);
            close((local+24+offset)-(local+offset),24);
            double privateOffset=absolute-anchor;
            close(anchor+privateOffset,absolute);
        }
        check(SharedSpacePolicy.inGuard(544,160,544)&&!SharedSpacePolicy.inGuard(545,160,544),"guard boundaries");
        for(int i=1;i<=5;i++)check(SharedSpacePolicy.speed(true,i)>SharedSpacePolicy.speed(false,i),"different local handling");
        check(SharedSpacePolicy.acceleration(true)>SharedSpacePolicy.acceleration(false),"different acceleration");
        System.out.println("Shared regions: 10,000 unique slots, 20,000 coordinate round trips and body-relative separation checks passed.");
    }
}
