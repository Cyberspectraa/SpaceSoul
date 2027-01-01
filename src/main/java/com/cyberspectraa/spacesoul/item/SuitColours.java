package com.cyberspectraa.spacesoul.item;
import net.minecraft.world.item.ItemStack;
public final class SuitColours {
    public static final int[] RGB={0xd4d2c9,0x8296a9,0xa8b3a7,0xc5b397,0xac6855,0xad985b,0x485a77,0x867997};
    public static final String[] NAMES={"White","Slate","Sage","Sand","Rust","Ochre","Navy","Purple"};
    public static int primary(ItemStack item){return item.hasTag()?Math.floorMod(item.getTag().getInt("SuitPrimary"),RGB.length):0;}
    public static int accent(ItemStack item){return item.hasTag()&&item.getTag().contains("SuitAccent")?Math.floorMod(item.getTag().getInt("SuitAccent"),RGB.length):1;}
    public static boolean valid(int index){return index>=0&&index<RGB.length;}
    private SuitColours(){}
}
