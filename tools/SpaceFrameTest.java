import com.cyberspectraa.spacesoul.flight.SpaceFramePolicy;
import java.util.HashSet;
public final class SpaceFrameTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        var unique=new HashSet<String>();
        for(int i=0;i<SpaceFramePolicy.COUNT;i++){
            double x=SpaceFramePolicy.x(i),z=SpaceFramePolicy.z(i);
            check(x>0&&z<0&&x<29000000&&z>-29000000,"reserved quadrant inside world border");
            check(unique.add(x+":"+z),"distinct frame");
        }
        check(!SpaceFramePolicy.validSlot(-1)&&!SpaceFramePolicy.validSlot(SpaceFramePolicy.COUNT),"bounded allocation");
        double travelled=SpaceFramePolicy.accumulate(0,128);
        check(!SpaceFramePolicy.probe(travelled,10000,100),"no early handoff");
        travelled=SpaceFramePolicy.accumulate(travelled,128);
        check(SpaceFramePolicy.probe(travelled,10000,100),"departure after accepted travel");
        check(!SpaceFramePolicy.probe(travelled,0,100),"hold and orbital carry not departure");
        check(!SpaceFramePolicy.probe(travelled,10000,19),"bounded probe rate");
        double oldX=SpaceFramePolicy.x(0)+.25,newX=SpaceFramePolicy.x(1);
        double oldZ=SpaceFramePolicy.z(0),newZ=SpaceFramePolicy.z(1);
        double absolute=1.25e11;
        double offset=absolute-oldX;
        check(Math.abs(SpaceFramePolicy.rebase(offset,oldX,newX)+newX-absolute)<.001,"absolute position preserved");
        check(Math.hypot(newX-oldX,newZ-oldZ)>SpaceFramePolicy.CONTACT_RANGE*2,"departed contact stays outside view");
        System.out.println("Private frame allocation, separation distance, idle gating and coordinate preservation passed.");
    }
}
