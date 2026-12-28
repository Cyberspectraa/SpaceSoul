import com.cyberspectraa.spacesoul.ship.RadioFilter;
public final class RadioFilterTest {
    private static double rms(short[] a){double p=0;for(short s:a)p+=(double)s*s;return Math.sqrt(p/a.length);}
    private static double tone(double hz){RadioFilter f=new RadioFilter();short[] p=new short[960];double val=0;
        for(int frame=0;frame<20;frame++){
            for(int i=0;i<p.length;i++)p[i]=(short)(10000*Math.sin(2*Math.PI*hz*(frame*p.length+i)/48000));
            int activity=f.apply(p);if(activity<0||activity>100)throw new AssertionError("activity bound");val=rms(p);
        }
        return val;
    }
    public static void main(String[] args){
        RadioFilter f=new RadioFilter();short[] silence=new short[960];
        if(f.apply(silence)!=0||rms(silence)!=0)throw new AssertionError("silent input");
        double voice=tone(1000),bass=tone(80),high=tone(15000);
        if(!(voice>bass*2&&voice>high*2&&voice>1500))throw new AssertionError("radio band shape");
        System.out.println("Radio filter silence, activity and speech-band response passed.");
    }
}
