import com.cyberspectraa.spacesoul.flight.TrafficPolicy;
import java.util.*;
public class TrafficPolicyTest {
    static TrafficPolicy.Point p(double x,double y,double z){return new TrafficPolicy.Point(x,y,z);}
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        var i=new TrafficPolicy.Index();var self=new UUID(0,1);var origin=p(1e13-1,0,-1);
        var near=new TrafficPolicy.Entry(new UUID(0,2),p(1e13+10,0,-1),p(2000,0,0));
        i.add(near);i.add(new TrafficPolicy.Entry(self,origin,p(0,0,0)));
        i.add(new TrafficPolicy.Entry(new UUID(0,3),p(1e13+5,0,0),p(0,0,0)));
        i.add(new TrafficPolicy.Entry(new UUID(0,4),p(1e13+300,0,0),p(2000,0,0)));
        check(i.near(self,origin,p(0,0,0)).equals(List.of(near)),"seam, self, same-frame, distance");
        for(int n=0;n<100;n++)i.add(new TrafficPolicy.Entry(new UUID(1,n),p(1e13+20+n,0,0),p(2000,0,0)));
        var contacts=i.near(self,origin,p(0,0,0));check(contacts.size()==12&&contacts.get(0).equals(near),"bounded nearest");
        check(TrafficPolicy.cell(p(-.1,-256.1,-256)).equals(new TrafficPolicy.Cell(-1,-2,-1)),"negative grid");
        System.out.println("Traffic index: astronomical seam, independent offsets, nearest cap and duplicate representation checks passed.");
    }
}
