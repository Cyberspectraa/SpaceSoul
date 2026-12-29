import com.cyberspectraa.spacesoul.ship.CabinInteraction;
import com.cyberspectraa.spacesoul.ship.CabinInteraction.Target;
import com.cyberspectraa.spacesoul.ship.CabinInteraction.Point;
public final class CabinInteractionTest {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    static boolean access(boolean owner,boolean same,boolean space,boolean landed,boolean member,boolean active){
        return CabinInteraction.accessible(true,owner,true,same,true,true,space,landed,member,active);
    }
    static Target ray(double x,double y,double z,double dx,double dy,double dz){return CabinInteraction.select(new Point(x,y,z),new Point(dx,dy,dz));}
    public static void main(String[] args){
        check(access(true,true,false,true,false,false),"landed owner needs no cabin tag");
        check(access(true,true,true,false,true,true),"walking in guided/HOLD cabin");
        check(!access(true,true,true,true,false,false),"no space access from stale landed flag");
        check(!access(true,true,false,false,true,true),"no surface access in flight");
        check(!access(false,true,false,true,false,false)&&!access(true,false,false,true,false,false),"ownership and world gate");
        check(!CabinInteraction.accessible(false,true,true,true,true,true,false,true,false,false),"transfer unavailable");
        check(!CabinInteraction.accessible(true,true,true,true,false,true,false,true,false,false),"no access while seated");
        for(int i=0;i<3;i++){
            double z=(.525+25.44*i)/16;
            check(ray(0,1.55,z,-1,0,0).locker()==i,"locker "+i);
            check(CabinInteraction.nearLocker(i,new Point(0,1.55,z)),"menu range "+i);
        }
        check(ray(0,1.5,1.3,1,0,0)==Target.BUNK,"bunk");
        check(ray(0,1.8,3.2,1,0,0)==Target.LIFE_SUPPORT,"service cabinet");
        check(ray(0,1.8,-1.7,0,0,-1)==Target.SEAT,"pilot seat");
        check(ray(0,1.55,0,0,0,1)==Target.NONE,"empty aisle");
        check(ray(0,1.55,7,0,0,1)==Target.NONE,"beyond reach");
        check(ray(Double.NaN,1,0,-1,0,0)==Target.NONE&&ray(0,1,0,0,0,0)==Target.NONE,"invalid rays");
        check(!CabinInteraction.nearLocker(0,new Point(8,1,0)),"distant menu closes");
        check(ray(0,1.55,0,-10,0,0)==Target.LOCKER_1,"normalised direction");
        System.out.println("Shared cabin permissions, landed access and physical fixture rays passed.");
    }
}
