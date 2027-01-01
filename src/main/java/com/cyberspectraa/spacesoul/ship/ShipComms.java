package com.cyberspectraa.spacesoul.ship;

import com.cyberspectraa.spacesoul.SpaceSoul;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Calls are opt-in, one per pilot, private and scoped to the currently implemented galaxy. */
@Mod.EventBusSubscriber(modid=SpaceSoul.MOD_ID)
public final class ShipComms {
    public static final UUID NIL=new UUID(0,0);
    public record State(int mode,UUID peer,String name,float yaw,float pitch,int activity,boolean audio,boolean discoverable,boolean npc){}
    public record Directory(List<String> pilots,Map<String,String> labels){
        public Directory(List<String> pilots){this(pilots,Map.of());}
        public String label(String pilot){return labels.getOrDefault(pilot,pilot);}
    }
    public static final State EMPTY=new State(0,NIL,"",0,0,0,false,false,false);
    private record Call(UUID caller,UUID callee,long expires,boolean active,boolean audio){}
    private static final Map<UUID,Call> calls=new HashMap<>();
    private record TestCall(long connectAt){}
    private static final Map<UUID,TestCall> tests=new HashMap<>();
    private static final Set<UUID> available=new HashSet<>();
    private static final Map<UUID,Integer> cooldown=new HashMap<>();
    private static volatile ShipRadio radio=ShipRadio.NONE;
    public static void install(ShipRadio bridge){radio=bridge;}
    private static boolean piloting(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&p.getVehicle() instanceof KestrelEntity k&&k.modern()&&k.getFirstPassenger()==p;}
    private static ServerPlayer find(MinecraftServer s,UUID id){return s.getPlayerList().getPlayer(id);}
    private static void say(ServerPlayer p,String text){if(p!=null)p.sendSystemMessage(Component.literal("[COMMS] "+text));}
    private static UUID peer(Call c,UUID id){return c.caller().equals(id)?c.callee():c.caller();}
    private static void state(ServerPlayer p){
        if(p==null)return;
        Call c=calls.get(p.getUUID());boolean enabled=available.contains(p.getUUID());
        TestCall test=tests.get(p.getUUID());
        if(test!=null){
            var ship=TestPilot.find(p.getServer(),p.getUUID());
            if(ship!=null&&ship.getFirstPassenger() instanceof com.cyberspectraa.spacesoul.npc.HumanPilot v){
                long elapsed=p.getServer().getTickCount()-test.connectAt();boolean active=elapsed>=0;
                int activity=active&&elapsed%100<18?(int)(25+55*Math.abs(Math.sin(elapsed*.7))):0;
                float yaw=Mth.clamp(Mth.wrapDegrees(v.getYHeadRot()-ship.getYRot()),-65,65);
                AstroNetwork.comms(p,new State(active?3:1,v.getUUID(),TestPilot.NAME,yaw,Mth.clamp(v.getXRot(),-40,40),activity,false,enabled,true));return;
            }
        }
        if(c==null){AstroNetwork.comms(p,new State(0,NIL,"",0,0,0,radio.connected(p.getUUID()),enabled,false));return;}
        ServerPlayer q=find(p.getServer(),peer(c,p.getUUID()));
        if(q==null)return;
        float yaw=q.getVehicle()==null?0:Mth.wrapDegrees(q.getYRot()-q.getVehicle().getYRot());
        AstroNetwork.comms(p,new State(c.active()?3:c.caller().equals(p.getUUID())?1:2,q.getUUID(),q.getGameProfile().getName(),Mth.clamp(yaw,-65,65),Mth.clamp(q.getXRot(),-40,40),c.active()&&c.audio()?radio.activity(q.getUUID()):0,c.audio(),enabled,false));
    }
    private static void end(MinecraftServer server,UUID id,String reason){
        if(tests.remove(id)!=null){ServerPlayer p=find(server,id);say(p,reason);state(p);return;}
        Call c=calls.remove(id);if(c==null)return;
        UUID other=peer(c,id);calls.remove(other);radio.end(id);radio.end(other);
        ServerPlayer a=find(server,id),b=find(server,other);
        say(a,reason);say(b,reason);state(a);state(b);
    }
    private static int directory(ServerPlayer p){
        if(!piloting(p))return 0;
        List<String> names=new ArrayList<>();
        if(TestPilot.available(p.getServer(),p.getUUID()))names.add(TestPilot.NAME);
        names.addAll(p.getServer().getPlayerList().getPlayers().stream()
                .filter(q->q!=p&&piloting(q)&&available.contains(q.getUUID())&&!calls.containsKey(q.getUUID())&&!tests.containsKey(q.getUUID()))
                .map(q->q.getGameProfile().getName()).sorted(String.CASE_INSENSITIVE_ORDER).limit(64-names.size()).toList());
        Map<String,String> labels=new HashMap<>();
        for(String name:names){var peer=p.getServer().getPlayerList().getPlayerByName(name);if(peer!=null&&peer.getVehicle() instanceof KestrelEntity ship)labels.put(name,ship.registration()+" / "+ship.vesselName()+" / "+name);}
        AstroNetwork.directory(p,new Directory(List.copyOf(names),Map.copyOf(labels)));state(p);return 1;
    }
    private static int toggle(ServerPlayer p){
        if(!piloting(p))return 0;
        if(!available.add(p.getUUID())){available.remove(p.getUUID());end(p.getServer(),p.getUUID(),"Radio unavailable.");}
        say(p,available.contains(p.getUUID())?"Discoverable in the Milky Way.":"Directory visibility disabled.");
        directory(p);return 1;
    }
    private static int dial(ServerPlayer p,String name){
        if(!piloting(p)||!available.contains(p.getUUID())){say(p,"Enable availability in the console first.");return 0;}
        var s=p.getServer();
        if(calls.containsKey(p.getUUID())||tests.containsKey(p.getUUID())){say(p,"End your current call first.");return 0;}
        if(TestPilot.NAME.equalsIgnoreCase(name)){
            if(!TestPilot.available(s,p.getUUID())){say(p,"Test pilot unavailable. Use /nomadcomms summon.");return 0;}
            int now=s.getTickCount();if(cooldown.getOrDefault(p.getUUID(),-1000)>now){say(p,"Wait before dialing again.");return 0;}
            cooldown.put(p.getUUID(),now+100);tests.put(p.getUUID(),new TestCall(now+20));
            say(p,"Calling test villager; simulated audio and portrait, no microphone connection.");state(p);return 1;
        }
        var q=s.getPlayerList().getPlayerByName(name);
        if(!piloting(q)||p==q||!available.contains(q.getUUID())||calls.containsKey(p.getUUID())||calls.containsKey(q.getUUID())||tests.containsKey(q.getUUID())){say(p,"Ship unavailable.");return 0;}
        int now=s.getTickCount();if(cooldown.getOrDefault(p.getUUID(),-1000)>now){say(p,"Wait before dialing again.");return 0;}
        cooldown.put(p.getUUID(),now+100);
        Call c=new Call(p.getUUID(),q.getUUID(),now+20*30,false,false);calls.put(c.caller(),c);calls.put(c.callee(),c);
        say(p,"Calling "+q.getGameProfile().getName());say(q,"Incoming ship call from "+p.getGameProfile().getName()+". Press C to accept or decline.");
        state(p);state(q);return 1;
    }
    private static int accept(ServerPlayer p){
        Call c=calls.get(p.getUUID());if(c==null||c.active()||!p.getUUID().equals(c.callee()))return 0;
        var s=p.getServer();var q=find(s,c.caller());
        if(!piloting(p)||!piloting(q)||c.expires()<s.getTickCount()){end(s,p.getUUID(),"Call expired.");return 0;}
        boolean audio=radio.begin(c.caller(),c.callee());
        Call active=new Call(c.caller(),c.callee(),Long.MAX_VALUE,true,audio);
        calls.put(c.caller(),active);calls.put(c.callee(),active);
        String status=audio?"Private radio connected. Use your voice chat push-to-talk.":"Avatar link connected; voice chat unavailable or in a voice group.";
        say(p,status);say(q,status);state(p);state(q);return 1;
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("nomadcomms")
            .then(Commands.literal("traffic").requires(s->s.hasPermission(2)).executes(c->AmbientTraffic.status(c.getSource())))
            .then(Commands.literal("summon").requires(s->s.hasPermission(2)).executes(c->TestPilot.summon(c.getSource())))
            .then(Commands.literal("remove").requires(s->s.hasPermission(2)).executes(c->{int result=TestPilot.remove(c.getSource());if(c.getSource().getEntity() instanceof ServerPlayer p&&tests.containsKey(p.getUUID()))end(p.getServer(),p.getUUID(),"Test pilot removed.");return result;}))
            .then(Commands.literal("cargo").executes(c->{var p=c.getSource().getPlayerOrException();if(p.getVehicle() instanceof KestrelEntity k&&k.cargoAccess(p)){k.openCargo(p);return 1;}return 0;}))
            .then(Commands.literal("list").executes(c->directory(c.getSource().getPlayerOrException())))
            .then(Commands.literal("toggle").executes(c->toggle(c.getSource().getPlayerOrException())))
            .then(Commands.literal("call").then(Commands.argument("pilot",StringArgumentType.word()).executes(c->dial(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"pilot")))))
            .then(Commands.literal("accept").executes(c->accept(c.getSource().getPlayerOrException())))
            .then(Commands.literal("end").executes(c->{var p=c.getSource().getPlayerOrException();end(p.getServer(),p.getUUID(),"Call ended.");return 1;})));
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        MinecraftServer s=e.getServer();int now=s.getTickCount();if(now%4!=0)return;
        for(var entry:new ArrayList<>(tests.entrySet())){
            UUID id=entry.getKey();ServerPlayer p=find(s,id);
            if(!piloting(p)||!TestPilot.available(s,id)){end(s,id,"Test link ended.");continue;}
            long elapsed=now-entry.getValue().connectAt();
            if(elapsed>=0&&elapsed%100<4){
                if(elapsed<4)say(p,"Test pilot connected. Close the console to view the left screen.");
                // Existing vanilla villager sound is a demo cue, not a real voice stream.
                p.playNotifySound(net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT,net.minecraft.sounds.SoundSource.NEUTRAL,.45f,.82f);
            }
            state(p);
        }
        for(Call c:new HashSet<>(calls.values())){
            var a=find(s,c.caller());var b=find(s,c.callee());
            if(!piloting(a)||!piloting(b)||c.expires()<now){
                // Allow the normal transfer path to finish in the same server tick.
                end(s,c.caller(),"Connection ended (pilot left seat or timed out).");continue;
            }
            if(c.active()&&c.audio()&&(!radio.connected(c.caller())||!radio.connected(c.callee()))){
                radio.end(c.caller());radio.end(c.callee());Call silent=new Call(c.caller(),c.callee(),Long.MAX_VALUE,true,false);
                calls.put(c.caller(),silent);calls.put(c.callee(),silent);say(a,"Voice disconnected.");say(b,"Voice disconnected.");
            }
            state(a);state(b);
        }
        if(now%20==0)for(var p:s.getPlayerList().getPlayers())if(piloting(p)&&!calls.containsKey(p.getUUID())&&!tests.containsKey(p.getUUID()))state(p);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){end(p.getServer(),p.getUUID(),"Pilot disconnected.");available.remove(p.getUUID());cooldown.remove(p.getUUID());TestPilot.logout(p);}
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e){
        for(UUID id:new HashSet<>(calls.keySet()))radio.end(id);
        calls.clear();tests.clear();available.clear();cooldown.clear();TestPilot.stop();
    }
    private ShipComms(){}
}
