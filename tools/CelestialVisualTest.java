import com.cyberspectraa.spacesoul.space.CelestialDetail;
import com.cyberspectraa.spacesoul.space.CloseBodyGeometry;
import com.cyberspectraa.spacesoul.space.GalacticSky;

public final class CelestialVisualTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    private static int luminance(int c){return ((c>>16)&255)+((c>>8)&255)+(c&255);}
    public static void main(String[] args){
        double focal=CelestialDetail.focalPixels(1080,1.5);
        check(focal==810,"projection and framebuffer height");
        check(CelestialDetail.focalPixels(2160,1.5)==2*focal,"higher screen resolution");
        check(CelestialDetail.focalPixels(0,Double.NaN)==500,"fallback projection");
        double previous=0;int lastGrid=0;
        for(int i=0;i<=200;i++){
            double distance=1e12*Math.pow(10,-i/25.0);
            double px=CelestialDetail.diameterPixels(6371000,distance,focal);
            int grid=CelestialDetail.grid(px);
            check(Double.isFinite(px)&&px>=previous-1e-8&&px<=16000,"monotonic apparent size");
            check(grid>=lastGrid&&grid<=48,"bounded monotonic mesh detail");
            previous=px;lastGrid=grid;
        }
        check(CelestialDetail.unresolved(.8)&&!CelestialDetail.unresolved(2),"point threshold");
        for(double gap:new double[]{1e-10,1e-8,1e-5,.001,.05,.11,.12,.8,3}){
            for(double eye:new double[]{-1.2,-1,-.97,-.1,0,.71,1,1.2,8}){
                for(int grid:new int[]{1,4,8,16,24,40,48}){
                    double[] a=CelestialDetail.axis(grid,eye,gap);
                    check(a.length>=2&&a.length<=CelestialDetail.MAX_AXIS,"axis budget");
                    check(a[0]==-1&&a[a.length-1]==1,"exact cube boundaries");
                    for(int i=1;i<a.length;i++)check(a[i]>a[i-1],"ordered distinct cuts");
                    // Interior face points must be the first ray intersection. Exact boundary
                    // cuts are checked above; the slab solver has strict edge-rounding rules.
                    for(double cut:a){
                        double x=Math.max(-.999,Math.min(.999,cut));
                        double dx=x-eye,dy=-.37,dz=1-(1+gap);
                        double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
                        double t=CloseBodyGeometry.hit(eye,.37,1+gap,dx/length,dy/length,dz/length);
                        check(t>=0&&Math.abs(t-length)<Math.max(1e-6,length*1e-4),"projected face ray");
                    }
                }
            }
        }
        check(CelestialDetail.light(-1,-1)<.06,"night side");
        check(CelestialDetail.light(1,1)>.99,"lit side");
        check(CelestialDetail.light(.5,1)>CelestialDetail.light(.5,-1),"face shading");
        double norm=Math.sqrt(.28*.28+.83*.83+.48*.48);
        double px=.28/norm,py=.83/norm,pz=.48/norm;
        double coreX=-.48/Math.hypot(.28,.48),coreZ=.28/Math.hypot(.28,.48);
        check(GalacticSky.band(px,py,pz)<1e-12,"dark galactic pole");
        check(GalacticSky.band(coreX,0,coreZ)>.999,"galactic plane");
        check(luminance(GalacticSky.color(coreX,0,coreZ))>luminance(GalacticSky.color(px,py,pz)),"brighter galactic band");
        for(int i=0;i<1000;i++){
            double a=i*.731,z=Math.sin(i*1.3),x=Math.cos(a)*Math.sqrt(1-z*z),y=Math.sin(a)*Math.sqrt(1-z*z);
            int c=GalacticSky.color(x,y,z);
            check(c==GalacticSky.color(x,y,z),"deterministic sky");
            check(c>=0&&c<=0xffffff,"RGB range");
            check(c==GalacticSky.color(x*8,y*8,z*8),"direction-only sky");
        }
        System.out.println("Celestial detail, exact face rays, lighting and deterministic sky tests passed.");
    }
}
