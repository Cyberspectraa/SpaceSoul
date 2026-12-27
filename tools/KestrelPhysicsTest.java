import com.cyberspectraa.spacesoul.ship.KestrelPhysics;
import com.cyberspectraa.spacesoul.ship.KestrelFit;
public final class KestrelPhysicsTest {
    static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void main(String[] args){
        check(KestrelPhysics.valid(63)&&!KestrelPhysics.valid(64)&&!KestrelPhysics.valid(-1),"input mask bounds");
        check(KestrelPhysics.axis(3,1,2)==0,"opposed input cancels");
        check(KestrelPhysics.ready(1)&&KestrelPhysics.ready(.165)&&KestrelPhysics.ready(.38),"solid worlds lift");
        check(!KestrelPhysics.ready(2.53)&&!KestrelPhysics.ready(Double.NaN),"invalid or high gravity");
        check(KestrelPhysics.ready(0),"zero-g mathematical case");
        for(double g:new double[]{.00025,.165,.38,1}){
            double a=0,v=0;
            for(int i=0;i<100;i++){
                a=KestrelPhysics.tilt(a,1,g,false);
                v=KestrelPhysics.vertical(v,0,a,g);
                check(Math.abs(v)<1e-8,"hover while vectoring");
            }
            check(Math.abs(a-60)<1e-8,"forward tilt");
            for(int i=0;i<20;i++)a=KestrelPhysics.tilt(a,-1,g,false);
            check(a==-60,"reverse tilt");
            for(int i=0;i<10;i++)a=KestrelPhysics.tilt(a,0,g,true);
            check(a==0,"vertical nacelle reset");
            v=0;for(int i=0;i<20;i++)v=KestrelPhysics.vertical(v,.30,a,g);
            check(Math.abs(v-.30)<1e-8,"takeoff speed");
            for(int i=0;i<20;i++)v=KestrelPhysics.vertical(v,0,a,g);
            check(Math.abs(v)<1e-8,"release hover");
            for(int i=0;i<20;i++)v=KestrelPhysics.vertical(v,-.20,a,g);
            check(Math.abs(v+.20)<1e-8,"controlled descent");
        }
        check(KestrelFit.fits(.6,1.8)&&!KestrelFit.fits(1.5,1.8)&&!KestrelFit.fits(.6,2.1),"pilot clearance");
        check(!KestrelPhysics.validSpeed(0)&&!KestrelPhysics.validSpeed(6),"speed bounds");
        for(int i=2;i<=5;i++){
            check(KestrelPhysics.localLimit(i)>KestrelPhysics.localLimit(i-1),"local speed levels");
            check(KestrelPhysics.cruiseLimit(i)>KestrelPhysics.cruiseLimit(i-1),"cruise levels");
            check(KestrelPhysics.ascent(i)>KestrelPhysics.ascent(i-1),"launch speed levels");
        }
        double roll=0;for(int i=0;i<20;i++)roll=KestrelPhysics.bank(roll,1,8,false);
        check(roll<0&&roll>=-18,"bounded bank");
        for(int i=0;i<20;i++)roll=KestrelPhysics.bank(roll,0,0,true);
        check(roll==0,"level on landing");
        System.out.println("Kestrel lift, vectoring, braking, input, fit and speed tests passed.");
    }
}
