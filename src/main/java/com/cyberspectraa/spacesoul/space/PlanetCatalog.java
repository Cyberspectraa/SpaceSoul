package com.cyberspectraa.spacesoul.space;

import net.minecraft.world.phys.Vec3;

/**
 * JPL approximate orbital elements and secular rates, table 1 (1800–2050).
 * Model day zero is J2000 for planetary positions, not the actual real date.
 * Source: https://ssd.jpl.nasa.gov/planets/approx_pos.html
 * Radii and rotation periods: https://ssd.jpl.nasa.gov/planets/phys_par.html
 */
public enum PlanetCatalog {
    MERCURY(2439.4,58.6462,.034,0xaaa29a,
        .38709927,.20563593,7.00497902,252.25032350,77.45779628,48.33076593,
        .00000037,.00001906,-.00594749,149472.67411175,.16047689,-.12534081),
    VENUS(6051.8,-243.018,2.64,0xf6d7a0,
        .72333566,.00677672,3.39467605,181.97909950,131.60246718,76.67984255,
        .00000390,-.00004107,-.00078890,58517.81538729,.00268329,-.27769418),
    EARTH(6371, .99726968,23.44,0x6799da,
        1.00000261,.01671123,-.00001531,100.46457166,102.93768193,0,
        .00000562,-.00004392,-.01294668,35999.37244981,.32327364,0),
    MARS(3389.5,1.02595676,25.19,0xd78d60,
        1.52371034,.09339410,1.84969142,-4.55343205,-23.94362959,49.55953891,
        .00001847,.00007882,-.00813131,19140.30268499,.44441088,-.29257343),
    JUPITER(69911,.41354,3.13,0xdcc8ae,
        5.20288700,.04838624,1.30439695,34.39644051,14.72847983,100.47390909,
        -.00011607,-.00013253,-.00183714,3034.74612775,.21252668,.20469106),
    SATURN(58232,.44401,26.73,0xe0cca1,
        9.53667594,.05386179,2.48599187,49.95424423,92.59887831,113.66242448,
        -.00125060,-.00050991,.00193609,1222.49362201,-.41897216,-.28867794),
    URANUS(25362,-.71833,82.23,0x97d4d8,
        19.18916464,.04725744,.77263783,313.23810451,170.95427630,74.01692503,
        -.00196176,-.00004397,-.00242939,428.48202785,.40805281,.04240589),
    NEPTUNE(24622,.67125,28.32,0x789dd3,
        30.06992276,.00859048,1.77004347,-55.12002969,44.96476227,131.78422574,
        .00026291,.00005105,.00035372,218.45945325,-.32241464,-.00508664);

    public static final double AU_METRES=149597870700.0;
    public final double halfEdge, rotationDays, tilt;
    public final int tint;
    private final double[] elements, rates;

    PlanetCatalog(double radiusKm,double rotationDays,double tiltDegrees,int tint,
                  double a,double e,double i,double l,double peri,double node,
                  double da,double de,double di,double dl,double dp,double dn) {
        this.halfEdge=radiusKm*1000;
        this.rotationDays=rotationDays;
        this.tilt=Math.toRadians(tiltDegrees);
        this.tint=tint;
        elements=new double[]{a,e,i,l,peri,node};
        rates=new double[]{da,de,di,dl,dp,dn};
    }

    public String id(){return name().toLowerCase(java.util.Locale.ROOT);}

    public Vec3 heliocentric(double days) {
        // Keep the secular elements within the published validity range.
        // Outside it, continue the mean longitude with frozen shape/orientation.
        double t=days/36525.0, bounded=Math.max(-2.0,Math.min(.499, t));
        double a=(elements[0]+rates[0]*bounded)*AU_METRES*SolarSystem.PLANET_ORBIT_SCALE;
        double e=elements[1]+rates[1]*bounded;
        double i=Math.toRadians(elements[2]+rates[2]*bounded);
        double peri=elements[4]+rates[4]*bounded;
        double node=Math.toRadians(elements[5]+rates[5]*bounded);
        double w=Math.toRadians(peri-Math.toDegrees(node));
        double m=Math.toRadians(Math.IEEEremainder(elements[3]+rates[3]*t-peri,360));
        double anomaly=m;
        for(int n=0;n<8;n++) anomaly-=(anomaly-e*Math.sin(anomaly)-m)/(1-e*Math.cos(anomaly));
        double x=a*(Math.cos(anomaly)-e), z=a*Math.sqrt(1-e*e)*Math.sin(anomaly);
        double p=x*Math.cos(w)-z*Math.sin(w), q=x*Math.sin(w)+z*Math.cos(w);
        double ex=p*Math.cos(node)-q*Math.cos(i)*Math.sin(node);
        double ey=p*Math.sin(node)+q*Math.cos(i)*Math.cos(node);
        double ez=q*Math.sin(i);
        // Ecliptic north maps to Minecraft +Y, increasing longitude to -Z.
        return new Vec3(ex,ez,-ey);
    }

    public Vec3 center(long ticks,float partial) {
        if(this==EARTH)return EarthPlanet.CENTER;
        double day=SolarSystem.days(ticks,partial);
        return EarthPlanet.CENTER.add(heliocentric(day).subtract(EARTH.heliocentric(day)));
    }

    public SolarSystem.Frame frame(long ticks,float partial){
        double angle=Math.IEEEremainder(2*Math.PI*SolarSystem.days(ticks,partial)/rotationDays,2*Math.PI);
        double ca=Math.cos(angle),sa=Math.sin(angle),ct=Math.cos(tilt),st=Math.sin(tilt);
        return new SolarSystem.Frame(new Vec3(ca,sa*st,-sa*ct),new Vec3(0,ct,st),new Vec3(sa,-ca*st,ca*ct));
    }
}
