package com.cyberspectraa.spacesoul.ship;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.function.Predicate;

/** Narrow-phase selection from the same R2 model faces as the renderer.
 * Keep the conservative entity bounds for tracking, flight and collision. */
public final class ShipPicking {
    private record Triangle(HullRay.V a,HullRay.V b,HullRay.V c){}
    private record Group(Vec3 pivot,int kind,int index,AABB bounds,List<Triangle> triangles){}
    private static final class Models{
        static final List<Group> SWIFT=load("swift"),NOMAD=load("nomad");
    }
    private static Vec3 vec(JsonArray a){return new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private static HullRay.V v(Vec3 a){return new HullRay.V(a.x,a.y,a.z);}
    private static List<Group> load(String name){
        try(var stream=ShipPicking.class.getResourceAsStream("/assets/spacesoul/ships/"+name+"_rebuild.json");
            var repair=ShipPicking.class.getResourceAsStream("/assets/spacesoul/ships/"+name+"_surface_repairs.json")){
            if(stream==null||repair==null)throw new IOException("Missing hull");
            var arr=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonArray();
            var patches=JsonParser.parseReader(new InputStreamReader(repair,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("patches");
            List<Group> result=new ArrayList<>();
            for(var entry:arr){
                var g=entry.getAsJsonObject();String group=g.get("name").getAsString();Map<Integer,Double> fixes=new HashMap<>();
                if(patches.has(group))for(var raw:patches.getAsJsonArray(group)){var pair=raw.getAsJsonArray();fixes.put(pair.get(0).getAsInt(),pair.get(1).getAsDouble());}
                List<Triangle> triangles=new ArrayList<>();AABB bounds=null;int index=0;
                for(var raw:g.getAsJsonArray("faces")){
                    Double fix=fixes.get(index++);if(fix!=null&&fix==0)continue;
                    var face=raw.getAsJsonArray();Vec3 normal=vec(face.get(3).getAsJsonArray());List<Vec3> points=new ArrayList<>();
                    for(var pt:face.get(4).getAsJsonArray()){
                        Vec3 p=vec(pt.getAsJsonArray()).add(normal.scale(fix==null?0:fix));
                        points.add(p);AABB box=new AABB(p.x,p.y,p.z,p.x,p.y,p.z);
                        bounds=bounds==null?box:bounds.minmax(box);
                    }
                    for(int i=1;i<points.size()-1;i++)triangles.add(new Triangle(v(points.get(0)),v(points.get(i)),v(points.get(i+1))));
                }
                if(bounds!=null)result.add(new Group(vec(g.getAsJsonArray("pivot")),g.get("kind").getAsInt(),g.get("index").getAsInt(),bounds.inflate(.01),List.copyOf(triangles)));
            }
            return List.copyOf(result);
        }catch(IOException e){throw new IllegalStateException("Ship pick geometry "+name,e);}
    }
    private static Vec3 rx(Vec3 v,double angle){double a=Math.toRadians(angle),c=Math.cos(a),s=Math.sin(a);return new Vec3(v.x,v.y*c-v.z*s,v.y*s+v.z*c);}
    private static Vec3 rz(Vec3 v,double angle){double a=Math.toRadians(angle),c=Math.cos(a),s=Math.sin(a);return new Vec3(v.x*c-v.y*s,v.x*s+v.y*c,v.z);}
    private static Vec3 local(KestrelEntity ship,Vec3 pos,boolean inside){
        Vec3 p=NomadInterior.local(ship,pos).scale(16);
        Vec3 eye=new Vec3(0,(ship.swift()?SwiftFit.EYE_Y:NomadHelm.EYE_Y)*16,(ship.swift()?SwiftFit.EYE_Z:NomadHelm.EYE_Z)*16);
        p=rx(p.subtract(eye),ship.hullPitch()).add(eye);
        Vec3 bank=new Vec3(0,21,0);return rz(p.subtract(bank),inside?0:-ship.cabinBank()).add(bank);
    }
    private static Vec3 inverseGroup(KestrelEntity s,Group g,Vec3 p,boolean inside){
        Vec3 v=p.subtract(g.pivot());
        v=switch(g.kind()){
            case 1->rx(v,s.pickTilt());
            case 2->new Vec3(v.x,v.y/SwiftFit.gearScale(s.pickGear()),v.z);
            case 3->rx(v,-(s.swift()?SwiftFit.CANOPY_ANGLE:NomadRamp.ANGLE)*s.pickRamp());
            case 5->rz(v,-65*s.pickLocker(g.index()));
            case 6->rx(v,22*s.pickExhaust());
            case 8->rz(v,65*s.pickLocker(0));
            case 7->rx(rz(v,inside?0:-s.cabinBank()*1.5),-Math.max(-18,Math.min(18,s.hullPitch()*.3)));
            default->v;
        };
        return v.add(g.pivot());
    }
    public static Vec3 hit(KestrelEntity ship,Vec3 start,Vec3 end,Entity viewer){
        boolean inside=viewer instanceof Player player&&(ship.hasPassenger(player)||ship.cabinMember(player));
        Vec3 a=local(ship,start,inside),b=local(ship,end,inside);double best=Double.POSITIVE_INFINITY;
        for(Group g:ship.swift()?Models.SWIFT:Models.NOMAD){
            Vec3 from=inverseGroup(ship,g,a,inside),to=inverseGroup(ship,g,b,inside);
            if(!g.bounds().contains(from)&&g.bounds().clip(from,to).isEmpty())continue;
            HullRay.V x=v(from),y=v(to);
            for(Triangle t:g.triangles())best=Math.min(best,HullRay.triangle(x,y,t.a(),t.b(),t.c()));
        }
        return Double.isFinite(best)?start.lerp(end,best):null;
    }
    public static boolean reachable(KestrelEntity ship,Player p){
        double reach=p.getEntityReach();if(!Double.isFinite(reach)||reach<=0)return false;
        Vec3 start=p.getEyePosition(),end=start.add(p.getLookAngle().scale(Math.min(32,reach+.25)));
        Vec3 at=hit(ship,start,end,p);if(at==null)return false;
        var block=p.level().clip(new ClipContext(start,at,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        return block.getType()==HitResult.Type.MISS||start.distanceToSqr(block.getLocation())+.0025>=start.distanceToSqr(at);
    }
    public static EntityHitResult pick(Entity viewer,Vec3 start,Vec3 end,AABB query,Predicate<Entity> filter,double max){
        // Vanilla handles all ordinary entities. Only modern hulls use the narrow phase.
        EntityHitResult best=ProjectileUtil.getEntityHitResult(viewer,start,end,query,e->filter.test(e)&&!(e instanceof KestrelEntity s&&s.modern()),max);
        double distance=best==null?max:Math.min(max,start.distanceToSqr(best.getLocation()));
        for(Entity e:viewer.level().getEntities(viewer,query.inflate(9),filter)){
            if(!(e instanceof KestrelEntity ship)||!ship.modern()||viewer.getRootVehicle()==ship)continue;
            if(!ship.getBoundingBox().contains(start)&&ship.getBoundingBox().inflate(.3).clip(start,end).isEmpty())continue;
            Vec3 at=hit(ship,start,end,viewer);if(at==null)continue;
            double d=start.distanceToSqr(at);if(d<distance){distance=d;best=new EntityHitResult(ship,at);}
        }
        return best;
    }
    private ShipPicking(){}
}
