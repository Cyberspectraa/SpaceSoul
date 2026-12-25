package com.cyberspectraa.spacesoul.space;

/** Artistic atmosphere zones, not a physical model of stellar or giant-planet interiors. */
public final class InteriorProfile {
    public record Palette(int upper,int middle,int deep,int highlight,int shadow){}
    public static Palette palette(String id){
        return switch(id){
            case "jupiter" -> new Palette(0xdac7aa,0x9d6347,0x44251d,0xf6e7cb,0x59372b);
            case "saturn" -> new Palette(0xe5d3a8,0xa99261,0x594b39,0xffe9bd,0x726043);
            case "uranus" -> new Palette(0x9bd2d3,0x538f9b,0x234955,0xd2f1e9,0x315966);
            case "neptune" -> new Palette(0x91b6df,0x456caa,0x1d2c5e,0xc0d9ff,0x263d78);
            case "sun" -> new Palette(0xf8be65,0xe66b20,0x902d12,0xfff1bb,0x9c3611);
            default -> new Palette(0x999999,0x777777,0x333333,0xdddddd,0x555555);
        };
    }
    public static double depth(double y){return Math.max(0,Math.min(1,(320-y)/300));}
    public static double smooth(double t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
    public static int blend(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));
        int c=0;for(int shift:new int[]{16,8,0})c|=(int)Math.round(((a>>shift)&255)*(1-t)+((b>>shift)&255)*t)<<shift;
        return c;
    }
    public static int color(String id,double y){
        Palette p=palette(id);double d=depth(y);
        return d<.5?blend(p.upper,p.middle,smooth(d*2)):blend(p.middle,p.deep,smooth(d*2-1));
    }
    private InteriorProfile(){}
}
