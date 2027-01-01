package com.cyberspectraa.spacesoul.ship;
import com.cyberspectraa.spacesoul.flight.AstroFlight;
import com.cyberspectraa.spacesoul.flight.SoulCoreFlight;
import com.cyberspectraa.spacesoul.space.SpaceTravel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Explicit UUID membership. No nearby entity attachment or hidden cabin dimension.
 * Walking takes place in the existing stationary private frame; route runs on the ship.
 * The pilot must re-seat before any dimension transfer. */
public final class CabinTravel {
    private static final String KEY="spacesoul_cabin_ship",WAIT="spacesoul_cabin_wait";
    public static boolean tagged(ServerPlayer p){return p.getPersistentData().hasUUID(KEY);}
    public static KestrelEntity ship(ServerPlayer p){
        if(!tagged(p)||!com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(p.level()))return null;
        var e=p.serverLevel().getEntity(p.getPersistentData().getUUID(KEY));
        return e instanceof KestrelEntity s&&s.nomad()&&!s.isRemoved()&&s.cabinMember(p)&&s.ownedBy(p)&&!s.testPilot()&&(!s.isVehicle()||s.getFirstPassenger()==p)?s:null;
    }
    public static boolean walking(Player p){
        if(p instanceof ServerPlayer sp)return ship(sp)!=null;
        if(p.isPassenger()||!com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(p.level()))return false;
        return !p.level().getEntitiesOfClass(KestrelEntity.class,p.getBoundingBox().inflate(10),s->s.nomad()&&s.cabinMember(p)).isEmpty();
    }
    public static boolean begin(ServerPlayer p,KestrelEntity s){
        if(!s.nomad()||s.testPilot()||!s.space()||s.getFirstPassenger()!=p||!s.ownedBy(p)||!AstroFlight.canWalk(p,s))return false;
        AstroFlight.settleCabin(p,s);s.clearPilotInput();
        p.getPersistentData().putUUID(KEY,s.getUUID());p.getPersistentData().remove(WAIT);
        s.setCabinWalker(p.getUUID());
        p.getAbilities().flying=false;p.getAbilities().mayfly=false;p.onUpdateAbilities();
        p.displayClientMessage(Component.literal("Cabin mode. Right-click the pilot seat to resume controls."),true);
        return true;
    }
    static void restoreBunk(ServerPlayer p,KestrelEntity ship){
        ship.clearPilotInput();ship.setDeltaMovement(Vec3.ZERO);ship.setCabinWalker(p.getUUID());
        p.getPersistentData().putUUID(KEY,ship.getUUID());p.getPersistentData().remove(WAIT);
        p.getAbilities().flying=false;p.getAbilities().mayfly=false;p.onUpdateAbilities();
    }
    public static Vec3 aisle(KestrelEntity ship){return NomadInterior.world(ship,new Vec3(0,NomadFit.DECK+.02,-1.70));}
    public static void finish(ServerPlayer p,KestrelEntity s){
        if(s!=null&&s.cabinMember(p))s.setCabinWalker(null);
        p.getPersistentData().remove(KEY);p.getPersistentData().remove(WAIT);
        if(p.isCreative()){p.getAbilities().mayfly=true;p.getAbilities().flying=false;p.onUpdateAbilities();}
        SoulCoreFlight.update(p);
    }
    /** Run before personal flight and landing. Return false while recovering a missing vessel. */
    public static boolean tick(ServerPlayer p){
        if(!tagged(p))return true;
        var s=ship(p);
        if(!p.isAlive()||p.isSpectator()||!com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(p.level())){finish(p,s);return true;}
        if(s==null){
            int wait=p.getPersistentData().getInt(WAIT)+1;p.getPersistentData().putInt(WAIT,wait);
            p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
            if(wait<=100)return false;
            finish(p,null);AstroFlight.stopCabinRoute(p);SoulCoreFlight.arriveInSpace(p);
            p.displayClientMessage(Component.literal("Cabin ship unavailable. Holding in personal flight."),true);return false;
        }
        p.getPersistentData().remove(WAIT);
        if(p.getVehicle()==s){finish(p,s);return true;}
        if(p.isPassenger()){finish(p,s);AstroFlight.stopCabinRoute(p);return true;}
        var a=p.getAbilities();if(a.flying||a.mayfly){a.flying=false;a.mayfly=false;p.onUpdateAbilities();}
        Vec3 local=NomadInterior.local(s,p.position());
        if(!CabinPolicy.within(local.x,local.y,local.z)){
            // Recovery only: normal locomotion uses vanilla collision and gravity.
            Vec3 at=aisle(s);p.connection.teleport(at.x,at.y,at.z,p.getYRot(),p.getXRot());p.setDeltaMovement(Vec3.ZERO);
        }
        p.fallDistance=0;return true;
    }
    private CabinTravel(){}
}
