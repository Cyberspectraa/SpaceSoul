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
import net.minecraftforge.registries.*;
import java.util.List;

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
    public static final RegistryObject<Item> RAW_ILMENITE=ITEMS.register("raw_ilmenite",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> KESTREL=ITEMS.register("kestrel",()->new com.cyberspectraa.spacesoul.ship.KestrelItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WAYFARER=ITEMS.register("wayfarer",()->new com.cyberspectraa.spacesoul.ship.KestrelItem(new Item.Properties().stacksTo(1),true));
    public static final RegistryObject<Item> SWIFT=ITEMS.register("swift",()->new com.cyberspectraa.spacesoul.ship.KestrelItem(new Item.Properties().stacksTo(1),3));
    public static final RegistryObject<Item> NOMAD=ITEMS.register("nomad",()->new com.cyberspectraa.spacesoul.ship.KestrelItem(new Item.Properties().stacksTo(1),2));
    private SoulItems(){}
}
