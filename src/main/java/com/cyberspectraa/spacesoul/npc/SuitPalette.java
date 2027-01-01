package com.cyberspectraa.spacesoul.npc;
/** Original suit pixels; preserve alpha and dark hardware, tint only cloth/accent.
 * NativeImage channel order is ABGR. */
public final class SuitPalette {
    private static final int[] CLOTH={0xd4d2c9,0xa8b3a7,0xc5b397};
    private static final int[] ACCENT={0x8296a9,0x9b825a,0x83988a};
    public static int recolor(int abgr,int variant){
        return recolorRgb(abgr,CLOTH[Math.floorMod(variant,3)],ACCENT[Math.floorMod(variant,3)]);
    }
    public static int recolorRgb(int abgr,int cloth,int trim){
        int a=abgr>>>24,r=abgr&255,g=abgr>>>8&255,b=abgr>>>16&255;
        int max=Math.max(r,Math.max(g,b));
        if(a==0||max<78)return abgr;
        boolean accent=b-r>10&&b-g>7;
        int color=accent?trim:cloth;
        // Keep the supplied shading; do not replace whole faces with flat color.
        double lum=(r*.2126+g*.7152+b*.0722)/(accent?155:185);
        int R=Math.min(255,(int)Math.round((color>>16&255)*lum)),G=Math.min(255,(int)Math.round((color>>8&255)*lum)),B=Math.min(255,(int)Math.round((color&255)*lum));
        return a<<24|B<<16|G<<8|R;
    }
    /** Slim 3+4+3+4 arm strips to vanilla wide 4+4+4+4 strip.
     * Side faces are not stretched. Duplicate one column of the narrow faces. */
    public static int sideSource(int x){
        if(x<4)return x;
        if(x<8)return 4+Math.min(2,(x-4)*3/4);
        if(x<12)return x-1;
        return 11+Math.min(2,(x-12)*3/4);
    }
    public static int capSource(int x){return x<4?Math.min(2,x*3/4):3+Math.min(2,(x-4)*3/4);}
    private SuitPalette(){}
}
