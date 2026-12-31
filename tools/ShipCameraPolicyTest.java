import com.cyberspectraa.spacesoul.ship.ShipCameraPolicy;
public final class ShipCameraPolicyTest{
 public static void main(String[] args){
  if(ShipCameraPolicy.distance(true)<10||ShipCameraPolicy.distance(false)<18||ShipCameraPolicy.distance(false)<=ShipCameraPolicy.distance(true))throw new AssertionError("Camera boom must clear both hulls");
  System.out.println("Ship camera distances clear nominal hulls.");
 }
}
