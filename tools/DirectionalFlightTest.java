import com.cyberspectraa.spacesoul.ship.*;
public final class DirectionalFlightTest {
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        for(boolean swift:new boolean[]{true,false}){
            double p=0;
            for(int i=0;i<100;i++)p=DirectionalFlight.pitch(swift,p,-90,30,1,0,true);
            check(p==-(swift?32:22),"climb limit");
            check(DirectionalFlight.climb(p,1,1)>0,"climb sign");
            for(int i=0;i<100;i++)p=DirectionalFlight.pitch(swift,p,90,30,1,0,true);
            check(p==(swift?32:22),"dive limit");
            check(DirectionalFlight.climb(p,1,1)<0,"dive sign");
            for(int i=0;i<100;i++)p=DirectionalFlight.pitch(swift,p,90,5,1,0,true);
            check(p==0,"ground leveling");
            check(DirectionalFlight.pitch(swift,0,-90,30,0,0,true)==0,"free look");
            check(DirectionalFlight.pitch(swift,0,-90,30,1,1,true)==0,"vertical override");
            for(double g:new double[]{0,.16,1,1.6})for(int pitch=-32;pitch<=32;pitch+=4)for(int bank=-18;bank<=18;bank+=6)for(int target:new int[]{-60,0,60}){
                double a=0;
                for(int i=0;i<100;i++)a=DirectionalFlight.podAngle(a,target,pitch,bank,g,5);
                check(Math.abs(a)<=60.00001,"pod range");
                double support=KestrelPhysics.MAX_ACCEL*Math.cos(Math.toRadians(DirectionalFlight.effectiveAngle(a,pitch,bank)));
                check(support>=KestrelPhysics.gravity(g)*1.2-1e-8,"gravity reserve");
            }
        }
        var b=DirectionalFlight.bounds(3,7,4,2.34,-4.45,22,9);
        check(b[0]>=3&&b[1]>=7&&b[2]<=0&&b[3]>=4,"conservative hull envelope");
        var flat=DirectionalFlight.bounds(3,7,4,2.34,-4.45,0,0);
        check(flat[0]==3&&flat[1]==7&&flat[2]==0&&flat[3]==4,"flat unchanged");
        System.out.println("Directional flight: climb/dive, assist, near-ground leveling and thrust reserve passed.");
    }
}
