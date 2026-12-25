package com.cyberspectraa.spacesoul.block;
import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.item.SoulItems;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.*;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class LunarBlocks {
    public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,SpaceSoul.MOD_ID);
    private static final List<RegistryObject<Item>> ITEMS=new ArrayList<>();
    public static final RegistryObject<Block> REGOLITH=block("lunar_regolith",.6f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> DUST=block("lunar_dust",.5f,SoundType.SAND,false);
    public static final RegistryObject<Block> STONE=block("lunar_stone",1.6f,SoundType.STONE,true);
    public static final RegistryObject<Block> BASALT=block("lunar_basalt",2f,SoundType.BASALT,true);
    public static final RegistryObject<Block> BRECCIA=block("lunar_breccia",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> POLISHED=block("polished_lunar_stone",1.6f,SoundType.STONE,true);
    public static final RegistryObject<Block> BRICKS=block("lunar_bricks",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> MERCURIAN_REGOLITH=block("mercurian_regolith",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> MERCURIAN_STONE=block("mercurian_stone",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> MERCURIAN_METALLIC_ROCK=block("mercurian_metallic_rock",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> MERCURIAN_GOLD_ORE=block("mercurian_gold_ore",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> POLISHED_MERCURIAN_STONE=block("polished_mercurian_stone",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> VENUSIAN_ASH=block("venusian_ash",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> VENUSIAN_BASALT=block("venusian_basalt",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> VENUSIAN_SULFUR_ROCK=block("venusian_sulfur_rock",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> VENUSIAN_COPPER_ORE=block("venusian_copper_ore",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> POLISHED_VENUSIAN_BASALT=block("polished_venusian_basalt",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> MARTIAN_REGOLITH=block("martian_regolith",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> MARTIAN_SANDSTONE=block("martian_sandstone",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> MARTIAN_HEMATITE=block("martian_hematite",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> MARTIAN_IRON_ORE=block("martian_iron_ore",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> POLISHED_MARTIAN_SANDSTONE=block("polished_martian_sandstone",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> LUNAR_ILMENITE_ORE=block("lunar_ilmenite_ore",2.2f,SoundType.STONE,true);
    public static final RegistryObject<Block> TITANIUM_BLOCK=block("titanium_block",2.2f,SoundType.METAL,true);
    public static final RegistryObject<Block> HABITAT_PANEL=block("habitat_panel",2.2f,SoundType.METAL,true);
    public static final RegistryObject<Block> HABITAT_FLOOR=block("habitat_floor",2.2f,SoundType.METAL,true);
    public static final RegistryObject<Block> HABITAT_LIGHT=block("habitat_light",2.2f,SoundType.METAL,true);
    public static final RegistryObject<Block> PHOBIAN_DUST=block("phobian_dust",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> PHOBIAN_BRECCIA=block("phobian_breccia",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> DEIMIAN_DUST=block("deimian_dust",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> DEIMIAN_STONE=block("deimian_stone",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> IONIAN_SULFUR=block("ionian_sulfur",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> IONIAN_BASALT=block("ionian_basalt",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> EUROPAN_ICE=block("europan_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> EUROPAN_BANDED_ICE=block("europan_banded_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> GANYMEDEAN_ICE=block("ganymedean_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> GANYMEDEAN_ROCK=block("ganymedean_rock",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> CALLISTAN_REGOLITH=block("callistan_regolith",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> CALLISTAN_BRECCIA=block("callistan_breccia",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> TITANIAN_SAND=block("titanian_sand",.65f,SoundType.GRAVEL,false);
    public static final RegistryObject<Block> TITANIAN_ICE=block("titanian_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> ENCELADAN_FROST=block("enceladan_frost",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> ENCELADAN_ICE=block("enceladan_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> TRITONIAN_NITROGEN_ICE=block("tritonian_nitrogen_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> TRITONIAN_ROCK=block("tritonian_rock",1.8f,SoundType.STONE,true);
    public static final RegistryObject<Block> PLUTONIAN_NITROGEN_ICE=block("plutonian_nitrogen_ice",1.8f,SoundType.GLASS,true);
    public static final RegistryObject<Block> PLUTONIAN_WATER_ICE=block("plutonian_water_ice",1.8f,SoundType.GLASS,true);
    private static RegistryObject<Block> block(String id,float hardness,SoundType sound,boolean tool){
        RegistryObject<Block> block=BLOCKS.register(id,()->{
            var p=BlockBehaviour.Properties.of().strength(hardness,hardness*3).sound(sound);
            if(tool)p.requiresCorrectToolForDrops();
            if(id.equals("habitat_light"))p.lightLevel(state->15);
            return new Block(p);
        });
        ITEMS.add(SoulItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties())));
        return block;
    }
    @SubscribeEvent public static void tab(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS))for(var item:ITEMS)e.accept(item.get());
    }
}
