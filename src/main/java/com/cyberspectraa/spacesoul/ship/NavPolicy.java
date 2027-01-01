package com.cyberspectraa.spacesoul.ship;
/** Shared CRT command and projection policy. No travel math or world mutation. */
public final class NavPolicy {
    public static final int TARGET=0, GUIDE=1, LAND=2, CANCEL=60, COUNT=20;
    public static int action(int button){return button>=0&&button<CANCEL?button/COUNT:-1;}
    public static int index(int button){return button>=0&&button<CANCEL?button%COUNT:-1;}
    public static boolean allowed(int button,boolean busy,boolean settled,boolean landable,boolean inRange){
        if(button==CANCEL)return true;
        if(busy||!settled)return false;
        return switch(action(button)){case TARGET,GUIDE->true;case LAND->landable&&inRange;default->false;};
    }
    public static double[] rotate(double x,double z,int turns){
        return switch(Math.floorMod(turns,4)){case 1->new double[]{-z,x};case 2->new double[]{-x,-z};case 3->new double[]{z,-x};default->new double[]{x,z};};
    }
    private NavPolicy(){}
}
