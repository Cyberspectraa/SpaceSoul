import com.cyberspectraa.spacesoul.ship.NomadPanel;
import com.cyberspectraa.spacesoul.ship.NomadHelm;
public final class NomadCockpitTest {
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    static double[] point(double x,double y,double z,float yaw){
        double a=Math.toRadians(NomadPanel.ANGLE),c=Math.cos(a),s=Math.sin(a);
        double dy=y-NomadPanel.PIVOT_Y,dz=z-NomadPanel.PIVOT_Z;
        y=dy*c-dz*s+NomadPanel.PIVOT_Y;z=dy*s+dz*c+NomadPanel.PIVOT_Z;
        a=Math.toRadians(180-yaw);c=Math.cos(a);s=Math.sin(a);
        return new double[]{(x*c+z*s)/16,y/16,(-x*s+z*c)/16};
    }
    static NomadPanel.Panel ray(double x,double y,float yaw,boolean front){
        double[] from=point(0,41,-55.48+(front?20:-20),yaw),to=point(x,y,NomadPanel.FACE_Z,yaw);
        double dx=to[0]-from[0],dy=to[1]-from[1],dz=to[2]-from[2],d=Math.sqrt(dx*dx+dy*dy+dz*dz);
        return NomadPanel.hit(from[0],from[1],from[2],dx/d,dy/d,dz/d,yaw);
    }
    public static void main(String[] args){
        for(float yaw:new float[]{0,45,90,180,-90,359}){
            check(ray(-13,31,yaw,true)==NomadPanel.Panel.COMMS,"left screen");
            check(ray(0,31,yaw,true)==NomadPanel.Panel.NAVIGATION,"middle screen");
            check(ray(13,31,yaw,true)==NomadPanel.Panel.FLIGHT,"right screen");
            check(ray(7.5,31,yaw,true)==NomadPanel.Panel.NONE,"physical gap");
            check(ray(0,36,yaw,true)==NomadPanel.Panel.NONE,"outside bezel");
            check(ray(0,31,yaw,false)==NomadPanel.Panel.NONE,"backface rejected");
            double sx=3.25,sz=-8.125,d=36.5/16;
            double x=NomadHelm.originX(sx,yaw,d),z=NomadHelm.originZ(sz,yaw,d);
            check(Math.abs(x-Math.sin(Math.toRadians(yaw))*d-sx)<1e-9,"seat X preserved");
            check(Math.abs(z+Math.cos(Math.toRadians(yaw))*d-sz)<1e-9,"seat Z preserved");
        }
        check(NomadPanel.interactive(true,false,false,0),"space hold");
        check(NomadPanel.interactive(false,false,false,.1),"parked/hover");
        check(!NomadPanel.interactive(true,true,true,10),"guided locked");
        check(!NomadPanel.interactive(true,false,true,0),"cruise locked");
        check(!NomadPanel.interactive(false,false,false,5),"moving locked");
        check(NomadHelm.manual(true,false,true,true,true),"manual thrust");
        check(!NomadHelm.manual(true,true,true,true,true),"autopilot independent");
        check(!NomadHelm.manual(false,false,true,true,true),"hold independent");
        check(!NomadHelm.manual(true,false,false,false,true),"no idle steering");
        check(!NomadHelm.manual(true,false,true,true,false),"stale input");
        check(NomadHelm.yawStep(179,-179)==181,"wrap correctly");
        check(NomadHelm.yawStep(0,90)==10,"bounded turn");
        System.out.println("Nomad dashboard ray, hold policy and seat-preserving helm tests passed.");
    }
}
