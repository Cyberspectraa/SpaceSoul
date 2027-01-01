import com.cyberspectraa.spacesoul.ship.NavPolicy;
public final class NavPolicyTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        for(int code=-100;code<=160;code++){
            boolean valid=code>=0&&code<60;
            check((NavPolicy.index(code)>=0)==valid,"button bounds");
            for(boolean busy:new boolean[]{false,true})for(boolean settled:new boolean[]{false,true})
            for(boolean solid:new boolean[]{false,true})for(boolean range:new boolean[]{false,true}){
                boolean expected=code==60||valid&&!busy&&settled&&(code<40||solid&&range);
                check(NavPolicy.allowed(code,busy,settled,solid,range)==expected,"button permission "+code);
            }
        }
        for(int i=0;i<20;i++)for(int action=0;action<3;action++){
            int code=action*20+i;check(NavPolicy.action(code)==action&&NavPolicy.index(code)==i,"round trip");
        }
        double[] p={14,-29};
        for(int i=0;i<4;i++){p=NavPolicy.rotate(p[0],p[1],1);check(p[0]*p[0]+p[1]*p[1]==1037,"rotation distance");}
        check(p[0]==14&&p[1]==-29,"full turn");
        check(NavPolicy.rotate(3,4,-1)[0]==4&&NavPolicy.rotate(3,4,-1)[1]==-3,"negative turn");
        System.out.println("CRT navigation: 4176 command combinations, 60 command codes and discrete rotation passed.");
    }
}
