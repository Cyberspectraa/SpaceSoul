package com.cyberspectraa.spacesoul.ship;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;
/** One ledger per save, shared by dimensions. */
final class VesselRegistry extends SavedData {
    private final VesselIdentity.Ledger ledger=new VesselIdentity.Ledger();
    private static VesselRegistry load(CompoundTag tag){
        VesselRegistry data=new VesselRegistry();
        for(Tag raw:tag.getList("Vessels",Tag.TAG_COMPOUND)){
            CompoundTag row=(CompoundTag)raw;
            if(row.hasUUID("Id"))data.ledger.restore(row.getUUID("Id"),row.getLong("Serial"));
        }
        data.ledger.retainCounter(tag.getLong("Next"));return data;
    }
    @Override public CompoundTag save(CompoundTag tag){
        ListTag rows=new ListTag();
        for(var entry:ledger.entries().entrySet()){
            CompoundTag row=new CompoundTag();row.putUUID("Id",entry.getKey());row.putLong("Serial",entry.getValue());rows.add(row);
        }
        tag.put("Vessels",rows);tag.putLong("Next",ledger.next());return tag;
    }
    static long serial(MinecraftServer server,UUID id){
        VesselRegistry data=server.overworld().getDataStorage().computeIfAbsent(VesselRegistry::load,VesselRegistry::new,"spacesoul_vessel_registry");
        long before=data.ledger.next(),serial=data.ledger.serial(id);
        if(before!=data.ledger.next())data.setDirty();
        return serial;
    }
}
