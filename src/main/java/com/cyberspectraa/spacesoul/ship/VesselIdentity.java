package com.cyberspectraa.spacesoul.ship;
import java.util.*;
import java.util.regex.Pattern;
public final class VesselIdentity {
    public static final int NAME_LIMIT=20;
    private static final Pattern NAME=Pattern.compile("[A-Za-z0-9][A-Za-z0-9 ._'-]{0,19}");
    public static String cleanName(String value){
        if(value==null||value.length()>NAME_LIMIT)return null;
        String s=value.trim();return s.isEmpty()||NAME.matcher(s).matches()?s:null;
    }
    public static String registration(long serial){return serial>0?String.format(Locale.ROOT,"SS-%04d",serial):"UNREGISTERED";}
    public static boolean mayRename(UUID owner,UUID actor,UUID vessel,UUID requested,boolean activePilot){
        return activePilot&&owner!=null&&owner.equals(actor)&&vessel!=null&&vessel.equals(requested);
    }
    public static final class Ledger{
        private final Map<UUID,Long> entries=new HashMap<>();
        private final Set<Long> used=new HashSet<>();
        private long next=1;
        public long serial(UUID id){
            Long old=entries.get(id);if(old!=null)return old;
            if(next==Long.MAX_VALUE)throw new IllegalStateException("Vessel registration exhausted");
            long n=next++;entries.put(id,n);used.add(n);return n;
        }
        public void restore(UUID id,long serial){
            if(id==null||serial<=0||serial==Long.MAX_VALUE||entries.containsKey(id)||used.contains(serial))throw new IllegalArgumentException("Invalid or duplicate vessel registration");
            entries.put(id,serial);used.add(serial);next=Math.max(next,serial+1);
        }
        public Map<UUID,Long> entries(){return Map.copyOf(entries);}
        public long next(){return next;}
        public void retainCounter(long counter){next=Math.max(next,Math.max(1,counter));}
    }
    private VesselIdentity(){}
}
