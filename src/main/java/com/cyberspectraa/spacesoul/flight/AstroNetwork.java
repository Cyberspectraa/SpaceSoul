package com.cyberspectraa.spacesoul.flight;

import com.cyberspectraa.spacesoul.SpaceSoul;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Optional;
import java.util.function.Supplier;

/** Server-owned snapshots; a buffered render clock samples position and celestial time together. */
public final class AstroNetwork {
    private static final String VERSION="39";
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(SpaceSoul.MOD_ID,"astro"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Input(TravelIntent intent){}
    public record ShipInput(int mask,int speed){}
    public record PaintVessel(java.util.UUID vessel,int scheme){}
    public static void paintVessel(java.util.UUID vessel,int scheme){CHANNEL.sendToServer(new PaintVessel(vessel,scheme));}
    public record RenameVessel(java.util.UUID vessel,String name){}
    public static void renameVessel(java.util.UUID vessel,String name){CHANNEL.sendToServer(new RenameVessel(vessel,name));}
    private static com.cyberspectraa.spacesoul.ship.ShipComms.State comms=com.cyberspectraa.spacesoul.ship.ShipComms.EMPTY;
    private static com.cyberspectraa.spacesoul.ship.ShipComms.Directory directory=new com.cyberspectraa.spacesoul.ship.ShipComms.Directory(java.util.List.of());
    public static com.cyberspectraa.spacesoul.ship.ShipComms.State comms(){return comms;}
    public static com.cyberspectraa.spacesoul.ship.ShipComms.Directory directory(){return directory;}
    public static void comms(ServerPlayer p,com.cyberspectraa.spacesoul.ship.ShipComms.State state){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),state);}
    public static void directory(ServerPlayer p,com.cyberspectraa.spacesoul.ship.ShipComms.Directory data){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),data);}

    public record Life(boolean shield,boolean hostile,int temperature){}
    private static Life life=new Life(false,false,15);
    public static Life life(){return life;}
    public static void resetLife(){life=new Life(false,false,15);}
    public static void life(ServerPlayer p,boolean shield,boolean hostile,int temperature){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Life(shield,hostile,temperature));}
    public record Snapshot(Vec3 offset,boolean enabled,int gear,int target,double speed,boolean eligible,boolean automatic,long day,long sequence,boolean snap,String orbit){}
    public record Transition(String title,int ticks,boolean finished,String body,boolean departing){}
    private static final Transition EMPTY_CUE=new Transition("",0,true,"earth",false);
    private static Transition cue=EMPTY_CUE;
    private static long cueStart,sequenceStart;
    public static double sequenceAge(){return (System.nanoTime()-sequenceStart)/1e9;}
    public static boolean cinematic(){return cue.ticks()>0&&cueAge()<60;}
    public static void beginTransition(ServerPlayer p,String title,int ticks,String body,boolean departing){
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Transition(title,ticks,false,body,departing));
    }
    public static Transition cue(){return cue;}
    public static double cueAge(){return (System.nanoTime()-cueStart)/1e9;}
    public static void clearCue(){cue=EMPTY_CUE;cueStart=0;sequenceStart=0;}
    public static void transition(ServerPlayer p,String title,int ticks,boolean finished){
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Transition(title,ticks,finished,"",false));
    }
    public record RenderSample(Vec3 offset,long day,float partial){}
    private static final Snapshot EMPTY=new Snapshot(Vec3.ZERO,false,AstroFlight.DEFAULT_GEAR,0,0,false,false,0,0,true,"");
    private static Snapshot client=EMPTY;
    private static final java.util.ArrayDeque<Snapshot> history=new java.util.ArrayDeque<>();
    private static double renderDay=Double.NaN;
    private static long renderNanos;
    private AstroNetwork(){}
    private static CosmicTraffic.Frame traffic=new CosmicTraffic.Frame(0,java.util.List.of());
    private static long trafficReceived;
    public static CosmicTraffic.Frame traffic(){return System.nanoTime()-trafficReceived>350_000_000L?new CosmicTraffic.Frame(0,java.util.List.of()):traffic;}
    public static long trafficReceived(){return trafficReceived;}
    public static void traffic(ServerPlayer p,CosmicTraffic.Frame frame){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),frame);}
    public record SuitRequest(){}
    public record SuitState(java.util.UUID id,boolean active,int primary,int accent,boolean animate){}
    private static final java.util.LinkedHashMap<java.util.UUID,SuitState> SUITS=new java.util.LinkedHashMap<>(64,.75f,true);
    private static final java.util.Map<java.util.UUID,Long> SUIT_START=new java.util.HashMap<>();
    public static SuitState suit(java.util.UUID id){return SUITS.getOrDefault(id,new SuitState(id,false,0,1,false));}
    public static float suitProgress(java.util.UUID id){Long start=SUIT_START.get(id);return start==null?1:Math.min(1,Math.max(0,(System.nanoTime()-start)/900000000f));}
    public static void clearSuits(){SUITS.clear();SUIT_START.clear();}
    public static void openAtmosphere(){CHANNEL.sendToServer(new SuitRequest());}
    public static void suitTo(ServerPlayer observer,java.util.UUID id,boolean active,int primary,int accent){CHANNEL.send(PacketDistributor.PLAYER.with(()->observer),new SuitState(id,active,primary,accent,false));}
    public static void suitSync(ServerPlayer p,boolean active,int primary,int accent,boolean animate){CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new SuitState(p.getUUID(),active,primary,accent,animate));}
    public record NavRequest(){}
    public static void openNavigation(){CHANNEL.sendToServer(new NavRequest());}
    public static void register(){
        CHANNEL.registerMessage(12,PaintVessel.class,(m,buf)->{buf.writeUUID(m.vessel());buf.writeVarInt(m.scheme());},buf->new PaintVessel(buf.readUUID(),buf.readVarInt()),(m,s)->{var c=s.get();c.enqueueWork(()->{
            var p=c.getSender();if(p!=null&&p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship)ship.paintVessel(p,m.vessel(),m.scheme());
        });c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(11,NavRequest.class,(m,buf)->{},buf->new NavRequest(),(m,s)->{var c=s.get();c.enqueueWork(()->{
            var p=c.getSender();if(p!=null)com.cyberspectraa.spacesoul.ship.NavigationMenu.open(p);
        });c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(9,SuitRequest.class,(m,buf)->{},buf->new SuitRequest(),(m,s)->{var c=s.get();c.enqueueWork(()->{
            var p=c.getSender();if(p!=null&&p.isAlive()&&!p.isSpectator()&&p.containerMenu==p.inventoryMenu&&p.getCapability(com.cyberspectraa.spacesoul.item.AtmosphereEquipment.CAP).isPresent())p.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,player)->new com.cyberspectraa.spacesoul.item.AtmosphereMenu(id,inv),net.minecraft.network.chat.Component.literal("Atmosphere")));
        });c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(10,SuitState.class,(m,buf)->{buf.writeUUID(m.id());buf.writeBoolean(m.active());buf.writeByte(m.primary());buf.writeByte(m.accent());buf.writeBoolean(m.animate());},buf->new SuitState(buf.readUUID(),buf.readBoolean(),buf.readUnsignedByte(),buf.readUnsignedByte(),buf.readBoolean()),(m,s)->{var c=s.get();c.enqueueWork(()->{
            if(!com.cyberspectraa.spacesoul.item.SuitColours.valid(m.primary())||!com.cyberspectraa.spacesoul.item.SuitColours.valid(m.accent()))return;
            var old=SUITS.put(m.id(),m);
            if(m.animate()&&m.active()&&(old==null||!old.active()))SUIT_START.put(m.id(),System.nanoTime());
            if(!m.active())SUIT_START.remove(m.id());
            if(SUITS.size()>512){var it=SUITS.keySet().iterator();var id=it.next();it.remove();SUIT_START.remove(id);}
        });c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(8,CosmicTraffic.Frame.class,(m,buf)->{
            buf.writeLong(m.tick());buf.writeVarInt(m.contacts().size());
            for(var c:m.contacts()){buf.writeUUID(c.id());buf.writeBoolean(c.swift());buf.writeUtf(c.registration(),32);buf.writeByte(c.paint());buf.writeDouble(c.relative().x);buf.writeDouble(c.relative().y);buf.writeDouble(c.relative().z);buf.writeFloat(c.yaw());buf.writeFloat(c.pitch());buf.writeFloat(c.bank());buf.writeFloat(c.tilt());}
        },buf->{
            long tick=buf.readLong();int n=buf.readVarInt();if(n<0||n>TrafficPolicy.MAX_CONTACTS)throw new IllegalArgumentException("Traffic count");
            var list=new java.util.ArrayList<CosmicTraffic.Contact>();
            for(int i=0;i<n;i++)list.add(new CosmicTraffic.Contact(buf.readUUID(),buf.readBoolean(),buf.readUtf(32),com.cyberspectraa.spacesoul.ship.VesselPaint.clean(buf.readUnsignedByte()),new Vec3(buf.readDouble(),buf.readDouble(),buf.readDouble()),buf.readFloat(),buf.readFloat(),buf.readFloat(),buf.readFloat()));
            return new CosmicTraffic.Frame(tick,java.util.List.copyOf(list));
        },(m,s)->{var ctx=s.get();ctx.enqueueWork(()->{traffic=m;trafficReceived=System.nanoTime();});ctx.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7,RenameVessel.class,(m,buf)->{buf.writeUUID(m.vessel());buf.writeUtf(m.name(),20);},buf->new RenameVessel(buf.readUUID(),buf.readUtf(20)),(m,s)->{var c=s.get();c.enqueueWork(()->{var p=c.getSender();if(p!=null&&p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship)ship.renameVessel(p,m.vessel(),m.name());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5,com.cyberspectraa.spacesoul.ship.ShipComms.State.class,(m,b)->{
            b.writeByte(m.mode());b.writeUUID(m.peer());b.writeUtf(m.name(),16);b.writeFloat(m.yaw());b.writeFloat(m.pitch());b.writeByte(m.activity());b.writeBoolean(m.audio());b.writeBoolean(m.discoverable());b.writeBoolean(m.npc());
        },b->new com.cyberspectraa.spacesoul.ship.ShipComms.State(b.readUnsignedByte(),b.readUUID(),b.readUtf(16),b.readFloat(),b.readFloat(),b.readUnsignedByte(),b.readBoolean(),b.readBoolean(),b.readBoolean()),(m,s)->{var c=s.get();c.enqueueWork(()->comms=m);c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6,com.cyberspectraa.spacesoul.ship.ShipComms.Directory.class,(m,b)->{
            b.writeVarInt(m.pilots().size());for(String name:m.pilots()){b.writeUtf(name,16);b.writeUtf(m.label(name),64);}
        },b->{int n=b.readVarInt();if(n<0||n>64)throw new IllegalArgumentException("Invalid directory");var list=new java.util.ArrayList<String>();var labels=new java.util.HashMap<String,String>();for(int i=0;i<n;i++){String name=b.readUtf(16);list.add(name);labels.put(name,b.readUtf(64));}return new com.cyberspectraa.spacesoul.ship.ShipComms.Directory(java.util.List.copyOf(list),java.util.Map.copyOf(labels));},(m,s)->{var c=s.get();c.enqueueWork(()->directory=m);c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4,ShipInput.class,(m,buf)->{buf.writeByte(m.mask());buf.writeByte(m.speed());},buf->new ShipInput(buf.readUnsignedByte(),buf.readUnsignedByte()),(m,s)->{var c=s.get();c.enqueueWork(()->{var p=c.getSender();if(p!=null&&p.getVehicle() instanceof com.cyberspectraa.spacesoul.ship.KestrelEntity ship)ship.controls(p,m.mask(),m.speed());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(0,Input.class,(m,b)->{b.writeEnum(m.intent().kind());b.writeUtf(m.intent().destination(),64);b.writeVarInt(m.intent().value());},b->new Input(new TravelIntent(b.readEnum(TravelIntent.Kind.class),b.readUtf(64),b.readVarInt())),AstroNetwork::handleInput,Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3,Life.class,(m,b)->{b.writeBoolean(m.shield());b.writeBoolean(m.hostile());b.writeInt(m.temperature());},b->new Life(b.readBoolean(),b.readBoolean(),b.readInt()),(m,s)->{var ctx=s.get();ctx.enqueueWork(()->life=m);ctx.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1,Snapshot.class,AstroNetwork::encode,AstroNetwork::decode,AstroNetwork::handleSnapshot,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2,Transition.class,(m,b)->{b.writeUtf(m.title(),80);b.writeVarInt(m.ticks());b.writeBoolean(m.finished());b.writeUtf(m.body(),32);b.writeBoolean(m.departing());},
                b->new Transition(b.readUtf(80),b.readVarInt(),b.readBoolean(),b.readUtf(32),b.readBoolean()),(m,supplier)->{
                    var ctx=supplier.get();ctx.enqueueWork(()->{
                        long now=System.nanoTime();
                        if(!m.finished()||sequenceStart==0){sequenceStart=now;cue=m;}
                        else cue=new Transition(m.title(),m.ticks(),true,cue.body(),cue.departing());
                        cueStart=now;
                    });ctx.setPacketHandled(true);
                },Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    private static void handleInput(Input m,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context ctx=supplier.get();
        ctx.enqueueWork(()->{ServerPlayer p=ctx.getSender();if(p!=null){var kind=m.intent().kind();if(kind!=TravelIntent.Kind.TARGET&&kind!=TravelIntent.Kind.GUIDE&&kind!=TravelIntent.Kind.GUIDE_ENTER&&kind!=TravelIntent.Kind.ENTER)AstroFlight.input(p,m.intent());}});
        ctx.setPacketHandled(true);
    }
    private static void encode(Snapshot m,FriendlyByteBuf b){
        b.writeDouble(m.offset().x);b.writeDouble(m.offset().y);b.writeDouble(m.offset().z);
        b.writeBoolean(m.enabled());b.writeByte(m.gear());b.writeByte(m.target());b.writeDouble(m.speed());b.writeBoolean(m.eligible());b.writeBoolean(m.automatic());b.writeLong(m.day());b.writeLong(m.sequence());b.writeBoolean(m.snap());b.writeUtf(m.orbit(),32);
    }
    private static Snapshot decode(FriendlyByteBuf b){
        return new Snapshot(new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readBoolean(),b.readUnsignedByte(),b.readUnsignedByte(),b.readDouble(),b.readBoolean(),b.readBoolean(),b.readLong(),b.readLong(),b.readBoolean(),b.readUtf(32));
    }
    private static void handleSnapshot(Snapshot m,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context ctx=supplier.get();ctx.enqueueWork(()->accept(m));ctx.setPacketHandled(true);
    }
    private static void accept(Snapshot m){
        Snapshot last=history.peekLast();
        client=m;
        if(m.snap()||last==null||m.sequence()<last.sequence()||m.sequence()-last.sequence()>10||Math.abs(m.day()-last.day())>10){
            history.clear();history.add(m);renderDay=m.sequence();renderNanos=System.nanoTime();return;
        }
        if(m.sequence()==last.sequence())history.removeLast();
        history.add(m);while(history.size()>12)history.removeFirst();
    }
    public static void sync(ServerPlayer p,Vec3 offset,boolean enabled,int gear,int target,double speed,boolean eligible,boolean automatic,long day,boolean snap){
        sync(p,offset,enabled,gear,target,speed,eligible,automatic,day,snap,"");
    }
    public static void sync(ServerPlayer p,Vec3 offset,boolean enabled,int gear,int target,double speed,boolean eligible,boolean automatic,long day,boolean snap,String orbit){
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(offset,enabled,gear,target,speed,eligible,automatic,day,p.level().getGameTime(),snap,orbit));
    }
    public static void shipInput(int mask,int speed){CHANNEL.sendToServer(new ShipInput(mask,speed));}
    public static void send(TravelIntent intent){CHANNEL.sendToServer(new Input(intent));}
    public static Snapshot client(){return client;}
    /** Hold a two-tick buffer, never extrapolate through a planet or a correction. */
    public static RenderSample sample(long fallbackDay,float fallbackPartial){
        if(history.isEmpty())return new RenderSample(client.offset(),fallbackDay,fallbackPartial);
        long now=System.nanoTime();
        double dt=Math.max(0,Math.min(.15,(now-renderNanos)/1e9));renderNanos=now;
        Snapshot first=history.peekFirst(),last=history.peekLast();
        double target=Math.max(first.sequence(),last.sequence()-2.0);
        double rate=Math.max(0,Math.min(30,20+(target-renderDay)*5));
        renderDay=Math.max(first.sequence(),Math.min(last.sequence(),renderDay+dt*rate));
        Snapshot a=first,b=last;
        for(Snapshot s:history){if(s.sequence()<=renderDay)a=s;else{b=s;break;}}
        double blend=b.sequence()==a.sequence()?0:Math.max(0,Math.min(1,(renderDay-a.sequence())/(b.sequence()-a.sequence())));
        double celestialDay=a.day()+(b.day()-a.day())*blend;
        long day=(long)Math.floor(celestialDay);
        return new RenderSample(a.offset().lerp(b.offset(),blend),day,(float)(celestialDay-day));
    }
    public static void resetCommsClient(){comms=com.cyberspectraa.spacesoul.ship.ShipComms.EMPTY;directory=new com.cyberspectraa.spacesoul.ship.ShipComms.Directory(java.util.List.of());}
    public static void resetFlightClient(){traffic=new CosmicTraffic.Frame(0,java.util.List.of());trafficReceived=0;client=EMPTY;history.clear();renderDay=Double.NaN;renderNanos=0;}
    public static void resetClient(){resetCommsClient();resetFlightClient();}
}
