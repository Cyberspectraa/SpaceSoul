package com.cyberspectraa.spacesoul.ship;
/** Two-sided segment/triangle intersection. Parameter is 0..1, infinity means miss. */
public final class HullRay {
    public record V(double x,double y,double z){
        public V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
        public V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        public double dot(V b){return x*b.x+y*b.y+z*b.z;}
    }
    public static double triangle(V start,V end,V a,V b,V c){
        V direction=end.sub(start),u=b.sub(a),v=c.sub(a),p=direction.cross(v);
        double det=u.dot(p);if(Math.abs(det)<1e-9)return Double.POSITIVE_INFINITY;
        V t=start.sub(a),q=t.cross(u);double x=t.dot(p)/det,y=direction.dot(q)/det,d=v.dot(q)/det;
        return x>=-1e-7&&y>=-1e-7&&x+y<=1+1e-7&&d>=0&&d<=1?d:Double.POSITIVE_INFINITY;
    }
    private HullRay(){}
}
