import com.cyberspectraa.spacesoul.space.AtlasProjection;
public class AtlasProjectionTest{
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] args){
        double range=7.7e11;
        double[] distances={0,5.79e9,1.082e10,1.496e10,2.279e10,7.785e10,1.434e11,2.872e11,4.495e11,5.906e11};
        double old=-1;
        for(double d:distances){double n=AtlasProjection.radial(d,range);check(n>old&&n<=1,"monotonic radius");old=n;}
        check(AtlasProjection.radial(0,range)==0,"center fixed");
        check(AtlasProjection.radial(range,range)==1,"range fixed");
        check(AtlasProjection.fit(10,2,100)==10,"unobstructed model");
        check(AtlasProjection.fit(10,2,20)*2*2<=20,"separate model bounds");
        check(AtlasProjection.fit(10,3,0)>0,"coincident models remain selectable");
        System.out.println("Atlas radial spacing and adaptive sizing passed.");
    }
}
