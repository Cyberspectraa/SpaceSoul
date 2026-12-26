package com.cyberspectraa.spacesoul.space;
/** One shared reserve, with server-owned consumption and recovery. */
public final class OxygenReserve {
    public static final int MAX=24000;
    public static int tick(int charge,boolean breathable,boolean core){
        int delta=breathable?120:core?-1:-20;
        return Math.max(0,Math.min(MAX,charge+delta));
    }
    public static int refill(int charge){return Math.min(MAX,Math.max(0,charge)+6000);}
    private OxygenReserve(){}
}
