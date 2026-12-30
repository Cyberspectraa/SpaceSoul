import com.cyberspectraa.spacesoul.ship.LaunchDynamics;
import com.cyberspectraa.spacesoul.ship.KestrelPhysics;
public final class LaunchDynamicsTest {
    static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    static int launch(LaunchDynamics d,LaunchDynamics.Profile p){
        double last=0;
        for(int i=1;i<=p.coldTicks();i++){
            boolean lift=d.tick(p,true,true,true,true,true);
            double power=d.groundPower(p);
            check(power>=last&&power<=1,"monotone spool");
            last=power;
            if(lift)return i;
        }
        throw new AssertionError("never ready");
    }
    public static void main(String[] args){
        for(var p:new LaunchDynamics.Profile[]{LaunchDynamics.SWIFT,LaunchDynamics.NOMAD}){
            var d=new LaunchDynamics();
            for(int i=0;i<100;i++)check(!d.tick(p,true,true,true,false,true),"open boarding");
            check(d.phase()==LaunchDynamics.Phase.ARMING&&d.groundPower(p)==0,"interlock");
            for(int i=0;i<100;i++)check(!d.tick(p,true,true,true,true,false),"gravity block");
            for(int i=0;i<p.coldTicks()/2;i++)check(!d.tick(p,true,true,true,true,true),"half charge");
            check(!d.tick(p,true,true,false,true,true)&&d.phase()==LaunchDynamics.Phase.OFF,"release abort");
            check(launch(d,p)==p.coldTicks(),"cold timing");
            check(d.tick(p,false,true,false,true,true)&&d.phase()==LaunchDynamics.Phase.FLIGHT,"airborne assist");
            check(!d.tick(p,true,true,false,true,true)&&d.phase()==LaunchDynamics.Phase.WARM,"warm touchdown");
            check(d.groundPower(p)==.18,"idle power");
            check(launch(d,p)<p.coldTicks(),"warm relift");
            d.tick(p,false,true,true,true,true);
            d.tick(p,true,true,false,true,true);
            for(int i=0;i<100;i++)check(!d.tick(p,true,true,false,true,true),"idle never launches");
            check(d.phase()==LaunchDynamics.Phase.OFF,"warm expiry");
            check(launch(d,p)==p.coldTicks(),"cold again");
            check(!d.tick(p,true,false,true,true,true),"pilot loss");
            check(d.phase()==LaunchDynamics.Phase.OFF,"pilot loss reset");
            check(launch(d,p)==p.coldTicks(),"no latent readiness");
            d.reset();
            check(!d.tick(p,true,true,true,true,true),"reload reset");
            for(double g:new double[]{0,.16,1,1.6,3}){
                double y=0;
                for(int i=0;i<40;i++){
                    double next=LaunchDynamics.vertical(p,y,.3,0,g);
                    check(Double.isFinite(next)&&next<=.300001,"bounded rise");
                    if(KestrelPhysics.ready(g))check(next-y<=p.verticalStep()+1e-8,"bounded vertical acceleration");
                    y=next;
                }
                if(!KestrelPhysics.ready(g))check(y<=0,"insufficient thrust");
            }
        }
        check(LaunchDynamics.horizontalStep(LaunchDynamics.SWIFT,45,false)>LaunchDynamics.horizontalStep(LaunchDynamics.NOMAD,45,false),"acceleration roles");
        check(LaunchDynamics.horizontalStep(LaunchDynamics.SWIFT,0,true)>LaunchDynamics.horizontalStep(LaunchDynamics.NOMAD,0,true),"braking roles");
        check(LaunchDynamics.yawStep(LaunchDynamics.SWIFT,90)>LaunchDynamics.yawStep(LaunchDynamics.NOMAD,90),"turn roles");
        System.out.println("Launch dynamics: cold/warm timing, abort, interlocks, pilot loss, gravity and handling roles passed.");
    }
}
