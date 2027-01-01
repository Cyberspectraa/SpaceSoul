package com.cyberspectraa.spacesoul.flight;
/** Separates personal flight equipment from spacecraft propulsion. No rescue teleport. */
public final class TravelAccess {
    public static boolean permitted(boolean core,boolean creative,boolean spectator,boolean authorizedPilot){
        return core||creative||spectator||authorizedPilot;
    }
    private TravelAccess(){}
}
