package com.cyberspectraa.spacesoul.flight;
import java.util.*;
/** Spatial index for actual astronomical positions, independent of chunk allocation. */
public final class TrafficPolicy {
    public static final double RANGE=256;
    public static final int MAX_CONTACTS=12;
    public record Point(double x,double y,double z){
        public Point minus(Point b){return new Point(x-b.x,y-b.y,z-b.z);}
        public double lengthSquared(){return x*x+y*y+z*z;}
        public boolean finite(){return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z);}
    }
    public record Cell(long x,long y,long z){}
    public static Cell cell(Point p){if(!p.finite())throw new IllegalArgumentException("Invalid traffic coordinate");return new Cell((long)Math.floor(p.x/RANGE),(long)Math.floor(p.y/RANGE),(long)Math.floor(p.z/RANGE));}
    public record Entry(UUID id,Point position,Point offset){}
    public static final class Index{
        private final Map<Cell,List<Entry>> cells=new HashMap<>();
        public void add(Entry e){if(e.position.finite()&&e.offset.finite())cells.computeIfAbsent(cell(e.position),k->new ArrayList<>()).add(e);}
        public List<Entry> near(UUID self,Point position,Point offset){
            Cell c=cell(position);List<Entry> matches=new ArrayList<>();
            for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++)
                for(Entry e:cells.getOrDefault(new Cell(c.x+x,c.y+y,c.z+z),List.of()))
                    if(!e.id.equals(self)&&e.offset.minus(offset).lengthSquared()>.01&&e.position.minus(position).lengthSquared()<=RANGE*RANGE)matches.add(e);
            matches.sort(Comparator.comparingDouble((Entry e)->e.position.minus(position).lengthSquared()).thenComparing(Entry::id));
            return List.copyOf(matches.subList(0,Math.min(MAX_CONTACTS,matches.size())));
        }
    }
    private TrafficPolicy(){}
}
