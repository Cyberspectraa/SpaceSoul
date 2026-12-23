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

/** Network packets have fixed direction; clients never submit positions or speeds. */
public final class AstroNetwork {
    private static final String VERSION="2";
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(SpaceSoul.MOD_ID,"astro"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Input(int action){}
    public record Snapshot(Vec3 offset,boolean enabled,int gear,int target,double speed,boolean eligible,boolean automatic){}
    private static final Snapshot EMPTY=new Snapshot(Vec3.ZERO,false,AstroFlight.DEFAULT_GEAR,0,0,false,false);
    private static Snapshot client=EMPTY;
    private static Vec3 previousOffset=Vec3.ZERO;
    private AstroNetwork(){}
    public static void register(){
        CHANNEL.registerMessage(0,Input.class,(m,b)->b.writeByte(m.action()),b->new Input(b.readUnsignedByte()),AstroNetwork::handleInput,Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1,Snapshot.class,AstroNetwork::encode,AstroNetwork::decode,AstroNetwork::handleSnapshot,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    private static void handleInput(Input m,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context ctx=supplier.get();
        ctx.enqueueWork(()->{ServerPlayer p=ctx.getSender();if(p!=null)AstroFlight.input(p,m.action());});
        ctx.setPacketHandled(true);
    }
    private static void encode(Snapshot m,FriendlyByteBuf b){
        b.writeDouble(m.offset().x);b.writeDouble(m.offset().y);b.writeDouble(m.offset().z);
        b.writeBoolean(m.enabled());b.writeByte(m.gear());b.writeByte(m.target());b.writeDouble(m.speed());b.writeBoolean(m.eligible());b.writeBoolean(m.automatic());
    }
    private static Snapshot decode(FriendlyByteBuf b){
        return new Snapshot(new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readBoolean(),b.readUnsignedByte(),b.readUnsignedByte(),b.readDouble(),b.readBoolean(),b.readBoolean());
    }
    private static void handleSnapshot(Snapshot m,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context ctx=supplier.get();ctx.enqueueWork(()->{previousOffset=client.offset();client=m;});ctx.setPacketHandled(true);
    }
    public static void sync(ServerPlayer p,Vec3 offset,boolean enabled,int gear,int target,double speed,boolean eligible,boolean automatic){
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(offset,enabled,gear,target,speed,eligible,automatic));
    }
    public static void send(int action){CHANNEL.sendToServer(new Input(action));}
    public static Snapshot client(){return client;}
    public static Vec3 renderOffset(float partial){return client.enabled()&&client.speed()>100000?previousOffset.lerp(client.offset(),Math.max(0,Math.min(1,partial))):client.offset();}
    public static void resetClient(){client=EMPTY;previousOffset=Vec3.ZERO;}
}
