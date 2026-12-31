package com.cyberspectraa.spacesoul.ship;
/** Third-person distance measured from the actual pilot eye, in blocks. */
public final class ShipCameraPolicy {
    public static double distance(boolean swift){return swift?14:22;}
    private ShipCameraPolicy(){}
}
