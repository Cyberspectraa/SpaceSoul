import com.cyberspectraa.spacesoul.ship.NomadPanel;
import com.cyberspectraa.spacesoul.ship.NomadHelm;
public final class NomadCockpitTest {
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    static double[] point(double x,double y,double z,float yaw,float pitch){
        double a=Math.toRadians(NomadPanel.ANGLE),c=Math.cos(a),s=Math.sin(a);
        double dy=y-NomadPanel.PIVOT_Y,dz=z-NomadPanel.PIVOT_Z;
        y=dy*c-dz*s+NomadPanel.PIVOT_Y;z=dy*s+dz*c+NomadPanel.PIVOT_Z;
        double py=NomadHelm.pitchY(y/16,z/16,pitch)*16,pz=NomadHelm.pitchZ(y/16,z/16,pitch)*16;
        y=py;z=pz;
        a=Math.toRadians(180-yaw);c=Math.cos(a);s=Math.sin(a);
        return new double[]{(x*c+z*s)/16,y/16,(-x*s+z*c)/16};
    }
    static NomadPanel.Panel ray(double x,double y,float yaw,boolean front){
        return ray(x,y,yaw,front,0);
    }
    static NomadPanel.Panel ray(double x,double y,float yaw,boolean front,float pitch){
        double[] from=point(0,41,NomadPanel.FACE_Z+(front?20:-20),yaw,pitch),to=point(x,y,NomadPanel.FACE_Z,yaw,pitch);
        double dx=to[0]-from[0],dy=to[1]-from[1],dz=to[2]-from[2],d=Math.sqrt(dx*dx+dy*dy+dz*dz);
        return NomadPanel.hit(from[0],from[1],from[2],dx/d,dy/d,dz/d,yaw,pitch);
    }
    public static void main(String[] args){
        for(float yaw:new float[]{0,45,90,180,-90,359}){
            check(ray(-13,31,yaw,true)==NomadPanel.Panel.COMMS,"left screen");
            check(ray(0,31,yaw,true)==NomadPanel.Panel.NAVIGATION,"middle screen");
            check(ray(13,31,yaw,true)==NomadPanel.Panel.FLIGHT,"right screen");
            check(ray(6.5,31,yaw,true)==NomadPanel.Panel.NONE,"physical gap");
            check(ray(0,36,yaw,true)==NomadPanel.Panel.NONE,"outside bezel");
            check(ray(0,31,yaw,false)==NomadPanel.Panel.NONE,"backface rejected");
            double sx=3.25,sz=-8.125,d=47.04/16;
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
        check(NomadHelm.validInput(127)&&!NomadHelm.validInput(128)&&!NomadHelm.validInput(-1),"mode bit validated");
        check(NomadHelm.movement(64)==0&&NomadHelm.mouse(64)&&!NomadHelm.mouse(63),"toggle alone cannot thrust");
        check(NomadHelm.mouseActive(true,false,true,true),"manual mouse helm even at zero thrust");
        check(!NomadHelm.mouseActive(false,false,true,true)&&!NomadHelm.mouseActive(true,true,true,true),"hold and guide retain free-look");
        check(!NomadHelm.mouseActive(true,false,false,true)&&!NomadHelm.mouseActive(true,false,true,false),"toggle off and stale input");
        float pitch=0;for(int i=0;i<20;i++)pitch=NomadHelm.pitchStep(pitch,-90);
        check(pitch==-80,"clamped nose-up");
        check(NomadHelm.pitchY(NomadHelm.EYE_Y,NomadHelm.EYE_Z-4,pitch)>NomadHelm.EYE_Y,"negative pitch nose up");
        check(NomadHelm.pitchY(NomadHelm.EYE_Y,NomadHelm.EYE_Z,pitch)==NomadHelm.EYE_Y&&NomadHelm.pitchZ(NomadHelm.EYE_Y,NomadHelm.EYE_Z,pitch)==NomadHelm.EYE_Z,"eye pivot fixed");
        for(int i=0;i<20;i++)pitch=NomadHelm.pitchStep(pitch,90);
        check(pitch==80,"clamped nose-down");
        for(float yaw:new float[]{0,45,90,180})for(float tilt:new float[]{-80,-35,35,80}){
            check(ray(-13,31,yaw,true,tilt)==NomadPanel.Panel.COMMS,"pitched left panel");
            check(ray(0,31,yaw,true,tilt)==NomadPanel.Panel.NAVIGATION,"pitched centre panel");
            check(ray(13,31,yaw,true,tilt)==NomadPanel.Panel.FLIGHT,"pitched right panel");
        }
        for(int i=0;i<20;i++)pitch=NomadHelm.pitchStep(pitch,0);
        check(pitch==0,"levels for hold");
        System.out.println("Nomad dashboard rays, toggle, pitch limits, fixed eye pivot and independent helm tests passed.");
    }
}
