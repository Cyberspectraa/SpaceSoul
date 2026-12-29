package com.cyberspectraa.spacesoul.client;

import java.util.ArrayList;
import java.util.List;

/** Bake the visible boundary of overlapping cuboids once. Static solids share a
 * clipping domain; animated assemblies only clip against their own members.
 * Coplanar exposed details have deterministic last-part priority. No depth bias,
 * extra geometry in the cockpit or per-frame CSG. */
final class NomadMesh {
    static final double EPS=0.00005;
    record V(double x,double y,double z){
        V add(V b){return new V(x+b.x,y+b.y,z+b.z);}
        V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
        V mul(double n){return new V(x*n,y*n,z*n);}
        double dot(V b){return x*b.x+y*b.y+z*b.z;}
        V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
    }
    record Plane(V n,double d){double side(V v){return n.dot(v)-d;}}
    record Face(int group,int color,boolean glass,boolean emissive,V normal,List<V> vertices,List<V> uv){
        Face(int group,int color,boolean glass,boolean emissive,V normal,List<V> vertices){this(group,color,glass,emissive,normal,vertices,List.of());}
    }
    record Solid(int group,int domain,int index,NomadGeometry.Part part,Plane[] planes,V[][] faces,V min,V max){}
    private static final V[] NORMALS={new V(0,0,-1),new V(0,0,1),new V(-1,0,0),new V(1,0,0),new V(0,1,0),new V(0,-1,0)};
    private static V rotate(V v,KestrelGeometry.Cube c){
        double a=Math.toRadians(c.rx()),s=Math.sin(a),n=Math.cos(a);
        v=new V(v.x,v.y*n-v.z*s,v.y*s+v.z*n);
        a=Math.toRadians(c.ry());s=Math.sin(a);n=Math.cos(a);
        v=new V(v.x*n+v.z*s,v.y,-v.x*s+v.z*n);
        a=Math.toRadians(c.rz());s=Math.sin(a);n=Math.cos(a);
        return new V(v.x*n-v.y*s,v.x*s+v.y*n,v.z);
    }
    private static V point(double x,double y,double z,KestrelGeometry.Cube c){
        V pivot=new V(c.px(),c.py(),c.pz());return rotate(new V(x,y,z).sub(pivot),c).add(pivot);
    }
    private static Solid solid(int group,int domain,int index,NomadGeometry.Part part){
        var c=part.cube();
        double x=c.x0(),y=c.y0(),z=c.z0(),X=c.x1(),Y=c.y1(),Z=c.z1();
        V a=point(x,y,z,c),b=point(X,y,z,c),d=point(X,Y,z,c),e=point(x,Y,z,c),
          A=point(x,y,Z,c),B=point(X,y,Z,c),D=point(X,Y,Z,c),E=point(x,Y,Z,c);
        V[][] faces={{b,a,e,d},{A,B,D,E},{a,A,E,e},{B,b,d,D},{E,D,d,e},{a,b,B,A}};
        Plane[] planes=new Plane[6];
        for(int i=0;i<6;i++){V normal=rotate(NORMALS[i],c);planes[i]=new Plane(normal,normal.dot(faces[i][0]));}
        V min=new V(Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY),max=min.mul(-1);
        for(V v:new V[]{a,b,d,e,A,B,D,E}){
            min=new V(Math.min(min.x,v.x),Math.min(min.y,v.y),Math.min(min.z,v.z));
            max=new V(Math.max(max.x,v.x),Math.max(max.y,v.y),Math.max(max.z,v.z));
        }
        return new Solid(group,domain,index,part,planes,faces,min,max);
    }
    private static boolean overlaps(Solid a,Solid b){
        return a.min.x<=b.max.x+EPS&&a.max.x>=b.min.x-EPS&&a.min.y<=b.max.y+EPS&&a.max.y>=b.min.y-EPS&&a.min.z<=b.max.z+EPS&&a.max.z>=b.min.z-EPS;
    }
    static double area(List<V> p){
        if(p.size()<3)return 0;V sum=new V(0,0,0),o=p.get(0);
        for(int i=1;i+1<p.size();i++)sum=sum.add(p.get(i).sub(o).cross(p.get(i+1).sub(o)));
        return Math.sqrt(sum.dot(sum))*.5;
    }
    private static List<V> half(List<V> poly,Plane plane,boolean inside){
        List<V> out=new ArrayList<>();
        if(poly.isEmpty())return out;
        V a=poly.get(poly.size()-1);double da=plane.side(a)-EPS;boolean ia=inside?da<=0:da>=0;
        for(V b:poly){
            double db=plane.side(b)-EPS;boolean ib=inside?db<=0:db>=0;
            if(ia!=ib){double t=da/(da-db);out.add(a.add(b.sub(a).mul(t)));}
            if(ib)out.add(b);
            a=b;da=db;ia=ib;
        }
        return out;
    }
    private static void subtract(List<V> poly,Solid blocker,List<List<V>> output){
        List<V> rest=poly;
        for(Plane plane:blocker.planes){
            if(rest.size()<3)return;
            // Points entirely on or inside a plane are not an exterior fragment.
            boolean exterior=false;
            for(V v:rest)if(plane.side(v)>EPS){exterior=true;break;}
            if(exterior){
                List<V> outside=half(rest,plane,false);
                if(area(outside)>EPS)output.add(outside);
            }
            rest=half(rest,plane,true);
        }
        // Remaining polygon is inside the blocker: drop it.
    }
    static List<Face> bake(NomadGeometry.Group[] groups){
        List<Solid> solids=new ArrayList<>();int index=0;
        for(int g=0;g<groups.length;g++)for(var part:groups[g].parts())
            solids.add(solid(g,groups[g].kind()==0?-1:g,index++,part));
        List<Face> output=new ArrayList<>();
        for(Solid a:solids)for(int i=0;i<6;i++){
            Plane own=a.planes[i];List<List<V>> fragments=new ArrayList<>();
            fragments.add(List.of(a.faces[i]));
            for(Solid b:solids){
                if(b==a||a.domain!=b.domain||!overlaps(a,b)||!a.part.glass()&&b.part.glass())continue;
                // Retain the later decorative surface when two outward planes coincide.
                if(a.part.glass()==b.part.glass()&&b.index<a.index){
                    boolean same=false;for(Plane q:b.planes)if(own.n.dot(q.n)>1-1e-9&&Math.abs(own.d-q.d)<EPS){same=true;break;}
                    if(same)continue;
                }
                List<List<V>> next=new ArrayList<>();
                for(List<V> fragment:fragments)subtract(fragment,b,next);
                fragments=next;if(fragments.isEmpty())break;
            }
            for(List<V> polygon:fragments)if(area(polygon)>EPS)
                output.add(new Face(a.group,a.part.cube().color(),a.part.glass(),a.part.emissive(),own.n,List.copyOf(polygon)));
        }
        return List.copyOf(output);
    }
    private NomadMesh(){}
}
