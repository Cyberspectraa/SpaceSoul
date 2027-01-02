import com.cyberspectraa.spacesoul.ship.SolJourneyPolicy;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.Point;
import java.util.*;
public final class SolJourneyPolicyTest {
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        int routes=0,segments=0,steps=0;
        var bodies=CompressedSolLayout.BODIES.stream().filter(b->!Set.of("sun","jupiter","saturn","uranus","neptune").contains(b.id())).toList();
        for(var source:bodies)for(int lane=0;lane<32;lane++)for(var target:bodies){
            if(source==target)continue;
            Point start=CompressedSolLayout.arrival(source,lane);
            var path=SolJourneyPolicy.route(target.id(),start);
            check(SolJourneyPolicy.valid(path),"unsafe route "+source.id()+" -> "+target.id());
            check(path.get(0).equals(start),"source");
            check(CompressedSolLayout.gap(target,path.get(path.size()-1))<=CompressedSolLayout.ENTRY,"arrival shell");
            double total=SolJourneyPolicy.length(path);
            check(total>0&&Double.isFinite(total),"route length");
            routes++;
            double d=0;
            for(int i=1;i<path.size();i++){
                double n=path.get(i).subtract(path.get(i-1)).length();
                double mid=d+n*.5;
                double next=SolJourneyPolicy.advance(path,mid,SolJourneyPolicy.speed(true));
                check(CompressedSolLayout.clear(SolJourneyPolicy.at(path,mid),SolJourneyPolicy.at(path,next)),"physical step");
                double corner=SolJourneyPolicy.advance(path,d+n-.1,3.2);
                check(Math.abs(corner-(d+n))<1e-5,"no corner cutting");
                d+=n;segments++;steps+=2;
            }
            double virtual=SolJourneyPolicy.offscreen(path,0,10,true);
            check(Math.abs(virtual-Math.min(total,32))<1e-8,"offscreen advancement");
            check(SolJourneyPolicy.offscreen(path,virtual,0,true)==virtual,"reload no progress jump");
            check(SolJourneyPolicy.offscreen(path,0,Long.MAX_VALUE,false)<=440.000001,"bounded catchup");
            check(SolJourneyPolicy.at(path,total+500).subtract(path.get(path.size()-1)).length()<1e-7,"clamp destination");
            check(SolJourneyPolicy.finished(path,total),"finish");
        }
        check(SolJourneyPolicy.route("invalid",new Point(0,0,0)).isEmpty(),"unknown destination");
        check(!SolJourneyPolicy.valid(List.of(new Point(0,256,0),new Point(1000,256,0))),"reject solar crossing");
        check(!SolJourneyPolicy.materialize(27*27)&&SolJourneyPolicy.materialize(28*28)&&SolJourneyPolicy.materialize(128*128)&&!SolJourneyPolicy.materialize(129*129),"observer bounds");
        for(int i=0;i<10000;i++){long delay=SolJourneyPolicy.layover(new UUID(0,i),i);check(delay>=1200&&delay<=2400,"layover bounds");}
        System.out.println("Sol NPC routes: "+routes+" routes, "+segments+" safe segments, "+steps+" physical step checks, bounded offscreen progress and layovers passed.");
    }
}
