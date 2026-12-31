import com.cyberspectraa.spacesoul.npc.SuitPalette;
public final class SuitPaletteTest{
    public static void main(String[] args){
        for(int v=0;v<3;v++){
            for(int c=0;c<78;c++){
                int p=0xff000000|c<<16|c<<8|c;
                if(SuitPalette.recolor(p,v)!=p)throw new AssertionError("Black changed");
            }
            if(SuitPalette.recolor(0x00123456,v)!=0x00123456)throw new AssertionError("Alpha");
            if(SuitPalette.recolor(0xffb8b5b5,v)>>>24!=255)throw new AssertionError("Opaque");
        }
        if(SuitPalette.recolor(0xffc5c0bd,0)==SuitPalette.recolor(0xffc5c0bd,1))throw new AssertionError("Palette");
        for(int x=0;x<16;x++)if(SuitPalette.sideSource(x)<0||SuitPalette.sideSource(x)>13)throw new AssertionError("Arm UV");
        for(int x=0;x<8;x++)if(SuitPalette.capSource(x)<0||SuitPalette.capSource(x)>5)throw new AssertionError("Cap UV");
        System.out.println("Suit palette: dark pixels and transparency retained, recolours and arm UVs passed.");
    }
}
