package com.cyberspectraa.spacesoul.space;

/** Real-world reference anchor, not a second local flight coordinate system.
 * Galactic-plane frame: centre at origin, +X from Galactic Centre toward Sol.
 * Rounded nominal distance; exact vertical position and frame transforms are future work.
 */
public record GalacticAddress(String galaxy,String region,String system,double xLy,double yLy,double zLy) {
    public static final GalacticAddress SOL=new GalacticAddress("Milky Way","Orion Spur","Solar System",26000,0,0);
    public double radiusLy(){return Math.hypot(xLy,zLy);}
    public String display(){return galaxy+" / "+region+" / "+system;}
}
