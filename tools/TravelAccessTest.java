import com.cyberspectraa.spacesoul.flight.TravelAccess;
import com.cyberspectraa.spacesoul.space.AtlasProjection;
public final class TravelAccessTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        check(TravelAccess.permitted(false,false,false,true),"survival ship pilot without Core");
        check(!TravelAccess.permitted(false,false,false,false),"no unearned personal flight");
        check(TravelAccess.permitted(true,false,false,false),"Core personal flight");
        check(TravelAccess.permitted(false,true,false,false)&&TravelAccess.permitted(false,false,true,false),"creative and spectator permissions");
        double previous=-1;
        for(int d=0;d<=26000;d+=100){double radius=AtlasProjection.compressedRadial(d,26000);check(radius>previous&&radius<=1,"monotonic compressed radius");check(radius>=d/26000.0-1e-12,"inner system spread");previous=radius;}
        for(int i=-180;i<=180;i++){double tilt=AtlasProjection.mapTilt(Math.toRadians(i));check(Math.sin(tilt)>.75,"no edge-on collapse");}
        for(int x=-50;x<=350;x++)check(AtlasProjection.labelX(x,50,10,300)>=10&&AtlasProjection.labelX(x,50,10,300)+50<=300,"label within panel");
        System.out.println("Travel access, compressed atlas spread, tilt and label bounds passed.");
    }
}
