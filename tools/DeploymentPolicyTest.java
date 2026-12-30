import com.cyberspectraa.spacesoul.ship.DeploymentPolicy;
public final class DeploymentPolicyTest {
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    private static int descend(boolean swift,double height){
        double remaining=height,last=Double.POSITIVE_INFINITY;int ticks=0;
        while(remaining>.045&&ticks<1000){
            double step=DeploymentPolicy.descent(swift,remaining);
            check(step>0&&step<=remaining,"no overshoot");
            check(step<=last+1e-9,"braking never accelerates");
            remaining-=step;last=step;ticks++;
        }
        check(remaining<=.045,"finite touchdown");
        return ticks;
    }
    public static void main(String[] args){
        check(DeploymentPolicy.approachHeight(64,320)==48,"normal sky");
        check(DeploymentPolicy.approachHeight(300,320)<DeploymentPolicy.MIN_APPROACH,"ceiling rejects");
        check(DeploymentPolicy.descent(true,-1)==0&&DeploymentPolicy.descent(false,Double.NaN)==0,"invalid distance");
        for(double h:new double[]{18,22,36,48}){
            int swift=descend(true,h),nomad=descend(false,h);
            check(swift<nomad,"ship roles");
            System.out.println(h+"m: Swift "+swift+" ticks; Nomad "+nomad+" ticks");
        }
        check(DeploymentPolicy.power(1)>DeploymentPolicy.power(10),"landing thrust feedback");
        System.out.println("Deployment policy: bounded descent, braking, ceiling and role tests passed.");
    }
}
