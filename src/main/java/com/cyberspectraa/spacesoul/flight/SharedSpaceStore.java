package com.cyberspectraa.spacesoul.flight;

import com.cyberspectraa.spacesoul.space.SolarSystem;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Persistent spatial index. Uses the same non-recycling slot allocator as
 * legacy transit frames, so no two astronomical regions alias chunks. */
final class SharedSpaceStore extends SavedData {
    static final String TAG="spacesoul_shared_region";
    record Region(SharedSpacePolicy.Key key,int slot){
        Vec3 anchor(){return new Vec3(SpaceFramePolicy.x(slot),128,SpaceFramePolicy.z(slot));}
        Vec3 reference(long day){return key.body().isEmpty()?Vec3.ZERO:SolarSystem.bodyCenter(key.body(),day,0);}
        Vec3 offset(long day){
            Vec3 r=reference(day),a=anchor();
            return new Vec3(SharedSpacePolicy.offset(r.x,key.centerX(),a.x),SharedSpacePolicy.offset(r.y,key.centerY(),a.y),SharedSpacePolicy.offset(r.z,key.centerZ(),a.z));
        }
    }
    private final Map<SharedSpacePolicy.Key,Integer> slots=new HashMap<>();
    static CompoundTag encode(SharedSpacePolicy.Key key){
        CompoundTag t=new CompoundTag();t.putString("Body",key.body());t.putLong("X",key.x());t.putLong("Y",key.y());t.putLong("Z",key.z());return t;
    }
    static SharedSpacePolicy.Key decode(CompoundTag t){
        String body=t.getString("Body");
        if(!body.isEmpty()&&!AstroFlight.BODIES.contains(body))return null;
        if(!t.contains("X",Tag.TAG_LONG)||!t.contains("Y",Tag.TAG_LONG)||!t.contains("Z",Tag.TAG_LONG))return null;
        var key=new SharedSpacePolicy.Key(body,t.getLong("X"),t.getLong("Y"),t.getLong("Z"));
        return Math.abs(key.centerX())<=2e14&&Math.abs(key.centerY())<=2e14&&Math.abs(key.centerZ())<=2e14?key:null;
    }
    private static SharedSpaceStore load(CompoundTag t){
        SharedSpaceStore data=new SharedSpaceStore();Set<Integer> used=new HashSet<>();
        for(Tag raw:t.getList("Regions",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;var key=decode(row);int slot=row.getInt("Slot");
            if(key==null||!row.contains("Slot",Tag.TAG_INT)||!SpaceFramePolicy.validSlot(slot)||!used.add(slot)||data.slots.putIfAbsent(key,slot)!=null)
                throw new IllegalArgumentException("Invalid shared space index");
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag t){
        ListTag rows=new ListTag();for(var e:slots.entrySet()){CompoundTag row=encode(e.getKey());row.putInt("Slot",e.getValue());rows.add(row);}
        t.put("Regions",rows);return t;
    }
    private static SharedSpaceStore of(ServerPlayer p){
        return p.getServer().overworld().getDataStorage().computeIfAbsent(SharedSpaceStore::load,SharedSpaceStore::new,"spacesoul_shared_regions");
    }
    static Region get(ServerPlayer p,SharedSpacePolicy.Key key,boolean create){
        if(key==null)return null;SharedSpaceStore store=of(p);Integer slot=store.slots.get(key);
        if(slot==null&&create){Vec3 anchor=SpaceFrameStore.reserve(p);if(anchor==null)return null;slot=SpaceFramePolicy.slotAt(anchor.x,anchor.z);store.slots.put(key,slot);store.setDirty();}
        return slot==null?null:new Region(key,slot);
    }
    static Region restore(ServerPlayer p){return p.getPersistentData().contains(TAG)?get(p,decode(p.getPersistentData().getCompound(TAG)),false):null;}
    static void remember(ServerPlayer p,Region r){if(r==null)p.getPersistentData().remove(TAG);else p.getPersistentData().put(TAG,encode(r.key()));}
}
