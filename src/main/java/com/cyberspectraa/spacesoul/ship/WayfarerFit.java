package com.cyberspectraa.spacesoul.ship;
/** Seat coordinates derived from the approved S2 cabin. Vanilla riding model
 * has the hip approximately 12 model units above the entity origin. */
public final class WayfarerFit {
    public static final double FLOOR=16,ROOF=47,WIDTH=25;
    public static final double RIDER_Y=10.0/16,RIDER_Z=19.0/16;
    public static boolean fits(double width,double height){
        return width>0&&height>0&&width*16<WIDTH&&(RIDER_Y+height)*16<ROOF;
    }
    public static double gearTarget(boolean space,boolean ground,double clearance,int vertical){
        return space?0:ground||clearance<5||vertical<0&&clearance<12?1:0;
    }
    public static double exhaustTarget(boolean space,boolean ground,boolean piloted,boolean moving,int vertical,double gravity){
        if(space)return piloted&&moving?.85:0;
        if(ground&&vertical<=0)return 0;
        if(!piloted)return .20;
        return Math.min(1,.24+.38*Math.max(0,gravity)+(moving?.18:0)+(vertical>0?.27:0));
    }
    private WayfarerFit(){}
}
