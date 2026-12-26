package com.cyberspectraa.spacesoul.flight;

/** Typed server-validated travel requests, independent of catalogue order and size. */
public record TravelIntent(Kind kind,String destination,int value) {
    public enum Kind {THRUST_OFF,THRUST_ON,TOGGLE,SET_GEAR,TARGET,GUIDE,ENTER,GUIDE_ENTER,MOVE}
    public static TravelIntent control(Kind kind){return new TravelIntent(kind,"",0);}
    public static TravelIntent target(Kind kind,String id){return new TravelIntent(kind,id,0);}
    public static TravelIntent move(int mask){return new TravelIntent(Kind.MOVE,"",mask);}
    public static TravelIntent gear(int value){return new TravelIntent(Kind.SET_GEAR,"",value);}
}
