package com.cyberspectraa.spacesoul.npc;
import java.util.*;
/** Stable UUID-selected appearance adapted from CyberNpc. */
public record PilotAppearance(boolean slim,int tone,int eyes,int hair,int uniform){
    private static final String[] TONES={"pale","medium","mediumdark","tan","tanmedium","tandark","dark"};
    private static final int[] RGB={0xF2C1B2,0xA46D33,0x79462A,0xFCC19D,0xDEA27B,0xC08359,0x5F3A1F};
    private static final String[] EYES={"low","middle","high"};
    private static final String[] HAIR={"bowlcut","center_parted_short","dreadlocks","shaggy","steve","wavy_long"};
    public static PilotAppearance of(UUID id){
        Random r=new Random(id.getMostSignificantBits()^Long.rotateLeft(id.getLeastSignificantBits(),23));
        return new PilotAppearance(r.nextBoolean(),r.nextInt(7),r.nextInt(3),r.nextInt(6),r.nextInt(3));
    }
    public String base(){return "base/"+(slim?"female":"male")+"/"+TONES[tone]+".png";}
    public String eyeLayer(){return "eyes/"+EYES[eyes]+".png";}
    public String hairLayer(){return "hair/brown/"+HAIR[hair]+".png";}
    public int rgb(){return RGB[tone];}
    public String key(){return (slim?"slim":"wide")+"_"+tone+"_"+eyes+"_"+hair+"_"+uniform;}
}
