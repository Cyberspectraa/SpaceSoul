import com.cyberspectraa.spacesoul.ship.VesselPaint;
import java.util.*;
public final class VesselPaintTest{
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(int p=0;p<8;p++)for(int a=0;a<8;a++){
            int code=VesselPaint.pack(p,a);check(VesselPaint.valid(code)&&VesselPaint.primary(code)==p&&VesselPaint.accent(code)==a,"palette round trip");
        }
        for(int code=-100;code<=100;code++)for(int flags=0;flags<8;flags++){
            boolean owner=(flags&1)!=0,available=(flags&2)!=0,settled=(flags&4)!=0;
            check(VesselPaint.mayApply(owner,available,settled,code)==(flags==7&&code>=0&&code<64),"paint permission");
        }
        check(VesselPaint.clean(-1)==0&&VesselPaint.clean(64)==0&&VesselPaint.clean(Integer.MAX_VALUE)==0,"invalid saved palette");
        Set<Integer> choices=new HashSet<>();
        for(int i=0;i<10000;i++){
            UUID id=new UUID(0x123456789abcdef0L,i);
            int n=VesselPaint.npc(id);
            check(n==VesselPaint.npc(UUID.fromString(id.toString()))&&VesselPaint.primary(n)>0&&VesselPaint.accent(n)>0,"persistent NPC scheme");
            choices.add(n);
        }
        check(choices.size()==49,"NPC palette coverage");
        int previous=-1;for(int v=0;v<=255;v++){
            int neutral=VesselPaint.neutral(0x80_000000|v<<16|v<<8|v,0xc2c0b3);
            check(neutral>>>24==128&&((neutral>>16)&255)==(neutral&255)&&((neutral>>8)&255)==(neutral&255),"alpha and neutral channels");
            check((neutral&255)>=previous,"texture luminance monotonic");previous=neutral&255;
        }
        check(VesselPaint.neutral(0xff000000,0xc2c0b3)==0xff000000,"black");
        System.out.println("Vessel paint: 64 schemes, 1608 permission cases, 10000 stable NPC assignments, 49 NPC schemes and pixel luminance passed.");
    }
}
