import com.cyberspectraa.spacesoul.space.CompressedSolLayout;
import com.cyberspectraa.spacesoul.space.CompressedSolLayout.*;
import java.util.*;
public final class CompressedSolLayoutTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] args){
        var bodies=CompressedSolLayout.BODIES;Set<String> ids=new HashSet<>();
        check(bodies.size()==20,"twenty destinations");
        check(CompressedSolLayout.SAFETY==16&&CompressedSolLayout.APPROACH==24&&CompressedSolLayout.ENTRY==42&&CompressedSolLayout.DEPARTURE==48,"closer approach and departure");
        int routes=0,detours=0;
        for(var a:bodies){
            check(ids.add(a.id()),"unique id");
            if(!a.parent().isEmpty())check(CompressedSolLayout.body(a.parent())!=null,"parent exists");
            check(CompressedSolLayout.inside(a.center(),a.half()+CompressedSolLayout.SAFETY),"body fits "+a.id());
            for(var b:bodies)if(a!=b)check(Math.max(Math.abs(a.center().x()-b.center().x()),Math.abs(a.center().z()-b.center().z()))>a.half()+b.half()+2*CompressedSolLayout.SAFETY,"body overlap");
            for(int lane=0;lane<32;lane++){
                Point start=CompressedSolLayout.arrival(a,lane);
                check(CompressedSolLayout.clear(start,start),"clear launch "+a.id()+"/"+lane);
                check(CompressedSolLayout.gap(a,start)>CompressedSolLayout.ENTRY&&CompressedSolLayout.gap(a,start)<=CompressedSolLayout.DEPARTURE*Math.sqrt(2)+.001,"arrival outside entry but close to cube");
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
        for(int yaw=-360;yaw<=360;yaw+=15){
            double rad=Math.toRadians(yaw);Point right=CompressedSolLayout.right(yaw);
            Point forward=new Point(-Math.sin(rad),0,Math.cos(rad));
            check(Math.abs(right.x()*forward.x()+right.z()*forward.z())<1e-9,"orthogonal strafe");
            check(Math.abs(right.x()+forward.z())<1e-9&&Math.abs(right.z()-forward.x())<1e-9,"right-handed Minecraft strafe");
        }
        check(CompressedSolLayout.right(0).x()<-0.99&&CompressedSolLayout.right(90).z()<-0.99,"cardinal D direction");
        for(var b:bodies){
            Point at=b.center().add(new Point(b.half()+CompressedSolLayout.SAFETY+1,0,0)),into=new Point(-1,0,0);
            check(CompressedSolLayout.blockingBody(at,at.add(into.scale(2)))==b,"approach boundary "+b.id());
            check(CompressedSolLayout.entryIntent(b,at,into,1,0,0)==!b.id().equals("sun"),"deliberate approach "+b.id());
            check(!CompressedSolLayout.entryIntent(b,at,into,0,1,0)&&!CompressedSolLayout.entryIntent(b,at,into,1,0,1)&&!CompressedSolLayout.entryIntent(b,at,into.scale(-1),1,0,0),"no strafe, vertical or outward auto entry");
            check(!CompressedSolLayout.entryIntent(b,CompressedSolLayout.arrival(b,0),into,1,0,0),"no distant entry");
        }
        Point origin=new Point(10,256,20);
        for(double speed:new double[]{.1,1,3,5}){
            Point ahead=CompressedSolLayout.lookAhead(origin,new Point(speed,0,0));
            check(ahead.x()-origin.x()>=24&&ahead.x()-origin.x()<=48&&ahead.z()==origin.z(),"bounded lookahead");
        }
        check(CompressedSolLayout.lookAhead(origin,new Point(0,5,0)).equals(origin),"vertical needs no extra horizontal chunks");
        var sun=CompressedSolLayout.body("sun");
        check(!CompressedSolLayout.clear(new Point(-1000,256,0),new Point(1000,256,0)),"swept Sun crossing");
        check(CompressedSolLayout.clear(new Point(-1000,800,0),new Point(1000,800,0)),"clear high lane");
        check(!CompressedSolLayout.clear(new Point(0,850,0),new Point(0,900,0)),"vertical boundary");
        for(int i=1;i<=5;i++)check(CompressedSolLayout.speed(true,true,i)>CompressedSolLayout.speed(false,true,i)&&CompressedSolLayout.speed(true,false,i)<CompressedSolLayout.speed(true,true,i),"class speed");
        System.out.println("Compressed Sol: 20 bodies, 640 arrival points, "+routes+" swept routes ("+detours+" detours) passed.");
    }
}
