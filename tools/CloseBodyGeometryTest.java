import com.cyberspectraa.spacesoul.space.CloseBodyGeometry;
public class CloseBodyGeometryTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        double sun=695700000;
        check(CloseBodyGeometry.near(sun+3000000,0,0,sun),"Sun guided arrival must use close projection");
        check(CloseBodyGeometry.near(sun+1000000,0,0,sun),"Sun safety boundary must stay visible");
        check(CloseBodyGeometry.gap(sun+3000000,0,0,sun)>0,"Sun approach outside actual cube");
        check(!CloseBodyGeometry.near(sun-1,0,0,sun),"inside detected separately");
        check(Math.abs(CloseBodyGeometry.hit(1.004,0,0,-1,0,0)-.004)<1e-9,"near face hit");
        check(CloseBodyGeometry.hit(1.004,0,0,1,0,0)<0,"away ray miss");
        check(CloseBodyGeometry.hit(1.004,0,0,0,1,0)<0,"parallel ray miss");
        check(CloseBodyGeometry.hit(1.01,1.01,1.01,-1,-1,-1)>0,"diagonal corner hit");
        check(CloseBodyGeometry.hit(-1.004,0,0,1,0,0)>0,"negative face hit");
        for(int face=0;face<6;face++){
            double x=face/2==0?(face%2==0?-1.004:1.004):0;
            double y=face/2==1?(face%2==0?-1.004:1.004):0;
            double z=face/2==2?(face%2==0?-1.004:1.004):0;
            check(CloseBodyGeometry.hit(x,y,z,-x,-y,-z)>0,"all six faces");
        }
        System.out.println("Close-body projection and solar approach checks passed.");
    }
}
