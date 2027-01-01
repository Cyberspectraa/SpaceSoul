package com.cyberspectraa.spacesoul.space;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.LaunchChunks;
import com.cyberspectraa.spacesoul.ship.KestrelEntity;
import com.cyberspectraa.spacesoul.ship.ShipArrival;
import com.cyberspectraa.spacesoul.ship.ShipTransferPolicy;
import java.util.UUID;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpaceSoul.MOD_ID)
public final class SpaceTravel {
    public static final ResourceKey<Level> SPACE = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation(SpaceSoul.MOD_ID, "space"));
    public static final ResourceKey<Level> MOON=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(SpaceSoul.MOD_ID,"moon"));
    private static final String DATA = "spacesoul_travel";
    private static final String SITES="spacesoul_surface_sites",LEGACY_SPACE="spacesoul_use_legacy_space";
    private static final double ENTRY_Y = 128.0;

    private SpaceTravel() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        var look=Commands.literal("look");
        var land=Commands.literal("land").then(Commands.literal("earth").executes(ctx->commandLand(ctx.getSource(),"earth")));
        for(var surface:PlanetSurfaces.values())if(NaturalTravel.landable(surface.id))land.then(Commands.literal(surface.id).executes(ctx->landSelected(ctx.getSource().getPlayerOrException(),surface.id)));
        look.then(Commands.literal("sun").executes(ctx->look(ctx.getSource(),"sun")));
        look.then(Commands.literal("moon").executes(ctx->look(ctx.getSource(),"moon")));
        for(PlanetCatalog planet:PlanetCatalog.values()){
            String id=planet.id();
            look.then(Commands.literal(id).executes(ctx->look(ctx.getSource(),id)));
        }
        for(ExtendedBodies body:ExtendedBodies.values())look.then(Commands.literal(body.id()).executes(ctx->look(ctx.getSource(),body.id())));
        var prepare=Commands.literal("prepare_asteroid").requires(source->source.hasPermission(2));
        for(MinorBodies body:MinorBodies.values())if(body.mineable())prepare.then(Commands.literal(body.id()).executes(ctx->{
            ServerLevel level=ctx.getSource().getServer().getLevel(SPACE);
            if(level==null)return 0;
            AsteroidSites.prepare(level,body);ctx.getSource().sendSuccess(()->Component.literal("Asteroid site ready: "+body.id()),false);return 1;
        }));
        var belt=Commands.literal("prepare_belt").requires(source->source.hasPermission(2)).then(
            Commands.argument("cell",com.mojang.brigadier.arguments.IntegerArgumentType.integer(0,BeltLayout.COUNT-1)).executes(ctx->{
                int cell=com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,"cell");
                ServerLevel level=ctx.getSource().getServer().getLevel(SPACE);if(level==null)return 0;
                AsteroidSites.prepareBelt(level,cell);
                ctx.getSource().sendSuccess(()->Component.literal("Belt cell ready: "+cell),false);return 1;
            }));
        event.getDispatcher().register(Commands.literal("spacesoul")
                .then(Commands.literal("deepspace").requires(source->source.hasPermission(2)).executes(c->DeepSpace.travel(c.getSource(),false)))
                .then(Commands.literal("solreturn").requires(source->source.hasPermission(2)).executes(c->DeepSpace.travel(c.getSource(),true)))
                .then(Commands.literal("clearshipspawn").executes(c->com.cyberspectraa.spacesoul.ship.NomadBunks.clear(c.getSource().getPlayerOrException())))
                .then(Commands.literal("soltest").requires(source->source.hasPermission(2)).executes(c->enterSolTest(c.getSource(),false)))
                .then(Commands.literal("legacyspace").requires(source->source.hasPermission(2)).executes(c->{ServerPlayer p=c.getSource().getPlayerOrException();if(inSpace(p))return 0;p.getPersistentData().putBoolean(LEGACY_SPACE,true);c.getSource().sendSuccess(()->Component.literal("Legacy space selected for future launches."),false);return 1;}))
                .then(Commands.literal("space").executes(context -> enter(context.getSource())))
                .then(Commands.literal("rendezvous").requires(source->source.hasPermission(2)).then(Commands.argument("pilot",net.minecraft.commands.arguments.EntityArgument.player()).executes(c->AstroFlight.rendezvous(c.getSource().getPlayerOrException(),net.minecraft.commands.arguments.EntityArgument.getPlayer(c,"pilot")))))
                .then(land)
                .then(prepare)
                .then(belt)
                .then(look));
    }

    private static Vec3 solArrival(ServerPlayer p){
        var surface=PlanetSurfaces.of(p.level().dimension());String id=surface==null?"earth":surface.id;
        return CompressedSol.vec(CompressedSolLayout.arrival(CompressedSolLayout.body(id),Math.floorMod(p.getUUID().hashCode(),32)));
    }
    /** Shared Sol is the default for departures; legacy space is an explicit recovery option. */
    private static int enterSolTest(CommandSourceStack source,boolean outward)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        ServerPlayer p=source.getPlayerOrException();
        if(inSpace(p)||!p.isAlive()||p.isSpectator()||!SoulCoreFlight.canEnter(p)||ShipArrival.active(p)||com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p))return 0;
        var surface=PlanetSurfaces.of(p.level().dimension());
        if(!Level.OVERWORLD.equals(p.level().dimension())&&surface==null)return 0;
        KestrelEntity ship=p.getVehicle() instanceof KestrelEntity k?k:null;
        if(p.isPassenger()&&(ship==null||!ship.modern()||!ship.ready()||ship.deploying()||ship.getFirstPassenger()!=p))return 0;
        ServerLevel destination=p.getServer().getLevel(CompressedSol.DIMENSION);if(destination==null)return 0;
        String body=surface==null?"earth":surface.id;
        Vec3 at=solArrival(p);
        if(!LaunchChunks.ready(p,destination,at)||!LaunchChunks.commitAllowed(p.getServer())){
            source.sendFailure(Component.literal("Preparing shared arrival chunks. Retry when ready."));return 0;
        }
        // Never teleport into an occupied arrival. A collision cancels without removing the source ship.
        var box=new net.minecraft.world.phys.AABB(at.x-12,at.y-8,at.z-12,at.x+12,at.y+8,at.z+12);
        if(!destination.getWorldBorder().isWithinBounds(box)||destination.getBlockCollisions(p,box).iterator().hasNext()||
            !destination.getEntities(p,box,e->!e.isSpectator()&&(e instanceof KestrelEntity||e instanceof net.minecraft.world.entity.LivingEntity)).isEmpty()){
            source.sendFailure(Component.literal("Shared arrival occupied. Wait for traffic to move away."));return 0;
        }
        CompoundTag previous=new CompoundTag();previous.putString("dimension",p.level().dimension().location().toString());
        if(surface==null||!surface.atmosphereOnly()){
            BlockPos safe=findLanding(p,p.serverLevel(),p.blockPosition(),true);
            if(safe==null){source.sendFailure(Component.literal("No safe departure site; move to open terrain first."));return 0;}
            previous.putDouble("x",safe.getX()+.5);previous.putDouble("y",safe.getY());previous.putDouble("z",safe.getZ()+.5);
        }
        previous.putFloat("yaw",p.getYRot());previous.putFloat("pitch",0);
        Vec3 direction=CompressedSol.center(body).subtract(at);
        if(outward)direction=direction.scale(-1);
        float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        com.mojang.logging.LogUtils.getLogger().info("SpaceSoul Sol entry: source={}, destination={}, mounted={}",p.level().dimension().location(),destination.dimension().location(),ship!=null);
        if(ship!=null){if(!ship.transferPilot(p,destination,at.x,at.y,at.z,yaw,0)){source.sendFailure(Component.literal("Space entry failed; original ship retained."));return 0;}}
        else p.teleportTo(destination,at.x,at.y,at.z,yaw,0);
        LaunchChunks.committed(p.getServer());AstroFlight.clear(p);p.getPersistentData().remove(LEGACY_SPACE);
        if(surface==null)p.getPersistentData().put(DATA,previous);
        else if(!surface.atmosphereOnly()){CompoundTag sites=p.getPersistentData().getCompound(SITES);sites.put(body,previous);p.getPersistentData().put(SITES,sites);}
        com.cyberspectraa.spacesoul.flight.CompressedSolFlight.target(p,body);
        SoulCoreFlight.arriveInSpace(p);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        com.mojang.logging.LogUtils.getLogger().info("SpaceSoul Sol entry completed: dimension={}, mounted={}",p.level().dimension().location(),p.isPassenger());
        source.sendSuccess(()->Component.literal("Shared Sol. Right-click your cockpit NAV screen. V: cruise."),false);return 1;
    }

    public static int enter(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return enter(source,false,null);
    }
    public static int enterNatural(CommandSourceStack source,UUID expectedShip) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return enter(source,true,expectedShip);
    }
    /** Natural launch waits on a non-blocking readiness check, retaining its reservation. */
    public static boolean launchReady(ServerPlayer p){
        if(!p.getPersistentData().getBoolean(LEGACY_SPACE)){
            ServerLevel target=p.getServer().getLevel(CompressedSol.DIMENSION);
            return target!=null&&LaunchChunks.ready(p,target,solArrival(p))&&LaunchChunks.commitAllowed(p.getServer());
        }
        ServerLevel level=p.getServer().getLevel(SPACE);
        Vec3 at=AstroFlight.reserveEntryAnchor(p);
        return level!=null&&at!=null&&LaunchChunks.ready(p,level,at)&&LaunchChunks.commitAllowed(p.getServer());
    }
    private static int enter(CommandSourceStack source,boolean natural,UUID expectedShip) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if(com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(player)){source.sendFailure(Component.literal("Return to the pilot seat before travelling to a surface."));return 0;}
        if(ShipArrival.active(player)){source.sendFailure(Component.literal("Wait for spacecraft arrival synchronization."));return 0;}
        KestrelEntity ship=player.getVehicle() instanceof KestrelEntity k?k:null;
        if(natural&&!ShipTransferPolicy.matches(expectedShip,ship==null?null:ship.getUUID())){
            source.sendFailure(Component.literal("Launch cancelled: pilot seat changed."));return 0;
        }
        if(player.isPassenger()&&ship==null){source.sendFailure(Component.literal("Leave the current vehicle before entering space."));return 0;}
        if (inSpace(player)) {
            source.sendFailure(Component.literal("You are already in space."));
            return 0;
        }
        if(!SoulCoreFlight.canEnter(player)){
            source.sendFailure(Component.literal("Use an owned spacecraft or carry a Soul Core for personal flight."));
            return 0;
        }
        ServerLevel destination = source.getServer().getLevel(SPACE);
        if (destination == null) {
            source.sendFailure(Component.literal("Space dimension is unavailable."));
            return 0;
        }
        PlanetSurfaces from=PlanetSurfaces.of(player.level().dimension());
        if(from==null&&!Level.OVERWORLD.equals(player.level().dimension())){source.sendFailure(Component.literal("Depart from Earth or a SpaceSoul surface."));return 0;}
        // Reserve and request the destination before mutating any travel state.
        if(natural&&!AltitudeLaunchPolicy.reached(player.getY(),player.level().getMaxBuildHeight())){
            source.sendFailure(Component.literal("Reach the launch altitude before departing."));return 0;
        }
        if(ship!=null&&(!natural||!ship.ready()||ship.deploying()||ship.getFirstPassenger()!=player)){
            source.sendFailure(Component.literal("Fly the ship above the launch altitude first."));return 0;
        }
        if(!player.getPersistentData().getBoolean(LEGACY_SPACE)){
            if(!natural&&ship==null&&!launchReady(player))return NaturalTravel.requestPersonalLaunch(player)?1:0;
            return enterSolTest(source,natural);
        }
        Vec3 sector=AstroFlight.reserveEntryAnchor(player);
        if(sector==null){AstroFlight.clear(player);source.sendFailure(Component.literal("No private space frame available; launch cancelled."));return 0;}
        if(!LaunchChunks.ready(player,destination,sector)||!LaunchChunks.commitAllowed(source.getServer())){
            if(!natural&&ship==null)return NaturalTravel.requestPersonalLaunch(player)?1:0;
            return 0;
        }
        // Preserve the original departure point across a Moon visit.
        restoreFlight(player);
        CompoundTag data = new CompoundTag();
        data.putString("dimension", player.level().dimension().location().toString());
        data.putDouble("x", player.getX());
        data.putDouble("y", player.getY());
        data.putDouble("z", player.getZ());
        data.putFloat("yaw", player.getYRot());
        data.putFloat("pitch", player.getXRot());
        if((from==null||!from.atmosphereOnly())&&(natural||!safeReturn(player,player.serverLevel(),player.getX(),player.getY(),player.getZ()))){
            BlockPos safe=findLanding(player,player.serverLevel(),player.blockPosition(),true);
            if(safe!=null){data.putDouble("x",safe.getX()+.5);data.putDouble("y",safe.getY());data.putDouble("z",safe.getZ()+.5);}
        }
        if(from!=null&&!from.atmosphereOnly()){CompoundTag sites=player.getPersistentData().getCompound(SITES);sites.put(from.id,data.copy());player.getPersistentData().put(SITES,sites);}
        if(from==null||!player.getPersistentData().contains(DATA))player.getPersistentData().put(DATA, data);
        long day=destination.getDayTime();
        Vec3 near=null,look=player.getLookAngle();
        float yaw=0,pitch=0;
        if(from!=null||natural){
            Vec3 up,east,south;
            if(from==null){
                var frame=SolarSystem.earthFrame(day,0);
                up=frame.x();east=frame.z().scale(-1);south=frame.y().scale(-1);
                near=SolarSystem.surfaceObserver(day,0).add(up.scale(200000));
            }else{
                var frame=from.frame(day,0);
                up=frame.x().scale(-1);east=frame.z();south=east.cross(up).normalize();
                near=from.observer(day,0,from==PlanetSurfaces.SUN?3000000:200000);
            }
            Vec3 worldLook=east.scale(look.x).add(up.scale(look.y)).add(south.scale(look.z));
            yaw=(float)Math.toDegrees(Math.atan2(-worldLook.x,worldLook.z));
            pitch=(float)-Math.toDegrees(Math.atan2(worldLook.y,Math.hypot(worldLook.x,worldLook.z)));
        }
        LaunchChunks.committed(source.getServer());
        if(ship!=null){
            // Face away from the departure face so the next thrust is outward.
            if(near!=null){
                String body=from==null?"earth":from.id;
                Vec3 outward=near.subtract(SolarSystem.bodyCenter(body,day,0)).normalize();
                yaw=(float)Math.toDegrees(Math.atan2(-outward.x,outward.z));
                pitch=(float)-Math.toDegrees(Math.atan2(outward.y,Math.hypot(outward.x,outward.z)));
            }
            if(!ship.transferPilot(player,destination,sector.x,sector.y,sector.z,yaw,pitch)){
                AstroFlight.clear(player);source.sendFailure(Component.literal("Ship transfer unavailable; ship retained on surface."));return 0;
            }
        }else{
            player.stopRiding();
            player.teleportTo(destination,sector.x,sector.y,sector.z,yaw,pitch);
        }
        AstroFlight.place(player,near==null?new Vec3(.5,ENTRY_Y,.5):near);
        if(near!=null){
            AstroFlight.holdNear(player,from==null?"earth":from.id);
            AstroFlight.target(player,from==null?"earth":from.id);
        }
        SoulCoreFlight.arriveInSpace(player);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        source.sendSuccess(() -> Component.literal("Use your cockpit NAV screen to select a destination, or travel manually."), false);
        return 1;
    }

    // Keep personal range-checked landing and operator diagnostics; ordinary
    // mounted pilots use the physical NAV screen rather than a command bypass.
    private static boolean consoleRequired(CommandSourceStack source,ServerPlayer p){
        if(p.getVehicle() instanceof KestrelEntity&&!source.hasPermission(2)){
            source.sendFailure(Component.literal("Use your cockpit NAV screen."));return true;
        }
        return false;
    }
    private static int commandLand(CommandSourceStack source,String body)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        ServerPlayer p=source.getPlayerOrException();
        return consoleRequired(source,p)?0:landSelected(p,body);
    }
    private static int look(CommandSourceStack source,String body) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if(DeepSpace.is(source.getLevel()))return 0;
        ServerPlayer player=source.getPlayerOrException();
        if(consoleRequired(source,player))return 0;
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
        Vec3 center=CompressedSol.is(player.level())?CompressedSol.center(body):SolarSystem.bodyCenter(body,day,0);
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
        if(DeepSpace.is(p.level()))return 0;
        if(com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(p)||ShipArrival.active(p)||!inSpace(p)||!SoulCoreFlight.canEnter(p))return 0;
        PlanetSurfaces surface=PlanetSurfaces.named(body);
        if(!NaturalTravel.landable(body)){p.displayClientMessage(Component.literal("This body has no landing destination. Fly through the Sun directly in space."),true);return 0;}
        if((CompressedSol.is(p.level())?CompressedSol.gap(body,p.position()):AstroFlight.surfaceDistance(body,AstroFlight.position(p),p.level().getDayTime(),0))>(CompressedSol.is(p.level())?CompressedSolLayout.ENTRY:NaturalTravel.entryRange(body))){
            p.displayClientMessage(Component.literal("Approach closer to "+body+" before entry."),true);return 0;
        }
        if(body.equals("earth"))return landEarth(p,p.createCommandSourceStack());
        ServerLevel destination=p.getServer().getLevel(surface.dimension);
        if(destination==null){p.displayClientMessage(Component.literal("Surface dimension unavailable."),true);return 0;}
        if(surface.atmosphereOnly()){
            if(p.getVehicle() instanceof KestrelEntity){p.displayClientMessage(Component.literal("This ship is not rated for gas giant entry."),true);return 0;}
            p.stopRiding();p.teleportTo(destination,.5,245,.5,0,0);
            AstroFlight.clear(p);SoulCoreFlight.arriveInSpace(p);p.fallDistance=0;
            p.displayClientMessage(Component.literal("Entered "+surface.title()+"'s atmosphere. Fly upward to escape; avoid deep pressure layers."),false);return 1;
        }
        CompoundTag saved=p.getPersistentData().getCompound(SITES).getCompound(body);
        BlockPos pos=null;
        if(saved.contains("x")&&safeReturn(p,destination,saved.getDouble("x"),saved.getDouble("y"),saved.getDouble("z")))pos=BlockPos.containing(saved.getDouble("x"),saved.getDouble("y"),saved.getDouble("z"));
        if(pos==null)pos=findLanding(p,destination,saved.contains("x")?BlockPos.containing(saved.getDouble("x"),0,saved.getDouble("z")):BlockPos.ZERO);
        if(pos==null)pos=findLanding(p,destination,BlockPos.ZERO);
        if(pos==null){p.displayClientMessage(Component.literal("Landing site obstructed."),true);return 0;}
        SoulCoreFlight.stopForTravel(p);
        if(p.getVehicle() instanceof KestrelEntity ship){
            if(!ship.transferPilot(p,destination,pos.getX()+.5,destination.getMaxBuildHeight()+5+ship.getPassengersRidingOffset(),pos.getZ()+.5,0,0)){
                p.displayClientMessage(Component.literal("Ship arrival failed; holding in space."),true);return 0;
            }
        }else{p.stopRiding();p.teleportTo(destination,pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);}
        p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        AstroFlight.clear(p);p.displayClientMessage(Component.literal(p.getVehicle() instanceof KestrelEntity?"Entered "+surface.title()+". Descend with sprint to land.":"Landed on "+surface.title()+". Sneak-use the Soul Core to depart."),false);return 1;
    }

    private static int landEarth(ServerPlayer player, CommandSourceStack source) {
        if(ShipArrival.active(player)||com.cyberspectraa.spacesoul.ship.CabinTravel.tagged(player)){source.sendFailure(Component.literal("Return to the pilot seat and wait for arrival synchronization."));return 0;}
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
        if(player.getVehicle() instanceof KestrelEntity ship){
            if(!ship.transferPilot(player,destination,x,destination.getMaxBuildHeight()+5+ship.getPassengersRidingOffset(),z,yaw,0)){
                source.sendFailure(Component.literal("Ship return failed; original ship retained."));return 0;
            }
        }else{
            player.stopRiding();
            player.teleportTo(destination, x, y, z, yaw, pitch);
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        restoreFlight(player);
        player.getPersistentData().remove(DATA);
        AstroFlight.clear(player);
        SoulCoreFlight.update(player);
        source.sendSuccess(() -> Component.literal("Entered Earth."), false);
        return 1;
    }

    /** A lost seat never moves the player to another dimension. */
    public static void recoverMissingShip(ServerPlayer player){
        if(player.isPassenger()||!player.isAlive())return;
        if(inSpace(player)){
            SoulCoreFlight.arriveInSpace(player);
            return;
        }
        BlockPos safe=findLanding(player,player.serverLevel(),player.blockPosition());
        if(safe!=null){
            player.connection.teleport(safe.getX()+.5,safe.getY(),safe.getZ()+.5,player.getYRot(),player.getXRot());
            player.fallDistance=0;
        }else SoulCoreFlight.arriveInSpace(player);
    }

    private static BlockPos findLanding(ServerPlayer p,ServerLevel level,BlockPos center){return findLanding(p,level,center,false);}
    private static BlockPos findLanding(ServerPlayer p,ServerLevel level,BlockPos center,boolean loadedOnly){
        for(int radius=0;radius<=16;radius+=4){
            for(int x=-radius;x<=radius;x+=4)for(int z=-radius;z<=radius;z+=4){
                if(radius>0&&Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
                BlockPos column=center.offset(x,0,z);
                if(loadedOnly&&level.getChunkSource().getChunkNow(column.getX()>>4,column.getZ()>>4)==null)continue;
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
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)||!player.isAlive()) return;
        // Restore pre-alpha.7 managed flight state once when upgrading.
        restoreFlight(player);
        if(!com.cyberspectraa.spacesoul.ship.CabinTravel.tick(player))return;
        SoulCoreFlight.update(player);
        if(ShipArrival.tick(player))return;
        if(CompressedSol.physical(player.level())){
            com.cyberspectraa.spacesoul.flight.CompressedSolFlight.tick(player);player.fallDistance=0;
            return;
        }
        com.cyberspectraa.spacesoul.flight.CompressedSolFlight.forget(player);
        if(NaturalTravel.tick(player))return;
        AstroFlight.tick(player);
        if (!inSpace(player)) return;
        player.fallDistance = 0;
        // NaturalTravel handles deliberate descent; a nearby Earth flyby does not force landing.
        // The build height is not a physical floor in space. Stay within the
        // vanilla packet-coordinate range while the deep-space rebase is pending.
        if (Math.abs(player.getY()) > 15000000) {
            Vec3 sector=AstroFlight.entryAnchor(player),absolute=AstroFlight.position(player);
            player.connection.teleport(sector.x,sector.y,sector.z,0,0);
            AstroFlight.place(player,absolute);
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void cloneTravel(net.minecraftforge.event.entity.player.PlayerEvent.Clone e){
        if(!e.getEntity().level().isClientSide)DeepSpace.copyReturn(e.getOriginal(),e.getEntity());
    }
    /** Death uses vanilla respawn or the separately validated Nomad bunk. */
    @SubscribeEvent
    public static void resetOnRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e){
        if(e.isEndConquered()||!(e.getEntity() instanceof ServerPlayer p))return;
        ShipArrival.cancel(p);NaturalTravel.reset(p);
        com.cyberspectraa.spacesoul.ship.CabinTravel.finish(p,com.cyberspectraa.spacesoul.ship.CabinTravel.ship(p));
        AstroFlight.clear(p);
    }

    private static boolean inSpace(ServerPlayer player) {
        return CompressedSol.vacuum(player.level());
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
