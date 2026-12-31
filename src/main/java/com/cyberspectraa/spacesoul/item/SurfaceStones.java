package com.cyberspectraa.spacesoul.item;
import com.cyberspectraa.spacesoul.block.LunarBlocks;
import com.cyberspectraa.spacesoul.block.LooseStoneBlock;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.RegistryObject;
import java.util.ArrayList;
import java.util.List;

/** Seven palettes, shared throwable behavior; existing spacesoul:rock remains a skipping stone. */
public final class SurfaceStones {
    private static final List<RegistryObject<Item>> ITEMS=new ArrayList<>();
    public static final String[] PALETTES={"earth","moon","mercury","mars","europa","titan","io"};
    static{
        for(String palette:PALETTES){
            for(RockPhysics.Kind kind:RockPhysics.Kind.values()){
                if(palette.equals("earth")&&kind==RockPhysics.Kind.SKIPPING)continue;
                String id=(palette.equals("earth")?"":palette+"_")+(switch(kind){case SKIPPING->"skipping_stone";case PEBBLE->"pebble";case HEAVY->"surface_rock";});
                ITEMS.add(SoulItems.ITEMS.register(id,()->new SkippingRock(new Item.Properties(),kind)));
            }
            for(boolean large:new boolean[]{false,true}){
                String id=palette+(large?"_loose_rock":"_loose_pebbles");
                LunarBlocks.BLOCKS.register(id,()->new LooseStoneBlock(large));
            }
        }
    }
    public static void init(){}
    public static void accept(CreativeModeTab.Output out){for(var item:ITEMS)out.accept(item.get());}
    private SurfaceStones(){}
}
