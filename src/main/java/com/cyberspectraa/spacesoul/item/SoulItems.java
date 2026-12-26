package com.cyberspectraa.spacesoul.item;

import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.ChatFormatting;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;
import java.util.List;

@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class SoulItems {
    public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,SpaceSoul.MOD_ID);
    public static final RegistryObject<Item> SOUL_CORE=ITEMS.register("soul_core",()->new Item(
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)){
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
            ItemStack stack=player.getItemInHand(hand);
            if(!player.isShiftKeyDown())return InteractionResultHolder.pass(stack);
            if(player instanceof ServerPlayer server){
                try{
                    if(SpaceTravel.SPACE.equals(level.dimension()))SpaceTravel.leave(server.createCommandSourceStack());
                    else SpaceTravel.enter(server.createCommandSourceStack());
                    player.getCooldowns().addCooldown(this,20);
                }catch(com.mojang.brigadier.exceptions.CommandSyntaxException ignored){return InteractionResultHolder.fail(stack);}
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
        @Override public boolean isFoil(ItemStack stack){return true;}
        @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
            tooltip.add(Component.translatable("item.spacesoul.soul_core.desc").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("item.spacesoul.soul_core.controls").withStyle(ChatFormatting.GRAY));
        }
    });
    public static final RegistryObject<Item> TITANIUM_INGOT=ITEMS.register("titanium_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROCK=ITEMS.register("rock",()->new SkippingRock(new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_CANISTER=ITEMS.register("oxygen_canister",()->new OxygenCanister(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ATMOSPHERE_DISC=ITEMS.register("atmosphere_disc",()->new AtmosphereDisc(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    private SoulItems(){}
    @SubscribeEvent public static void creativeTab(BuildCreativeModeTabContentsEvent event){
        if(event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)){event.accept(SOUL_CORE.get());event.accept(ATMOSPHERE_DISC.get());}
        if(event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)){event.accept(TITANIUM_INGOT.get());event.accept(ROCK.get());}
    }
}
