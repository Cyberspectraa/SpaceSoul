import com.cyberspectraa.spacesoul.ship.VesselIdentity;
import java.util.UUID;
public final class VesselIdentityTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        var a=new VesselIdentity.Ledger();UUID owner=UUID.randomUUID(),other=UUID.randomUUID(),ship=UUID.randomUUID();
        check(a.serial(ship)==1&&a.serial(ship)==1,"stable identity");
        for(int i=2;i<=10001;i++)check(a.serial(new UUID(1,i))==i,"unique serial");
        var b=new VesselIdentity.Ledger();a.entries().forEach(b::restore);b.retainCounter(a.next());
        check(b.serial(ship)==1&&b.serial(new UUID(2,1))==10002,"reload continuity");
        try{b.restore(other,1);throw new AssertionError("duplicate accepted");}catch(IllegalArgumentException expected){}
        check(VesselIdentity.registration(42).equals("SS-0042")&&VesselIdentity.registration(10001).equals("SS-10001"),"format");
        check("Dust Runner".equals(VesselIdentity.cleanName(" Dust Runner "))&&"".equals(VesselIdentity.cleanName("")),"valid and reset");
        for(String invalid:new String[]{"bad\nname","§aName","/command","012345678901234567890"})check(VesselIdentity.cleanName(invalid)==null,"reject invalid name");
        check(VesselIdentity.mayRename(owner,owner,ship,ship,true),"owner pilot allowed");
        check(!VesselIdentity.mayRename(owner,other,ship,ship,true)&&!VesselIdentity.mayRename(owner,owner,ship,other,true)&&!VesselIdentity.mayRename(owner,owner,ship,ship,false),"authorization and stale request");
        System.out.println("Vessel identity: 10,001 unique registrations, reload continuity, validation and permissions passed.");
    }
}
