import com.cyberspectraa.spacesoul.npc.PilotAppearance;
import java.util.*;
public class PilotAppearanceTest {
    public static void main(String[] args){
        Set<String> keys=new HashSet<>();Random r=new Random(20261231);
        for(int i=0;i<10000;i++){
            UUID id=new UUID(r.nextLong(),r.nextLong());var a=PilotAppearance.of(id);
            if(!a.equals(PilotAppearance.of(id))||a.tone()<0||a.tone()>6||a.eyes()>2||a.hair()>5||a.uniform()>2)throw new AssertionError("Appearance");
            keys.add(a.key());
        }
        if(keys.size()<700||keys.size()>756)throw new AssertionError("Expected broad bounded variety: "+keys.size());
        System.out.println("Human appearance: "+keys.size()+" deterministic combinations.");
    }
}
