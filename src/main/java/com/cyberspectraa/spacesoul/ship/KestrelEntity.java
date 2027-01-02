package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.item.SoulItems;
import com.cyberspectraa.spacesoul.space.EntityGravity;
import com.cyberspectraa.spacesoul.space.PlanetSurfaces;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import java.util.List;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;

/** Server-owned one-pilot vehicle. Cosmic translation is integrated by AstroFlight. */
public final class KestrelEntity extends Entity {
    private static final EntityDataAccessor<Float> HULL_PITCH=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private float hullPitch,oldHullPitch,renderHullPitch;
    private final LaunchDynamics propulsion=new LaunchDynamics();
    private static final EntityDataAccessor<Integer> PROPULSION=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.INT);
    public LaunchDynamics.Phase propulsionPhase(){return LaunchDynamics.Phase.values()[Math.max(0,Math.min(LaunchDynamics.Phase.values().length-1,entityData.get(PROPULSION)))];}
    private boolean mousePreferred;
    private static final EntityDataAccessor<Float> TILT=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BANK=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SPEED=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ACTUAL_SPEED=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GEAR=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> EXHAUST=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RAMP=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<java.util.Optional<UUID>> CABIN_WALKER=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> OPEN_LOCKERS=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.INT);
    private final float[] oldLocker=new float[CabinPolicy.LOCKERS],renderLocker=new float[CabinPolicy.LOCKERS];
    private static final EntityDataAccessor<Boolean> PARKED=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.BOOLEAN);
    private List<AABB> cachedInterior=List.of();
    private double cachedX=Double.NaN,cachedY,cachedZ;private float cachedYaw;private boolean cachedOpen;
    private float oldRamp,renderRamp;
    private int input,lastInput=-100;
    private UUID owner;
    private static final EntityDataAccessor<String> REGISTRATION=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> VESSEL_NAME=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> OWNER_NAME=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<java.util.Optional<UUID>> IDENTITY_OWNER=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> PAINT=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.INT);
    private int lastPaint=-100;
    private long vesselSerial;
    private int lastRename=-100;
    public int paintScheme(){return VesselPaint.clean(entityData.get(PAINT));}
    public void paintVessel(ServerPlayer p,UUID expected,int scheme){
        boolean pilot=VesselIdentity.mayRename(owner,p.getUUID(),getUUID(),expected,getFirstPassenger()==p&&p.getVehicle()==this);
        boolean available=modern()&&!ambient()&&!testPilot()&&!isRemoved()&&!deploying()&&!transferring&&p.isAlive()&&!p.isSpectator()&&p.level()==level()&&!ShipArrival.active(p)&&!com.cyberspectraa.spacesoul.space.NaturalTravel.busy(p);
        boolean settled=Math.abs(actualSpeed())<.5&&getDeltaMovement().length()<.025&&(space()?localSpaceInput(p)==0&&!com.cyberspectraa.spacesoul.flight.AstroFlight.navigationBusy(p):parked()||onGround());
        if(!VesselPaint.mayApply(pilot,available,settled,scheme)){p.displayClientMessage(Component.literal("Only the owner may repaint a parked ship or a ship in HOLD."),true);return;}
        if(tickCount-lastPaint<10)return;
        lastPaint=tickCount;entityData.set(PAINT,scheme);p.displayClientMessage(Component.literal("Vessel paint saved."),true);
    }
    public String registration(){return entityData.get(REGISTRATION);}
    public String customVesselName(){return entityData.get(VESSEL_NAME);}
    public String vesselName(){return customVesselName().isEmpty()?shipName():customVesselName();}
    public String vesselOwnerName(){return entityData.get(OWNER_NAME).isEmpty()?(entityData.get(IDENTITY_OWNER).isPresent()?"Unknown":"Unassigned"):entityData.get(OWNER_NAME);}
    public boolean identityOwnedBy(Player p){return p!=null&&entityData.get(IDENTITY_OWNER).filter(p.getUUID()::equals).isPresent();}
    private void ensureIdentity(){
        if(!modern()||!(level() instanceof ServerLevel server))return;
        if(vesselSerial==0){
            vesselSerial=VesselRegistry.serial(server.getServer(),getUUID());
            entityData.set(REGISTRATION,VesselIdentity.registration(vesselSerial));
        }
        entityData.set(IDENTITY_OWNER,java.util.Optional.ofNullable(owner));
        if(owner!=null&&(entityData.get(OWNER_NAME).isEmpty()||tickCount%100==0)){
            var online=server.getServer().getPlayerList().getPlayer(owner);
            if(online!=null)entityData.set(OWNER_NAME,online.getGameProfile().getName());
        }
    }
    public void renameVessel(ServerPlayer p,UUID expected,String value){
        if(!modern()||deploying()||transferring||testPilot()||!p.isAlive()||p.isSpectator()||p.level()!=level()||
            !VesselIdentity.mayRename(owner,p.getUUID(),getUUID(),expected,getFirstPassenger()==p&&p.getVehicle()==this)){
            p.displayClientMessage(Component.literal("Only the owner at the pilot seat can rename this ship."),true);return;
        }
        String name=VesselIdentity.cleanName(value);
        if(name==null){p.displayClientMessage(Component.literal("Use up to 20 letters, numbers, spaces or . _ ' -"),true);return;}
        if(tickCount-lastRename<10)return;
        lastRename=tickCount;ensureIdentity();entityData.set(VESSEL_NAME,name);
        p.displayClientMessage(Component.literal(registration()+" / "+vesselName()),true);
    }
    private final SimpleContainer swiftCargo=new SimpleContainer(SwiftFit.CARGO){
        @Override public boolean stillValid(Player player){return cargoAccess(player);}
        @Override public void startOpen(Player player){if(!level().isClientSide&&swift()&&!space()&&getFirstPassenger()!=player&&cargoAccess(player))entityData.set(OPEN_LOCKERS,1);}
        @Override public void stopOpen(Player player){if(!level().isClientSide&&swift())entityData.set(OPEN_LOCKERS,0);}
    };
    private final SimpleContainer[] lockers=createLockers();
    private SimpleContainer[] createLockers(){
        SimpleContainer[] result=new SimpleContainer[CabinPolicy.LOCKERS];
        for(int i=0;i<result.length;i++){final int index=i;result[i]=new SimpleContainer(CabinPolicy.SLOTS){
            @Override public boolean stillValid(Player p){return lockerAccess(p,index);}
            @Override public void startOpen(Player p){if(!level().isClientSide&&lockerAccess(p,index)){entityData.set(OPEN_LOCKERS,entityData.get(OPEN_LOCKERS)|(1<<index));level().playSound(null,getX(),getY(),getZ(),net.minecraft.sounds.SoundEvents.CHEST_OPEN,net.minecraft.sounds.SoundSource.BLOCKS,.45f,1f);}}
            @Override public void stopOpen(Player p){if(!level().isClientSide){entityData.set(OPEN_LOCKERS,entityData.get(OPEN_LOCKERS)&~(1<<index));level().playSound(null,getX(),getY(),getZ(),net.minecraft.sounds.SoundEvents.CHEST_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.45f,1f);}}
        };}
        return result;
    }
    private boolean lockerAccess(Player p,int i){
        return CabinPolicy.locker(i)&&furnitureAccess(p)&&NomadInterior.nearLocker(this,p,i);
    }
    private void openLocker(ServerPlayer p,int index){
        if(!lockerAccess(p,index))return;
        p.openMenu(new SimpleMenuProvider((id,inventory,player)->new net.minecraft.world.inventory.ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x3,id,inventory,lockers[index],3),Component.literal("Nomad cargo "+(index+1))));
    }
    private boolean cargoEmpty(){if(swift())return swiftCargo.isEmpty();for(var c:lockers)if(!c.isEmpty())return false;return true;}
    private CompoundTag nomadCargoTag(){
        var items=net.minecraft.core.NonNullList.withSize(CabinPolicy.LOCKERS*CabinPolicy.SLOTS,net.minecraft.world.item.ItemStack.EMPTY);
        for(int i=0;i<items.size();i++)items.set(i,lockers[i/CabinPolicy.SLOTS].getItem(i%CabinPolicy.SLOTS));
        return ContainerHelper.saveAllItems(new CompoundTag(),items);
    }
    private void loadNomadCargo(CompoundTag tag){
        var items=net.minecraft.core.NonNullList.withSize(CabinPolicy.LOCKERS*CabinPolicy.SLOTS,net.minecraft.world.item.ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag,items);
        for(int i=0;i<items.size();i++)lockers[i/CabinPolicy.SLOTS].setItem(i%CabinPolicy.SLOTS,items.get(i));
    }
    public float lockerOpen(int i,float partial){return i>=0&&i<CabinPolicy.LOCKERS?Mth.lerp(partial,oldLocker[i],renderLocker[i]):0;}
    public boolean cabinField(){return nomad()&&space()&&!testPilot()&&!isRemoved()&&!transferring&&rampState()<=.01f&&(isVehicle()||cabinActive());}
    public boolean cabinProtects(Player p){return cabinField()&&ownedBy(p)&&p.isAlive()&&(getFirstPassenger()==p||cabinMember(p)&&NomadInterior.inside(this,p));}
    private boolean furnitureAccess(Player p){
        return CabinInteraction.accessible(nomad()&&!testPilot()&&!isRemoved()&&!transferring,ownedBy(p),p.isAlive()&&!p.isSpectator(),p.level()==level(),!p.isPassenger(),NomadInterior.inside(this,p),space(),parked()||onGround(),cabinMember(p),cabinActive());
    }
    private void restAtBunk(ServerPlayer p){
        if(!furnitureAccess(p))return;
        if(actualSpeed()>.5){p.displayClientMessage(Component.literal("Rest in HOLD or when parked."),true);return;}
        boolean protectedRest=cabinProtects(p)||com.cyberspectraa.spacesoul.item.AtmosphereDisc.equipped(p)||!space()&&PlanetSurfaces.of(level().dimension())==null||p.isCreative();
        if(!protectedRest){p.displayClientMessage(Component.literal("Environmental protection required to rest."),true);return;}
        if(!NomadBunks.bind(p,this)){p.displayClientMessage(Component.literal("Park or settle in shared HOLD before binding the bunk."),true);return;}
        long now=level().getGameTime(),last=p.getPersistentData().getLong("spacesoul_bunk_rest");
        if(last>0&&now>=last&&now-last<600){p.displayClientMessage(Component.literal("You've rested recently."),true);return;}
        if(!p.isCreative()&&p.getFoodData().getFoodLevel()<6){p.displayClientMessage(Component.literal("Eat before resting."),true);return;}
        p.getPersistentData().putLong("spacesoul_bunk_rest",Math.max(1,now));p.resetStat(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST));
        if(!p.isCreative())p.causeFoodExhaustion(4);p.heal(2);
        p.displayClientMessage(Component.literal("Rested. Ship respawn bound; time unchanged."),true);
    }
    public boolean cargoAccess(Player p){return swift()&&!isRemoved()&&!transferring&&p.isAlive()&&p.level()==level()&&ownedBy(p)&&actualSpeed()<.5&&(getFirstPassenger()==p||!space()&&parked()&&!isVehicle()&&SwiftInterior.nearCargo(this,p));}
    public void openCargo(ServerPlayer p){
        if(!cargoAccess(p))return;
        p.openMenu(new SimpleMenuProvider((id,inventory,player)->new net.minecraft.world.inventory.ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x1,id,inventory,swiftCargo,1),Component.literal("Swift S-2 cargo")));
    }
    private CompoundTag cargoTag(){
        var items=net.minecraft.core.NonNullList.withSize(SwiftFit.CARGO,net.minecraft.world.item.ItemStack.EMPTY);
        for(int i=0;i<items.size();i++)items.set(i,swiftCargo.getItem(i));
        return ContainerHelper.saveAllItems(new CompoundTag(),items);
    }
    private void loadCargo(CompoundTag tag){
        var items=net.minecraft.core.NonNullList.withSize(SwiftFit.CARGO,net.minecraft.world.item.ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag,items);
        for(int i=0;i<items.size();i++)swiftCargo.setItem(i,items.get(i));
    }
    private static final EntityDataAccessor<Boolean> DEPLOYING=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DEPLOY_PHASE=SynchedEntityData.defineId(KestrelEntity.class,EntityDataSerializers.INT);
    private double deploymentX, deploymentY=Double.NaN, deploymentZ, deploymentHeight;
    private int deploymentBlocked,deploymentAlign,deploymentAge;
    public boolean deploying(){return entityData.get(DEPLOYING);}
    public String deploymentLabel(){return switch(entityData.get(DEPLOY_PHASE)){case DeploymentPolicy.APPROACH->"INBOUND";case DeploymentPolicy.ALIGN->"ALIGN";default->"AUTO LAND";};}
    void beginDeployment(double x,double y,double z,double height,boolean inbound){
        deploymentX=x;deploymentY=y;deploymentZ=z;deploymentHeight=height;
        deploymentBlocked=deploymentAlign=deploymentAge=0;entityData.set(DEPLOYING,true);
        entityData.set(DEPLOY_PHASE,inbound?DeploymentPolicy.APPROACH:DeploymentPolicy.LAND);
        entityData.set(PARKED,false);entityData.set(RAMP,0f);entityData.set(GEAR,inbound?0f:1f);entityData.set(EXHAUST,.49f);
        setDeltaMovement(Vec3.ZERO);setBoundingBox(makeBoundingBox());
    }
    private void finishDeployment(){
        deploymentY=Double.NaN;deploymentBlocked=0;entityData.set(DEPLOYING,false);entityData.set(DEPLOY_PHASE,0);
        setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
    }
    private void deploymentTick(){
        if(!(level() instanceof ServerLevel server)||!modern()||space()||isVehicle()||!cargoEmpty()){finishDeployment();return;}
        double remaining=getY()-deploymentY;
        double dx=deploymentX-getX(),dz=deploymentZ-getZ(),distance=Math.hypot(dx,dz);
        if(!Double.isFinite(deploymentY)||!Double.isFinite(distance)||!Double.isFinite(deploymentHeight)||remaining<-.06||remaining>DeploymentPolicy.MAX_APPROACH+1||distance>100||++deploymentAge>1200){discard();return;}
        ServerPlayer requester=owner==null?null:server.getServer().getPlayerList().getPlayer(owner);
        if(requester==null||requester.level()!=server||!FlareDeployment.allowed(requester)){discard();return;}
        entityData.set(PARKED,false);entityData.set(RAMP,0f);entityData.set(BANK,0f);
        int phase=entityData.get(DEPLOY_PHASE);
        if(phase!=DeploymentPolicy.APPROACH&&distance>.06){discard();return;}
        if(tickCount%5==0)server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,deploymentX,deploymentY+.12,deploymentZ,3,.06,.04,.06,.015);
        if(tickCount%10==0)server.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE,deploymentX,deploymentY+.18,deploymentZ,2,.08,.02,.08,.012);
        double step=phase==DeploymentPolicy.APPROACH?DeploymentPolicy.inbound(swift(),distance,getDeltaMovement().horizontalDistance()):phase==DeploymentPolicy.LAND?DeploymentPolicy.descent(swift(),remaining):0;
        Vec3 motion=phase==DeploymentPolicy.APPROACH&&distance>1e-8?new Vec3(dx/distance*step,0,dz/distance*step):new Vec3(0,-step,0);
        AABB pad=FlareDeployment.targetPad(this,deploymentX,deploymentY,deploymentZ);
        AABB sweep=getBoundingBox().inflate(.25,0,.25).expandTowards(motion.x*1.5,motion.y,motion.z*1.5);
        // Never project the downward sweep below the actual support plane.
        if(!FlareDeployment.loaded(server,pad)||!FlareDeployment.supports(this,server,deploymentX,deploymentY,deploymentZ)||!FlareDeployment.clear(this,server,pad)||!FlareDeployment.clear(this,server,sweep)){
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
            entityData.set(TILT,(float)KestrelPhysics.approach(entityData.get(TILT),0,4));animate(1,.55);
            if(++deploymentBlocked>=DeploymentPolicy.BLOCKED_LIMIT){FlareDeployment.message(requester,"Landing aborted: zone blocked. Throw a new flare.");discard();}
            return;
        }
        deploymentBlocked=0;
        if(phase==DeploymentPolicy.APPROACH){
            double tilt=Math.min(52,Math.max(0,step*45));
            entityData.set(TILT,(float)KestrelPhysics.approach(entityData.get(TILT),tilt,4));
            animate(distance<14?1:0,.60+.15*Math.min(1,step));
            if(distance<=.045){
                // The residual is at most 4.5cm; the swept pad is already clear.
                setPos(deploymentX,getY(),deploymentZ);setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
                entityData.set(DEPLOY_PHASE,DeploymentPolicy.ALIGN);deploymentAlign=0;return;
            }
        }else if(phase==DeploymentPolicy.ALIGN){
            entityData.set(TILT,(float)KestrelPhysics.approach(entityData.get(TILT),0,4));
            animate(1,.57);setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
            if(++deploymentAlign>=DeploymentPolicy.alignTicks(swift())&&Math.abs(entityData.get(TILT))<.01&&entityData.get(GEAR)>.98)entityData.set(DEPLOY_PHASE,DeploymentPolicy.LAND);
            return;
        }else{
            entityData.set(TILT,0f);animate(1,DeploymentPolicy.power(remaining));
            if(remaining<=.045){
                setPos(deploymentX,deploymentY,deploymentZ);setOnGround(true);finishDeployment();entityData.set(PARKED,true);
                FlareDeployment.message(requester,shipName()+" landed.");return;
            }
        }
        setDeltaMovement(motion);move(MoverType.SELF,motion);
        entityData.set(ACTUAL_SPEED,(float)(motion.length()*20));fallDistance=0;
    }
    private boolean transferring;
    private UUID ambientPilot;
    private String ambientKey="";
    private Vec3 ambientTarget=Vec3.ZERO;
    private double ambientAltitude;
    private float ambientHeading;
    private int ambientPhase,ambientWait,ambientEpoch;
    public int ambientEpoch(){return ambientEpoch;}
    private boolean shoreDone,shoreRock;
    private Vec3 shoreExit;
    private int shoreDuration=600,shoreActivity;
    public boolean ambient(){return ambientPilot!=null;}
    void configureAmbient(com.cyberspectraa.spacesoul.npc.HumanPilot pilot,String key,Vec3 target,boolean space){
        ambientPilot=pilot.getUUID();ambientKey=key;ambientTarget=target;ambientAltitude=getY();ambientHeading=getYRot();
        ambientPhase=space?AmbientTraffic.SPACE_PATROL:AmbientTraffic.DESCEND;ambientWait=0;
        owner=ambientPilot;entityData.set(IDENTITY_OWNER,java.util.Optional.of(owner));entityData.set(OWNER_NAME,pilot.getName().getString());
        entityData.set(PAINT,VesselPaint.npc(getUUID()));
        entityData.set(VESSEL_NAME,space?"Survey Vessel":"Surface Explorer");entityData.set(RAMP,0f);entityData.set(GEAR,space?0f:1f);
    }
    void prepareAmbientArrival(AmbientTraffic.Arrival approach){
        Vec3 at=approach.start();moveTo(at.x,at.y,at.z,approach.heading(),0);
        setOnGround(false);setDeltaMovement(Vec3.ZERO);entityData.set(PARKED,false);entityData.set(RAMP,0f);entityData.set(GEAR,0f);
        ambientTarget=approach.pad();ambientHeading=approach.heading();ambientAltitude=at.y;
        ambientPhase=AmbientTraffic.TRANSIT;ambientWait=0;shoreDone=false;shoreRock=false;shoreExit=null;
        setBoundingBox(makeBoundingBox());
    }
    void prepareSol(Vec3 at,float yaw){
        moveTo(at.x,at.y,at.z,yaw,0);setOnGround(false);setDeltaMovement(Vec3.ZERO);
        entityData.set(PARKED,false);entityData.set(RAMP,0f);entityData.set(GEAR,0f);
        entityData.set(ACTUAL_SPEED,0f);ambientTarget=at;ambientPhase=AmbientTraffic.SPACE_PATROL;ambientWait=0;
        setBoundingBox(makeBoundingBox());
    }
    boolean stepSol(ServerLevel level,Vec3 delta){
        if(delta.horizontalDistanceSqr()>.00001&&!ambientTurn(level,(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)))){
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);animate(0,.35);return false;
        }
        return ambientMove(level,delta,false,.65);
    }
    private boolean ambientTurn(ServerLevel level,float heading){
        float old=getYRot(),next=swift()?SwiftFit.yawStep(old,heading):NomadHelm.yawStep(old,heading);
        setYRot(next);setBoundingBox(makeBoundingBox());
        if(!AmbientTraffic.clear(this,level,getBoundingBox().inflate(.12,0,.12))){
            setYRot(old);setBoundingBox(makeBoundingBox());return false;
        }
        return Math.abs(Mth.wrapDegrees(next-heading))<.05;
    }
    private boolean ambientMove(ServerLevel level,Vec3 motion,boolean gear,double power){
        if(!AmbientTraffic.clear(this,level,getBoundingBox().inflate(.12,0,.12).expandTowards(motion))){
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);animate(gear?1:0,.50);return false;
        }
        Vec3 before=position();
        setOnGround(false);setDeltaMovement(motion);move(MoverType.SELF,motion);
        Vec3 moved=position().subtract(before);
        entityData.set(ACTUAL_SPEED,(float)(moved.length()*20));animate(gear?1:0,power);fallDistance=0;
        return moved.subtract(motion).lengthSqr()<.0025;
    }
    private void ambientTick(){
        if(!(level() instanceof ServerLevel server))return;
        if(!space()&&ambientPhase==AmbientTraffic.SHORE){shoreTick(server);return;}
        // Never replace a missing pilot or create another ship on reload.
        if(!(getFirstPassenger() instanceof com.cyberspectraa.spacesoul.npc.HumanPilot pilot)||!pilot.isAlive()||!ambientPilot.equals(pilot.getUUID())||!pilot.remembers(getUUID())){
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);entityData.set(PROPULSION,LaunchDynamics.Phase.OFF.ordinal());
            entityData.set(PARKED,!space()&&(ambientPhase==AmbientTraffic.LANDED||ambientPhase==AmbientTraffic.SPOOL));animate(space()?0:1,0);
            return;
        }
        if(space()||ambientPhase!=AmbientTraffic.LANDED&&ambientPhase!=AmbientTraffic.SPOOL)entityData.set(RAMP,0f);
        entityData.set(BANK,0f);setHullPitch(0);
        entityData.set(PROPULSION,(space()?LaunchDynamics.Phase.FLIGHT:ambientPhase==AmbientTraffic.LANDED?LaunchDynamics.Phase.OFF:ambientPhase==AmbientTraffic.SPOOL?LaunchDynamics.Phase.SPOOL:LaunchDynamics.Phase.FLIGHT).ordinal());
        pilot.setYRot(getYRot());pilot.setYHeadRot(getYRot());pilot.setYBodyRot(getYRot());pilot.setXRot(0);pilot.fallDistance=0;fallDistance=0;
        if(space()){
            entityData.set(PARKED,false);
            if(com.cyberspectraa.spacesoul.space.CompressedSol.is(server)&&AmbientTraffic.flySol(this,pilot,server))return;
            Vec3 d=ambientTarget.subtract(position());
            if(d.lengthSqr()<.25||ambientWait>=80){
                setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
                if(tickCount%40==0){Vec3 target=AmbientTraffic.spaceWaypoint(this,server,ambientKey);if(target!=null){ambientTarget=target;ambientWait=0;}}
                animate(0,0);return;
            }
            if(d.horizontalDistanceSqr()>.04&&!ambientTurn(server,(float)Math.toDegrees(Math.atan2(-d.x,d.z)))){ambientWait++;animate(0,.35);return;}
            Vec3 step=d.scale(Math.min(d.length(),swift()?.68:.42)/d.length());
            entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,1,0,false));
            if(ambientMove(server,step,false,.52))ambientWait=0;else ambientWait++;return;
        }
        if(ambientPhase==AmbientTraffic.LANDED){
            entityData.set(PARKED,true);setOnGround(true);setDeltaMovement(Vec3.ZERO);
            entityData.set(ACTUAL_SPEED,0f);entityData.set(TILT,0f);animate(1,0);
            if(!shoreDone){
                boolean opening=entityData.get(RAMP)>.05||(swift()?SwiftInterior.canOpen(this):AmbientTraffic.pad(this,server,position()));
                if(opening){
                    entityData.set(RAMP,(float)KestrelPhysics.approach(entityData.get(RAMP),1,.065));
                    setBoundingBox(makeBoundingBox());
                    if(entityData.get(RAMP)<.95f)return;
                    Vec3 exit=PilotShoreLeave.exit(this,pilot,server);
                    if(exit!=null){
                        shoreExit=exit;shoreRock=false;shoreActivity=0;shoreDuration=400+server.random.nextInt(801);ambientWait=0;ambientPhase=AmbientTraffic.SHORE;
                        pilot.stopRiding();pilot.moveTo(exit.x,exit.y,exit.z,getYRot(),0);
                        pilot.setDeltaMovement(Vec3.ZERO);pilot.setNoAi(false);return;
                    }
                }
                shoreDone=true;ambientWait=0;
            }
            if(++ambientWait<400)return;
            ambientWait=300;
            if(NomadInterior.occupiedByOther(this,pilot))return;
            if(!AmbientTraffic.departureClear(this,server))return;
            ambientAltitude=AmbientJourneyPolicy.atmosphere(server.getMaxBuildHeight());
            ambientPhase=AmbientTraffic.SPOOL;ambientWait=0;return;
        }
        if(ambientPhase==AmbientTraffic.SPOOL){
            entityData.set(PARKED,true);setOnGround(true);setDeltaMovement(Vec3.ZERO);animate(1,.6);
            if(NomadInterior.occupiedByOther(this,pilot)){ambientPhase=AmbientTraffic.LANDED;ambientWait=0;return;}
            entityData.set(RAMP,(float)KestrelPhysics.approach(entityData.get(RAMP),0,.065));setBoundingBox(makeBoundingBox());
            if(entityData.get(RAMP)>.01f)return;
            if(++ambientWait>=LaunchDynamics.profile(swift()).coldTicks()){ambientPhase=ambientAltitude>=AmbientJourneyPolicy.atmosphere(server.getMaxBuildHeight())?AmbientTraffic.DEPART:AmbientTraffic.CLIMB;ambientWait=0;}
            return;
        }
        entityData.set(PARKED,false);
        if(ambientPhase==AmbientTraffic.DEPART){
            double dy=AmbientJourneyPolicy.atmosphere(server.getMaxBuildHeight())-getY();entityData.set(TILT,0f);
            if(dy<=.05){setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);AmbientTraffic.depart(this,pilot,server);return;}
            ambientMove(server,new Vec3(0,Math.min(swift()?1.45:.95,dy),0),dy>20,.78);return;
        }
        if(ambientPhase==AmbientTraffic.CLIMB){
            double dy=ambientAltitude-getY();entityData.set(TILT,0f);
            if(dy<=.05){ambientPhase=AmbientTraffic.TRANSIT;setDeltaMovement(Vec3.ZERO);return;}
            ambientMove(server,new Vec3(0,Math.min(swift()?.44:.30,dy),0),dy>17,.66);return;
        }
        if(ambientPhase==AmbientTraffic.TRANSIT){
            if(!ambientTurn(server,ambientHeading)){setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);animate(0,.55);return;}
            Vec3 d=new Vec3(ambientTarget.x-getX(),0,ambientTarget.z-getZ());
            if(d.length()<.05){if(!ambientMove(server,d,false,.55))return;ambientPhase=AmbientTraffic.DESCEND;setDeltaMovement(Vec3.ZERO);return;}
            double speed=DeploymentPolicy.inbound(swift(),d.length(),getDeltaMovement().horizontalDistance());
            entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,1,gravityFactor(),false));
            ambientMove(server,d.normalize().scale(speed),false,.65);return;
        }
        entityData.set(TILT,(float)KestrelPhysics.approach(entityData.get(TILT),0,4));
        if(!AmbientTraffic.pad(this,server,ambientTarget)){setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);animate(1,.55);return;}
        double remaining=getY()-ambientTarget.y;
        if(remaining<-.05){setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);return;}
        if(remaining<=.045){
            setPos(ambientTarget.x,ambientTarget.y,ambientTarget.z);setOnGround(true);entityData.set(PARKED,true);animate(1,0);
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);ambientPhase=AmbientTraffic.LANDED;ambientWait=0;shoreDone=false;shoreExit=null;return;
        }
        ambientMove(server,new Vec3(0,-AmbientJourneyPolicy.descent(swift(),remaining),0),remaining<20,DeploymentPolicy.power(remaining));
    }
    private void shoreTick(ServerLevel server){
        entityData.set(PARKED,true);setOnGround(true);setDeltaMovement(Vec3.ZERO);
        entityData.set(ACTUAL_SPEED,0f);entityData.set(PROPULSION,LaunchDynamics.Phase.OFF.ordinal());
        entityData.set(RAMP,1f);setBoundingBox(makeBoundingBox());animate(1,0);
        if(!(server.getEntity(ambientPilot) instanceof com.cyberspectraa.spacesoul.npc.HumanPilot pilot)||!pilot.isAlive()||!pilot.remembers(getUUID()))return;
        if(pilot.getVehicle()==this){pilot.setNoAi(true);shoreDone=true;ambientPhase=AmbientTraffic.LANDED;ambientWait=400;return;}
        if(pilot.isPassenger()||shoreExit==null)return;
        pilot.setNoAi(false);
        if(shoreActivity>0){
            pilot.getNavigation().stop();
            if(--shoreActivity==0)shoreRock=PilotShoreLeave.skipStone(this,pilot,server);
            return;
        }
        if(ambientWait<shoreDuration){
            ambientWait++;
            if(ambientWait%40==1){
                if(!shoreRock&&ambientWait>40&&PilotShoreLeave.prepareRock(this,pilot,server)){shoreActivity=30;return;}
                if(!shoreRock&&ambientWait%80==1&&PilotShoreLeave.seekWater(this,pilot,server,shoreExit))return;
                PilotShoreLeave.wander(this,pilot,server,shoreExit);
            }
            return;
        }
        pilot.setItemInHand(InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
        if(pilot.position().distanceToSqr(shoreExit)<=2.25&&PilotShoreLeave.safe(pilot,server,shoreExit)){
            pilot.getNavigation().stop();
            // Only the exact remembered living pilot can reboard this parked ship.
            if(pilot.startRiding(this,true)){
                pilot.setNoAi(true);positionRider(pilot);shoreDone=true;shoreExit=null;
                ambientPhase=AmbientTraffic.LANDED;ambientWait=400;
            }
        }else if(tickCount%40==0){
            if(!PilotShoreLeave.safe(pilot,server,shoreExit)){
                Vec3 alternate=PilotShoreLeave.exit(this,pilot,server);if(alternate!=null)shoreExit=alternate;
            }
            pilot.getNavigation().moveTo(shoreExit.x,shoreExit.y,shoreExit.z,1.1);
        }
    }
    private UUID testOwner;
    private Vec3 patrolHome;
    private float oldTilt,oldBank,oldGear=1,oldExhaust,renderTilt,renderBank,renderGear=1,renderExhaust;
    private int lerpTicks;
    private double tx,ty,tz,tyaw;
    public KestrelEntity(EntityType<? extends KestrelEntity> type,Level level){super(type,level);}
    public static boolean supported(Level level){
        var s=PlanetSurfaces.of(level.dimension());
        return com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(level)||Level.OVERWORLD.equals(level.dimension())||(s!=null&&!s.atmosphereOnly());
    }
    public void assignOwner(Player p){owner=p.getUUID();entityData.set(IDENTITY_OWNER,java.util.Optional.of(owner));entityData.set(OWNER_NAME,p.getGameProfile().getName());}
    public boolean testPilot(){return testOwner!=null&&patrolHome!=null;}
    public void configureTestPilot(UUID owner,Vec3 home){this.testOwner=owner;this.patrolHome=home;entityData.set(PAINT,VesselPaint.npc(getUUID()));entityData.set(SPEED,1);}
    public void removeTestPilot(){
        if(testOwner==null)return;
        TestPilot.forget(this,testOwner);
        for(Entity rider:List.copyOf(getPassengers()))if(rider.getTags().contains(TestPilot.PILOT_TAG))rider.discard();
        discard();
    }
    private void patrol(){
        if(!(level() instanceof ServerLevel server))return;
        if(!TestPilot.claim(this,testOwner)||!TestPilot.ownerOnline(server.getServer(),testOwner)||!(getFirstPassenger() instanceof com.cyberspectraa.spacesoul.npc.HumanPilot pilot)||!pilot.isAlive()){
            removeTestPilot();return;
        }
        entityData.set(PARKED,false);entityData.set(RAMP,0f);
        double t=tickCount*.025;
        // Gentle bounded local patrol, not astronomical travel or a real NPC navigation AI.
        Vec3 target=patrolHome.add(Math.sin(t)*2.5,Math.sin(t*.7)*.5,Math.cos(t)*2.5);
        Vec3 velocity=target.subtract(position()).scale(.09);
        if(velocity.length()>.12)velocity=velocity.normalize().scale(.12);
        if(!server.hasChunkAt(BlockPos.containing(position().add(velocity)))||!server.noCollision(this,getBoundingBox().move(velocity))||com.cyberspectraa.spacesoul.space.CompressedSol.is(level())&&!com.cyberspectraa.spacesoul.space.CompressedSol.clear(position(),position().add(velocity)))velocity=Vec3.ZERO;
        setDeltaMovement(velocity);move(MoverType.SELF,velocity);
        double yaw=Math.toRadians(getYRot());Vec3 forward=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
        int direction=Math.abs(velocity.dot(forward))<.015?0:velocity.dot(forward)>0?1:-1;
        entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,direction,gravityFactor(),false));
        entityData.set(BANK,(float)NomadFit.bank(oldBank,Math.abs(velocity.x)<.02?0:velocity.x>0?1:-1,0,false));
        animate(0,space()?.65:.55);entityData.set(ACTUAL_SPEED,(float)(velocity.length()*20));
        float look=(float)(Math.sin(t*1.8)*32);
        pilot.setYRot(getYRot()+look);pilot.setYHeadRot(getYRot()+look);pilot.setYBodyRot(getYRot());
        pilot.setXRot((float)(Math.sin(t*1.2)*8));pilot.fallDistance=0;fallDistance=0;
    }
    @Override protected void defineSynchedData(){entityData.define(PAINT,0);entityData.define(REGISTRATION,"");entityData.define(VESSEL_NAME,"");entityData.define(OWNER_NAME,"");entityData.define(IDENTITY_OWNER,java.util.Optional.empty());entityData.define(HULL_PITCH,0f);entityData.define(DEPLOYING,false);entityData.define(DEPLOY_PHASE,0);entityData.define(PROPULSION,LaunchDynamics.Phase.OFF.ordinal());entityData.define(TILT,0f);entityData.define(BANK,0f);entityData.define(SPEED,KestrelPhysics.DEFAULT_SPEED);entityData.define(ACTUAL_SPEED,0f);entityData.define(GEAR,1f);entityData.define(EXHAUST,0f);entityData.define(RAMP,0f);entityData.define(PARKED,false);entityData.define(OPEN_LOCKERS,0);entityData.define(CABIN_WALKER,java.util.Optional.empty());}
    public boolean mouseSteering(){return modern()&&space()&&mousePreferred&&tickCount-lastInput<=8;}
    public float hullPitch(){return level().isClientSide?renderHullPitch:hullPitch;}
    public float hullPitch(float partial){return level().isClientSide?Mth.lerp(partial,oldHullPitch,renderHullPitch):hullPitch;}
    public void steerMouse(ServerPlayer p){
        if(!mouseSteering()||getFirstPassenger()!=p)return;
        turnCosmic(p.getYRot(),p);
        setHullPitch(swift()?SwiftFit.pitchStep(hullPitch,p.getXRot()):NomadHelm.pitchStep(hullPitch,p.getXRot()));
    }
    public void levelHull(){setHullPitch(NomadHelm.pitchStep(hullPitch,0));}
    private void setHullPitch(float next){
        if(hullPitch==next)return;
        hullPitch=next;entityData.set(HULL_PITCH,next);
        if(modern())setBoundingBox(makeBoundingBox());
    }
    public float pickTilt(){return level().isClientSide?renderTilt:entityData.get(TILT);}
    public float pickGear(){return level().isClientSide?renderGear:entityData.get(GEAR);}
    public float pickRamp(){return level().isClientSide?renderRamp:entityData.get(RAMP);}
    public float pickExhaust(){return level().isClientSide?renderExhaust:entityData.get(EXHAUST);}
    public float pickLocker(int i){return i>=0&&i<CabinPolicy.LOCKERS?(level().isClientSide?renderLocker[i]:(entityData.get(OPEN_LOCKERS)&(1<<i))!=0?1:0):0;}
    public float trafficTilt(){return entityData.get(TILT);}
    public float tilt(float partial){return Mth.lerp(partial,oldTilt,renderTilt);}
    public float bank(float partial){return Mth.lerp(partial,oldBank,renderBank);}
    public boolean wayfarer(){return getType()==com.cyberspectraa.spacesoul.item.SoulEntities.WAYFARER.get();}
    public boolean nomad(){return getType()==com.cyberspectraa.spacesoul.item.SoulEntities.NOMAD.get();}
    public boolean swift(){return getType()==com.cyberspectraa.spacesoul.item.SoulEntities.SWIFT.get();}
    public boolean modern(){return nomad()||swift();}
    public boolean ownedBy(Player p){return owner!=null&&owner.equals(p.getUUID());}
    public boolean cabinMember(Player p){return entityData.get(CABIN_WALKER).filter(p.getUUID()::equals).isPresent();}
    public boolean cabinActive(){return nomad()&&space()&&entityData.get(CABIN_WALKER).isPresent();}
    public void setCabinWalker(UUID id){entityData.set(CABIN_WALKER,java.util.Optional.ofNullable(id));}
    public double cabinBank(){return entityData.get(BANK);}
    public Vec3 seatPosition(){double yaw=Math.toRadians(getYRot());return new Vec3(getX()-Math.sin(yaw)*riderZ(),getY()+getPassengersRidingOffset(),getZ()+Math.cos(yaw)*riderZ());}
    public boolean parked(){return modern()&&entityData.get(PARKED);}
    public float rampState(){return entityData.get(RAMP);}
    @Override protected AABB makeBoundingBox(){return swift()?SwiftInterior.envelope(this):nomad()?NomadInterior.envelope(this):super.makeBoundingBox();}
    public List<AABB> interiorBoxes(){
        boolean open=rampState()>=NomadRamp.OPEN;
        if(cachedX!=getX()||cachedY!=getY()||cachedZ!=getZ()||cachedYaw!=getYRot()||cachedOpen!=open){
            cachedInterior=List.copyOf(swift()?SwiftInterior.boxes(this):NomadInterior.boxes(this));cachedX=getX();cachedY=getY();cachedZ=getZ();cachedYaw=getYRot();cachedOpen=open;
        }
        return cachedInterior;
    }
    public boolean physicalInstruments(){return wayfarer()||modern();}
    public String shipName(){return swift()?"Swift S-2":nomad()?"Nomad N-01":wayfarer()?"Wayfarer S2":"Kestrel";}
    public float ramp(float partial){return Mth.lerp(partial,oldRamp,renderRamp);}
    public float gear(float partial){return Mth.lerp(partial,oldGear,renderGear);}
    public float exhaust(float partial){return Mth.lerp(partial,oldExhaust,renderExhaust);}
    public void clearPilotInput(){input=0;lastInput=-100;setDeltaMovement(Vec3.ZERO);}
    public int localSpaceInput(ServerPlayer p){
        return space()&&getFirstPassenger()==p&&p.isAlive()&&!p.isSpectator()&&tickCount-lastInput<=8&&rampState()<=.01f?input:0;
    }
    public void localSpaceVisual(int forward,int vertical,int strafe,double step){
        if(!space()||!modern())return;
        boolean powered=step>.01||forward!=0||vertical!=0||strafe!=0;
        entityData.set(TILT,(float)KestrelPhysics.tilt(entityData.get(TILT),powered?forward:0,0,vertical!=0||!powered));
        animate(0,powered?.55:0);
    }
    public void cosmicSpeed(double speed){if(space())entityData.set(ACTUAL_SPEED,(float)Math.max(0,speed));}
    private void animate(double gear,double exhaust){
        entityData.set(GEAR,(float)KestrelPhysics.approach(entityData.get(GEAR),gear,.09));
        entityData.set(EXHAUST,(float)KestrelPhysics.approach(entityData.get(EXHAUST),exhaust,.13));
    }
    private double riderZ(){return swift()?SwiftFit.RIDER_Z:nomad()?NomadFit.RIDER_Z:wayfarer()?WayfarerFit.RIDER_Z:KestrelFit.RIDER_Z;}
    public double localLimit(int level){return swift()?SwiftFit.localLimit(level):KestrelPhysics.localLimit(level);}
    public double cruiseLimit(int level){return swift()?SwiftFit.cruiseLimit(level):KestrelPhysics.cruiseLimit(level);}
    public int speedLevel(){return entityData.get(SPEED);}
    public float actualSpeed(){return entityData.get(ACTUAL_SPEED);}
    public boolean space(){return com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(level());}
    public boolean transferring(){return transferring;}
    /** Turn about the seat so yaw changes cannot shift the player's astronomical position. */
    public void guideHeading(Vec3 direction){
        if(!space()||level().isClientSide||!(getFirstPassenger() instanceof ServerPlayer p))return;
        if(Math.hypot(direction.x,direction.z)<1e-5)return;
        turnCosmic((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)),p);
    }
    private void turnCosmic(float heading,Player pilot){
        float next=swift()?SwiftFit.yawStep(getYRot(),heading):NomadHelm.yawStep(getYRot(),heading);
        if(Math.abs(next-getYRot())<.001)return;
        Vec3 seat=pilot.position();
        setYRot(next);
        setPos(NomadHelm.originX(seat.x,next,riderZ()),seat.y-getPassengersRidingOffset(),NomadHelm.originZ(seat.z,next,riderZ()));
        if(modern())setBoundingBox(makeBoundingBox());
        positionRider(pilot);
    }
    public boolean wantsLaunch(){return (!modern()||propulsion.phase()==LaunchDynamics.Phase.FLIGHT)&&tickCount-lastInput<=8&&(input&KestrelPhysics.UP)!=0&&(!modern()||(swift()?SwiftFit.canLift(entityData.get(RAMP)):NomadFit.canLift(entityData.get(RAMP))));}
    public boolean pilotFits(Player p){double w=Math.max(.6,p.getBbWidth()),h=Math.max(1.8,p.getBbHeight());return swift()?SwiftFit.fits(w,h):nomad()?NomadFit.fits(w,h):wayfarer()?WayfarerFit.fits(w,h):KestrelFit.fits(w,h);}
    public double gravityFactor(){return EntityGravity.factor(level());}
    public boolean ready(){return supported(level())&&KestrelPhysics.ready(gravityFactor());}
    public void controls(ServerPlayer p,int mask,int speed){
        if(p==getFirstPassenger()&&p.isAlive()&&!p.isSpectator()&&(modern()?NomadHelm.validInput(mask):KestrelPhysics.valid(mask))&&KestrelPhysics.validSpeed(speed)){
            entityData.set(SPEED,speed);
            input=NomadHelm.movement(mask);mousePreferred=modern()&&NomadHelm.mouse(mask);lastInput=tickCount;
        }
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){
            oldHullPitch=renderHullPitch;renderHullPitch=Mth.lerp(.65f,renderHullPitch,entityData.get(HULL_PITCH));
            for(int i=0;i<CabinPolicy.LOCKERS;i++){oldLocker[i]=renderLocker[i];renderLocker[i]=Mth.lerp(.32f,renderLocker[i],(entityData.get(OPEN_LOCKERS)&(1<<i))!=0?1f:0f);}
            oldTilt=renderTilt;oldBank=renderBank;oldGear=renderGear;oldExhaust=renderExhaust;oldRamp=renderRamp;
            renderTilt=Mth.lerp(.50f,renderTilt,entityData.get(TILT));renderBank=Mth.lerp(.50f,renderBank,entityData.get(BANK));
            renderGear=Mth.lerp(.50f,renderGear,entityData.get(GEAR));renderExhaust=Mth.lerp(.50f,renderExhaust,entityData.get(EXHAUST));renderRamp=Mth.lerp(.50f,renderRamp,entityData.get(RAMP));
            if(cabinActive()&&lerpTicks>0){
                // Finish a queued hull correction immediately rather than sliding the deck for several ticks under the walker.
                setPos(tx,ty,tz);setYRot((float)tyaw);xo=tx;yo=ty;zo=tz;yRotO=(float)tyaw;lerpTicks=0;
            }
            if(lerpTicks>0){
                setPos(getX()+(tx-getX())/lerpTicks,getY()+(ty-getY())/lerpTicks,getZ()+(tz-getZ())/lerpTicks);
                setYRot(getYRot()+Mth.wrapDegrees((float)tyaw-getYRot())/lerpTicks);
                lerpTicks--;
            }
            if(modern())setBoundingBox(makeBoundingBox());
            return;
        }
        ensureIdentity();
        if(nomad()&&(tickCount<=1||tickCount%20==0))NomadBunks.track(this,owner);
        if(swift()&&entityData.get(OPEN_LOCKERS)!=0&&level() instanceof ServerLevel server){var user=owner==null?null:server.getServer().getPlayerList().getPlayer(owner);if(user==null||!cargoAccess(user)||!(user.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu)||menu.getContainer()!=swiftCargo)entityData.set(OPEN_LOCKERS,0);}
        if(nomad()&&entityData.get(OPEN_LOCKERS)!=0&&level() instanceof ServerLevel server){
            var user=owner==null?null:server.getServer().getPlayerList().getPlayer(owner);
            int open=entityData.get(OPEN_LOCKERS);
            for(int i=0;i<CabinPolicy.LOCKERS;i++)if((open&(1<<i))!=0&&(user==null||!lockerAccess(user,i)||!(user.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu)||menu.getContainer()!=lockers[i]))open&=~(1<<i);
            entityData.set(OPEN_LOCKERS,open);
        }
        oldTilt=entityData.get(TILT);oldBank=entityData.get(BANK);
        if(!supported(level())){ejectPassengers();setDeltaMovement(Vec3.ZERO);return;}
        if(testPilot()){patrol();return;}
        if(ambient()){ambientTick();return;}
        if(deploying()){deploymentTick();return;}
        if(cabinActive()&&level() instanceof ServerLevel server){
            UUID id=entityData.get(CABIN_WALKER).orElse(null);
            ServerPlayer walker=id==null?null:server.getServer().getPlayerList().getPlayer(id);
            if(walker!=null&&(!walker.isAlive()||walker.level()!=level()||!CabinTravel.tagged(walker)))setCabinWalker(null);
        }
        Player pilot=getFirstPassenger() instanceof Player p&&p.isAlive()&&!p.isSpectator()?p:null;
        int mask=pilot!=null&&tickCount-lastInput<=8?input:0;
        if(pilot==null){input=0;lastInput=-100;}
        int forward=KestrelPhysics.axis(mask,KestrelPhysics.FORWARD,KestrelPhysics.BACK);
        int strafe=KestrelPhysics.axis(mask,KestrelPhysics.RIGHT,KestrelPhysics.LEFT);
        int vertical=KestrelPhysics.axis(mask,KestrelPhysics.UP,KestrelPhysics.DOWN);
        double g=gravityFactor();
        boolean ascentRequested=vertical>0;
        boolean occupiedInterlock=false;
        if(nomad()){
            entityData.set(PARKED,!space()&&onGround());
            boolean other=parked()&&NomadInterior.occupiedByOther(this,pilot);
            if(other){occupiedInterlock=true;vertical=0;forward=0;strafe=0;}
            entityData.set(RAMP,(float)KestrelPhysics.approach(entityData.get(RAMP),NomadFit.rampTarget(space(),onGround(),pilot!=null&&!other),.065));
            if(!NomadFit.canLift(entityData.get(RAMP))){forward=0;strafe=0;if(vertical>0)vertical=0;}
        }
        if(swift()){
            entityData.set(PARKED,!space()&&onGround());
            boolean canopyClear=onGround()&&(pilot!=null||entityData.get(RAMP)>=.95||SwiftInterior.canOpen(this));
            entityData.set(RAMP,(float)SwiftFit.canopy(entityData.get(RAMP),space(),canopyClear,pilot!=null));
            setBoundingBox(makeBoundingBox());
            if(!SwiftFit.canLift(entityData.get(RAMP))){forward=0;strafe=0;if(vertical>0)vertical=0;}
        }
        if(space()){
            propulsion.reset();entityData.set(PROPULSION,LaunchDynamics.Phase.OFF.ordinal());
            // Astronomical displacement is owned by AstroFlight, not by vanilla entity motion.
            boolean manual=pilot instanceof ServerPlayer serverPilot&&com.cyberspectraa.spacesoul.flight.AstroFlight.manualShipSteering(serverPilot);
            float turn=manual?Mth.wrapDegrees(pilot.getYRot()-getYRot()):0;
            if(manual&&!mouseSteering())turnCosmic(pilot.getYRot(),pilot);
            if(!manual){forward=0;strafe=0;vertical=0;}
            entityData.set(BANK,(float)(nomad()?NomadFit.bank(oldBank,strafe,turn,false):KestrelPhysics.bank(oldBank,strafe,turn,false)));
            ServerPlayer operator=pilot instanceof ServerPlayer sp?sp:owner!=null&&cabinActive()&&level() instanceof ServerLevel sl?sl.getServer().getPlayerList().getPlayer(owner):null;
            boolean active=operator!=null&&com.cyberspectraa.spacesoul.flight.AstroFlight.shipPowered(operator);
            if(forward==0&&strafe==0&&vertical==0&&active)forward=1;
            entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,active?forward:0,g,vertical!=0||!active));
            if(operator==null||!com.cyberspectraa.spacesoul.flight.AstroFlight.sharedLocalMode(operator))animate(0,WayfarerFit.exhaustTarget(true,false,pilot!=null||cabinActive(),active,vertical,g));
            if(pilot==null){if(!cabinActive())entityData.set(ACTUAL_SPEED,0f);levelHull();}
            setDeltaMovement(Vec3.ZERO);fallDistance=0;return;
        }
        if(!modern())levelHull();
        LaunchDynamics.Profile handling=LaunchDynamics.profile(swift());
        boolean groundContact=onGround();
        boolean launch=ready()&&(!groundContact||vertical>0);
        if(modern()){
            boolean sealed=!occupiedInterlock&&entityData.get(RAMP)<=.01f;
            boolean permitted=propulsion.tick(handling,groundContact,pilot!=null,ascentRequested,sealed,ready());
            entityData.set(PROPULSION,propulsion.phase().ordinal());
            launch=launch&&permitted;
        }
        // No taxi acceleration while parked: lift first.
        if(!launch){forward=0;strafe=0;if(vertical>0)vertical=0;}
        float change=0;
        if(pilot!=null&&launch&&(forward!=0||strafe!=0||vertical!=0)){
            change=Mth.wrapDegrees(pilot.getYRot()-getYRot());
            float prior=getYRot();setYRot(prior+(modern()?(float)LaunchDynamics.yawStep(handling,change):Mth.clamp(change,-8,8)));
            if(modern()){
                setBoundingBox(makeBoundingBox());
                if(!level().noCollision(this)){setYRot(prior);setBoundingBox(makeBoundingBox());}
            }
        }
        double ground=level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,blockPosition().getX(),blockPosition().getZ());
        double clearance=Math.max(0,getY()-ground);
        double targetY=pilot==null?-.14:vertical>0?KestrelPhysics.ascent(speedLevel())*(modern()?handling.ascentScale():1):vertical<0?(clearance>16?-.65:modern()?-handling.descent():-.20):0;
        if(modern()&&vertical>0&&clearance<3)targetY=Math.min(targetY,swift()?.30:.21);
        if(modern()&&groundContact){forward=0;strafe=0;}
        if(modern()){
            float prior=hullPitch,priorBank=entityData.get(BANK);
            float pitch=(float)DirectionalFlight.pitch(swift(),prior,pilot==null?0:pilot.getXRot(),clearance,forward,vertical,pilot!=null&&!groundContact&&launch);
            double desiredBank=nomad()?Mth.clamp(-strafe*7-change*.35,-9,9):Mth.clamp(-strafe*13-change*.65,-18,18);
            entityData.set(BANK,(float)(groundContact?0:DirectionalFlight.bank(oldBank,desiredBank,clearance,swift())));
            setHullPitch(groundContact?0:pitch);
            setBoundingBox(makeBoundingBox());
            if(!groundContact&&!level().noCollision(this,getBoundingBox())){
                entityData.set(BANK,priorBank);setHullPitch(prior);setBoundingBox(makeBoundingBox());
            }
        }else entityData.set(BANK,(float)KestrelPhysics.bank(oldBank,strafe,change,onGround()));
        double power=modern()&&groundContact?propulsion.groundPower(handling):WayfarerFit.exhaustTarget(false,onGround(),pilot!=null,forward!=0||strafe!=0,vertical,g);
        animate(WayfarerFit.gearTarget(false,onGround(),getY()-ground,vertical),power);
        if(onGround()&&targetY<=0){
            setDeltaMovement(Vec3.ZERO);entityData.set(ACTUAL_SPEED,0f);
            entityData.set(TILT,(float)KestrelPhysics.tilt(oldTilt,0,g,true));
            return;
        }
        double angle=modern()?LaunchDynamics.tilt(handling,oldTilt,forward,g,vertical!=0||pilot==null):KestrelPhysics.tilt(oldTilt,forward,g,vertical!=0||pilot==null);
        if(modern()){
            double worldTarget=pilot==null?0:forward*(vertical!=0?30.0:60.0);
            angle=DirectionalFlight.podAngle(oldTilt,worldTarget,hullPitch,entityData.get(BANK),g,handling.tiltRate());
        }
        entityData.set(TILT,(float)angle);
        Vec3 old=getDeltaMovement();
        double yaw=Math.toRadians(getYRot());
        Vec3 dir=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
        Vec3 side=new Vec3(-Math.cos(yaw),0,-Math.sin(yaw));
        double thrustFraction=Math.max(0,forward*Math.sin(Math.toRadians(angle+(modern()?hullPitch:0))))/Math.sin(Math.toRadians(60));
        double limit=localLimit(speedLevel());
        Vec3 desired=dir.scale(forward*limit*Math.min(1,thrustFraction)).add(side.scale(strafe*limit*.65));
        if(modern()&&vertical==0&&forward>0&&pilot!=null&&!groundContact)targetY=DirectionalFlight.climb(hullPitch,Math.min(limit,Math.hypot(old.x,old.z)),KestrelPhysics.ascent(speedLevel())*handling.ascentScale());
        if(desired.length()>limit)desired=desired.normalize().scale(limit);
        Vec3 h=new Vec3(old.x,0,old.z);
        Vec3 diff=desired.subtract(h);
        boolean braking=desired.lengthSqr()<h.lengthSqr()||desired.dot(h)<0;
        double maxStep=modern()?LaunchDynamics.horizontalStep(handling,angle,braking):KestrelPhysics.horizontalStep(angle);
        if(diff.length()>maxStep)diff=diff.normalize().scale(maxStep);
        Vec3 velocity=h.add(diff).add(0,modern()?LaunchDynamics.vertical(handling,old.y,targetY,DirectionalFlight.effectiveAngle(angle,hullPitch,entityData.get(BANK)),g):KestrelPhysics.vertical(old.y,targetY,angle,g),0);
        // Keep an unoccupied or unqualified ship near the surface launch boundary.
        if(getY()>=level().getMaxBuildHeight()+32)velocity=new Vec3(velocity.x,Math.min(0,velocity.y),velocity.z);
        if(!level().hasChunkAt(BlockPos.containing(position().add(velocity))))velocity=new Vec3(0,velocity.y,0);
        // Vanilla move derives Y from the AABB bottom. Restore the hull origin
        // after moving the pitched/rolled envelope to avoid accumulating drift.
        double originOffset=modern()?getY()-getBoundingBox().minY:0;
        setDeltaMovement(velocity);
        move(MoverType.SELF,velocity);
        if(modern()&&onGround()){
            // Conservative envelope touched terrain: settle flat at its supported bottom.
            double bottom=getBoundingBox().minY;
            entityData.set(BANK,0f);setHullPitch(0);setPos(getX(),bottom,getZ());setBoundingBox(makeBoundingBox());
        }else if(Math.abs(originOffset)>1e-7)setPos(getX(),getBoundingBox().minY+originOffset,getZ());
        if(modern())entityData.set(PARKED,onGround());
        if(horizontalCollision)setDeltaMovement(0,getDeltaMovement().y,0);
        if(verticalCollision)setDeltaMovement(getDeltaMovement().x,0,getDeltaMovement().z);
        entityData.set(ACTUAL_SPEED,(float)(getDeltaMovement().length()*20));
        fallDistance=0;
        if(pilot!=null){
            pilot.fallDistance=0;
        }
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
        // Sector handoffs are discrete changes of local frame, never a flight
        // animation through tens of kilometres of vanilla coordinates.
        if(cabinActive()||distanceToSqr(x,y,z)>512.0*512){
            setPos(x,y,z);setYRot(yaw);
            xo=x;yo=y;zo=z;yRotO=yaw;
            lerpTicks=0;return;
        }
        tx=x;ty=y;tz=z;tyaw=yaw;lerpTicks=Math.max(1,steps);
    }
    @Override protected boolean canAddPassenger(Entity p){return getPassengers().isEmpty()&&(ambient()?p instanceof com.cyberspectraa.spacesoul.npc.HumanPilot h&&ambientPilot.equals(h.getUUID())&&h.remembers(getUUID()):testPilot()?p instanceof com.cyberspectraa.spacesoul.npc.HumanPilot&&p.getTags().contains(TestPilot.PILOT_TAG):p instanceof Player player&&pilotFits(player));}
    @Override public double getPassengersRidingOffset(){return swift()?SwiftFit.RIDER_Y:nomad()?NomadFit.RIDER_Y:wayfarer()?WayfarerFit.RIDER_Y:KestrelFit.RIDER_Y;}
    @Override protected void positionRider(Entity p,MoveFunction move){
        if(!hasPassenger(p))return;
        double yaw=Math.toRadians(getYRot());
        move.accept(p,getX()-Math.sin(yaw)*riderZ(),getY()+getPassengersRidingOffset(),getZ()+Math.cos(yaw)*riderZ());
        if(p instanceof LivingEntity rider){rider.setYBodyRot(getYRot());}
    }
    @Override public InteractionResult interact(Player p,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
        if(modern()&&!ShipPicking.reachable(this,p))return InteractionResult.PASS;
        if(deploying()){if(!level().isClientSide)p.displayClientMessage(Component.literal("Wait until the spacecraft has landed."),true);return InteractionResult.FAIL;}
        if(!level().isClientSide){
            if(ambient()){p.displayClientMessage(Component.literal("This spacecraft belongs to an independent pilot."),true);return InteractionResult.FAIL;}
            if(testPilot()){p.displayClientMessage(Component.literal("Test pilot ship. Contact it using C from your own Nomad."),true);return InteractionResult.FAIL;}
            if(!supported(level()))return InteractionResult.FAIL;
            if(owner!=null&&!owner.equals(p.getUUID())&&(space()||!p.isCreative())){
                p.displayClientMessage(Component.literal("This test ship belongs to another player."),true);return InteractionResult.FAIL;
            }
            if(nomad()&&p instanceof ServerPlayer server&&furnitureAccess(p)){
                var target=NomadInterior.target(this,p);
                if(target==CabinInteraction.Target.BUNK){restAtBunk(server);return InteractionResult.SUCCESS;}
                if(target==CabinInteraction.Target.LIFE_SUPPORT){
                    p.displayClientMessage(Component.literal(cabinField()?"Life support active: sealed space cabin. Solar heat still dangerous.":"Life support standby: field activates in sealed space cabin. Keep your Atmosphere Module equipped outside."),false);return InteractionResult.SUCCESS;}
                int locker=target.locker();
                if(locker>=0){openLocker(server,locker);return InteractionResult.SUCCESS;}
                if(space()&&cabinMember(p)&&target==CabinInteraction.Target.SEAT&&!isVehicle()&&pilotFits(p)){
                    if(p.startRiding(this,true)){CabinTravel.finish(server,this);positionRider(p);}
                    return InteractionResult.SUCCESS;
                }
            }
            if(swift()&&p instanceof ServerPlayer server&&!p.isShiftKeyDown()&&cargoAccess(p)&&SwiftInterior.cargoHit(this,p)){openCargo(server);return InteractionResult.SUCCESS;}
            if(swift()&&!p.isShiftKeyDown()&&!SwiftInterior.seatHit(this,p)){
                p.displayClientMessage(Component.literal("Climb onto a side foothold with the canopy open, then right-click the seat."),true);return InteractionResult.FAIL;
            }
            if(nomad()&&!p.isShiftKeyDown()&&!NomadInterior.seatHit(this,p)){
                p.displayClientMessage(Component.literal("Enter using the rear ramp and right-click the pilot seat."),true);return InteractionResult.FAIL;
            }
            if(p.isShiftKeyDown()){
                if(modern()&&!cargoEmpty()){p.displayClientMessage(Component.literal("Empty all ship cargo before packing the ship."),true);return InteractionResult.FAIL;}
                if(!space()&&!isVehicle()&&onGround()&&(!nomad()||!NomadInterior.inside(this,p)&&!NomadInterior.occupiedByOther(this,null))){
                    if(!p.isCreative())spawnAtLocation(swift()?SoulItems.SWIFT.get():nomad()?SoulItems.NOMAD.get():wayfarer()?SoulItems.WAYFARER.get():SoulItems.KESTREL.get());
                    discard();
                }
            }else if(!isVehicle()&&ready()&&pilotFits(p)&&!space()&&(!modern()||onGround())){
                if(owner==null)assignOwner(p);
                p.startRiding(this);
                p.displayClientMessage(Component.literal("Space: lift | WASD: fly | Sprint: descend | Wheel: speed | Sneak: exit"),true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    /** Preflight and transfer the only pilot with the same ship UUID and Swift cargo. Single pilot only.
     * Leave the original untouched until the destination copy is spawned and boarded. */
    public boolean transferPilot(ServerPlayer p,ServerLevel destination,double x,double y,double z,float yaw,float pitch){
        if(transferring||ShipArrival.active(p)||p.getVehicle()!=this||getFirstPassenger()!=p||!(level() instanceof ServerLevel source)||source==destination||!supported(destination)||!pilotFits(p))return false;
        if(destination.getEntity(getUUID())!=null)return false;
        if(!(getType().create(destination) instanceof KestrelEntity next))return false;
        ensureIdentity();next.setUUID(getUUID());next.owner=owner;next.vesselSerial=vesselSerial;
        next.entityData.set(PAINT,paintScheme());next.entityData.set(REGISTRATION,registration());next.entityData.set(VESSEL_NAME,customVesselName());
        next.entityData.set(OWNER_NAME,entityData.get(OWNER_NAME));next.entityData.set(IDENTITY_OWNER,java.util.Optional.ofNullable(owner));next.entityData.set(SPEED,speedLevel());next.mousePreferred=mousePreferred;
        if(swift())next.loadCargo(cargoTag());
        if(nomad())next.loadNomadCargo(nomadCargoTag()); // source retained until the existing transaction commits
        double heading=Math.toRadians(yaw);
        // x/y/z designate the pilot feet, not the hull centre.
        next.moveTo(x+Math.sin(heading)*riderZ(),y-getPassengersRidingOffset(),z-Math.cos(heading)*riderZ(),yaw,0);
        var bounds=next.getBoundingBox();
        for(double cx:new double[]{bounds.minX,bounds.maxX})for(double cz:new double[]{bounds.minZ,bounds.maxZ}){
            BlockPos at=BlockPos.containing(cx,next.getY(),cz);
            if(!destination.getWorldBorder().isWithinBounds(at))return false;
            if(com.cyberspectraa.spacesoul.space.CompressedSol.vacuum(destination)){
                if(destination.getChunkSource().getChunkNow(at.getX()>>4,at.getZ()>>4)==null)return false;
            }else destination.getChunkAt(at);
        }
        if(!destination.noCollision(next)||!destination.getEntitiesOfClass(KestrelEntity.class,bounds).isEmpty())return false;
        // Keep both sides ticking while the client changes dimensions. Each pilot
        // has its own ticket identifier and distinct reserved space frame.
        destination.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,new net.minecraft.world.level.ChunkPos(BlockPos.containing(x,y,z)),2,p.getId());
        source.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,new net.minecraft.world.level.ChunkPos(blockPosition()),2,p.getId());
        if(!destination.addFreshEntity(next))return false;
        Vec3 old=p.position();float oldYaw=p.getYRot(),oldPitch=p.getXRot();
        boolean success=false;
        transferring=true;
        try{
            p.stopRiding();
            if(p.isPassenger())return false;
            p.teleportTo(destination,x,y,z,yaw,pitch);
            if(p.level()==destination&&p.startRiding(next,true)&&p.getVehicle()==next&&next.getFirstPassenger()==p){
                next.positionRider(p);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;success=true;
                ShipArrival.begin(p,next);
            }
        }finally{
            try{
                if(!success){
                    next.transferring=true;
                    if(p.getVehicle()==next)p.stopRiding();
                    next.discard();
                    if(p.level()!=source)p.teleportTo(source,old.x,old.y,old.z,oldYaw,oldPitch);
                    if(p.level()==source&&!p.isPassenger()&&p.startRiding(this,true))positionRider(p);
                    if(p.level()==source&&!isRemoved()&&(p.getVehicle()==this||!p.isPassenger()))ShipArrival.begin(p,this);
                    else p.sendSystemMessage(Component.literal("Transfer cancelled: ship retained at its original location; seat recovery failed."));
                }
            }finally{transferring=false;}
        }
        if(success)discard(); // the new Nomad updates its bunk lookup after the transaction, in tick()
        return success;
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){
        if(p instanceof Player player&&cabinMember(player)&&cabinActive())return CabinTravel.aisle(this);
        if(onGround()){
            if(swift()){Vec3 exit=SwiftInterior.exit(this,p);if(exit!=null)return exit;}
            if(nomad())return NomadInterior.world(this,new Vec3(0,NomadFit.DECK+.02,-1.70));
            int d=nomad()?9:5;
            for(int[] offset:new int[][]{{d,0},{-d,0},{0,d},{0,-d}}){
                Vec3 at=position().add(offset[0],.05,offset[1]);
                if(level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position())))&&level().getBlockState(net.minecraft.core.BlockPos.containing(at.subtract(0,.2,0))).isSolidRender(level(),net.minecraft.core.BlockPos.containing(at.subtract(0,.2,0))))return at;
            }
        }
        return super.getDismountLocationForPassenger(p);
    }
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return !isRemoved()&&!parked()&&!cabinActive();}
    @Override public boolean isPushable(){return false;}
    @Override public boolean hurt(DamageSource source,float amount){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag tag){owner=tag.hasUUID("Owner")?tag.getUUID("Owner"):null;
        entityData.set(PAINT,tag.contains("PaintScheme",99)?VesselPaint.clean(tag.getInt("PaintScheme")):tag.hasUUID("AmbientPilot")||tag.hasUUID("TestOwner")?VesselPaint.npc(getUUID()):0);
        vesselSerial=0;entityData.set(REGISTRATION,"");entityData.set(IDENTITY_OWNER,java.util.Optional.ofNullable(owner));
        String savedName=VesselIdentity.cleanName(tag.getString("VesselName"));entityData.set(VESSEL_NAME,savedName==null?"":savedName);
        String savedOwner=tag.getString("VesselOwnerName");entityData.set(OWNER_NAME,savedOwner.matches("[A-Za-z0-9_]{1,16}")?savedOwner:"");
        if(tag.hasUUID("AmbientPilot")){
            ambientPilot=tag.getUUID("AmbientPilot");ambientKey=tag.getString("AmbientKey");
            ambientTarget=new Vec3(tag.getDouble("AmbientX"),tag.getDouble("AmbientY"),tag.getDouble("AmbientZ"));
            ambientAltitude=tag.getDouble("AmbientAltitude");ambientHeading=tag.getFloat("AmbientHeading");
            ambientEpoch=Math.max(0,tag.getInt("AmbientEpoch"));ambientPhase=Mth.clamp(tag.getInt("AmbientPhase"),0,7);ambientWait=Mth.clamp(tag.getInt("AmbientWait"),0,1200);
            shoreDone=tag.getBoolean("ShoreDone");shoreRock=tag.getBoolean("ShoreRock");shoreActivity=Mth.clamp(tag.getInt("ShoreActivity"),0,30);shoreDuration=tag.contains("ShoreDuration")?Mth.clamp(tag.getInt("ShoreDuration"),400,1200):600;
            if(tag.contains("ShoreX")&&tag.contains("ShoreY")&&tag.contains("ShoreZ")){
                Vec3 exit=new Vec3(tag.getDouble("ShoreX"),tag.getDouble("ShoreY"),tag.getDouble("ShoreZ"));
                if(Double.isFinite(exit.lengthSqr()))shoreExit=exit;
            }
            if(!Double.isFinite(ambientTarget.lengthSqr())||!Double.isFinite(ambientAltitude)||!Float.isFinite(ambientHeading)){
                ambientTarget=position();ambientAltitude=getY();ambientHeading=getYRot();ambientPhase=AmbientTraffic.LANDED;
            }
        }
        if(tag.hasUUID("TestOwner")){testOwner=tag.getUUID("TestOwner");patrolHome=new Vec3(tag.getDouble("PatrolX"),tag.getDouble("PatrolY"),tag.getDouble("PatrolZ"));}
        if(swift()&&tag.contains("SwiftCargo"))loadCargo(tag.getCompound("SwiftCargo"));
        if(nomad()&&tag.contains("NomadCargo"))loadNomadCargo(tag.getCompound("NomadCargo"));
        if(nomad()&&tag.hasUUID("CabinWalker"))setCabinWalker(tag.getUUID("CabinWalker"));
        propulsion.reset();entityData.set(PROPULSION,LaunchDynamics.Phase.OFF.ordinal());if(modern()&&tag.contains("DeploymentY")&&Double.isFinite(tag.getDouble("DeploymentY"))){double y=tag.getDouble("DeploymentY"),x=tag.contains("DeploymentX")?tag.getDouble("DeploymentX"):getX(),z=tag.contains("DeploymentZ")?tag.getDouble("DeploymentZ"):getZ();
            int phase=tag.contains("DeploymentPhase")?tag.getInt("DeploymentPhase"):DeploymentPolicy.LAND;
            beginDeployment(x,y,z,tag.contains("DeploymentHeight")?tag.getDouble("DeploymentHeight"):getY()-y,phase==DeploymentPolicy.APPROACH);
            entityData.set(DEPLOY_PHASE,Math.max(DeploymentPolicy.APPROACH,Math.min(DeploymentPolicy.LAND,phase)));
            deploymentAge=Math.max(0,Math.min(1200,tag.getInt("DeploymentAge")));deploymentAlign=Math.max(0,Math.min(24,tag.getInt("DeploymentAlign")));deploymentBlocked=Math.max(0,Math.min(DeploymentPolicy.BLOCKED_LIMIT,tag.getInt("DeploymentBlocked")));}
        input=0;lastInput=-100;int speed=tag.getInt("SpeedLevel");if(KestrelPhysics.validSpeed(speed))entityData.set(SPEED,speed);}
    @Override protected void addAdditionalSaveData(CompoundTag tag){if(owner!=null)tag.putUUID("Owner",owner);if(modern()){tag.putInt("PaintScheme",paintScheme());tag.putString("VesselName",customVesselName());tag.putString("VesselOwnerName",entityData.get(OWNER_NAME));}if(deploying()&&Double.isFinite(deploymentY)){tag.putDouble("DeploymentX",deploymentX);tag.putDouble("DeploymentY",deploymentY);tag.putDouble("DeploymentZ",deploymentZ);tag.putDouble("DeploymentHeight",deploymentHeight);tag.putInt("DeploymentPhase",entityData.get(DEPLOY_PHASE));tag.putInt("DeploymentAge",deploymentAge);tag.putInt("DeploymentAlign",deploymentAlign);tag.putInt("DeploymentBlocked",deploymentBlocked);}if(ambient()){tag.putUUID("AmbientPilot",ambientPilot);tag.putString("AmbientKey",ambientKey);tag.putDouble("AmbientX",ambientTarget.x);tag.putDouble("AmbientY",ambientTarget.y);tag.putDouble("AmbientZ",ambientTarget.z);tag.putDouble("AmbientAltitude",ambientAltitude);tag.putFloat("AmbientHeading",ambientHeading);tag.putInt("AmbientPhase",ambientPhase);tag.putInt("AmbientEpoch",ambientEpoch);tag.putInt("AmbientWait",ambientWait);tag.putBoolean("ShoreDone",shoreDone);tag.putBoolean("ShoreRock",shoreRock);tag.putInt("ShoreActivity",shoreActivity);tag.putInt("ShoreDuration",shoreDuration);if(shoreExit!=null){tag.putDouble("ShoreX",shoreExit.x);tag.putDouble("ShoreY",shoreExit.y);tag.putDouble("ShoreZ",shoreExit.z);}}if(testPilot()){tag.putUUID("TestOwner",testOwner);tag.putDouble("PatrolX",patrolHome.x);tag.putDouble("PatrolY",patrolHome.y);tag.putDouble("PatrolZ",patrolHome.z);}tag.putInt("SpeedLevel",speedLevel());if(swift())tag.put("SwiftCargo",cargoTag());if(nomad()){tag.put("NomadCargo",nomadCargoTag());entityData.get(CABIN_WALKER).ifPresent(id->tag.putUUID("CabinWalker",id));}}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
