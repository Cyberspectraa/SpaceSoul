import com.cyberspectraa.spacesoul.item.RockPhysics;
import com.cyberspectraa.spacesoul.space.WorldHazards;
public class PhysicsWeatherTest {
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        require(RockPhysics.Kind.SKIPPING.skips==8&&RockPhysics.Kind.PEBBLE.skips==0&&RockPhysics.Kind.HEAVY.skips==0,"only flat stone skips");
        require(RockPhysics.Kind.SKIPPING.speed>RockPhysics.Kind.PEBBLE.speed&&RockPhysics.Kind.PEBBLE.speed>RockPhysics.Kind.HEAVY.speed,"throw speed roles");
        require(RockPhysics.Kind.HEAVY.damage>RockPhysics.Kind.PEBBLE.damage&&RockPhysics.Kind.SKIPPING.damage==0,"impact roles");
        require(RockPhysics.gravity(0)==0,"space zero gravity");
        require(Math.abs(RockPhysics.gravity(.165)/RockPhysics.gravity(1)-.165)<1e-9,"Moon gravity ratio");
        require(RockPhysics.gravity(2.53)>RockPhysics.gravity(1),"Jupiter gravity");
        for(double g:new double[]{0,.00025,.165,.38,1,2.53})for(double v:new double[]{0,.001,.05,.1,.2,.4,1}){
            double bounce=RockPhysics.rebound(v,g);
            require(bounce>=0&&bounce<=v,"bounce must lose energy");
        }
        for(String id:new String[]{"earth","mars","venus","moon","io","titan","enceladus","jupiter","space"}){
            double previous=0,max=0;boolean clear=false;
            for(long tick=0;tick<40000;tick++){
                var sample=WorldHazards.sample(id,tick,0);
                double s=sample.strength();max=Math.max(max,s);clear|=s==0;
                require(s>=0&&s<=1,"strength bounds");
                if(tick>0)require(Math.abs(s-previous)<.02,"weather jump: "+id+" at "+tick);
                require(sample.event()!=WorldHazards.Event.NONE||s==0,"clear intensity");previous=s;
            }
            require(clear,"no clear interval: "+id);
            require(id.equals("earth")?max==0:max>.99,"no full event: "+id);
        }
        System.out.println("Rock gravity, rebound energy and weather transition tests passed.");
    }
}
