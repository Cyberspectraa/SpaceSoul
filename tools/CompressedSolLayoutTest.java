import com.cyberspectraa.spacesoul.space.CompressedSolLayout;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.*;
import java.util.*;
public final class CompressedSolLayoutTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] args){
        var bodies=CompressedSolLayout.BODIES;Set<String> ids=new HashSet<>();
        check(bodies.size()==20,"twenty destinations");
        int routes=0,detours=0;
        for(var a:bodies){
            check(ids.add(a.id()),"unique id");
            if(!a.parent().isEmpty())check(CompressedSolLayout.body(a.parent())!=null,"parent exists");
            check(CompressedSolLayout.inside(a.center(),a.half()+CompressedSolLayout.SAFETY),"body fits "+a.id());
            for(var b:bodies)if(a!=b)check(Math.max(Math.abs(a.center().x()-b.center().x()),Math.abs(a.center().z()-b.center().z()))>a.half()+b.half()+2*CompressedSolLayout.SAFETY,"body overlap");
            for(int lane=0;lane<32;lane++){
                Point start=CompressedSolLayout.arrival(a,lane);
                check(CompressedSolLayout.clear(start,start),"clear launch "+a.id()+"/"+lane);
                check(CompressedSolLayout.gap(a,start)>CompressedSolLayout.ENTRY,"arrival outside entry");
                for(var b:bodies)if(a!=b){
                    var path=CompressedSolLayout.route(b,start);
                    check(!path.isEmpty(),"route "+a.id()+" -> "+b.id()+"/"+lane);
                    Point previous=start;
                    for(var point:path){check(CompressedSolLayout.clear(previous,point),"swept path");previous=point;}
                    check(CompressedSolLayout.gap(b,previous)<=CompressedSolLayout.ENTRY,"entry range");
                    routes++;if(path.size()>1)detours++;
                }
            }
        }
        var sun=CompressedSolLayout.body("sun");
        check(!CompressedSolLayout.clear(new Point(-1000,256,0),new Point(1000,256,0)),"swept Sun crossing");
        check(CompressedSolLayout.clear(new Point(-1000,800,0),new Point(1000,800,0)),"clear high lane");
        check(!CompressedSolLayout.clear(new Point(0,850,0),new Point(0,900,0)),"vertical boundary");
        for(int i=1;i<=5;i++)check(CompressedSolLayout.speed(true,true,i)>CompressedSolLayout.speed(false,true,i)&&CompressedSolLayout.speed(true,false,i)<CompressedSolLayout.speed(true,true,i),"class speed");
        System.out.println("Compressed Sol: 20 bodies, 640 arrival points, "+routes+" swept routes ("+detours+" detours) passed.");
    }
}
