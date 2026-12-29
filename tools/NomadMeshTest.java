package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.ship.NomadFit;
import com.cyberspectraa.spacesoul.ship.KestrelPhysics;

public final class NomadMeshTest {
    static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    static NomadGeometry.Part box(float x,float X,int color){
        return new NomadGeometry.Part(new KestrelGeometry.Cube(x,0,0,X,1,1,0,0,0,0,0,0,color),false,false);
    }
    static double area(NomadGeometry.Part... parts){
        return NomadMesh.bake(new NomadGeometry.Group[]{new NomadGeometry.Group(0,0,0,0,parts)})
                .stream().mapToDouble(f->NomadMesh.area(f.vertices())).sum();
    }
    public static void main(String[] args){
        check(Math.abs(area(box(0,1,1))-6)<.001,"single cube");
        check(Math.abs(area(box(0,1,1),box(1,2,2))-10)<.002,"remove internal touching faces");
        check(Math.abs(area(box(0,1,1),box(0,1,2))-6)<.002,"duplicate coplanar faces");
        check(Math.abs(area(box(0,1,1),box(.5f,1.5f,2))-8)<.002,"partial overlapping solids");
        var mesh=NomadMesh.bake(NomadGeometry.GROUPS);
        check(!mesh.isEmpty()&&mesh.size()<20000,"bounded cached mesh");
        check(mesh.stream().anyMatch(NomadMesh.Face::glass),"glazing retained");
        for(var face:mesh){
            check(NomadMesh.area(face.vertices())>0,"valid polygon");
            for(var v:face.vertices())check(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z()),"finite vertex");
        }
        check(NomadFit.fits(.6,1.8)&&!NomadFit.fits(1.4,1.8)&&!NomadFit.fits(.6,2.5),"pilot fit");
        check(NomadFit.RIDER_Y*16+12-NomadFit.SEAT_TOP>=0&&NomadFit.RIDER_Y*16+12-NomadFit.SEAT_TOP<3,"seat clearance");
        check(NomadFit.rampTarget(false,true,false)==1&&NomadFit.rampTarget(true,true,false)==0,"ramp operating environment");
        check(NomadFit.rampTarget(false,true,true)==0&&!NomadFit.canLift(.2),"occupied ramp interlock");
        double ramp=1;for(int i=0;i<20;i++)ramp=KestrelPhysics.approach(ramp,0,.065);
        check(NomadFit.canLift(ramp),"ramp closes before lift");
        System.out.println("Nomad mesh union, "+mesh.size()+" historical mesh polygons, active seat and ramp policy passed.");
    }
}
