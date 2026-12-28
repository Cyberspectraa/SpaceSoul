package com.cyberspectraa.spacesoul.flight;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/** Persist allocation across logout/restart. A retired local frame must not
 * be silently assigned to a different astronomical location. This is a
 * finite private-sector prototype, not the shared spatial index. */
final class SpaceFrameStore extends SavedData {
    private static final String SLOT="spacesoul_private_frame";
    private int next;
    private static SpaceFrameStore load(CompoundTag tag){
        SpaceFrameStore data=new SpaceFrameStore();
        data.next=Math.max(0,Math.min(SpaceFramePolicy.COUNT,tag.getInt("next")));
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag){tag.putInt("next",next);return tag;}
    private static SpaceFrameStore of(ServerPlayer p){
        return p.getServer().overworld().getDataStorage().computeIfAbsent(SpaceFrameStore::load,SpaceFrameStore::new,"spacesoul_private_frames");
    }
    private static Vec3 at(int slot){return new Vec3(SpaceFramePolicy.x(slot),128,SpaceFramePolicy.z(slot));}
    static Vec3 current(ServerPlayer p){
        SpaceFrameStore store=of(p);
        CompoundTag tag=p.getPersistentData();
        if(tag.contains(SLOT)){
            int slot=tag.getInt(SLOT);
            if(SpaceFramePolicy.validSlot(slot)&&slot<store.next)return at(slot);
        }
        return fresh(p);
    }
    /** Null means no unused slot is available. Never recycle an occupied/saved frame. */
    static Vec3 fresh(ServerPlayer p){
        Vec3 at=reserve(p);
        if(at!=null)adopt(p,at);
        return at;
    }
    /** Reserve without changing the saved current frame until the actual move. */
    static Vec3 reserve(ServerPlayer p){
        SpaceFrameStore store=of(p);
        if(!SpaceFramePolicy.validSlot(store.next))return null;
        int slot=store.next++;store.setDirty();return at(slot);
    }
    static void adopt(ServerPlayer p,Vec3 at){
        int x=(int)Math.round((at.x-.5)/SpaceFramePolicy.SPACING)-1;
        int z=(int)Math.round((.5-at.z)/SpaceFramePolicy.SPACING)-1;
        int slot=z*SpaceFramePolicy.SIDE+x;
        if(x<0||x>=SpaceFramePolicy.SIDE||z<0||z>=SpaceFramePolicy.SIDE||!SpaceFramePolicy.validSlot(slot)||slot>=of(p).next)throw new IllegalArgumentException("Invalid reserved space frame");
        p.getPersistentData().putInt(SLOT,slot);
    }
    static void clear(ServerPlayer p){p.getPersistentData().remove(SLOT);}
}
