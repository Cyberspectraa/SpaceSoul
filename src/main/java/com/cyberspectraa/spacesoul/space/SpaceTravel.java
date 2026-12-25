package com.cyberspectraa.spacesoul.space;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID)
public final class SpaceTravel {
    public static final ResourceKey<Level> SPACE = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation(SpaceSoul.MOD_ID, "space"));
    public static final ResourceKey<Level> MOON=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(SpaceSoul.MOD_ID,"moon"));
    private static final String DATA = "spacesoul_travel";
    private static final double ENTRY_Y = 128.0;

    private SpaceTravel() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        var look=Commands.literal("look");
        var land=Commands.literal("land").then(Commands.literal("earth").executes(ctx->landSelected(ctx.getSource().getPlayerOrException(),"earth")));
        for(var surface:PlanetSurfaces.values())land.then(Commands.literal(surface.id).executes(ctx->landSelected(ctx.getSource().getPlayerOrException(),surface.id)));
        look.then(Commands.literal("sun").executes(ctx->look(ctx.getSource(),"sun")));
        look.then(Commands.literal("moon").executes(ctx->look(ctx.getSource(),"moon")));
        for(PlanetCatalog planet:PlanetCatalog.values()){
            String id=planet.id();
            look.then(Commands.literal(id).executes(ctx->look(ctx.getSource(),id)));
        }
        event.getDispatcher().register(Commands.literal("spacesoul")
                .then(Commands.literal("space").executes(context -> enter(context.getSource())))
                .then(Commands.literal("return").executes(context -> leave(context.getSource())))
                .then(land)
                .then(look));
    }

    public static int enter(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (inSpace(player)) {
            source.sendFailure(Component.literal("You are already in space."));
            return 0;
        }
        if(!SoulCoreFlight.canEnter(player)){
            source.sendFailure(Component.literal("Carry a Soul Core to enter space in Survival mode."));
            return 0;
        }
        ServerLevel destination = source.getServer().getLevel(SPACE);
        if (destination == null) {
            source.sendFailure(Component.literal("Space dimension is unavailable."));
            return 0;
        }
        PlanetSurfaces from=PlanetSurfaces.of(player.level().dimension());
        if(from==null&&!Level.OVERWORLD.equals(player.level().dimension())){source.sendFailure(Component.literal("Depart from Earth or a SpaceSoul surface."));return 0;}
        // Preserve the original departure point across a Moon visit.
        restoreFlight(player);
        CompoundTag data = new CompoundTag();
        data.putString("dimension", player.level().dimension().location().toString());
        data.putDouble("x", player.getX());
        data.putDouble("y", player.getY());
        data.putDouble("z", player.getZ());
        data.putFloat("yaw", player.getYRot());
        data.putFloat("pitch", player.getXRot());
        if(from==null||!player.getPersistentData().contains(DATA))player.getPersistentData().put(DATA, data);
        player.stopRiding();
        player.teleportTo(destination, 0.5, ENTRY_Y, 0.5, 0.0F, 0.0F);
        AstroFlight.clear(player);
        if(from!=null){
            long day=destination.getDayTime();
            Vec3 near=from.observer(day,0,200000);
            AstroFlight.place(player,near);AstroFlight.holdNear(player,from.id);AstroFlight.target(player,"earth");
        }
        SoulCoreFlight.arriveInSpace(player);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        source.sendSuccess(() -> Component.literal("Welcome to space! G guided travel, L land, V manual cosmic flight, B opens atlas, N selects target, M changes map. Use /spacesoul return to leave."), false);
        return 1;
    }

    private static int look(CommandSourceStack source,String body) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player=source.getPlayerOrException();
        boolean space=inSpace(player);
        PlanetSurfaces surface=PlanetSurfaces.of(player.level().dimension());
        if(!space&&surface==null&&!Level.OVERWORLD.equals(player.level().dimension())){
            source.sendFailure(Component.literal("Look commands work in space or on Earth."));
            return 0;
        }
        if(!space&&body.equals(surface==null?"earth":surface.id)){
            source.sendFailure(Component.literal("You are standing on this body."));
            return 0;
        }
        long day=player.level().getDayTime();
        Vec3 center=SolarSystem.bodyCenter(body,day,0);
        if(space)AstroFlight.target(player,body);
        Vec3 direction=space?center.subtract(player.getEyePosition().add(AstroFlight.offset(player))).normalize():
                surface!=null?surface.direction(center.subtract(surface.observer(day,0,0)),day,0).normalize():
                SolarSystem.surfaceDirection(center.subtract(SolarSystem.surfaceObserver(day,0)),day,0).normalize();
        double altitude=Math.toDegrees(Math.asin(Math.max(-1,Math.min(1,direction.y))));
        String phase=body.equals("moon")?String.format(java.util.Locale.ROOT,", illuminated %.0f%%",SolarSystem.moonIlluminatedFraction(day,0)*100):"";
        if(!space&&altitude<0){
            source.sendSuccess(()->Component.literal(String.format(java.util.Locale.ROOT,"%s is %.1f degrees below the horizon%s.",body,-altitude,phase)),false);
            return 1;
        }
        float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(direction.y,Math.hypot(direction.x,direction.z)));
        player.connection.teleport(player.getX(),player.getY(),player.getZ(),yaw,pitch);
        source.sendSuccess(()->Component.literal(String.format(java.util.Locale.ROOT,"Facing %s (altitude %.1f degrees%s).",body,altitude,phase)),false);
        return 1;
    }

    public static int landSelected(ServerPlayer p,String body){
        if(!inSpace(p)||!SoulCoreFlight.canEnter(p))return 0;
        PlanetSurfaces surface=PlanetSurfaces.named(body);
        if(surface==null&&!body.equals("earth")){p.displayClientMessage(Component.literal("This body has no solid landing destination."),true);return 0;}
        if(AstroFlight.surfaceDistance(body,AstroFlight.position(p),p.level().getDayTime(),0)>350000){
            p.displayClientMessage(Component.literal("Approach within 350 km of "+body+" before landing."),true);return 0;
        }
        if(body.equals("earth"))return returnToSurface(p,p.createCommandSourceStack(),true);
        ServerLevel destination=p.getServer().getLevel(surface.dimension);
        if(destination==null){p.displayClientMessage(Component.literal("Surface dimension unavailable."),true);return 0;}
        BlockPos pos=findLanding(p,destination,new BlockPos(0,0,0));
        if(pos==null){p.displayClientMessage(Component.literal("Landing site obstructed."),true);return 0;}
        SoulCoreFlight.stopForTravel(p);p.stopRiding();
        p.teleportTo(destination,pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        AstroFlight.clear(p);p.displayClientMessage(Component.literal("Landed on "+surface.title()+". Sneak-use the Soul Core to depart."),false);return 1;
    }

    public static int leave(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return returnToSurface(source.getPlayerOrException(), source, false);
    }

    private static int returnToSurface(ServerPlayer player, CommandSourceStack source, boolean earthLanding) {
        if (!inSpace(player)&&PlanetSurfaces.of(player.level().dimension())==null) {
            source.sendFailure(Component.literal("You are already on Earth or outside SpaceSoul."));
            return 0;
        }
        CompoundTag data = player.getPersistentData().getCompound(DATA);
        ResourceLocation id = ResourceLocation.tryParse(data.getString("dimension"));
        ServerLevel destination = id == null ? null : source.getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, id));
        double x = data.getDouble("x"), y = data.getDouble("y"), z = data.getDouble("z");
        float yaw = data.getFloat("yaw"), pitch = data.getFloat("pitch");
        // A missing or obstructed departure point falls back to the Overworld spawn area.
        if (destination == null || destination.dimension().equals(SPACE)
                || !destination.dimension().equals(Level.OVERWORLD)
                || !safeReturn(player, destination, x, y, z)) {
            destination = source.getServer().overworld();
            BlockPos spawn = destination.getSharedSpawnPos();
            BlockPos surface = findLanding(player,destination,spawn);
            if(surface==null){
                source.sendFailure(Component.literal("No safe Earth spawn found; ask an operator for help."));return 0;
            }
            x = surface.getX() + 0.5;
            y = Math.max(surface.getY(), destination.getMinBuildHeight() + 1);
            z = surface.getZ() + 0.5;
            if (!safeReturn(player, destination, x, y, z)) {
                source.sendFailure(Component.literal("Return location is obstructed. Ask an operator to teleport you to a safe location."));
                return 0;
            }
        }
        SoulCoreFlight.stopForTravel(player);
        player.stopRiding();
        player.teleportTo(destination, x, y, z, yaw, pitch);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        restoreFlight(player);
        player.getPersistentData().remove(DATA);
        AstroFlight.clear(player);
        SoulCoreFlight.update(player);
        source.sendSuccess(() -> Component.literal(earthLanding ? "Landed on Earth (Overworld)." : "Returned from space."), false);
        return 1;
    }

    private static BlockPos findLanding(ServerPlayer p,ServerLevel level,BlockPos center){
        for(int radius=0;radius<=16;radius+=4){
            for(int x=-radius;x<=radius;x+=4)for(int z=-radius;z<=radius;z+=4){
                if(radius>0&&Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
                BlockPos pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,center.offset(x,0,z));
                if(safeReturn(p,level,pos.getX()+.5,pos.getY(),pos.getZ()+.5))return pos;
            }
        }
        return null;
    }

    private static boolean safeReturn(ServerPlayer player, ServerLevel level, double x, double y, double z) {
        BlockPos feet = BlockPos.containing(x, y, z);
        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(feet)) return false;
        level.getChunkAt(feet);
        if (!level.noCollision(player, player.getBoundingBox().move(x - player.getX(), y - player.getY(), z - player.getZ()))) return false;
        if (player.isCreative() || player.isSpectator()) return true;
        BlockPos below = feet.below();
        return level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)
                && level.getFluidState(feet).isEmpty() && level.getFluidState(feet.above()).isEmpty();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        // Restore pre-alpha.7 managed flight state once when upgrading.
        restoreFlight(player);
        SoulCoreFlight.update(player);
        AstroFlight.tick(player);
        if (!inSpace(player)) return;
        // Recover a player who loses their core in space when a safe return exists.
        if(!SoulCoreFlight.canEnter(player)&&player.tickCount%20==0){
            if(returnToSurface(player,player.createCommandSourceStack(),false)!=0)return;
        }
        player.fallDistance = 0;
        // The server owns landing detection. Earth is linked to the existing Overworld.
        if (EarthPlanet.isInLandingZone(AstroFlight.position(player), player.level().getDayTime()) && player.tickCount % 10 == 0) {
            if (returnToSurface(player, player.createCommandSourceStack(), true) != 0) return;
        }
        // The build height is not a physical floor in space. Stay within the
        // vanilla packet-coordinate range while the deep-space rebase is pending.
        if (Math.abs(player.getY()) > 15000000) {
            player.connection.teleport(0.5,ENTRY_Y,0.5,0,0);
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void protectFromVoid(LivingAttackEvent event) {
        if(event.getEntity() instanceof ServerPlayer player && inSpace(player)
                && event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) event.setCanceled(true);
    }

    private static boolean inSpace(ServerPlayer player) {
        return player.level().dimension().equals(SPACE);
    }

    private static String mode(ServerPlayer player) {
        return player.gameMode.getGameModeForPlayer().getName();
    }

    private static void restoreFlight(ServerPlayer player) {
        CompoundTag data = player.getPersistentData().getCompound(DATA);
        if (!data.getBoolean("managedFlight")) return;
        Abilities abilities = player.getAbilities();
        if (mode(player).equals(data.getString("flightMode"))) {
            abilities.mayfly = data.getBoolean("previousMayfly");
            abilities.flying = abilities.mayfly && data.getBoolean("previousFlying");
            player.onUpdateAbilities();
        }
        data.remove("managedFlight");
        player.getPersistentData().put(DATA, data);
    }
}
