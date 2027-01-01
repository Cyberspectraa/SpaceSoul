package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.space.*;
import com.cyberspectraa.spacesoul.flight.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
/** View adapter: the test dimension never uses old astronomical offsets. */
final class NavigationSpace {
    static boolean compressed(){return CompressedSol.is(Minecraft.getInstance().level);}
    static Vec3 center(String id,long day,float partial){return compressed()?CompressedSol.center(id):SolarSystem.bodyCenter(id,day,partial);}
    static double half(String id){return compressed()?CompressedSol.half(id):SolarSystem.half(id);}
    static Vec3 offset(Vec3 legacy){return compressed()?Vec3.ZERO:legacy;}
    static double gap(String id,Vec3 pos,long day,float partial){return compressed()?CompressedSol.gap(id,pos):AstroFlight.surfaceDistance(id,pos,day,partial);}
    static double entry(String id){return compressed()?CompressedSolLayout.ENTRY:NaturalTravel.entryRange(id);}
    private NavigationSpace(){}
}
