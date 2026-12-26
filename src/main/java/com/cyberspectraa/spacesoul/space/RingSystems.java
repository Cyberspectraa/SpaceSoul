package com.cyberspectraa.spacesoul.space;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Map;
/** Square equatorial bands, fitted inside their physical outer radial extent. */
public final class RingSystems {
    public record Band(double inner,double outer,int color,int alpha){}
    private static final Map<String,List<Band>> BANDS=Map.of(
        "jupiter",fit(69911000,new Band(92000000,122500000,0xb19b89,3),new Band(122500000,129000000,0xa89482,18),new Band(129000000,226000000,0x8b8074,2)),
        "saturn",fit(58232000,new Band(74500000,92000000,0xb6a98b,95),new Band(92000000,117500000,0xe2d1ad,185),new Band(117500000,122000000,0x655b4c,30),new Band(122000000,140220000,0xc8b38e,155)),
        "uranus",fit(25362000,new Band(38000000,39000000,0x8d9b9e,38),new Band(41800000,42200000,0x9ca9ac,72),new Band(44500000,44900000,0x9aa6a6,75),new Band(51000000,51500000,0xb5c0c0,125),new Band(66000000,98000000,0x688ca1,16)),
        "neptune",fit(24622000,new Band(41900000,43000000,0x8e8d99,32),new Band(53000000,53500000,0xa5a0a5,55),new Band(62000000,63200000,0xb0a6a0,80))
    );
    private static List<Band> fit(double half,Band... raw){
        double inner=raw[0].inner(),outer=raw[raw.length-1].outer();
        return java.util.Arrays.stream(raw).map(b->new Band(
            RingGeometry.squareEdge(b.inner(),inner,outer,half),
            RingGeometry.squareEdge(b.outer(),inner,outer,half),b.color(),b.alpha())).toList();
    }
    public static List<Band> bands(String id){return BANDS.getOrDefault(id,List.of());}
    public static Vec3 point(double radius,double t){
        int side=Math.min(3,(int)t);double u=(t-side)*2-1;
        return switch(side){case 0->new Vec3(radius,0,u*radius);case 1->new Vec3(-u*radius,0,radius);case 2->new Vec3(-radius,0,-u*radius);default->new Vec3(u*radius,0,-radius);};
    }
    private RingSystems(){}
}
