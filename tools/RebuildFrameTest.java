import com.cyberspectraa.spacesoul.flight.SpaceFramePolicy;
public final class RebuildFrameTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(int i=0;i<SpaceFramePolicy.COUNT;i++){
            double x=SpaceFramePolicy.x(i),z=SpaceFramePolicy.z(i);
            check(SpaceFramePolicy.slotAt(x,z)==i,"round trip "+i);
            check(SpaceFramePolicy.slotAt(x+1,z)==-1,"reject shifted position "+i);
        }
        check(SpaceFramePolicy.slotAt(Double.NaN,0)==-1,"reject invalid");
        check(SpaceFramePolicy.slotAt(0,0)==-1,"reject origin");
        check(SpaceFramePolicy.slotAt(SpaceFramePolicy.x(0),SpaceFramePolicy.z(0)-.01)==-1,"reject non-anchor");
        System.out.println("All "+SpaceFramePolicy.COUNT+" private-frame anchors verified; invalid positions rejected.");
    }
}
