package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.ship.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/** One hull transform for the mesh and the seated player. Local axes: nose -Z. */
final class ShipRenderTransform {
    static void tilt(PoseStack p,KestrelEntity ship,float partial,float bank,double units){
        double ey=(ship.swift()?SwiftFit.EYE_Y:NomadHelm.EYE_Y)*units;
        double ez=(ship.swift()?SwiftFit.EYE_Z:NomadHelm.EYE_Z)*units;
        p.translate(0,ey,ez);p.mulPose(Axis.XP.rotationDegrees(-ship.hullPitch(partial)));p.translate(0,-ey,-ez);
        double by=21.0/16*units;
        p.translate(0,by,0);p.mulPose(Axis.ZP.rotationDegrees(bank));p.translate(0,-by,0);
    }
    static void pilot(PoseStack p,KestrelEntity ship,float partial,float yaw){
        // Player renderer already begins at the unbanked passenger origin.
        // Conjugate the shared hull transform into that world-aligned origin;
        // this rotates the avatar AND translates its anchor into the tilted seat.
        double y=ship.swift()?SwiftFit.RIDER_Y:NomadFit.RIDER_Y;
        double z=-(ship.swift()?SwiftFit.RIDER_Z:NomadFit.RIDER_Z);
        float angle=180-yaw;
        p.mulPose(Axis.YP.rotationDegrees(angle));p.translate(0,-y,-z);
        tilt(p,ship,partial,ship.bank(partial),1);
        p.translate(0,y,z);p.mulPose(Axis.YP.rotationDegrees(-angle));
    }
    private ShipRenderTransform(){}
}
