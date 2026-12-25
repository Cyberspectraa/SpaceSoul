import com.cyberspectraa.spacesoul.space.InteriorProfile;
public class InteriorProfileTest {
    static void check(boolean result,String message){if(!result)throw new AssertionError(message);}
    public static void main(String[] args){
        check(InteriorProfile.depth(320)==0,"upper bound");
        check(InteriorProfile.depth(-64)==1,"deep bound");
        for(String id:new String[]{"jupiter","saturn","uranus","neptune","sun"}){
            var p=InteriorProfile.palette(id);
            check(InteriorProfile.color(id,320)==p.upper(),"upper "+id);
            check(InteriorProfile.color(id,170)==p.middle(),"middle "+id);
            check(InteriorProfile.color(id,20)==p.deep(),"deep "+id);
            for(int y=-64;y<400;y++){
                int a=InteriorProfile.color(id,y),b=InteriorProfile.color(id,y+1);
                for(int shift:new int[]{0,8,16})check(Math.abs(((a>>shift)&255)-((b>>shift)&255))<=4,"palette jump "+id);
            }
        }
        System.out.println("Atmosphere and plasma depth-palette checks passed.");
    }
}
