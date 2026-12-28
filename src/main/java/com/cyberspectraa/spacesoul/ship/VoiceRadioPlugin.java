package com.cyberspectraa.spacesoul.ship;

import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.audiochannel.StaticAudioChannel;
import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.api.opus.*;
import java.util.*;

/** Loaded by Simple Voice Chat only. Never touches Minecraft world state on its audio thread. */
@ForgeVoicechatPlugin
public final class VoiceRadioPlugin implements VoicechatPlugin,ShipRadio {
    private VoicechatServerApi api;
    private final Map<UUID,Link> links=new HashMap<>();
    private static final class Link {
        final UUID peer;
        final StaticAudioChannel channel;
        final OpusDecoder decoder;
        final OpusEncoder encoder;
        final RadioFilter filter=new RadioFilter();
        int level;boolean failed;
        long last;
        Link(UUID peer,StaticAudioChannel channel,OpusDecoder decoder,OpusEncoder encoder){this.peer=peer;this.channel=channel;this.decoder=decoder;this.encoder=encoder;}
        void close(){channel.clearTargets();channel.flush();decoder.close();encoder.close();}
    }
    @Override public String getPluginId(){return "spacesoul_radio";}
    @Override public void registerEvents(EventRegistration reg){
        reg.registerEvent(VoicechatServerStartedEvent.class,e->{synchronized(this){api=e.getVoicechat();ShipComms.install(this);}});
        reg.registerEvent(VoicechatServerStoppedEvent.class,e->{synchronized(this){for(Link link:links.values())link.close();links.clear();api=null;ShipComms.install(ShipRadio.NONE);}});
        reg.registerEvent(MicrophonePacketEvent.class,this::microphone);
    }
    private VoicechatConnection connection(UUID id){
        if(api==null)return null;
        var c=api.getConnectionOf(id);
        return c!=null&&c.isConnected()&&!c.isDisabled()&&!c.isInGroup()?c:null;
    }
    @Override public synchronized boolean connected(UUID id){return connection(id)!=null&&(!links.containsKey(id)||!links.get(id).failed);}
    private Link open(UUID peer,VoicechatConnection target){
        var channel=api.createStaticAudioChannel(UUID.randomUUID());
        if(channel==null)return null;
        channel.addTarget(target);
        return new Link(peer,channel,api.createDecoder(),api.createEncoder());
    }
    @Override public synchronized boolean begin(UUID a,UUID b){
        var first=connection(a);var second=connection(b);
        if(first==null||second==null||links.containsKey(a)||links.containsKey(b))return false;
        Link ab=null,ba=null;
        try{
            ab=open(b,second);ba=open(a,first);
            if(ab==null||ba==null){if(ab!=null)ab.close();if(ba!=null)ba.close();return false;}
            links.put(a,ab);links.put(b,ba);return true;
        }catch(RuntimeException ex){if(ab!=null)ab.close();if(ba!=null)ba.close();return false;}
    }
    @Override public synchronized void end(UUID id){
        Link link=links.remove(id);if(link!=null){link.close();Link back=links.remove(link.peer);if(back!=null)back.close();}
    }
    @Override public synchronized int activity(UUID id){
        Link l=links.get(id);return l==null||System.nanoTime()-l.last>350_000_000L?0:l.level;
    }
    private synchronized void microphone(MicrophonePacketEvent e){
        var sender=e.getSenderConnection();if(sender==null)return;
        UUID id=sender.getPlayer().getUuid();Link link=links.get(id);
        if(link==null)return;
        // A connected private radio call never also broadcasts the same mic packet to proximity.
        e.cancel();
        if(link.failed||connection(id)==null||connection(link.peer)==null)return;
        byte[] opus=e.getPacket().getOpusEncodedData();
        if(opus==null||opus.length==0||opus.length>4096)return;
        try{
            short[] pcm=link.decoder.decode(opus);
            if(pcm==null||pcm.length!=960)return;
            link.level=link.filter.apply(pcm);link.last=System.nanoTime();
            link.channel.send(link.encoder.encode(pcm));
        }catch(RuntimeException ex){link.failed=true;}
    }
}
