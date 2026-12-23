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
    private static RegistryObject<Block> block(String id,float hardness,SoundType sound,boolean tool){
        RegistryObject<Block> block=BLOCKS.register(id,()->{
            var p=BlockBehaviour.Properties.of().strength(hardness,hardness*3).sound(sound);
            if(tool)p.requiresCorrectToolForDrops();
            return new Block(p);
        });
        ITEMS.add(SoulItems.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties())));
        return block;
    }
    @SubscribeEvent public static void tab(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS))for(var item:ITEMS)e.accept(item.get());
    }
}
