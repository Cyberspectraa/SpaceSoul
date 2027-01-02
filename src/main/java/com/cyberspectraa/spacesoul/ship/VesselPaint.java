package com.cyberspectraa.spacesoul.ship;
import java.util.UUID;
/** Two palette indices, 0 means unmodified factory texture. */
public final class VesselPaint {
    public static final int COUNT=8;
    private static final int[] PRIMARY={0xffffff,0xd4d5cf,0x626b70,0xb9a68b,0x78866d,0x708a9d,0x995c4b,0xd58b48};
    private static final int[] ACCENT={0xffffff,0x4e8baa,0xd88a3d,0xbcb8a1,0x535c62,0x995c4b,0x78866d,0xc0a85e};
    private static final String[] PRIMARY_NAMES={"Factory","Ivory","Graphite","Sand","Olive","Slate","Rust","Rescue"};
    private static final String[] ACCENT_NAMES={"Factory","Blue","Orange","Cream","Graphite","Rust","Olive","Yellow"};
    public static boolean validIndex(int index){return index>=0&&index<COUNT;}
    public static boolean valid(int scheme){return scheme>=0&&scheme<COUNT*COUNT;}
    public static int clean(int scheme){return valid(scheme)?scheme:0;}
    public static int pack(int primary,int accent){if(!validIndex(primary)||!validIndex(accent))throw new IllegalArgumentException("Invalid paint");return primary*COUNT+accent;}
    public static int primary(int scheme){return clean(scheme)/COUNT;}
    public static int accent(int scheme){return clean(scheme)%COUNT;}
    public static int rgb(boolean secondary,int index){return (secondary?ACCENT:PRIMARY)[validIndex(index)?index:0];}
    public static String name(boolean secondary,int index){return (secondary?ACCENT_NAMES:PRIMARY_NAMES)[validIndex(index)?index:0];}
    public static boolean mayApply(boolean ownedPilot,boolean available,boolean settled,int scheme){return ownedPilot&&available&&settled&&valid(scheme);}
    public static int npc(UUID vessel){
        long n=vessel.getMostSignificantBits()^Long.rotateLeft(vessel.getLeastSignificantBits(),29);
        n=(n^(n>>>30))*0xbf58476d1ce4e5b9L;n=(n^(n>>>27))*0x94d049bb133111ebL;n^=n>>>31;
        return pack(1+Math.floorMod(n,7),1+Math.floorMod(n>>>32,7));
    }
    private static double luminance(int r,int g,int b){return .2126*r+.7152*g+.0722*b;}
    /** NativeImage ABGR pixel to neutral luminance, retaining alpha and fine texel detail. */
    public static int neutral(int abgr,int originalRgb){
        double base=luminance((originalRgb>>>16)&255,(originalRgb>>>8)&255,originalRgb&255);
        int v=(int)Math.round(255*luminance(abgr&255,(abgr>>>8)&255,(abgr>>>16)&255)/Math.max(20,base));
        v=Math.min(255,Math.max(0,v));return (abgr&0xff000000)|v<<16|v<<8|v;
    }
    private VesselPaint(){}
}
