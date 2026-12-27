package com.cyberspectraa.spacesoul.ship;
/** Player-scale cabin envelope, in model units (16 = 1m). */
public final class KestrelFit {
    public static final double FLOOR=17,ROOF=51,INNER_WIDTH=22,INNER_LENGTH=36;
    public static final double RIDER_Y=19.0/16,RIDER_Z=25.0/16;
    public static final double PLAYER_WIDTH=.6,PLAYER_HEIGHT=1.8,PLAYER_EYE=1.62;
    public static boolean fits(double width,double height){return width>0&&height>0&&width*16<INNER_WIDTH&&(RIDER_Y+height)*16<ROOF;}
    private KestrelFit(){}
}
